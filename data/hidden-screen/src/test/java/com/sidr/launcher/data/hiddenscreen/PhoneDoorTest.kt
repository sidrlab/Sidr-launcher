package com.sidr.launcher.data.hiddenscreen

import com.flyfishxu.kadb.exception.AdbPairAuthException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLProtocolException

class PhoneDoorTest {
    /** One left alive would keep its rights after they are revoked. */
    @Test fun `a new helper replaces the old one`() =
        assertTrue(PhoneDoor.helperCommand("com.sidr", "/base.apk").startsWith("kill \$(pidof sidr_hidden)"))

    /** The phone refuses a key after the handshake, where Kadb no longer gives the refusal its own name. */
    @Test fun `a refused key is known from a connection that did not work out`() {
        val refused = SSLProtocolException("Read error: ssl=0xb400007d8c0adec8: Failure in SSL library, usually a protocol error")
        for (e in listOf(refused, IOException("wrapped", refused), AdbPairAuthException())) assertTrue("$e", keyRefused(e))
        for (e in listOf(ConnectException(), SocketTimeoutException(), EOFException())) assertFalse("$e", keyRefused(e))
    }
}
