package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object SpamAiDetector {
    data class ScanResult(
        val isSpam: Boolean,
        val confidence: Float,
        val reason: String?,
        val detectedIndicators: List<String>,
        val category: String = if (isSpam) "SMISHING" else "LEGITIMO",
        val engineUsed: String = "Modelo Local Autónomo KDF"
    )

    private val suspiciousKeywords = listOf(
        "urgente", "bloqueada", "cuenta suspendida", "tarjeta cancelada", "tarjeta bloqueada",
        "has ganado", "premio", "felicidades", "reclamo", "sorteo",
        "código de verificación", "transfiere", "banco", "actualizar datos",
        "inicia sesión aquí", "reclamar recompensa", "haga clic aquí", "paquete retenido",
        "entrega pendiente", "costo aduanal", "spei retenido", "último aviso",
        "multa pendiente", "sat", "cfe adeudo", "duplica tu dinero", "inversión garantizada"
    )

    private val suspiciousUrlPatterns = listOf(
        "bit.ly", "tinyurl", "cutt.ly", "banco-seguro", "verify-account",
        "promo-kdf", "gift-card", "acceso-directo", "premio-latam", "login-update",
        "t.co", "is.gd", "ow.ly", "goo.gl", "cuenta-actualiza", "bancamovil-segura"
    )

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    fun isGeminiConfigured(): Boolean {
        val key = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

    /**
     * Primary AI analysis pipeline:
     * Attempts Gemini AI API (gemini-flash-latest) if API key is present or requested.
     * Automatically and seamlessly falls back to the high-performance on-device local model.
     */
    suspend fun classifyMessage(text: String, enginePreference: String = "AUTO"): ScanResult = withContext(Dispatchers.IO) {
        if (enginePreference != "LOCAL" && isGeminiConfigured()) {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=$apiKey"

                val prompt = "Eres un clasificador experto en ciberseguridad móvil especializado en detección de SMS/RCS Spam, Phishing y Smishing. " +
                        "Analiza el siguiente mensaje y responde ÚNICAMENTE con un objeto JSON válido con los campos exactos: " +
                        "\"isSpam\" (booleano), \"confidence\" (número flotante entre 0.0 y 1.0), " +
                        "\"category\" (cadena: 'SMISHING', 'FRAUDE_BANCARIO', 'SPAM_COMERCIAL', o 'LEGITIMO'), " +
                        "\"reason\" (explicación concisa en español del riesgo o legitimidad), " +
                        "\"indicators\" (array de cadenas en español con los patrones específicos encontrados). " +
                        "Mensaje a evaluar:\n\"$text\""

                val partsArray = JSONArray().put(JSONObject().put("text", prompt))
                val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
                val requestJson = JSONObject().apply {
                    put("contents", contentsArray)
                    put("generationConfig", JSONObject().apply {
                        put("responseMimeType", "application/json")
                        put("temperature", 0.1)
                    })
                }

                val body = requestJson.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    if (!responseBody.isNullOrBlank()) {
                        val root = JSONObject(responseBody)
                        val candidates = root.optJSONArray("candidates")
                        if (candidates != null && candidates.length() > 0) {
                            val candidate = candidates.getJSONObject(0)
                            val content = candidate.optJSONObject("content")
                            val parts = content?.optJSONArray("parts")
                            val generatedText = parts?.optJSONObject(0)?.optString("text")

                            if (!generatedText.isNullOrBlank()) {
                                val clean = generatedText.trim().removeSurrounding("```json", "```").trim()
                                val parsed = JSONObject(clean)
                                val isSpam = parsed.optBoolean("isSpam", false)
                                val confidence = parsed.optDouble("confidence", 0.85).toFloat().coerceIn(0.1f, 0.99f)
                                val category = parsed.optString("category", if (isSpam) "SMISHING" else "LEGITIMO")
                                val reason = parsed.optString("reason", "Análisis Gemini AI completado")
                                val indicatorsArray = parsed.optJSONArray("indicators")
                                val indicatorsList = mutableListOf<String>()
                                if (indicatorsArray != null) {
                                    for (i in 0 until indicatorsArray.length()) {
                                        indicatorsList.add(indicatorsArray.getString(i))
                                    }
                                }

                                return@withContext ScanResult(
                                    isSpam = isSpam,
                                    confidence = confidence,
                                    reason = "Gemini Flash AI: $reason",
                                    detectedIndicators = indicatorsList,
                                    category = category,
                                    engineUsed = "Gemini Flash Cloud AI"
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Network or parsing failed, seamlessly fall back to local model below
            }
        }

        // On-device local model fallback
        val local = analyzeMessage(text)
        local.copy(engineUsed = if (isGeminiConfigured() && enginePreference != "LOCAL") "Modelo Local KDF (Respaldo Autónomo)" else "Modelo Local Autónomo KDF")
    }

    suspend fun analyzeMessageWithAi(text: String): ScanResult = classifyMessage(text, "AUTO")

    /**
     * High-speed, on-device local classification model.
     * Evaluates social engineering heuristics, suspicious shortlinks, and pressure patterns
     * using the pure Java LocalSpamClassifier (AIDE / Termux compatible, 100% offline).
     */
    fun analyzeMessage(text: String): ScanResult {
        val localResult = com.example.nlp.LocalSpamClassifier.getInstance().classifyMessage("", text)
        val finalConfidence = (localResult.threatScore / 100f).coerceIn(0.05f, 0.99f)
        val isSpam = localResult.isSpam

        val category = when (localResult.verdict) {
            com.example.nlp.LocalSpamClassifier.Verdict.SPAM_CRITICO -> "SMISHING_CRITICO"
            com.example.nlp.LocalSpamClassifier.Verdict.SOSPECHOSO -> "SOSPECHOSO"
            else -> "LEGITIMO"
        }

        return ScanResult(
            isSpam = isSpam,
            confidence = finalConfidence,
            reason = localResult.explanation,
            detectedIndicators = localResult.detectedRules,
            category = category,
            engineUsed = "Motor Local Offline (Java AIDE/Termux)"
        )
    }
}
