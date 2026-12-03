package dev.katrinanext.toolkit

import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class DeviceProfile(
    val label: String,
    val era: String,
    val brand: String,
    val manufacturer: String,
    val model: String,
    val device: String,
    val board: String,
    val release: String,
    val sdk: String,
    val buildId: String,
    val incremental: String,
    val securityPatch: String,
    val dpi: String
) {
    fun toFingerprint(): String =
        "$brand/$device/$device:$release/$buildId/$incremental:user/release-keys"
}

object DeviceSpoofManager {

    val presets = listOf(
        DeviceProfile("Samsung Galaxy S25 Ultra", "NEW", "samsung", "samsung", "SM-S938B", "pa3q", "sun", "15", "35", "AP3A.250105.002", "S938BXXU1AYA4", "2026-02-01", "480"),
        DeviceProfile("Google Pixel 10 Pro", "NEW", "google", "Google", "Pixel 10 Pro", "blazer", "laguna", "16", "36", "BP2A.260205.004", "12984512", "2026-03-05", "420"),
        DeviceProfile("Xiaomi 15 Pro", "NEW", "Xiaomi", "Xiaomi", "2410DPN6CC", "haotian", "sun", "15", "35", "UKQ1.240916.001", "OS2.0.104.0.VOBCNXM", "2025-11-01", "480"),
        DeviceProfile("ASUS ROG Phone 9 Pro", "NEW", "asus", "asus", "ASUS_AI2501", "AI2501", "sun", "15", "35", "AQ3A.241012.001", "35.1810.1810.98", "2025-12-05", "440"),
        DeviceProfile("Samsung Galaxy S10+", "LEGACY", "samsung", "samsung", "SM-G975F", "beyond2lte", "exynos9820", "12", "31", "SP1A.210812.016", "G975FXXSGHWC1", "2023-03-01", "420"),
        DeviceProfile("Redmi Note 8 Pro", "LEGACY", "Redmi", "Xiaomi", "Redmi Note 8 Pro", "begonia", "mt6785", "11", "30", "RP1A.200720.011", "V12.5.8.0.RGGMIXM", "2022-06-01", "440"),
        DeviceProfile("Google Pixel 4 XL", "LEGACY", "google", "Google", "Pixel 4 XL", "coral", "msmnile", "13", "33", "TP1A.221005.002", "9012097", "2022-10-05", "560"),
        DeviceProfile("POCOPHONE F1", "LEGACY", "Xiaomi", "Xiaomi", "POCOPHONE F1", "beryllium", "sdm845", "10", "29", "QKQ1.190828.002", "V12.0.3.0.QEJMIXM", "2021-01-01", "440")
    )

    private val codenamePool = listOf("pa3q", "blazer", "komodo", "husky", "haotian", "marble", "beyond2lte", "begonia", "coral", "beryllium", "guacamole")
    private val boardPool = listOf("sun", "kalama", "pineapple", "zumapro", "mt6991", "sdm845", "msmnile", "exynos9820", "mt6785")
    private val dpiPool = listOf("400", "420", "440", "480", "520", "560")

    private fun randomBuildTag(release: String): String {
        val prefix = if ((release.toIntOrNull() ?: 15) >= 15) listOf("AP3A", "AP4A", "BP1A", "BP2A").random() else listOf("RP1A", "SP1A", "TP1A", "UKQ1").random()
        val yy = Random.nextInt(21, 27)
        val mm = Random.nextInt(1, 13).toString().padStart(2, '0')
        val build = Random.nextInt(1, 29).toString().padStart(3, '0')
        return "$prefix.${yy}${mm}05.$build"
    }

    private fun randomIncremental(brand: String): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789"
        val suffix = (1..6).map { chars.random() }.joinToString("")
        return when (brand.lowercase()) {
            "samsung" -> "S9" + Random.nextInt(10, 99) + "BXXU1" + suffix.take(4)
            "xiaomi", "redmi" -> "OS2.0." + Random.nextInt(10, 210) + ".0.V" + suffix.take(5)
            else -> Random.nextInt(8000000, 14999999).toString()
        }
    }

    fun randomizePart(current: DeviceProfile, field: String): DeviceProfile {
        return when (field) {
            "brand" -> {
                val pick = presets.random()
                current.copy(brand = pick.brand, manufacturer = pick.manufacturer)
            }
            "model" -> {
                val num = Random.nextInt(100, 999)
                val nextModel = when (current.brand.lowercase()) {
                    "samsung" -> "SM-S${num}B"
                    "xiaomi", "redmi" -> "24${Random.nextInt(10, 12)}DPN${Random.nextInt(1, 9)}C"
                    "google" -> listOf("Pixel 10 Pro", "Pixel 9 Pro XL", "Pixel 8a", "Pixel 6 Pro", "Pixel 4 XL").random()
                    else -> current.brand.uppercase() + "_" + num + "PRO"
                }
                current.copy(model = nextModel)
            }
            "device" -> current.copy(device = codenamePool.random())
            "board" -> current.copy(board = boardPool.random())
            "version" -> {
                val pairs = listOf("16" to "36", "15" to "35", "14" to "34", "13" to "33", "12" to "31", "11" to "30", "10" to "29")
                val (rel, sdk) = pairs.random()
                current.copy(release = rel, sdk = sdk)
            }
            "buildId" -> current.copy(buildId = randomBuildTag(current.release))
            "incremental" -> current.copy(incremental = randomIncremental(current.brand))
            "dpi" -> current.copy(dpi = dpiPool.random())
            else -> current
        }
    }

    private fun sanitize(input: String): String =
        input.replace(Regex("[^a-zA-Z0-9._:/ -]"), "")

    suspend fun applySpoofSystemless(profile: DeviceProfile): CommandOutput = withContext(Dispatchers.IO) {
        val propsMap = mapOf(
            "ro.product.brand" to sanitize(profile.brand),
            "ro.product.manufacturer" to sanitize(profile.manufacturer),
            "ro.product.model" to sanitize(profile.model),
            "ro.product.device" to sanitize(profile.device),
            "ro.product.name" to sanitize(profile.device),
            "ro.board.platform" to sanitize(profile.board),
            "ro.build.id" to sanitize(profile.buildId),
            "ro.build.version.incremental" to sanitize(profile.incremental),
            "ro.build.version.security_patch" to sanitize(profile.securityPatch),
            "ro.sf.lcd_density" to sanitize(profile.dpi),
            "ro.build.fingerprint" to sanitize(profile.toFingerprint())
        )

        val checkBak = Shell.cmd("[ -f /data/adb/katrinanext/device_orig.bak ]").exec()
        if (!checkBak.isSuccess) {
            val bakCmds = propsMap.keys.map { k ->
                val cur = sanitize(Shell.cmd("getprop '$k'").exec().out.firstOrNull().orEmpty())
                "echo '$k=$cur' >> /data/adb/katrinanext/device_orig.bak"
            }
            Shell.cmd("mkdir -p /data/adb/katrinanext", *bakCmds.toTypedArray()).exec()
        }

        val applyCmds = propsMap.map { (k, v) -> "resetprop -n '$k' '$v'" }.toTypedArray()
        val res = Shell.cmd(*applyCmds).exec()
        CommandOutput(res.isSuccess, listOf("Model aktif: ${profile.brand} ${profile.model}") + res.out + res.err)
    }

    suspend fun restoreOriginalDevice(): CommandOutput = withContext(Dispatchers.IO) {
        val lines = Shell.cmd("cat /data/adb/katrinanext/device_orig.bak 2>/dev/null").exec().out
        val restoreCmds = lines.mapNotNull { line ->
            val idx = line.indexOf('=')
            if (idx > 0) {
                val k = sanitize(line.substring(0, idx))
                val v = sanitize(line.substring(idx + 1))
                "resetprop -n '$k' '$v'"
            } else null
        }
        val res = if (restoreCmds.isNotEmpty()) {
            Shell.cmd(*restoreCmds.toTypedArray()).exec()
        } else {
            Shell.cmd("true").exec()
        }
        CommandOutput(res.isSuccess, listOf("Profil perangkat asli dipulihkan.") + res.out)
    }
}