package dev.katrinanext.toolkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                KatrinaNextScreen(
                    onApplyMockGps = { lat, lon ->
                        MockLocationHelper.pushMockCoordinate(this, lat, lon)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatrinaNextScreen(onApplyMockGps: (Double, Double) -> Unit) {
    val scope = rememberCoroutineScope()
    var pkgName by remember { mutableStateOf("com.zhiliaoapp.musically") }
    var slotName by remember { mutableStateOf("slot_utama") }
    var presetIndex by remember { mutableIntStateOf(0) }
    var currentSpoof by remember { mutableStateOf(DeviceSpoofManager.presets.first()) }
    var statusLog by remember { mutableStateOf("Siap menerima instruksi root/Shizuku.") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KatrinaNext Toolkit v2.0") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Device Model Spoofer (Lama & Baru)", style = MaterialTheme.typography.titleMedium)
                        Text("Target: ${currentSpoof.brand} ${currentSpoof.model} (${currentSpoof.device}) • Android ${currentSpoof.release}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = {
                                presetIndex = (presetIndex + 1) % DeviceSpoofManager.presets.size
                                currentSpoof = DeviceSpoofManager.presets[presetIndex]
                            }) { Text("Ganti Preset") }

                            FilledTonalButton(onClick = {
                                currentSpoof = DeviceSpoofManager.randomizePart(currentSpoof, "model")
                                    .let { DeviceSpoofManager.randomizePart(it, "buildId") }
                                    .let { DeviceSpoofManager.randomizePart(it, "incremental") }
                            }) { Text("Acak Bagian") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    val out = DeviceSpoofManager.applySpoofSystemless(currentSpoof)
                                    statusLog = out.logs.joinToString("\n")
                                }
                            }) { Text("Terapkan Spoof") }

                            OutlinedButton(onClick = {
                                scope.launch {
                                    val out = DeviceSpoofManager.restoreOriginalDevice()
                                    statusLog = out.logs.joinToString("\n")
                                }
                            }) { Text("Reset Asli") }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Split APK + Zstandard Session Backup", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = pkgName,
                            onValueChange = { pkgName = it },
                            label = { Text("Nama Paket Aplikasi") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = slotName,
                            onValueChange = { slotName = it },
                            label = { Text("Nama Slot Profil") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    val out = RootBackupEngine.backupAppSession(pkgName, slotName)
                                    statusLog = out.logs.joinToString("\n")
                                }
                            }) { Text("Backup .tar.zst") }

                            FilledTonalButton(onClick = {
                                scope.launch {
                                    val out = RootBackupEngine.restoreAppSession(pkgName, slotName)
                                    statusLog = out.logs.joinToString("\n")
                                }
                            }) { Text("Restore + Restorecon") }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ritual Cleaner + Storage fstrim & Mock GPS", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    val out = RootBackupEngine.runRitualCleaner(includeTrim = true)
                                    statusLog = out.logs.joinToString("\n")
                                }
                            }) { Text("Cleaner + fstrim") }

                            FilledTonalButton(onClick = {
                                runCatching {
                                    onApplyMockGps(-6.2088, 106.8456)
                                    statusLog = "Mock GPS QA diatur ke Jakarta Pusat."
                                }.onFailure {
                                    statusLog = "Pilih KatrinaNext di Developer Options > Mock Location App."
                                }
                            }) { Text("Mock GPS Jakarta") }
                        }
                    }
                }
            }

            item {
                Surface(
                    tonalElevation = 2.dp,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusLog,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}