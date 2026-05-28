package com.example

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Generates funny Bengali captions for a meme context or description.
     */
    suspend fun generateBengaliCaptions(userPrompt: String, category: String, templateTitle: String): List<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder")
            return@withContext getMockBengaliCaptions(category, templateTitle)
        }

        val promptText = """
            You are 'Hriday Meme Maker AI', an expert in Bangladeshi meme culture and colloquial Bengali humor.
            Create 3 funny, highly engaging, and relatable Bengali caption options for a meme.
            
            Meme Template Name: $templateTitle
            Category: $category
            User Prompt / Incident Description: $userPrompt
            
            Requirements:
            - Write in casual, conversational Bengali (using local slang like "প্যারা", "চিল", "ভাই কি শুরু করলা", "টুরু লাভ", "খেলা হবে" where appropriate).
            - Separate the 3 caption options with a newline and a number prefix like "1. ", "2. ", "3. ". Do not add additional explanations or English text. Only output the captions.
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", promptText)
                        })
                    })
                })
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Request failed with code ${response.code}")
                    return@withContext getMockBengaliCaptions(category, templateTitle)
                }

                val bodyString = response.body?.string() ?: ""
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.getJSONObject("content")
                val parts = content.getJSONArray("parts")
                val text = parts.getJSONObject(0).getString("text")

                // Extract captions split by newlines
                val lines = text.split("\n")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .map { line ->
                        // strip numbers e.g. "1. Caption" -> "Caption"
                        if (line.matches(Regex("^\\d+\\.\\s*.*"))) {
                            line.replaceFirst(Regex("^\\d+\\.\\s*"), "")
                        } else {
                            line
                        }
                    }
                
                if (lines.isNotEmpty()) {
                    lines.take(3)
                } else {
                    getMockBengaliCaptions(category, templateTitle)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API: ${e.message}", e)
            getMockBengaliCaptions(category, templateTitle)
        }
    }

    private fun getMockBengaliCaptions(category: String, title: String): List<String> {
        return when (category) {
            "Funny" -> listOf(
                "ভাইরে ভাই! এগুলা কি দেখতেছি লাইফে? 😂",
                "প্যারা নাই ভাই, লাইফটা জাস্ট চিল করুন! 😎",
                "ভাই কি শুরু করলা? একদম খেলা হবে! 🔥"
            )
            "Love" -> listOf(
                "ও মা গো, এটা তো পুরো টুরু লাভ! 💖",
                "অভিমানী মিষ্টি ক্রাশ, তুমিই আমার সোনা পাখি! 🥺",
                "প্রথম দেখাতেই কলার খোসায় পিছলে পড়ার মতো ক্রাশ খাইলাম! 😍"
            )
            "School" -> listOf(
                "পরীক্ষার আগের রাতে পুরো সিলেবাস শেষ করার আকাশকুসুম চিন্তা! 📚",
                "রোল ১ যখন ২০ এ ২০ পেয়ে কান্নাকাটি করে, মেজাজ কেমন লাগে! 🤓",
                "লাস্ট বেঞ্চের রাজারা ক্লাসের প্রাণ, বাকিরা তো সাইলেন্ট স্পেক্টেইটর! 👑"
            )
            "Office" -> listOf(
                "অবশেষে শুক্রবার! ল্যাপটপ বন্ধ করার পরম শান্তি! 🎉",
                "ছুটির ৫ মিনিট আগে বসের নতুন কাজ দেওয়ার অপার্থিব সুখ! 😭",
                "কাজের চাপ যখন পাহাড়সম অথচ স্যালারি জাস্ট টম এন্ড জেরি টাইপ! 💸"
            )
            "Eid" -> listOf(
                "সালামি নিয়ে বড় ভাইদের সাথে বাজেট অধিবেশন শুরু! 🧧",
                "ঈদের সেমাই খাওয়ার রেকর্ড এ বছরও ভেঙে দিলাম! 🍜",
                "পাঞ্জাবি ফিটিং নিয়ে যখন বন্ধুরা হাসাহাসি করে! 🥋"
            )
            "Kurbani" -> listOf(
                "ব্যাপারি বলল ৩ লাখ, আমি বুক ফুলায়ে বললাম ৮০ হাজার! 🐂",
                "গরু যখন রশি ছিঁড়ে এলাকা প্রকম্পিত করে দৌড়ায়! 🏃‍♂️",
                "মাংস কাটার ওস্তাদদের স্যালুট, আমরা শুধু খাইয়া চিল করি! 🥩"
            )
            "Chattogram" -> listOf(
                "ওদা বাজি, কনে যান? মেজ্বান ভাত খাইতে আসবেন তো? 🗣️",
                "মেজবানি লাল মাংস খেয়ে কান দিয়ে ধোঁয়া বের হওয়া স্বাভাবিক! 🌶️",
                "চাটগাঁইয়া শ্বশুরবাড়ির ৫৭ পদের আদর খাওয়ানোর ঐতিহ্য! 🐟"
            )
            else -> listOf(
                "ভাই কি শুরু করলা? এর চেয়ে মেজবানি লাল মাংস খাওয়াইতা! 😂",
                "সারা জীবন একই কস্ট, ডাবল কাচ্চি চেয়ে সিঙ্গেল পাওয়া! 🍲",
                "এবার হবে জমজমাট খেলা, দেখে যাও বাংলার মেলা! 🎡"
            )
        }
    }
}
