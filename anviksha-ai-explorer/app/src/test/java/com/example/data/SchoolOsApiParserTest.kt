package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolOsApiParserTest {
    @Test
    fun routesSchoolOfficeToItsDedicatedWebsiteSignIn() {
        assertEquals("school-office", SchoolOsPortalRoutes.nativePortalPath("office"))
        assertEquals(null, SchoolOsPortalRoutes.nativePortalPath("student"))
    }

    @Test
    fun parsesPublishedStoreCatalogAndKeepsImagesOnTheWebsiteOrigin() {
        val result = SchoolOsApiParser.parseStoreCatalog(
            """
                {
                  "settings": {
                    "storeName": "North School Store",
                    "storeIntro": "Published school products",
                    "currency": "INR"
                  },
                  "catalog": [
                    {
                      "id": "bag-1",
                      "name": "School bag",
                      "description": "A school backpack",
                      "category": "Bags",
                      "pricePaise": 135000,
                      "imageUrl": "/api/store/products/bag-1/image"
                    },
                    {
                      "id": "uniform-1",
                      "name": "Uniform",
                      "description": "A school uniform",
                      "category": "Uniforms",
                      "pricePaise": 120000,
                      "imageUrl": "https://images.example.net/uniform.jpg"
                    }
                  ]
                }
            """.trimIndent(),
            "https://school.example.org/"
        )

        assertEquals("North School Store", result.name)
        assertEquals("Published school products", result.intro)
        assertEquals(2, result.items.size)
        assertTrue(result.items[0].priceLabel.contains("1,350.00"))
        assertEquals(
            "https://school.example.org/api/store/products/bag-1/image",
            result.items[0].imageUrl
        )
        assertNull(result.items[1].imageUrl)
    }

    @Test
    fun parsesOnlyPublishedPublicNoticesFromTheWebsiteApiShape() {
        val notices = SchoolOsApiParser.parsePublicNotices(
            """
                {
                  "notices": [
                    {
                      "id": "notice-1",
                      "title": "School closed",
                      "body": "The campus is closed tomorrow.",
                      "createdAt": "2026-12-01T10:00:00.000Z"
                    },
                    {
                      "id": "notice-2",
                      "title": "Incomplete notice",
                      "body": ""
                    }
                  ]
                }
            """.trimIndent()
        )

        assertEquals(1, notices.size)
        assertEquals("School closed", notices.single().title)
        assertEquals("2026-12-01T10:00:00.000Z", notices.single().publishedAt)
        assertTrue(notices.single().isLiveFromServer)
    }
}
