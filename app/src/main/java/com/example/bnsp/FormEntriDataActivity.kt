package com.example.bnsp

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FormEntriDataActivity : AppCompatActivity(), DatePickerDialog.OnDateSetListener {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var btnAksesLokasi: Button
    private lateinit var alamatEditText: EditText
    private lateinit var tanggalEditText: EditText
    private lateinit var recyclerView: RecyclerView

    private var uriString: String? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 123
        private const val PICK_IMAGE_REQUEST = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_entri_data)

        // Initialize UI elements...
        val nikEditText: EditText = findViewById(R.id.nikEditText)
        val namaEditText: EditText = findViewById(R.id.namaEditText)
        val noHpEditText: EditText = findViewById(R.id.noHpEditText)
        val jenisKelaminSpinner: Spinner = findViewById(R.id.jenisKelaminSpinner)
        alamatEditText = findViewById(R.id.alamatEditText)
        btnAksesLokasi = findViewById(R.id.btnAksesLokasi)
        val btnUnggahFoto: Button = findViewById(R.id.btnUnggahFoto)
        val btnSubmit: Button = findViewById(R.id.btnSubmit)
        tanggalEditText = findViewById(R.id.tanggalEditText)

        // Isi Spinner dengan opsi Jenis Kelamin...
        val jenisKelaminOptions = arrayOf("Laki-Laki", "Perempuan")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jenisKelaminOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        jenisKelaminSpinner.adapter = adapter

        // Implementasikan logika untuk akses lokasi dan unggah gambar
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Set up button click listeners
        btnAksesLokasi.setOnClickListener {
            if (checkLocationPermission()) {
                accessLocation()
            } else {
                requestLocationPermission()
            }
        }

        tanggalEditText.setOnClickListener {
            val datePickerFragment = DatePickerFragment()
            datePickerFragment.show(supportFragmentManager, "datePicker")
        }

        btnUnggahFoto.setOnClickListener {
            // intent to pick an image from the gallery
            val galleryIntent =
                Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST)
        }

        // Set up click listener untuk submit button
        btnSubmit.setOnClickListener {
            val nik = nikEditText.text.toString()
            val nama = namaEditText.text.toString()
            val noHp = noHpEditText.text.toString()
            val jenisKelamin = jenisKelaminSpinner.selectedItem.toString()
            val tanggal = tanggalEditText.text.toString()
            val alamat = alamatEditText.text.toString()

            val dbHelper = DatabaseHelper(this)
            uriString?.let { it1 ->
                dbHelper.insertPemilih(nik, nama, noHp, jenisKelamin, tanggal, alamat,
                    it1
                )
            }

            // message
            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()

            // pindah ke DataPemilihActivity
            startActivity(Intent(this, DataPemilihActivity::class.java))
        }
    }

    private fun checkLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    private fun accessLocation() {
        if (checkLocationPermission()) {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        val latitude = location.latitude
                        val longitude = location.longitude

                        val geocoder = Geocoder(this, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(latitude, longitude, 1)

                        if (addresses != null) {
                            if (addresses.isNotEmpty()) {
                                val address = addresses[0]
                                val addressText =
                                    "${address.getAddressLine(0)}, ${address.locality}, ${address.countryName}"
                                Toast.makeText(this, "Location: $addressText", Toast.LENGTH_SHORT)
                                    .show()

                                alamatEditText.setText(addressText)
                            } else {
                                Toast.makeText(this, "Address not found", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(
                        this,
                        "Error getting location: ${e.message}",
                        Toast.LENGTH_SHORT
                    )
                        .show()
                }
        } else {
            Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                accessLocation()
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            val selectedImageUri: Uri = data.data ?: return

            val photoImageView: ImageView = findViewById(R.id.photoImageView)
            photoImageView.setImageURI(selectedImageUri)

            uriString = selectedImageUri.toString()
        }
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, dayOfMonth)
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val formattedDate = dateFormat.format(calendar.time)
        tanggalEditText.setText(formattedDate)
    }
}

class DatePickerFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        return DatePickerDialog(requireActivity(), activity as DatePickerDialog.OnDateSetListener, year, month, day)
    }
}
