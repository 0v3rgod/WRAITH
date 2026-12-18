package com.spook.kalilauncher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spook.kalilauncher.KaliCommands
import com.spook.kalilauncher.TermuxBridge
import com.spook.kalilauncher.Tool
import com.spook.kalilauncher.ToolCatalog

/** Cores em ciclo para os ícones das categorias. */
private val paletaCat = listOf(SpookPink, SpookCyan, SpookOrange, SpookViolet, SpookLime)

@Composable
fun ToolsScreen() {
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Tool?>(null) }

    val cats = ToolCatalog.categories
    val tools = remember(query, cat) {
        val base = if (cat == null) cats.flatMap { it.tools }
        else cats.firstOrNull { it.name == cat }?.tools ?: cats.flatMap { it.tools }
        if (query.isBlank()) base
        else base.filter {
            it.name.contains(query, true) || it.desc.contains(query, true) || it.pkg.contains(query, true)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("buscar ferramenta, pacote...") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
        LazyRow(
            Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(selected = cat == null, onClick = { cat = null }, label = { Text("Todas") })
            }
            items(cats.size) { i ->
                val c = cats[i]
                FilterChip(
                    selected = cat == c.name,
                    onClick = { cat = if (cat == c.name) null else c.name },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SpookIcone(c.icon, paletaCat[i % paletaCat.size], 20.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(c.name)
                        }
                    },
                )
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tools.size) { i ->
                val t = tools[i]
                Card {
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = t }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row {
                                Text(t.name, fontWeight = FontWeight.SemiBold)
                                if (t.gui) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "GUI", fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Text(
                                t.desc, fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { TermuxBridge.run(ctx, KaliCommands.runTool(t.bin)) }) {
                            Icon(Icons.Filled.PlayArrow, "Executar")
                        }
                    }
                }
            }
        }
    }

    selected?.let { t ->
        var args by remember(t) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(t.name) },
            text = {
                Column {
                    Text(t.desc)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Pacote: ${t.pkg}${if (t.gui) " · GUI (use via KeX)" else ""}",
                        fontSize = 12.sp, fontFamily = MonoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = args,
                        onValueChange = { args = it },
                        placeholder = {
                            Text(
                                t.hint.ifBlank { "argumentos (opcional)" },
                                fontFamily = MonoFont, fontSize = 12.sp,
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(fontFamily = MonoFont),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = {
                        TermuxBridge.runCapture(ctx, "${t.bin} $args".trim())
                        selected = null
                    }) { Text("Capturar") }
                    Button(onClick = {
                        TermuxBridge.run(ctx, KaliCommands.runTool(t.bin))
                        selected = null
                    }) { Text("Executar") }
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val cmd = if (t.pip) KaliCommands.pipInstall(t.pkg)
                        else KaliCommands.install(t.pkg)
                        TermuxBridge.run(ctx, cmd)
                        selected = null
                    }) { Text("Instalar") }
                    TextButton(onClick = { selected = null }) { Text("Fechar") }
                }
            },
        )
    }
}
