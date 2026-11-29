package com.example.music_libraly

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity

class AboutActivity :  FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val aboutTitle = findViewById<TextView>(R.id.NameProject)
        val aboutTheme = findViewById<TextView>(R.id.Topic)


        aboutTitle.text = getString(R.string.NameProj)

        val btnBack = findViewById<Button>(R.id.btnBackAbout)
        btnBack.setOnClickListener {
            // Закрываем текущую Activity и возвращаемся назад
            finish()
        }
        val theme = intent.getStringExtra("Topic") ?: "не указана"
        aboutTheme.text = "$theme"
    }

}