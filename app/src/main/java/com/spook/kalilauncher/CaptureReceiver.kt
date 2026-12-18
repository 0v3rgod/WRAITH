package com.spook.kalilauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Recebe o resultado de um comando rodado no Termux com captura de saída
 * (RUN_COMMAND_PENDING_INTENT) e salva tudo como relatório.
 */
class CaptureReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val comando = intent.getStringExtra(EXTRA_COMANDO) ?: return
        val bundle = intent.getBundleExtra("result")
        val stdout = bundle?.getString("stdout") ?: ""
        val stderr = bundle?.getString("stderr") ?: ""
        val exit = bundle?.getInt("exitCode", -1) ?: -1
        val lenOriginal = bundle?.getInt("stdout_original_length", 0) ?: 0
        val truncado = lenOriginal > stdout.length
        val saida = buildString {
            append(stdout)
            if (stderr.isNotBlank()) {
                if (isNotEmpty() && !endsWith("\n")) appendLine()
                appendLine("[stderr]")
                append(stderr)
            }
        }
        val r = ReportStore.salvar(context, comando, saida, exit, truncado)
        Toast.makeText(
            context,
            "Relatório salvo: ${r.ferramenta} (${if (r.ok) "OK" else "erro $exit"})",
            Toast.LENGTH_SHORT,
        ).show()
    }

    companion object {
        const val EXTRA_COMANDO = "com.spook.kalilauncher.COMANDO"
    }
}
