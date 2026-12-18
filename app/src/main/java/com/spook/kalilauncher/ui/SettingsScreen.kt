package com.spook.kalilauncher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.spook.kalilauncher.KaliCommands
import com.spook.kalilauncher.LauncherPrefs
import com.spook.kalilauncher.TermuxBridge

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
    )
}

@Composable
private fun SettingRow(icone: Int, cor: Color, title: String, sub: String, cmd: String) {
    val ctx = LocalContext.current
    Card {
        Row(
            Modifier.fillMaxWidth().clickable { TermuxBridge.run(ctx, cmd) }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpookIcone(icone, cor, 30.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val versao = remember {
        runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        }.getOrNull() ?: "?"
    }
    var colunas by remember { mutableIntStateOf(LauncherPrefs.columns(ctx)) }
    var sort by remember { mutableStateOf(LauncherPrefs.sortMode(ctx)) }
    var mostrarOcultos by remember { mutableStateOf(LauncherPrefs.showHidden(ctx)) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { SectionTitle("Launcher") }
        item {
            Card {
                Column(Modifier.padding(14.dp)) {
                    Text("Colunas da grade", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = colunas == 4,
                            onClick = { colunas = 4; LauncherPrefs.setColumns(ctx, 4) },
                            label = { Text("4") },
                        )
                        FilterChip(
                            selected = colunas == 5,
                            onClick = { colunas = 5; LauncherPrefs.setColumns(ctx, 5) },
                            label = { Text("5") },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Ordenação da grade", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = sort == "az",
                            onClick = { sort = "az"; LauncherPrefs.setSortMode(ctx, "az") },
                            label = { Text("A-Z") },
                        )
                        FilterChip(
                            selected = sort == "uso",
                            onClick = { sort = "uso"; LauncherPrefs.setSortMode(ctx, "uso") },
                            label = { Text("Mais usados") },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Mostrar apps ocultos", fontWeight = FontWeight.SemiBold)
                            Text(
                                "os ocultos voltam a aparecer na grade",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = mostrarOcultos,
                            onCheckedChange = {
                                mostrarOcultos = it
                                LauncherPrefs.setShowHidden(ctx, it)
                            },
                        )
                    }
                    Row {
                        TextButton(onClick = {
                            LauncherPrefs.clearDock(ctx)
                            Toast.makeText(ctx, "Dock restaurado", Toast.LENGTH_SHORT).show()
                        }) { Text("Restaurar dock") }
                        TextButton(onClick = {
                            LauncherPrefs.clearHidden(ctx)
                            Toast.makeText(ctx, "Apps ocultos reexibidos", Toast.LENGTH_SHORT).show()
                        }) { Text("Reexibir ocultos") }
                    }
                }
            }
        }

        item { SectionTitle("KeX (desktop VNC)") }
        item { SettingRow(6, SpookPink, "Definir senha do KeX", "senha do VNC", KaliCommands.kexPasswd()) }
        item { SettingRow(2, SpookCyan, "Iniciar KeX", "sobe o VNC na porta 5901", KaliCommands.kexStart()) }
        item { SettingRow(3, SpookError, "Parar KeX", "encerra o VNC", KaliCommands.kexStop()) }

        item { SectionTitle("Manutenção") }
        item { SettingRow(4, SpookViolet, "Atualizar Kali", "apt update + full-upgrade", KaliCommands.update()) }
        item { SettingRow(5, SpookLime, "Wordlists", "instala dicionários (rockyou)", KaliCommands.wordlists()) }
        item { SettingRow(7, SpookOrange, "Backup do rootfs", "gera .tar.xz no home do Termux", KaliCommands.backup()) }

        item { SectionTitle("Termux") }
        item { SettingRow(8, SpookLime, "Shell do Termux", "fora do Kali", KaliCommands.termuxShell()) }
        item { SettingRow(0, SpookPink, "Shell do Kali", "dentro do chroot", KaliCommands.openShell()) }

        item { SectionTitle("Sobre") }
        item {
            Card {
                Column(Modifier.padding(14.dp)) {
                    Text("WRAITH v$versao", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Redmi Note 11 (spes) · Kali NetHunter Rootless",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Termux → RUN_COMMAND → nh",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
