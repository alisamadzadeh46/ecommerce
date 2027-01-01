package com.example.ecommerce

import com.example.ecommerce.data.remote.parseApiError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiErrorTest {

    @Test
    fun `reads the message of the server`() {
        assertEquals("Not found.", parseApiError("""{"detail": "Not found."}"""))
        assertEquals("Too short.", parseApiError("""{"password1": ["Too short.", "Too common."]}"""))
        assertEquals("Only 2 left.", parseApiError("""["Only 2 left."]"""))
    }

    @Test
    fun `an answer that is not json has no message`() {
        assertNull(parseApiError("<h1>Server Error (500)</h1>"))
        assertNull(parseApiError(""))
        assertNull(parseApiError("{}"))
    }
}
