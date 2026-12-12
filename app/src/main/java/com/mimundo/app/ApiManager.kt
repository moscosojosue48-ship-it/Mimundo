package com.mimundo.app

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

object ApiManager {
    private val client = OkHttpClient()

    fun enviarMensaje(apiKey: String, prompt: String, callback: (String) -> Unit) {
        val json = JSONObject().apply {
            put("model", "gpt-3.5-turbo") 
            put("messages", org.json.JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            }))
        }
        val body = json.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Error de red: ${e.message}")
            }
            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { 
                    callback(it) 
                }
            }
        })
    }
}
