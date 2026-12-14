package com.unpad.padukampus.ui.schedule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.unpad.padukampus.R
import com.unpad.padukampus.data.local.relation.MataKuliahRingkasan
import com.unpad.padukampus.databinding.ItemCourseBinding

class CourseAdapter(private val delete: (MataKuliahRingkasan) -> Unit) :
    ListAdapter<MataKuliahRingkasan, CourseAdapter.Holder>(Diff) {
    class Holder(val ui: ItemCourseBinding) : RecyclerView.ViewHolder(ui.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val context = holder.ui.root.context
        with(holder.ui) {
            name.text = item.mataKuliah.nama
            detail.text =
                context.getString(
                    R.string.course_detail,
                    item.mataKuliah.kode.ifBlank { null }?.let { "$it · " }.orEmpty(),
                    item.mataKuliah.sks,
                    item.jumlahJadwal,
                    item.jumlahTugas,
                )
            delete.contentDescription =
                context.getString(R.string.course_delete, item.mataKuliah.nama)
            delete.setOnClickListener { delete(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<MataKuliahRingkasan>() {
        override fun areItemsTheSame(oldItem: MataKuliahRingkasan, newItem: MataKuliahRingkasan) =
            oldItem.mataKuliah.id == newItem.mataKuliah.id

        override fun areContentsTheSame(
            oldItem: MataKuliahRingkasan,
            newItem: MataKuliahRingkasan,
        ) = oldItem == newItem
    }
}
