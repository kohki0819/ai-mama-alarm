package com.github.kohki0819

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.*
import android.util.Log
import android.widget.TextView
import android.app.TimePickerDialog

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var timeDisplayTextView: TextView
    private lateinit var tts: TextToSpeech
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_main)
        // TTS 初期化
        tts = TextToSpeech(this, this)

        // ボタンのクリックリスナー
        val pushButton: Button = findViewById(R.id.pushButton)
        pushButton.setOnClickListener {
            speakText(getString(R.string.pushed_message))  // ボタン押下で音声読み上げ
            Toast.makeText(this, getString(R.string.pushed_message), Toast.LENGTH_SHORT).show()
        }

        // EdgeToEdge用のウィンドウインセット調整
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        timeDisplayTextView = findViewById(R.id.time_display_text_view)

        // TextViewにクリックリスナーを設定
        timeDisplayTextView.setOnClickListener {
            showTimePickerDialog()
        }
    }

    private fun showTimePickerDialog() {
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        timeDisplayTextView.isEnabled = false

        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { view, selectedHour, selectedMinute ->
                // 選択された時刻をTextViewに表示
                val formattedTime = String.format(Locale.JAPAN, "%02d:%02d", selectedHour, selectedMinute)
                timeDisplayTextView.text = formattedTime

                // 必要であれば、Logcatにも出力
                Log.d("TimePicker", "Selected time: $formattedTime")


                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                calendar.set(Calendar.MINUTE, selectedMinute)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                val intent = Intent(this, AlarmReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)

            },
            hour,
            minute,
            true
        )

        timePickerDialog.setOnDismissListener { dialog ->
            timeDisplayTextView.isEnabled = true
        }


        timePickerDialog.show()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.JAPANESE // 日本語設定
        }
    }

    private fun speakText(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    override fun onDestroy() {
        // アクティビティ終了時に TTS を解放
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
