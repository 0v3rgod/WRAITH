package com.spook.kalilauncher

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Um relatório de execução: comando rodado no Kali + saída capturada. */
data class Relatorio(
    val arquivo: String,
    val data: String,
    val ferramenta: String,
    val comando: String,
    val status: Int,
    val corpo: String,
) {
    val ok: Boolean get() = status == 0
}

/**
 * Relatórios locais no estilo SPOOK: cada execução capturada vira um arquivo
 * Markdown em filesDir/relatorios com cabeçalho, comando e saída.
 */
object ReportStore {
    private const val DIR = "relatorios"
    private const val SEP = "---------------------"

    /** Muda a cada relatório salvo/apagado para a UI recarregar a lista. */
    var versao by mutableIntStateOf(0)
        private set

    private fun dir(ctx: Context): File = File(ctx.filesDir, DIR).apply { mkdirs() }

    fun salvar(
        ctx: Context,
        comando: String,
        saida: String,
        exit: Int,
        truncado: Boolean = false,
    ): Relatorio {
        val agora = Date()
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(agora)
        val data = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(agora)
        val ferramenta = comando.trim().substringBefore(' ').substringAfterLast('/').ifBlank { "kali" }
        val texto = buildString {
            appendLine("WRAITH // SCAN REPORT")
            appendLine("=====================")
            appendLine("data: $data")
            appendLine("ferramenta: $ferramenta")
            appendLine("comando: $comando")
            appendLine("status: ${if (exit == 0) "OK" else "ERRO"} (exit $exit)")
            if (truncado) appendLine("nota: saída truncada pelo Termux")
            appendLine(SEP)
            appendLine(saida.trimEnd().ifBlank { "(sem saída)" })
            appendLine(SEP)
            append("END OF REPORT")
        }
        val arquivo = "rel-$stamp.md"
        File(dir(ctx), arquivo).writeText(texto)
        versao++
        return Relatorio(arquivo, data, ferramenta, comando, exit, saida)
    }

    fun listar(ctx: Context): List<Relatorio> =
        dir(ctx).listFiles { f -> f.extension == "md" }
            ?.sortedByDescending { it.name }
            ?.mapNotNull { ler(ctx, it.name) }
            ?: emptyList()

    fun ler(ctx: Context, arquivo: String): Relatorio? {
        val f = File(dir(ctx), arquivo)
        if (!f.exists()) return null
        val linhas = f.readText().lines()
        fun campo(nome: String) =
            linhas.firstOrNull { it.startsWith("$nome: ") }?.removePrefix("$nome: ")
        val iSep = linhas.indexOf(SEP)
        val iFim = linhas.lastIndexOf(SEP)
        val corpo = if (iSep >= 0 && iFim > iSep) {
            linhas.subList(iSep + 1, iFim).joinToString("\n")
        } else ""
        val exit = Regex("\\(exit (-?\\d+)\\)")
            .find(campo("status") ?: "")?.groupValues?.get(1)?.toIntOrNull() ?: -1
        return Relatorio(
            arquivo = arquivo,
            data = campo("data") ?: "",
            ferramenta = campo("ferramenta") ?: "kali",
            comando = campo("comando") ?: "",
            status = exit,
            corpo = corpo,
        )
    }

    fun texto(ctx: Context, arquivo: String): String = File(dir(ctx), arquivo).readText()

    fun apagar(ctx: Context, arquivo: String) {
        File(dir(ctx), arquivo).delete()
        versao++
    }
}
