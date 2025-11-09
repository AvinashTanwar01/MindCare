// OpenRouterApi.kt
package com.example.blueguard.data

import com.example.mindcareapp.data.OpenRouterRequest
import com.example.mindcareapp.data.OpenRouterResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenRouterApi {
    @POST("chat/completions")
    fun getChatCompletion(
        @Header("Authorization") token: String,
        @Header("HTTP-Referer") referer: String? = null,
        @Header("X-Title") title: String? = null,
        @Body request: OpenRouterRequest
    ): Call<OpenRouterResponse> // ✅ Changed from ResponseBody to OpenRouterResponse
}