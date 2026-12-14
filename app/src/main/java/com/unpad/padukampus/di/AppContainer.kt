package com.unpad.padukampus.di

import android.content.Context
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.room.InvalidationTracker
import androidx.room.Room
import androidx.room.withTransaction
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.memoryCacheSettings
import com.unpad.padukampus.PaduKampusApp
import com.unpad.padukampus.core.constants.AppConstants
import com.unpad.padukampus.core.util.AndroidNetworkMonitor
import com.unpad.padukampus.core.util.NetworkMonitor
import com.unpad.padukampus.data.local.db.PaduKampusDatabase
import com.unpad.padukampus.data.remote.api.OpenMeteoApi
import com.unpad.padukampus.data.remote.sync.*
import com.unpad.padukampus.data.repository.*
import com.unpad.padukampus.worker.*
import java.time.Clock
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val clock: Clock = Clock.systemUTC()
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val database by lazy {
        Room.databaseBuilder(appContext, PaduKampusDatabase::class.java, AppConstants.DATABASE_NAME)
            .build()
    }
    val networkMonitor: NetworkMonitor by lazy { AndroidNetworkMonitor(appContext) }
    val notifications by lazy { NotificationHelper(appContext) }
    val reminderScheduler: TaskReminderScheduler by lazy {
        WorkManagerTaskReminderScheduler(WorkManager.getInstance(appContext), notifications, clock)
    }
    val classReminders: ClassReminderScheduler by lazy {
        WorkManagerClassReminderScheduler(
            WorkManager.getInstance(appContext),
            appContext.getSharedPreferences("class_reminders", Context.MODE_PRIVATE),
            clock,
        )
    }
    /** Pengingat kelas (FR-07) yang mengikuti perubahan jadwal. */
    val pengingatKelas by lazy {
        ClassReminderCoordinator(jadwalRepository, classReminders, applicationScope)
    }
    private val api by lazy {
        val client =
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
        Retrofit.Builder()
            .baseUrl(AppConstants.WEATHER_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApi::class.java)
    }
    val kampusRepository: KampusRepository by lazy {
        OfflineKampusRepository(
            database.kampusDao(),
            appContext.getSharedPreferences("campus", Context.MODE_PRIVATE),
        )
    }
    val jadwalRepository: JadwalRepository by lazy {
        OfflineJadwalRepository(database, clock, onTugasDihapus = { reminderScheduler.cancel(it) })
    }
    val tugasRepository: TugasRepository by lazy {
        OfflineTugasRepository(database, reminderScheduler, clock)
    }
    val cuacaRepository: CuacaRepository by lazy {
        OfflineCuacaRepository(api, database.cuacaDao(), networkMonitor, clock)
    }

    /** FirebaseInitProvider hanya aktif bila build memuat google-services.json. */
    private val firebaseTersedia: Boolean by lazy { FirebaseApp.getApps(appContext).isNotEmpty() }
    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val syncState by lazy {
        PrefsSyncStateStore(appContext.getSharedPreferences("sync", Context.MODE_PRIVATE))
    }
    val syncScheduler: SyncScheduler by lazy {
        WorkManagerSyncScheduler(WorkManager.getInstance(appContext))
    }
    val cloudSyncManager: CloudSyncManager by lazy {
        if (!firebaseTersedia) return@lazy NotConfiguredCloudSyncManager()
        val firestore =
            FirebaseFirestore.getInstance().apply {
                // Room sudah menjadi cache luring; cache Firestore cukup di memori.
                firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(memoryCacheSettings {})
                }
            }
        FirestoreCloudSyncManager(
            dao = database.syncDao(),
            remote = FirestoreSyncDataSource(firestore),
            uid = { firebaseAuth.currentUser?.uid },
            network = networkMonitor,
            state = syncState,
            clock = clock,
            runInTransaction = { block -> database.withTransaction { block() } },
            onTugasDiperbarui = reminderScheduler::schedule,
        )
    }
    private val sesi: SesiPengguna by lazy {
        SesiAplikasi(
            syncState = syncState,
            kampusRepository = kampusRepository,
            jadwalRepository = jadwalRepository,
            tugasRepository = tugasRepository,
            cloudSyncManager = cloudSyncManager,
            syncScheduler = syncScheduler,
            reminderScheduler = reminderScheduler,
            classReminders = classReminders,
        )
    }
    val authRepository: AuthRepository by lazy {
        if (firebaseTersedia) FirebaseAuthRepository(firebaseAuth, sesi, applicationScope)
        else LocalOnlyAuthRepository()
    }

    /** Setiap perubahan tabel yang disinkronkan memicu pengiriman ke cloud saat online. */
    fun pantauPerubahanLokal() {
        if (!firebaseTersedia) return
        syncState.muatAkun(firebaseAuth.currentUser?.uid)
        database.invalidationTracker.addObserver(
            object : InvalidationTracker.Observer(SyncMapper.KOLEKSI.toTypedArray()) {
                override fun onInvalidated(tables: Set<String>) {
                    if (authRepository.akun.value != null) syncScheduler.mintaSegera()
                }
            }
        )
        // Sudah login dari sesi sebelumnya: tarik data terbaru dan lengkapi kurikulum/ruangan
        // (misalnya setelah aplikasi diperbarui), lalu jadwalkan sinkron berkala.
        authRepository.akun.value?.let { akun ->
            applicationScope.launch { sesi.setelahMasuk(akun) }
        }
    }
}

private const val TAG = "PaduKampusSync"

/** UI may resolve its factory here; it does not access Room, Retrofit or preferences directly. */
val Fragment.appContainer: AppContainer
    get() = (requireActivity().application as PaduKampusApp).container
