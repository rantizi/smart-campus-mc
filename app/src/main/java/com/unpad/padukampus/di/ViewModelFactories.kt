package com.unpad.padukampus.di

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unpad.padukampus.ui.auth.LoginViewModel
import com.unpad.padukampus.ui.home.HomeViewModel
import com.unpad.padukampus.ui.map.MapViewModel
import com.unpad.padukampus.ui.profile.ProfileViewModel
import com.unpad.padukampus.ui.schedule.ChangeFormViewModel
import com.unpad.padukampus.ui.schedule.CourseListViewModel
import com.unpad.padukampus.ui.schedule.ScheduleFormViewModel
import com.unpad.padukampus.ui.schedule.ScheduleViewModel
import com.unpad.padukampus.ui.tasks.TaskViewModel

/*
 * Factory ViewModel per layar. Dipisah dari AppContainer agar container hanya berisi dependensi;
 * Fragment memanggil, misalnya, appContainer.homeFactory().
 */

fun AppContainer.homeFactory() = viewModelFactory {
    initializer {
        HomeViewModel(
            jadwalRepository,
            tugasRepository,
            cuacaRepository,
            kampusRepository,
            networkMonitor,
            clock,
        )
    }
}

fun AppContainer.scheduleFactory() = viewModelFactory {
    initializer { ScheduleViewModel(jadwalRepository, createSavedStateHandle(), clock) }
}

fun AppContainer.courseListFactory() = viewModelFactory {
    initializer { CourseListViewModel(jadwalRepository, createSavedStateHandle()) }
}

fun AppContainer.scheduleFormFactory(jadwalId: String = "") = viewModelFactory {
    initializer {
        ScheduleFormViewModel(
            jadwalRepository,
            kampusRepository,
            createSavedStateHandle(),
            jadwalId,
        )
    }
}

fun AppContainer.changeFormFactory(jadwalId: String = "", tanggal: String = "") = viewModelFactory {
    initializer {
        ChangeFormViewModel(
            jadwalRepository,
            kampusRepository,
            createSavedStateHandle(),
            jadwalId,
            tanggal,
            clock,
        )
    }
}

fun AppContainer.taskFactory(taskId: String = "") = viewModelFactory {
    initializer { TaskViewModel(tugasRepository, createSavedStateHandle(), taskId) }
}

fun AppContainer.mapFactory(kodeRuangan: String = "") = viewModelFactory {
    initializer { MapViewModel(kampusRepository, createSavedStateHandle(), kodeRuangan) }
}

fun AppContainer.profileFactory() = viewModelFactory {
    initializer {
        ProfileViewModel(
            kampusRepository,
            cloudSyncManager,
            authRepository,
            createSavedStateHandle(),
        )
    }
}

fun AppContainer.loginFactory() = viewModelFactory {
    initializer { LoginViewModel(authRepository, createSavedStateHandle()) }
}
