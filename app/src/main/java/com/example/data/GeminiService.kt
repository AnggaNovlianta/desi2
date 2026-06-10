package com.example.data

import android.util.Log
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

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Call the Gemini API to get formatted content.
     */
    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")) {
            Log.w(TAG, "Gemini API Key is not set, using local helper fallback.")
            return@withContext generateLocalFallback(prompt)
        }

        try {
            // Build JSON Request manually using org.json
            val contentsArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            }

            val requestBodyJson = JSONObject().apply {
                put("contents", contentsArray)

                if (systemInstruction != null) {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", systemInstruction)
                            })
                        })
                    })
                }
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBodyStr = response.body?.string() ?: ""
                Log.d(TAG, "API Response code: ${response.code}")
                
                if (response.isSuccessful) {
                    val rootJson = JSONObject(responseBodyStr)
                    val candidates = rootJson.getJSONArray("candidates")
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.getJSONObject("content")
                    val parts = contentObj.getJSONArray("parts")
                    val text = parts.getJSONObject(0).getString("text")
                    return@withContext text
                } else {
                    Log.e(TAG, "API Error: ${response.code} - $responseBodyStr")
                    return@withContext "Gagal terhubung dengan Layanan Google AI (Kode: ${response.code}).\nBerikut hasil draf otomatis:\n\n${generateLocalFallback(prompt)}"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception calling Gemini: ", e)
            return@withContext "Koneksi terganggu. Menggunakan draf otomatis lokal:\n\n${generateLocalFallback(prompt)}"
        }
    }

    /**
     * High-quality local generator fallback when offline or API key is not supplied.
     */
    private fun generateLocalFallback(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("undangan") || lower.contains("surat") -> {
                val topic = if (lower.contains("rutin")) "Rapat Rutin Komisi" else "Rapat Paripurna DPRD"
                """
                DEWAN PERWAKILAN RAKYAT DAERAH (DPRD) KOTA PRABUMULIH
                Jl. Jend. Sudirman Km. 12, Kota Prabumulih, Sumatra Selatan
                ==========================================================
                Nomor   : 005 / DPRD-PBM / VI / 2026
                Sifat   : Penting / Segera
                Lampiran: 1 (satu) Berkas Draf Dokumen
                Perihal : Undangan Rapat Kerja DPRD Kota Prabumulih
                
                Kepada Yth.
                Seluruh Anggota DPRD dan Kepala Bagian Sekretariat DPRD
                Kota Prabumulih
                di Tempat
                
                Dengan hormat,
                Berdasarkan hasil rapat Badan Musyawarah DPRD Kota Prabumulih, draf agenda yang dihasilkan terkait dengan "$prompt". 
                
                Maka, kami mengharapkan kehadiran Ibu/Bapak Anggota DPRD Prabumulih dalam rapat yang akan diselenggarakan pada:
                Hari/Tanggal : Senin / Pekan Depan
                Waktu        : 09.00 WIB s/d Selesai
                Tempat       : Ruang Rapat Paripurna Utama Lantai II DPRD Kota Prabumulih
                Agenda       : Penyampaian Laporan Panitia Khusus dan Penandatanganan Persetujuan Bersama.
                
                Mengingat pentingnya rapat ini, dimohon kehadiran Bapak/Ibu tepat pada waktunya. Atas perhatian dan kerjasamanya kami ucapkan terima kasih.
                
                Sekretaris DPRD Kota Prabumulih
                (Sekwan Admin)
                """.trimIndent()
            }
            lower.contains("agenda") || lower.contains("jadwal") -> {
                """
                DRAF AGENDA DAN JADWAL STRATEGIS SEKRETARIAT DEWAN:
                1. 08:30 - Registrasi Anggota DPRD & Pengisian Daftar Hadir Elektronik DESI
                2. 09:00 - Pembukaan oleh Ketua DPRD Prabumulih
                3. 09:30 - Pemaparan Pokok-pokok Pikiran Rekomendasi DPRD Prabumulih
                4. 11:00 - Diskusi Lintas Faksi/Komisi terkait Rapat Evaluasi
                5. 12:00 - Ishoma (Istirahat, Sholat, Makan siang)
                6. 13:30 - Pengesahan Hasil Keputusan & Delegasi Tugas
                7. 15:00 - Penutup oleh Sekretaris Dewan (Sekwan)
                """.trimIndent()
            }
            else -> {
                """
                Halo! Saya adalah DESI AI Assistant (Sekretariat Interaktif Prabumulih).
                
                Saya dapat membantu Anda mengelola delegasi undangan dewan, mengatur jadwal kegiatan DPRD Kota Prabumulih, serta menyusun draf persuratan sekretariat dewan dengan pintar secara digital.
                
                Silakan ketik pertanyaan Anda seputar agenda DPRD Prabumulih atau cara menggunakan aplikasi DESI ini!
                """.trimIndent()
            }
        }
    }
}
