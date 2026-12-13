package com.example.techtrack
import org.junit.Test
import org.junit.Assert.*

class AddressTest {
    @Test fun optionalOrValid() {
        listOf("", "0.0.0.0","192.0.2.20","255.255.255.255").forEach { assertTrue(validAddress(it)) }
    }
    @Test fun malformed() {
        listOf("1.2.3", "1.2.3.4.5", "256.0.0.0", "a.b.c.d", "1..2.3", "-1.2.3.4","1234.0.0.1").forEach { assertFalse(validAddress(it)) }
    }
}
