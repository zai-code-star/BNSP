package com.example.bnsp


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity


class InformasiPemilihanUmumActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_informasi_pemilihan_umum)

        // Set action bar title
        supportActionBar?.title = "Informasi Pemilihan Umum"
    }
}
