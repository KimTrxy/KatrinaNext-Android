package dev.katrinanext.toolkit

import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CommandOutput(val success: Boolean, val logs: List<String>)

object RootBackupEngine {

    private const val BACKUP_DIR = "/data/media/0/KatrinaNext/Backups"

    private fun sanitizeToken(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9._-]"), "")

    suspend fun backupAppSession(pkgInput: String, slotInput: String): CommandOutput =
        withContext(Dispatchers.IO) {
            val pkg = sanitizeToken(pkgInput)
            val slot = sanitizeToken(slotInput).ifEmpty { "default" }
            val outDir = "$BACKUP_DIR/$pkg/$slot"

            val apkPathOut = Shell.cmd("pm path '$pkg'").exec().out.firstOrNull().orEmpty()
            val apkDir = apkPathOut.removePrefix("package:").substringBeforeLast("/", "")
            val copyApkCmd = if (apkDir.isNotEmpty()) {
                "cp -a '$apkDir'/*.apk '$outDir'/ 2>/dev/null || true"
            } else {
                "true"
            }

            val cmds = arrayOf(
                "mkdir -p '$outDir'",
                "am force-stop '$pkg'",
                copyApkCmd,
                "tar -cf - -C /data/user/0 '$pkg' --exclude='cache' --exclude='code_cache' | zstd -3 -T0 -o '$outDir/userdata.tar.zst'"
            )

            val res = Shell.cmd(*cmds).exec()
            CommandOutput(res.isSuccess, listOf("Snapshot tersimpan di $outDir") + res.out + res.err)
        }

    suspend fun restoreAppSession(pkgInput: String, slotInput: String): CommandOutput =
        withContext(Dispatchers.IO) {
            val pkg = sanitizeToken(pkgInput)
            val slot = sanitizeToken(slotInput).ifEmpty { "default" }
            val inDir = "$BACKUP_DIR/$pkg/$slot"

            val uid = Shell.cmd("stat -c '%u' '/data/user/0/$pkg'").exec().out.firstOrNull()?.trim().orEmpty()
            val chownCmd = if (uid.isNotEmpty()) "chown -R '$uid:$uid' '/data/user/0/$pkg'" else "true"

            val cmds = arrayOf(
                "am force-stop '$pkg'",
                "rm -rf '/data/user/0/$pkg'/*",
                "zstd -dc '$inDir/userdata.tar.zst' | tar -xf - -C /data/user/0",
                chownCmd,
                "restorecon -RF '/data/user/0/$pkg'"
            )

            val res = Shell.cmd(*cmds).exec()
            CommandOutput(res.isSuccess, listOf("Sesi $pkg ($slot) dipulihkan + restorecon selesai") + res.out + res.err)
        }

    suspend fun runRitualCleaner(includeTrim: Boolean): CommandOutput =
        withContext(Dispatchers.IO) {
            val cmds = mutableListOf(
                "rm -rf /data/cache/* /data/tombstones/* /data/anr/*",
                "logcat -c"
            )
            if (includeTrim) {
                cmds.add("sm fstrim")
            }
            val res = Shell.cmd(*cmds.toTypedArray()).exec()
            CommandOutput(res.isSuccess, listOf("Ritual Cleaner selesai dijalankan") + res.out + res.err)
        }
}