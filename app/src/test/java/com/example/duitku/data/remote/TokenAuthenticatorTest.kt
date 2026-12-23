package com.example.duitku.data.remote

import com.example.duitku.data.local.TokenStorage
import com.sun.net.httpserver.HttpServer
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger

class TokenAuthenticatorTest {

    private lateinit var server: HttpServer
    private lateinit var baseUrl: String
    private val protectedHits = AtomicInteger(0)
    private val refreshHits = AtomicInteger(0)
    private var refreshStatusCode = 200
    private var refreshBody = """{"success":true,"message":"ok","data":{"access_token":"new-token"}}"""
    private var requiredToken = "new-token"

    private class FakeTokenStorage(
        var accessToken: String? = null,
        var refreshToken: String? = null
    ) : TokenStorage {
        var cleared = false
        var expiredNotified = false

        override suspend fun getAccessToken(): String? = accessToken
        override suspend fun getRefreshToken(): String? = refreshToken
        override suspend fun updateAccessToken(accessToken: String) {
            this.accessToken = accessToken
        }

        override suspend fun clearSession(notifyExpired: Boolean) {
            cleared = true
            expiredNotified = notifyExpired
            accessToken = null
            refreshToken = null
        }
    }

    @Before
    fun setUp() {
        protectedHits.set(0)
        refreshHits.set(0)
        refreshStatusCode = 200
        refreshBody = """{"success":true,"message":"ok","data":{"access_token":"new-token"}}"""
        requiredToken = "new-token"

        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/wallets") { exchange ->
            protectedHits.incrementAndGet()
            val auth = exchange.requestHeaders.getFirst("Authorization")
            val (code, body) = if (auth == "Bearer $requiredToken") {
                200 to """{"success":true}"""
            } else {
                401 to """{"success":false,"message":"expired"}"""
            }
            val bytes = body.toByteArray()
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.createContext("/api/auth/refresh") { exchange ->
            refreshHits.incrementAndGet()
            val bytes = refreshBody.toByteArray()
            exchange.sendResponseHeaders(refreshStatusCode, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        baseUrl = "http://127.0.0.1:${server.address.port}/api/"
    }

    @After
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun refreshesTokenOn401AndRetriesRequest() {
        val storage = FakeTokenStorage(accessToken = "old-token", refreshToken = "valid-refresh")
        val client = ApiClient(storage, baseUrl)
        val request = Request.Builder().url("${baseUrl}wallets").build()

        val response = client.retrofit.callFactory().newCall(request).execute()

        assertEquals(200, response.code)
        assertEquals("new-token", storage.accessToken)
        assertEquals(2, protectedHits.get())
        assertEquals(1, refreshHits.get())
        assertFalse(storage.cleared)
        response.close()
    }

    @Test
    fun clearsSessionWhenRefreshReturns401() {
        refreshStatusCode = 401
        refreshBody = """{"success":false,"message":"invalid refresh"}"""
        val storage = FakeTokenStorage(accessToken = "old-token", refreshToken = "expired-refresh")
        val client = ApiClient(storage, baseUrl)
        val request = Request.Builder().url("${baseUrl}wallets").build()

        val response = client.retrofit.callFactory().newCall(request).execute()

        assertEquals(401, response.code)
        assertEquals(1, refreshHits.get())
        assertTrue(storage.cleared)
        assertTrue(storage.expiredNotified)
        assertNull(storage.accessToken)
        response.close()
    }

    @Test
    fun stopsRetryingWhenRetriedRequestStillReturns401() {
        requiredToken = "different-token"
        val storage = FakeTokenStorage(accessToken = "old-token", refreshToken = "valid-refresh")
        val client = ApiClient(storage, baseUrl)
        val request = Request.Builder().url("${baseUrl}wallets").build()

        val response = client.retrofit.callFactory().newCall(request).execute()

        assertEquals(401, response.code)
        assertEquals(2, protectedHits.get())
        assertEquals(1, refreshHits.get())
        assertTrue(storage.cleared)
        assertTrue(storage.expiredNotified)
        response.close()
    }

    @Test
    fun skipsAuthorizationHeaderOnPublicAuthPaths() {
        assertTrue(AuthInterceptor.isPublicAuthPath("/api/auth/login"))
        assertTrue(AuthInterceptor.isPublicAuthPath("/api/auth/register"))
        assertTrue(AuthInterceptor.isPublicAuthPath("/api/auth/refresh"))
        assertFalse(AuthInterceptor.isPublicAuthPath("/api/wallets"))
    }
}
