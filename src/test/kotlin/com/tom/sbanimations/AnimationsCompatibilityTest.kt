package com.tom.sbanimations

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnimationsCompatibilityTest {

    @Test
    fun `legacy config clamps values and normalizes null updateChannel`() {
        val dir = Files.createTempDirectory("sb-anim-test")
        val cfgPath = dir.resolve("sb-animations.json")
        Files.writeString(cfgPath, """{"enabled": true, "size": 99.0, "speed": -5, "updateChannel": null}""")

        val loaded = AnimationsConfig.loadFromPath(cfgPath)
        assertTrue(loaded.enabled)
        assertEquals(3.0f, loaded.size)
        assertEquals(0, loaded.speed)
        assertEquals("stable", loaded.updateChannel)
        assertEquals(1, loaded.schemaVersion)
    }

    @Test
    fun `corrupt config creates backup and falls back safely`() {
        val dir = Files.createTempDirectory("sb-anim-corrupt")
        val cfgPath = dir.resolve("sb-animations.json")
        Files.writeString(cfgPath, "not json")

        val loaded = AnimationsConfig.loadFromPath(cfgPath)
        assertEquals(0.5f, loaded.size)
        assertEquals("stable", loaded.updateChannel)
        assertTrue(Files.exists(dir.resolve("sb-animations.json.corrupt.bak")))
    }

    @Test
    fun `semver and cleanupOldJars work reliably`() {
        assertTrue(AutoUpdater.compareSemver("v1.3.1", "1.3.1-beta.2+26.2") > 0)
        val tags = """[{"name":"v1.3.1-beta.2"},{"name":"v1.3.0"}]"""
        assertEquals("v1.3.0", AutoUpdater.selectBestTag(tags, includeBeta = false))
        assertEquals("v1.3.1-beta.2", AutoUpdater.selectBestTag(tags, includeBeta = true))

        val modsDir = Files.createTempDirectory("sb-anim-mods")
        val oldJar = Files.createFile(modsDir.resolve("sb-animations-1.2.0+26.2.jar"))
        val curJar = Files.createFile(modsDir.resolve("sb-animations-1.3.1-beta.2+26.2.jar"))
        AutoUpdater.cleanupOldJars(modsDir, curJar)
        assertFalse(Files.exists(oldJar))
        assertTrue(Files.exists(curJar))
    }
}
