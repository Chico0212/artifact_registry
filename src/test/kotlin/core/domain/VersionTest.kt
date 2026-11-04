package core.domain

import core.domain.exceptions.InvalidVersionException
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VersionTest {

    @Test
    fun `create version`() {
        val version = Version.parse("1.2.3")

        assertEquals("1.2.3", version.toString())
    }

    @Test
    fun `fail to create version`() {
        assertFailsWith<InvalidVersionException> { Version.parse("") }
        assertFailsWith<InvalidVersionException> { Version.parse("1.2.3/4") }
        assertFailsWith<InvalidVersionException> { Version.parse("1\\2\\3/4") }
    }
}