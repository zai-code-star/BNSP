package com.example.bnsp

import DataPemilihAdapter
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DataPemilihActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataPemilihAdapter: DataPemilihAdapter

    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_pemilih)
        Log.d("DataPemilihActivity", "onCreate called") // Tambahkan log ini

        recyclerView = findViewById(R.id.recyclerViewDataPemilih)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Dapatkan data terbaru dari database
        val newData = getSampleData()

        // Inisialisasi adapter dengan data
        dataPemilihAdapter = DataPemilihAdapter(newData)

        // Atur adapter ke RecyclerView
        recyclerView.adapter = dataPemilihAdapter
    }

    private fun getSampleData(): List<DataPemilihModel> {
        // Mengembalikan contoh data
        val dbHelper = DatabaseHelper(this)
        return dbHelper.getAllPemilih()
    }
}

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "PemilihDB"
        private const val TABLE_PEMILIH = "pemilih"

        private const val KEY_NIK = "nik"
        private const val KEY_NAMA = "nama"
        private const val KEY_NO_HP = "no_hp"
        private const val KEY_JENIS_KELAMIN = "jenis_kelamin"
        private const val KEY_TANGGAL = "tanggal"
        private const val KEY_ALAMAT = "alamat"
        private const val KEY_FOTO_URL = "foto_url"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_PEMILIH ("
                + "$KEY_NIK TEXT PRIMARY KEY,"
                + "$KEY_NAMA TEXT,"
                + "$KEY_NO_HP TEXT,"
                + "$KEY_JENIS_KELAMIN TEXT,"
                + "$KEY_TANGGAL TEXT,"
                + "$KEY_ALAMAT TEXT,"
                + "$KEY_FOTO_URL TEXT)")
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PEMILIH")
        onCreate(db)
    }

    @OptIn(UnstableApi::class)
    @SuppressLint("Range")
    fun getAllPemilih(): List<DataPemilihModel> {
        val pemilihList = mutableListOf<DataPemilihModel>()
        val selectQuery = "SELECT * FROM $TABLE_PEMILIH"

        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val pemilih = DataPemilihModel(
                    cursor.getString(cursor.getColumnIndex(KEY_NIK)),
                    cursor.getString(cursor.getColumnIndex(KEY_NAMA)),
                    cursor.getString(cursor.getColumnIndex(KEY_NO_HP)),
                    cursor.getString(cursor.getColumnIndex(KEY_JENIS_KELAMIN)),
                    cursor.getString(cursor.getColumnIndex(KEY_TANGGAL)),
                    cursor.getString(cursor.getColumnIndex(KEY_ALAMAT)),
                    cursor.getString(cursor.getColumnIndex(KEY_FOTO_URL))
                )
                pemilihList.add(pemilih)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        Log.d("DatabaseHelper", "getAllPemilih: Data retrieved successfully") // Tambahkan log ini

        return pemilihList
    }

    fun insertPemilih(
        nik: String,
        nama: String,
        noHp: String,
        jenisKelamin: String,
        tanggal: String,
        alamat: String,
        fotoUrl: String
    ) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NIK, nik)
            put(KEY_NAMA, nama)
            put(KEY_NO_HP, noHp)
            put(KEY_JENIS_KELAMIN, jenisKelamin)
            put(KEY_TANGGAL, tanggal)
            put(KEY_ALAMAT, alamat)
            put(KEY_FOTO_URL, fotoUrl)
        }

        db.insert(TABLE_PEMILIH, null, values)
        db.close()
    }

}



