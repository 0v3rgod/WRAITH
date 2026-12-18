package com.spook.kalilauncher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spook.kalilauncher.KaliCommands
import com.spook.kalilauncher.TermuxBridge

/** Comandos essenciais: um toque preenche o campo, é só ajustar o alvo. */
private val COMANDOS_ESSENCIAIS = listOf(
    "ip a",
    "nmap -sn 192.168.0.0/24",
    "nmap -sV 192.168.0.1",
    "whois exemplo.com",
    "dig exemplo.com",
    "ping -c 4 192.168.0.1",
    "curl -I http://192.168.0.1",
    "searchsploit apache",
    "ls /usr/share/wordlists",
    "msfconsole",
)

@Composable
fun TerminalScreen() {
    val ctx = LocalContext.current
    var cmd by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Comando no Kali", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = cmd,
            onValueChange = { cmd = it },
            placeholder = { Text("ex: nmap -sV 192.168.0.1", fontFamily = MonoFont) },
            textStyle = LocalTextStyle.current.copy(fontFamily = MonoFont),
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(COMANDOS_ESSENCIAIS.size) { i ->
                val c = COMANDOS_ESSENCIAIS[i]
                FilterChip(
                    selected = false,
                    onClick = { cmd = c },
                    label = { Text(c, fontSize = 12.sp, fontFamily = MonoFont) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    // Só limpa o campo se o comando foi realmente enviado ao Termux
                    if (TermuxBridge.run(ctx, KaliCommands.exec(cmd))) cmd = ""
                },
                enabled = cmd.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Executar")
            }
            OutlinedButton(
                onClick = { TermuxBridge.runCapture(ctx, cmd) },
                enabled = cmd.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Text("Capturar")
            }
        }
        Text(
            "Executar abre o Termux com o comando rodando no Kali. Capturar roda em " +
                "segundo plano e salva um relatório (aba Relatórios) quando termina - " +
                "use só em comandos que encerram sozinhos. Ferramentas interativas " +
                "(ex: msfconsole) devem ser abertas pela aba Ferramentas.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
