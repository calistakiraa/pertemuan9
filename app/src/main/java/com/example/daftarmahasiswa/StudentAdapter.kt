package com.example.daftarmahasiswa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StudentAdapter(
    private val studentList: ArrayList<Student>,
    private val onEdit: (Student) -> Unit,   // Callback untuk Edit
    private val onDelete: (Student) -> Unit  // Callback untuk Delete
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvNim: TextView = itemView.findViewById(R.id.tvNim)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete) // Tambahan
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]
        holder.tvNama.text = student.nama
        holder.tvNim.text = student.nim

        // Klik pada item (CardView) untuk Edit
        holder.itemView.setOnClickListener {
            onEdit(student)
        }

        // Klik pada ikon Sampah untuk Delete
        holder.btnDelete.setOnClickListener {
            onDelete(student)
        }
    }

    override fun getItemCount(): Int {
        return studentList.size
    }

    fun setData(list: List<Student>) {
        studentList.clear()
        studentList.addAll(list)
    }
}
