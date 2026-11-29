package com.robin.claudeusage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * CCRM-88 (Scoped Queries): the main manifest asks for no broad package visibility, and
 * its `<queries>` names exactly what the code probes — the browsers the sign-in picker
 * looks for. CCRM-124 (Tap to All) removed the provider apps: no notification tap opens
 * one any more, so no `<package>` line may come back.
 */
class ManifestQueriesTest {

    private val android = "http://schemas.android.com/apk/res/android"

    // Gradle runs unit tests from the module directory.
    private val manifest = DocumentBuilderFactory.newInstance()
        .apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse(File("src/main/AndroidManifest.xml"))
        .documentElement

    private fun Element.all(tag: String): List<Element> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    @Test
    fun `QUERY_ALL_PACKAGES is not requested`() {
        val permissions = manifest.all("uses-permission").map { it.getAttributeNS(android, "name") }
        assertFalse(permissions.contains("android.permission.QUERY_ALL_PACKAGES"))
    }

    @Test
    fun `CCRM-124 no package is visible by name - the provider apps went with the tap setting`() {
        val queries = manifest.all("queries").single()
        assertEquals(emptyList<String>(), queries.all("package").map { it.getAttributeNS(android, "name") })
    }

    @Test
    fun `the browser query matches the picker's probe`() {
        val intent = manifest.all("queries").single().all("intent").single()
        assertEquals(
            listOf("android.intent.action.VIEW"),
            intent.all("action").map { it.getAttributeNS(android, "name") },
        )
        assertEquals(
            listOf("android.intent.category.BROWSABLE"),
            intent.all("category").map { it.getAttributeNS(android, "name") },
        )
        assertEquals(listOf("https"), intent.all("data").map { it.getAttributeNS(android, "scheme") })
    }
}
