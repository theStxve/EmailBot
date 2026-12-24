package com.example.emailbot.mail

import com.example.emailbot.data.EmailTask
import com.example.emailbot.data.SecurityType
import com.example.emailbot.data.SmtpSettings
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.Collections
import kotlin.concurrent.thread

/** Runs against a small SMTP server on this machine. No mail ever leaves it. */
class SmtpClientTest {

    private val server = ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))
    private val mails = Collections.synchronizedList(mutableListOf<String>())

    /** The server takes the mail but hangs up instead of confirming it. */
    @Volatile private var dropConfirmation = false

    init {
        thread(isDaemon = true) {
            runCatching { while (true) server.accept().use { runCatching { serve(it) } } }
        }
    }

    @After fun tearDown() = server.close()

    private fun serve(socket: Socket) {
        val input = socket.getInputStream().bufferedReader()
        val out = socket.getOutputStream()
        fun reply(line: String) { out.write("$line\r\n".toByteArray()); out.flush() }
        reply("220 test")
        while (true) {
            val line = input.readLine() ?: return
            when (line.take(4).uppercase()) {
                "EHLO" -> reply("250-test\r\n250 AUTH PLAIN")
                "AUTH" -> reply("235 ok")
                "DATA" -> {
                    reply("354 go")
                    mails += generateSequence { input.readLine() }.takeWhile { it != "." }.joinToString("\n")
                    if (dropConfirmation) return
                    reply("250 ok")
                }
                "QUIT" -> { reply("221 bye"); return }
                else -> reply("250 ok")
            }
        }
    }

    private val task = EmailTask(id = 1, recipientTo = "empfaenger@example.org", subject = "Test", body = "Hallo")

    private fun send(messageId: String) = SmtpClient.send(
        task,
        SmtpSettings(host = "127.0.0.1", port = server.localPort, username = "absender@example.org", password = "x", security = SecurityType.NONE),
        messageId
    )

    private fun String.header(name: String) = lines().single { it.startsWith("$name:") }.substringAfter(':').trim()

    @Test fun mailCarriesTheGivenMessageId() {
        send("job-1")
        assertEquals("<job-1@example.org>", mails.single().header("Message-ID"))
        assertEquals("Test", mails.single().header("Subject"))
    }

    @Test fun retryAfterLostConfirmationIsTheSameMail() {
        dropConfirmation = true
        try {
            send("job-1")
            fail("a lost confirmation must be an error")
        } catch (e: Exception) {
            assertTrue("a retry must be possible: $e", e !is PermanentSendException)
        }
        dropConfirmation = false
        send("job-1")
        send("job-2")
        val ids = mails.map { it.header("Message-ID") }
        assertEquals(3, ids.size)
        assertEquals(ids[0], ids[1])
        assertNotEquals(ids[1], ids[2])
    }
}
