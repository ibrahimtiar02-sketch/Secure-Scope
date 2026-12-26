package com.securescope

import com.securescope.core.common.HashUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class HashUtilsTest {

    @Test
    fun computesKnownSha256() {
        val expected = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824"
        val actual = HashUtils.sha256Hex(ByteArrayInputStream("hello".toByteArray()))
        assertEquals(expected, actual)
    }

    @Test(expected = IllegalStateException::class)
    fun enforcesStreamMaxByteLimit() {
        HashUtils.sha256Hex(ByteArrayInputStream("0123456789".toByteArray()), maxBytes = 5)
    }
}
