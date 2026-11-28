package com.svobnick.planning_poker.api

import org.springframework.messaging.converter.SimpleMessageConverter
import org.springframework.messaging.simp.stomp.StompFrameHandler
import org.springframework.messaging.simp.stomp.StompHeaders
import org.springframework.messaging.simp.stomp.StompSession
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter
import org.springframework.web.socket.client.standard.StandardWebSocketClient
import org.springframework.web.socket.messaging.WebSocketStompClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.lang.reflect.Type
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.concurrent.CompletableFuture
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

val json: JsonMapper = JsonMapper.builder().build()

class Response(val status: Int, val body: String) {
    fun json(): JsonNode = json.readTree(body)
}

/** Plain HTTP calls to the running app, like the browser makes them. */
class Http(port: Int) {
    private val base = "http://localhost:$port"
    private val client = HttpClient.newHttpClient()

    fun get(path: String): Response = send(HttpRequest.newBuilder(URI(base + path)).GET())

    fun post(path: String, body: Any): Response = postAsync(path, body).get(10, TimeUnit.SECONDS)

    fun postAsync(path: String, body: Any): CompletableFuture<Response> {
        val text = body as? String ?: json.writeValueAsString(body)
        val request = HttpRequest.newBuilder(URI(base + path))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(text))
        return client.sendAsync(request.build(), HttpResponse.BodyHandlers.ofString())
            .thenApply { Response(it.statusCode(), it.body()) }
    }

    private fun send(request: HttpRequest.Builder): Response =
        client.send(request.build(), HttpResponse.BodyHandlers.ofString()).let { Response(it.statusCode(), it.body()) }
}

/** A browser tab's WebSocket connection. Messages land in queues, one per subscription. */
class Stomp(port: Int) : AutoCloseable {
    private val client = WebSocketStompClient(StandardWebSocketClient()).apply {
        messageConverter = SimpleMessageConverter()
    }
    private val session: StompSession =
        client.connectAsync("ws://localhost:$port/poker", object : StompSessionHandlerAdapter() {}).get(5, TimeUnit.SECONDS)

    fun subscribe(destination: String): LinkedBlockingQueue<String> {
        val queue = LinkedBlockingQueue<String>()
        session.subscribe(destination, object : StompFrameHandler {
            override fun getPayloadType(headers: StompHeaders): Type = ByteArray::class.java
            override fun handleFrame(headers: StompHeaders, payload: Any?) {
                queue.add(String(payload as ByteArray))
            }
        })
        return queue
    }

    fun send(destination: String, body: String) {
        session.send(destination, body.toByteArray())
    }

    // The server handles frames of one connection in order, so once it answers a later frame
    // the subscriptions made before it are registered too. A rename echoes back on /task/name.
    fun sync(roomId: String, taskId: String, name: String) {
        val names = subscribe("/task/name/$roomId")
        send("/app/change-name/$roomId", json.writeValueAsString(mapOf("taskId" to taskId, "taskname" to name)))
        checkNotNull(names.poll(5, TimeUnit.SECONDS)) { "no answer from the server" }
    }

    override fun close() {
        if (session.isConnected) session.disconnect()
        client.stop()
    }
}

fun <T> LinkedBlockingQueue<T>.next(): T = checkNotNull(poll(5, TimeUnit.SECONDS)) { "no message in 5 seconds" }
