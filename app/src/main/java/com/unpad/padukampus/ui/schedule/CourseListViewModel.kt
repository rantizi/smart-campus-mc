package com.unpad.padukampus.ui.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unpad.padukampus.R
import com.unpad.padukampus.core.common.UiText
import com.unpad.padukampus.data.local.relation.MataKuliahRingkasan
import com.unpad.padukampus.data.repository.JadwalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CourseListUiState(
    val query: String = "",
    val loading: Boolean = true,
    val mataKuliah: List<MataKuliahRingkasan> = emptyList(),
    val error: UiText? = null,
    /** Nama mata kuliah yang baru dihapus, untuk pesan singkat. */
    val dihapus: String? = null,
)

/** Kelola Mata Kuliah (FR-02): cari dan hapus mata kuliah beserta jadwal dan tugasnya. */
class CourseListViewModel(
    private val repository: JadwalRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val query = savedState.getStateFlow("course_query", "")
    private val event = MutableStateFlow(CourseListUiState(loading = false))

    val uiState: StateFlow<CourseListUiState> =
        combine(
                repository
                    .observeRingkasanMataKuliah()
                    .map<List<MataKuliahRingkasan>, Result<List<MataKuliahRingkasan>>> {
                        Result.success(it)
                    }
                    .catch { emit(Result.failure(it)) },
                query,
                event,
            ) { rows, text, extra ->
                val kata = text.trim()
                CourseListUiState(
                    query = text,
                    loading = false,
                    mataKuliah =
                        rows.getOrDefault(emptyList()).filter {
                            kata.isEmpty() ||
                                it.mataKuliah.nama.contains(kata, ignoreCase = true) ||
                                it.mataKuliah.kode.contains(kata, ignoreCase = true)
                        },
                    error =
                        extra.error
                            ?: if (rows.isFailure) UiText.Res(R.string.error_course_read) else null,
                    dihapus = extra.dihapus,
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CourseListUiState())

    fun setQuery(value: String) {
        savedState["course_query"] = value
    }

    fun hapus(item: MataKuliahRingkasan) {
        viewModelScope.launch {
            try {
                event.value = CourseListUiState(loading = false)
                repository.hapusMataKuliah(item.mataKuliah.id)
                event.value = CourseListUiState(loading = false, dihapus = item.mataKuliah.nama)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                event.value =
                    CourseListUiState(loading = false, error = UiText.Res(R.string.error_course_delete))
            }
        }
    }

    fun pesanDitampilkan() {
        event.value = event.value.copy(dihapus = null)
    }
}
