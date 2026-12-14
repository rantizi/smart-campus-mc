package com.unpad.padukampus.ui.schedule

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.unpad.padukampus.R
import com.unpad.padukampus.databinding.FragmentCourseListBinding
import com.unpad.padukampus.di.appContainer
import com.unpad.padukampus.di.courseListFactory
import kotlinx.coroutines.launch

/** Kelola Mata Kuliah (FR-02). */
class CourseListFragment : Fragment(R.layout.fragment_course_list) {
    private var _binding: FragmentCourseListBinding? = null
    private val model: CourseListViewModel by viewModels { appContainer.courseListFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val ui = FragmentCourseListBinding.bind(view)
        _binding = ui
        val adapter =
            CourseAdapter(
                delete = { item ->
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.course_delete_title)
                        .setMessage(
                            getString(
                                R.string.course_delete_confirm,
                                item.mataKuliah.nama,
                                item.jumlahJadwal,
                                item.jumlahTugas,
                            )
                        )
                        .setNegativeButton(R.string.form_cancel, null)
                        .setPositiveButton(R.string.course_delete_action) { _, _ ->
                            model.hapus(item)
                        }
                        .show()
                }
            )
        ui.courses.layoutManager = LinearLayoutManager(requireContext())
        ui.courses.adapter = adapter
        ui.search.setText(model.uiState.value.query)
        ui.search.doAfterTextChanged { model.setQuery(it?.toString().orEmpty()) }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.uiState.collect { state ->
                    val error = state.error?.asString(requireContext())
                    ui.status.text =
                        error
                            ?: when {
                                state.loading -> getString(R.string.form_loading)
                                state.mataKuliah.isEmpty() -> getString(R.string.course_empty)
                                else -> getString(R.string.course_count, state.mataKuliah.size)
                            }
                    ui.status.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            if (error != null) R.color.pk_galat else R.color.pk_teks_sekunder,
                        )
                    )
                    adapter.submitList(state.mataKuliah)
                    state.dihapus?.let { nama ->
                        Snackbar.make(ui.root, getString(R.string.course_deleted, nama), Snackbar.LENGTH_SHORT)
                            .show()
                        model.pesanDitampilkan()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding?.courses?.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
