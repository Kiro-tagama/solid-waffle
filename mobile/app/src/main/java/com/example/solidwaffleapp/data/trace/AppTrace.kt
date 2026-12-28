package com.example.solidwaffleapp.data.trace

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

object AppTrace {
    private const val TAG = "SolidWaffleTrace"

    fun event(area: String, message: String) {
        Log.i(TAG, "[$area] $message")
    }

    fun apiInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request()
        val method = request.method
        val path = request.url.encodedPath
        val startedAt = System.nanoTime()
        event("api", "request method=$method path=$path")

        try {
            val response: Response = chain.proceed(request)
            val durationMs = (System.nanoTime() - startedAt) / 1_000_000
            val responseBytes = response.body?.contentLength()?.takeIf { it >= 0 }?.toString() ?: "unknown"
            event(
                "api",
                "response method=$method path=$path status=${response.code} durationMs=$durationMs responseBytes=$responseBytes"
            )
            response
        } catch (error: IOException) {
            val durationMs = (System.nanoTime() - startedAt) / 1_000_000
            event("api", "failure method=$method path=$path durationMs=$durationMs type=${error.javaClass.simpleName}")
            throw error
        }
    }
}
