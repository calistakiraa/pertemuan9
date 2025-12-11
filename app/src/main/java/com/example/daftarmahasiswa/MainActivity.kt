package com.example.daftarmahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var btnSave: Button
    private lateinit var recyclerView: RecyclerView

    // Variabel untuk menyimpan data mahasiswa yang sedang diedit (Null jika mode insert)
    private var studentToUpdate: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inisialisasi View
        etNama = findViewById(R.id.etNama)
        etNim = findViewById(R.id.etNim)
        btnSave = findViewById(R.id.btnSave)
        recyclerView = findViewById(R.id.recyclerView)

        // 2. Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // 3. Setup RecyclerView & Adapter
        // Kita masukkan logika Edit dan Delete di dalam constructor Adapter
        studentAdapter = StudentAdapter(
            arrayListOf(),
            onEdit = { student ->
                // Logika saat item diklik (Edit Mode)
                setupEditMode(student)
            },
            onDelete = { student ->
                // Logika saat ikon sampah diklik (Delete)
                deleteData(student)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = studentAdapter
        }

        // 4. Load Data Awal
        loadData()

        // 5. Aksi Tombol Simpan / Update
        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            if (nama.isNotEmpty() && nim.isNotEmpty()) {
                if (studentToUpdate == null) {
                    // Mode SIMPAN BARU
                    saveData(nama, nim)
                } else {
                    // Mode UPDATE
                    updateData(studentToUpdate!!, nama, nim)
                }
            } else {
                Toast.makeText(this, "Nama dan NIM tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fungsi Load Data
    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students)
            studentAdapter.notifyDataSetChanged()
        }
    }

    // Fungsi Simpan Data Baru
    private fun saveData(nama: String, nim: String) {
        val newStudent = Student(nama = nama, nim = nim)
        lifecycleScope.launch {
            db.studentDao().insertStudent(newStudent)
            loadData()
            clearInput()
        }
    }

    // Fungsi Update Data
    private fun updateData(student: Student, newNama: String, newNim: String) {
        // Copy object lama tapi ganti nama dan nim baru (ID tetap sama)
        val updatedStudent = student.copy(nama = newNama, nim = newNim)

        lifecycleScope.launch {
            db.studentDao().updateStudent(updatedStudent)
            loadData()
            clearInput() // Kembali ke mode simpan biasa
            Toast.makeText(this@MainActivity, "Data diupdate", Toast.LENGTH_SHORT).show()
        }
    }

    // Fungsi Hapus Data
    private fun deleteData(student: Student) {
        lifecycleScope.launch {
            db.studentDao().deleteStudent(student)
            loadData()
            // Jika yang dihapus adalah yang sedang diedit, reset form
            if (studentToUpdate?.id == student.id) {
                clearInput()
            }
            Toast.makeText(this@MainActivity, "Data dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    // Mengatur tampilan saat item diklik (Mode Edit)
    private fun setupEditMode(student: Student) {
        etNama.setText(student.nama)
        etNim.setText(student.nim)
        btnSave.text = "Update" // Ubah teks tombol
        studentToUpdate = student // Simpan data sementara
    }

    // Membersihkan input dan reset mode ke Simpan
    private fun clearInput() {
        etNama.text.clear()
        etNim.text.clear()
        btnSave.text = "Simpan" // Kembalikan teks tombol
        studentToUpdate = null // Reset variabel edit
    }
}
