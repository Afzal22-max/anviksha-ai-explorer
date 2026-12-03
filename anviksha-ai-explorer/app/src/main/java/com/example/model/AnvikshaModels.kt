package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PortalAdminAccent
import com.example.ui.theme.PortalOfficeAccent
import com.example.ui.theme.PortalParentAccent
import com.example.ui.theme.PortalPrincipalAccent
import com.example.ui.theme.PortalRegionalAccent
import com.example.ui.theme.PortalStudentAccent
import com.example.ui.theme.PortalTeacherAccent

data class RolePortal(
    val id: String,
    val number: String,
    val workspaceLabel: String,
    val title: String,
    val description: String,
    val highlights: String,
    val actionLabel: String,
    val portalQueryParam: String,
    val accentColor: Color,
    val isWebManagedNotice: Boolean = false
)

data class NoticeItem(
    val id: String,
    val badge: String,
    val title: String,
    val body: String,
    val publishedAt: String,
    val category: String,
    val isLiveFromServer: Boolean = false
)

data class StoreItem(
    val id: String,
    val category: String,
    val shortCode: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val priceLabel: String,
    val gradientStart: Color,
    val gradientEnd: Color
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class LeadershipProfile(
    val name: String,
    val roleTitle: String,
    val bio: String,
    val responsibilities: String,
    val organization: String
)

data class WebQuickLink(
    val id: String,
    val title: String,
    val subtitle: String,
    val path: String
)

sealed interface ConnectionStatus {
    data object Checking : ConnectionStatus
    data class Connected(
        val latencyMs: Long,
        val serverTitle: String,
        val lastSyncedTime: String,
        val liveNoticeCount: Int
    ) : ConnectionStatus

    data class Unreachable(
        val reason: String,
        val lastAttemptTime: String
    ) : ConnectionStatus
}

object AnvikshaCatalog {
    const val DEFAULT_BASE_URL = "https://anviksha-ai.tail9743c3.ts.net/"
    const val SUPPORT_EMAIL = "schoolos.ai@gmail.com"
    const val SUPPORT_PHONE = "+91 8910 4535 931"

    val rolePortals = listOf(
        RolePortal(
            id = "student",
            number = "01",
            workspaceLabel = "STUDENT WORKSPACE",
            title = "Student portal",
            description = "A personal space to learn, practise and stay organised with 60+ built-in study tools.",
            highlights = "Online classes · Shared whiteboard · AI tutor",
            actionLabel = "Enter as student",
            portalQueryParam = "student",
            accentColor = PortalStudentAccent
        ),
        RolePortal(
            id = "parent",
            number = "02",
            workspaceLabel = "PARENT WORKSPACE",
            title = "Parent portal",
            description = "Keep up with linked child attendance, marks, homework, and school conversations.",
            highlights = "Learner progress · Diary · Messages",
            actionLabel = "Enter as parent",
            portalQueryParam = "parent",
            accentColor = PortalParentAccent
        ),
        RolePortal(
            id = "teacher",
            number = "03",
            workspaceLabel = "TEACHER WORKSPACE",
            title = "Teacher portal",
            description = "Share class resources, run live classes, mark attendance, and keep teaching connected.",
            highlights = "Live classes · Shared whiteboard · Attendance",
            actionLabel = "Enter as teacher",
            portalQueryParam = "teacher",
            accentColor = PortalTeacherAccent
        ),
        RolePortal(
            id = "principal",
            number = "04",
            workspaceLabel = "PRINCIPAL WORKSPACE",
            title = "Principal portal",
            description = "Coordinate the school community, teaching assignments, registers, and store orders.",
            highlights = "School overview · Accounts · Registers",
            actionLabel = "Enter as principal",
            portalQueryParam = "principal",
            accentColor = PortalPrincipalAccent
        ),
        RolePortal(
            id = "admin",
            number = "05",
            workspaceLabel = "ADMINISTRATOR WORKSPACE",
            title = "Administrator portal",
            description = "Managed via the web Admin Portal for onboarding, Feature Control, AI & CMS.",
            highlights = "Schools · AI settings · Live CMS (Web)",
            actionLabel = "Open web admin portal",
            portalQueryParam = "admin",
            accentColor = PortalAdminAccent,
            isWebManagedNotice = true
        ),
        RolePortal(
            id = "regional",
            number = "06",
            workspaceLabel = "REGIONAL OFFICE WORKSPACE",
            title = "Regional office portal",
            description = "Review schools, verification summaries, and analytics for your assigned region.",
            highlights = "Regional command centre · Analytics",
            actionLabel = "Enter as regional office",
            portalQueryParam = "regional",
            accentColor = PortalRegionalAccent
        ),
        RolePortal(
            id = "office",
            number = "07",
            workspaceLabel = "SCHOOL OFFICE WORKSPACE",
            title = "School Office portal",
            description = "Coordinate 15 school departments and 70 staff roles with School Code verification.",
            highlights = "15 departments · 70 staff roles · School Code",
            actionLabel = "Enter as school office",
            portalQueryParam = "office",
            accentColor = PortalOfficeAccent
        )
    )

    val quickLinks = listOf(
        WebQuickLink(
            id = "home",
            title = "Live Website Home",
            subtitle = "Open the full ANVIKSHA AI (SchoolOS-AI) web experience",
            path = "?source=mobile"
        ),
        WebQuickLink(
            id = "register",
            title = "Register a School",
            subtitle = "32-question official school onboarding & evidence upload",
            path = "?source=mobile#register"
        ),
        WebQuickLink(
            id = "forms",
            title = "Public Forms & Enquiries",
            subtitle = "Submit public school forms and enquiries without signing in",
            path = "?source=mobile#contact"
        ),
        WebQuickLink(
            id = "guide",
            title = "User Guide",
            subtitle = "Read platform steps, AI privacy notes and onboarding help",
            path = "user-guide.html"
        ),
        WebQuickLink(
            id = "storeweb",
            title = "Official Store Operations (/storeweb)",
            subtitle = "For platform-issued SchoolOS store managers only",
            path = "storeweb"
        )
    )

    val faqs = listOf(
        FaqItem(
            question = "Who can use ANVIKSHA AI (SchoolOS-AI)?",
            answer = "Students, parents, teachers, principals, regional offices, School Office staff (across 15 departments), and platform administrators each get their own dedicated, permission-scoped portal."
        ),
        FaqItem(
            question = "Does AI make decisions for my school?",
            answer = "No. Configured AI tools assist with explanations, study notes, quizzes, and operational drafts. Teachers and authorized school leaders review outputs and own all official records and decisions."
        ),
        FaqItem(
            question = "What do I need for a live class?",
            answer = "A signed-in teacher and student session, camera and microphone permissions when prompted, and a stable HTTPS connection. The Explorer app handles WebRTC camera/mic permissions automatically when joining."
        ),
        FaqItem(
            question = "Which payment methods can I use in the school store?",
            answer = "Depending on school configuration, checkout supports Cash at School, Direct UPI (manual reference verification), and Razorpay online checkout for approved buyers."
        ),
        FaqItem(
            question = "Can school administrators see my password?",
            answer = "No. Passwords are stored using salted scrypt hashes on the server and cannot be viewed or recovered in plaintext by anyone."
        )
    )

    val leadership = listOf(
        LeadershipProfile(
            name = "MD Afzal",
            roleTitle = "FOUNDER, CEO & CHIEF ADMINISTRATOR, SCHOOLOS AI",
            bio = "MD Afzal founded SchoolOS AI to bring every part of school life — learning, teaching, family communication and administration — into one secure, connected platform.",
            responsibilities = "Overall platform vision and product direction; school onboarding approvals; security, privacy and account governance; AI provider and website configuration.",
            organization = "SchoolOS AI"
        ),
        LeadershipProfile(
            name = "Mr. Arkopal Ray",
            roleTitle = "PGT COMPUTER SCIENCE · PROJECT GUIDE",
            bio = "Mr. Arkopal Ray guides the ANVIKSHA AI project as Project Guide, reviewing the platform's technical design, classroom usefulness and day-to-day school practice.",
            responsibilities = "Project guidance; review of technical design, classroom usefulness, public descriptions and approved project content.",
            organization = "ANVIKSHA AI Project"
        )
    )

    val highlights = listOf(
        "Attendance tracking",
        "Assignments",
        "Quiz practice",
        "Video lessons",
        "Voice notices",
        "Live class whiteboard",
        "Study timer",
        "Study planning",
        "Private messaging",
        "Progress insights"
    )
}
