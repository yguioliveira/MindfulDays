package dev.mindfuldays.app

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.net.ServerSocket
import kotlin.concurrent.thread

class ReflectionClientTest {
    private fun exchange(status: Int, body: String): String {
        ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1")).use { listener ->
            val worker = thread {
                listener.accept().use { socket ->
                    val reader = socket.getInputStream().bufferedReader()
                    var length = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        if (line.startsWith("Content-Length:", true)) length=line.substringAfter(':').trim().toInt()
                    }
                    repeat(length) { reader.read() }
                    val bytes=body.toByteArray()
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 $status Result\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(bytes); flush()
                    }
                }
            }
            try { return runBlocking { ReflectionClient("http://127.0.0.1:${listener.localPort}/reflection").fetch(1,"en") } }
            finally { worker.join(2000) }
        }
    }
    @Test fun parsesReflectionOverHttp() { assertEquals("Practice.",exchange(200,"""{"text":"Practice."}""")) }
    @Test fun rejectsUnavailableAndMalformedResponses() {
        for ((status,body) in listOf(503 to "{}",200 to "invalid",200 to "{}")) {
            assertThrows(IOException::class.java) { exchange(status,body) }
        }
    }
}
