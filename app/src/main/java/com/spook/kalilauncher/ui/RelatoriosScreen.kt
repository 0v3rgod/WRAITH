package com.spook.kalilauncher.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spook.kalilauncher.Relatorio
import com.spook.kalilauncher.ReportStore

/** Compartilha um texto (relatório) com qualquer app: chat, e-mail, hub... */
internal fun compartilharTexto(ctx: Context, texto: String) {
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    ctx.startActivity(
        Intent.createChooser(i, "Compartilhar relatório")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

@Composable
fun RelatoriosScreen() {
    val ctx = LocalContext.current
    // Ler "versao" assina as mudanças: quando um relatório é salvo ou apagado,
    // a lista recarrega sozinha.
    val versao = ReportStore.versao
    val lista = remember(versao) { ReportStore.listar(ctx) }
    var aberto by remember { mutableStateOf<Relatorio?>(null) }
    var confirmarLimpeza by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Relatórios", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(8.dp))
            Text(
                "${lista.size}",
                fontFamily = MonoFont,
                color = SpookCyan,
                fontSize = 14.sp,
            )
            Spacer(Modifier.weight(1f))
            if (lista.isNotEmpty()) {
                TextButton(onClick = { confirmarLimpeza = true }) { Text("Limpar") }
            }
        }
        if (lista.isEmpty()) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                Text(
                    "Nenhum relatório ainda.",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "Rode algo pela aba Terminal (Capturar) ou pelo Ferramentas " +
                        "para gerar seu primeiro relatório.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lista.size) { i ->
                    val r = lista[i]
                    Card {
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { aberto = r }
                                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(9.dp).clip(CircleShape)
                                    .background(if (r.ok) SpookLime else SpookError)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(r.ferramenta, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        r.data,
                                        fontSize = 11.sp,
                                        fontFamily = MonoFont,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    r.comando,
                                    fontFamily = MonoFont,
                                    fontSize = 12.sp,
                                    color = SpookPink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    r.corpo.lineSequence().firstOrNull { it.isNotBlank() } ?: "(sem saída)",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = {
                                compartilharTexto(ctx, ReportStore.texto(ctx, r.arquivo))
                            }) { Icon(Icons.Filled.Share, "Compartilhar", tint = SpookCyan) }
                            IconButton(onClick = { ReportStore.apagar(ctx, r.arquivo) }) {
                                Icon(Icons.Filled.Delete, "Apagar", tint = SpookError)
                            }
                        }
                    }
                }
            }
        }
    }

    aberto?.let { r ->
        AlertDialog(
            onDismissRequest = { aberto = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(9.dp).clip(CircleShape)
                            .background(if (r.ok) SpookLime else SpookError)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${r.ferramenta} · ${if (r.ok) "OK" else "erro ${r.status}"}")
                }
            },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        ReportStore.texto(ctx, r.arquivo),
                        fontFamily = MonoFont,
                        fontSize = 11.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    compartilharTexto(ctx, ReportStore.texto(ctx, r.arquivo))
                }) { Text("Compartilhar") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        ReportStore.apagar(ctx, r.arquivo)
                        aberto = null
                    }) { Text("Apagar", color = SpookError) }
                    TextButton(onClick = { aberto = null }) { Text("Fechar") }
                }
            },
        )
    }

    if (confirmarLimpeza) {
        AlertDialog(
            onDismissRequest = { confirmarLimpeza = false },
            title = { Text("Apagar todos os relatórios?") },
            text = { Text("${lista.size} relatório(s) serão removidos do celular.") },
            confirmButton = {
                TextButton(onClick = {
                    lista.forEach { ReportStore.apagar(ctx, it.arquivo) }
                    confirmarLimpeza = false
                }) { Text("Apagar", color = SpookError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarLimpeza = false }) { Text("Cancelar") }
            },
        )
    }
}
