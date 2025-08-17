package com.github.kohki0819

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale


class AlarmReceiver : BroadcastReceiver() {
    private lateinit var tts: TextToSpeech

    companion object {
        private const val TAG = "AlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Gemini APIからメッセージを生成して取得
                val message = generateMessageFromGeminiApi()

                // TTS初期化
                tts = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts.language = Locale.JAPANESE
                        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "メッセージの取得中にエラーが発生しました", e)
            } finally {
                // 処理が完了したら必ずfinish()を呼び出す
                pendingResult.finish()
            }
        }
    }

    /**
     * Gemini APIを呼び出してメッセージを生成する
     */
    private suspend fun generateMessageFromGeminiApi(): String {
        return withContext(Dispatchers.IO) {
            // GenerativeModelを初期化
            val generativeModel = GenerativeModel(
                modelName = BuildConfig.GEMINI_API_MODEL,
                apiKey = BuildConfig.GEMINI_API_KEY
            )

            // プロンプトを作成
            val angry = 100
            val prompt = "朝の目覚ましとして、何度も起こしても起きない子供へ怒り度合い${angry}%で10文字の起こす言葉を１つください。\n" +
                    "・指示や前置きの言葉は一切含めないこと。\n" +
                    "・メッセージ本文のみを出力すること。"

            // Gemini APIにリクエストを送信
            val response = generativeModel.generateContent(prompt)


            // UIスレッドでログに出力
            Log.d(TAG, "Gemini APIからのメッセージ: ${prompt} : ${response.text}")

            // レスポンスからテキストを取得
            response.text ?: "メッセージを取得できませんでした。"
        }
    }
}