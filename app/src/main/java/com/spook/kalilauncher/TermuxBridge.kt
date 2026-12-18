package com.spook.kalilauncher

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Ponte com o Termux via RUN_COMMAND (Termux precisa de allow-external-apps=true,
 * que já está habilitado no Redmi Note 11).
 */
object TermuxBridge {
    private const val TERMUX_PKG = "com.termux"
    const val RUN_COMMAND_PERMISSION = "com.termux.permission.RUN_COMMAND"
    private const val RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"

    private const val EXTRA_PATH = "com.termux.RUN_COMMAND_PATH"
    private const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    private const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
    private const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    private const val EXTRA_PENDING_INTENT = "com.termux.RUN_COMMAND_PENDING_INTENT"

    private const val TERMUX_HOME = "/data/data/com.termux/files/home"
    private const val TERMUX_BASH = "/data/data/com.termux/files/usr/bin/bash"

    /**
     * Roda um comando no Kali em segundo plano e captura a saída: quando terminar,
     * o [CaptureReceiver] salva um relatório com stdout/stderr/exit code.
     * Comandos interativos não terminam sozinhos - use apenas os que encerram.
     */
    fun runCapture(context: Context, comandoReal: String): Boolean {
        val comandoEscapado = "'" + comandoReal.replace("'", "'\\''") + "'"
        // timeout: evita comando pendurado travar o relatório para sempre.
        val wrapper = "timeout 1800 nh $comandoEscapado"

        val resultIntent = Intent(context, CaptureReceiver::class.java)
            .putExtra(CaptureReceiver.EXTRA_COMANDO, comandoReal)
        val pending = PendingIntent.getBroadcast(
            context,
            (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
            resultIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
        val intent = Intent().apply {
            setClassName(TERMUX_PKG, RUN_COMMAND_SERVICE)
            action = ACTION_RUN_COMMAND
            putExtra(EXTRA_PATH, TERMUX_BASH)
            putExtra(EXTRA_ARGUMENTS, arrayOf("-c", wrapper))
            putExtra(EXTRA_WORKDIR, TERMUX_HOME)
            putExtra(EXTRA_BACKGROUND, true)
            putExtra(EXTRA_PENDING_INTENT, pending)
        }
        return try {
            context.startService(intent)
            Toast.makeText(context, "Rodando em segundo plano - relatório ao terminar", Toast.LENGTH_SHORT).show()
            true
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Não consegui falar com o Termux: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    /** Executa um comando no Termux. background=false abre o Termux com a sessão rodando. */
    fun run(context: Context, command: String, background: Boolean = false): Boolean {
        val intent = Intent().apply {
            setClassName(TERMUX_PKG, RUN_COMMAND_SERVICE)
            action = ACTION_RUN_COMMAND
            putExtra(EXTRA_PATH, TERMUX_BASH)
            putExtra(EXTRA_ARGUMENTS, arrayOf("-c", command))
            putExtra(EXTRA_WORKDIR, TERMUX_HOME)
            putExtra(EXTRA_BACKGROUND, background)
        }
        return try {
            context.startService(intent)
            if (!background) {
                // O Android 13 bloqueia o Termux de se abrir sozinho em segundo
                // plano; como o launcher está em primeiro plano aqui, abrimos
                // o Termux nós mesmos para o usuário ver o comando rodando.
                context.packageManager.getLaunchIntentForPackage(TERMUX_PKG)?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(it)
                }
            }
            true
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Não consegui falar com o Termux: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }
}
