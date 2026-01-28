package com.example.bnsp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnInformasiPemilihanUmum: Button = findViewById(R.id.btnInformasiPemilihanUmum)
        val btnFormEntriData: Button = findViewById(R.id.btnFormEntriData)
        val btnMelihatInformasi: Button = findViewById(R.id.btnMelihatInformasi)
        val btnKeluar: Button = findViewById(R.id.btnKeluar)

        btnInformasiPemilihanUmum.setOnClickListener {
            startActivity(Intent(this, InformasiPemilihanUmumActivity::class.java))
        }

        btnFormEntriData.setOnClickListener {
            startActivity(Intent(this, FormEntriDataActivity::class.java))
        }

        btnMelihatInformasi.setOnClickListener {
            startActivity(Intent(this, DataPemilihActivity::class.java))
        }

        btnKeluar.setOnClickListener {
            finish()
        }
    }
}
