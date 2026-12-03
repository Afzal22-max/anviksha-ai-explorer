package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnvikshaCatalog
import com.example.model.ConnectionStatus
import com.example.model.NoticeItem
import com.example.model.StoreItem
import com.example.ui.theme.StoreBagsEnd
import com.example.ui.theme.StoreBagsStart
import com.example.ui.theme.StoreSportsEnd
import com.example.ui.theme.StoreSportsStart
import com.example.ui.theme.StoreStationeryEnd
import com.example.ui.theme.StoreStationeryStart
import com.example.ui.theme.StoreUniformsEnd
import com.example.ui.theme.StoreUniformsStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.net.URI
import java.net.UnknownHostException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Currency
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "anviksha_explorer_prefs")

data class LiveSyncResult(
    val status: ConnectionStatus,
    val notices: List<NoticeItem>,
    val storeName: String,
    val storeIntro: String,
    val storeItems: List<StoreItem>,
    val discoveredPortalPaths: Map<String, String>
)

internal object SchoolOsPortalRoutes {
    fun nativePortalPath(portalQueryParam: String): String? = when (portalQueryParam) {
        "office" -> "school-office"
        else -> null
    }
}

internal data class LiveStoreCatalog(
    val name: String,
    val intro: String,
    val items: List<StoreItem>
)

internal object SchoolOsApiParser {
    fun parseStoreCatalog(raw: String, baseUrl: String): LiveStoreCatalog {
        val results = mutableListOf<StoreItem>()
        val root = JSONObject(raw)
        val settings = root.optJSONObject("settings")
        val currencyCode = settings?.optString("currency").orEmpty().ifBlank { "INR" }
        val currency = Currency.getInstance(currencyCode)
        val priceFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            this.currency = currency
            minimumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
            maximumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
        }
        val catalog = root.optJSONArray("catalog")
            ?: throw IOException("The public store response did not contain a catalog.")
        for (i in 0 until catalog.length()) {
            val item = catalog.optJSONObject(i) ?: continue
            val title = item.optString("name").trim()
            val description = item.optString("description").trim()
            val category = item.optString("category").ifBlank { "School" }.trim()
            val pricePaise = item.optLong("pricePaise", -1L)
            if (title.isBlank() || pricePaise < 0L) continue

            val (start, end, code) = when {
                category.contains("Bag", true) -> Triple(StoreBagsStart, StoreBagsEnd, "SB")
                category.contains("Sport", true) -> Triple(StoreSportsStart, StoreSportsEnd, "SS")
                category.contains("Stationery", true) -> Triple(StoreStationeryStart, StoreStationeryEnd, "SK")
                else -> Triple(StoreUniformsStart, StoreUniformsEnd, "SU")
            }
            results.add(
                StoreItem(
                    id = item.optString("id").ifBlank { "live_store_$i" },
                    category = category,
                    shortCode = code,
                    title = title,
                    description = description.ifBlank { "Available via connected School Store." },
                    imageUrl = sameOriginImageUrl(baseUrl, item.optString("imageUrl")),
                    priceLabel = priceFormatter.format(pricePaise / 100.0),
                    gradientStart = start,
                    gradientEnd = end
                )
            )
        }
        return LiveStoreCatalog(
            name = settings?.optString("storeName").orEmpty().ifBlank { "School Store" },
            intro = settings?.optString("storeIntro").orEmpty(),
            items = results
        )
    }

    fun parsePublicNotices(raw: String): List<NoticeItem> {
        val results = mutableListOf<NoticeItem>()
        val root = JSONObject(raw)
        val notices = root.optJSONArray("notices")
            ?: throw IOException("The public notices response did not contain a notices list.")
        for (i in 0 until notices.length()) {
            val item = notices.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            val body = item.optString("body").trim()
            if (title.isBlank() || body.isBlank()) continue
            val date = item.optString("createdAt").ifBlank { "Live from website" }
            results.add(
                NoticeItem(
                    id = item.optString("id").ifBlank { "live_$i" },
                    badge = "SCHOOL-WIDE NOTICE · SCHOOLOS-AI",
                    title = title,
                    body = body,
                    publishedAt = date,
                    category = "School-Wide",
                    isLiveFromServer = true
                )
            )
        }
        return results
    }

    private fun sameOriginImageUrl(baseUrl: String, rawImageUrl: String): String? {
        val imageUrl = rawImageUrl.trim()
        if (imageUrl.isBlank()) return null
        val normalizedBase = AnvikshaRepository.normalizeBaseUrl(baseUrl)
        if (imageUrl.startsWith("/")) return "$normalizedBase${imageUrl.trimStart('/')}"
        if (!imageUrl.startsWith("https://", ignoreCase = true)) return null
        return try {
            val baseUri = URI(normalizedBase)
            val imageUri = URI(imageUrl)
            if (imageUri.host.equals(baseUri.host, ignoreCase = true) && imageUri.port == baseUri.port) {
                imageUri.toString()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}

class AnvikshaRepository(private val context: Context) {

    private val serverUrlKey = stringPreferencesKey("server_base_url")

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    val serverUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        normalizeBaseUrl(prefs[serverUrlKey] ?: AnvikshaCatalog.DEFAULT_BASE_URL)
    }

    suspend fun getServerUrl(): String = serverUrlFlow.first()

    suspend fun saveServerUrl(rawUrl: String) {
        val normalized = normalizeBaseUrl(rawUrl)
        context.dataStore.edit { prefs ->
            prefs[serverUrlKey] = normalized
        }
    }

    suspend fun resetServerUrl() {
        context.dataStore.edit { prefs ->
            prefs[serverUrlKey] = AnvikshaCatalog.DEFAULT_BASE_URL
        }
    }

    fun buildPortalUrl(
        baseUrl: String,
        portalQueryParam: String,
        discoveredPaths: Map<String, String> = emptyMap()
    ): String {
        val cleanBase = normalizeBaseUrl(baseUrl)
        SchoolOsPortalRoutes.nativePortalPath(portalQueryParam)?.let { path ->
            return buildPathUrl(cleanBase, path)
        }
        val discovered = discoveredPaths[portalQueryParam]
        if (!discovered.isNullOrBlank()) {
            return if (discovered.startsWith("http://") || discovered.startsWith("https://")) {
                discovered
            } else {
                buildPathUrl(cleanBase, discovered)
            }
        }
        return "${cleanBase}?source=mobile&portal=$portalQueryParam"
    }

    fun buildPathUrl(baseUrl: String, path: String): String {
        val cleanBase = normalizeBaseUrl(baseUrl)
        val trimmed = path.trimStart('/')
        return when {
            trimmed.isEmpty() -> cleanBase
            trimmed.startsWith("?") || trimmed.startsWith("#") -> "$cleanBase$trimmed"
            else -> "$cleanBase$trimmed"
        }
    }

    suspend fun syncFromWebsite(baseUrl: String): LiveSyncResult = withContext(Dispatchers.IO) {
        val cleanBase = normalizeBaseUrl(baseUrl)
        val nowTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val startNs = System.nanoTime()

        try {
            val homeRequest = Request.Builder()
                .url(cleanBase)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36 AnvikshaExplorer/1.0"
                )
                .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
                .build()

            val homeResponse = httpClient.newCall(homeRequest).execute()
            val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)

            homeResponse.use { response ->
                if (!response.isSuccessful) {
                    return@withContext LiveSyncResult(
                        status = ConnectionStatus.Unreachable(
                            reason = "Server responded with HTTP ${response.code}",
                            lastAttemptTime = nowTime
                        ),
                        notices = emptyList(),
                        storeName = "",
                        storeIntro = "",
                        storeItems = emptyList(),
                        discoveredPortalPaths = emptyMap()
                    )
                }

                val htmlBody = response.body?.string().orEmpty()
                val pageTitle = extractHtmlTitle(htmlBody).ifBlank { "ANVIKSHA AI (SchoolOS-AI)" }
                val discoveredPortals = discoverPortalPaths(htmlBody)
                val liveNotices = fetchNoticesFromWebsite(cleanBase)
                val liveStore = fetchStoreFromWebsite(cleanBase)

                LiveSyncResult(
                    status = ConnectionStatus.Connected(
                        latencyMs = latencyMs,
                        serverTitle = pageTitle,
                        lastSyncedTime = nowTime,
                        liveNoticeCount = liveNotices.size
                    ),
                    notices = liveNotices,
                    storeName = liveStore.name,
                    storeIntro = liveStore.intro,
                    storeItems = liveStore.items,
                    discoveredPortalPaths = discoveredPortals
                )
            }
        } catch (e: UnknownHostException) {
            LiveSyncResult(
                status = ConnectionStatus.Unreachable(
                    reason = "DNS could not resolve host. Connect Tailscale VPN or verify server URL.",
                    lastAttemptTime = nowTime
                ),
                notices = emptyList(),
                storeName = "",
                storeIntro = "",
                storeItems = emptyList(),
                discoveredPortalPaths = emptyMap()
            )
        } catch (e: Exception) {
            val message = e.localizedMessage?.take(120)
                ?: "Unable to reach host (check Tailscale VPN or Internet)"
            LiveSyncResult(
                status = ConnectionStatus.Unreachable(
                    reason = message,
                    lastAttemptTime = nowTime
                ),
                notices = emptyList(),
                storeName = "",
                storeIntro = "",
                storeItems = emptyList(),
                discoveredPortalPaths = emptyMap()
            )
        }
    }

    private fun discoverPortalPaths(html: String): Map<String, String> {
        if (html.isBlank()) return emptyMap()
        val map = mutableMapOf<String, String>()
        // Match links like href="/?portal=student" or href="/login?portal=teacher" or href="/portal/student"
        val portalParamRegex = Regex("""(?:href|to)=["']([^"']*[?&]portal=([a-zA-Z0-9_-]+)[^"']*)["']""")
        portalParamRegex.findAll(html).forEach { m ->
            val fullPath = m.groupValues[1]
            val roleKey = m.groupValues[2].lowercase(Locale.ROOT)
            val normalizedKey = when (roleKey) {
                "school-office", "school_office", "schooloffice" -> "office"
                else -> roleKey
            }
            if (!map.containsKey(normalizedKey)) {
                map[normalizedKey] = fullPath
            }
        }
        return map
    }

    private fun fetchNoticesFromWebsite(cleanBase: String): List<NoticeItem> {
        val raw = fetchJson(cleanBase, "api/notices/public")
        return SchoolOsApiParser.parsePublicNotices(raw)
    }

    private fun fetchStoreFromWebsite(cleanBase: String): LiveStoreCatalog {
        val raw = fetchJson(cleanBase, "api/store/public")
        return SchoolOsApiParser.parseStoreCatalog(raw, cleanBase)
    }

    private fun fetchJson(cleanBase: String, path: String): String {
        val request = Request.Builder()
            .url("$cleanBase$path")
            .header("Accept", "application/json")
            .build()
        return httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("$path returned HTTP ${response.code}")
            }
            response.body?.string()?.trim()?.takeIf { it.isNotEmpty() }
                ?: throw IOException("$path returned an empty response")
        }
    }

    private fun extractHtmlTitle(html: String): String {
        val match = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html) ?: return ""
        return stripTags(match.groupValues[1])
    }

    private fun stripTags(input: String): String {
        return input
            .replace(Regex("<[^>]+>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    companion object {
        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return AnvikshaCatalog.DEFAULT_BASE_URL
            val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
