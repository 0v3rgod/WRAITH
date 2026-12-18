package com.spook.kalilauncher

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.spook.kalilauncher.ui.HomeScreen
import com.spook.kalilauncher.ui.KaliTheme
import com.spook.kalilauncher.ui.RelatoriosScreen
import com.spook.kalilauncher.ui.SettingsScreen
import com.spook.kalilauncher.ui.SpookCyan
import com.spook.kalilauncher.ui.SpookLime
import com.spook.kalilauncher.ui.SpookOrange
import com.spook.kalilauncher.ui.SpookPink
import com.spook.kalilauncher.ui.SpookViolet
import com.spook.kalilauncher.ui.TerminalScreen
import com.spook.kalilauncher.ui.ToolsScreen

class MainActivity : ComponentActivity() {
    // Incrementa a cada vez que o sistema entrega um novo HOME à activity
    // já aberta (launchMode=singleTask): sinaliza para voltar à aba Início.
    private var homePresses by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A permissão do Termux é do tipo "dangerous": sem pedir aqui, numa
        // instalação nova os comandos falhariam em silêncio.
        if (ContextCompat.checkSelfPermission(this, TermuxBridge.RUN_COMMAND_PERMISSION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(TermuxBridge.RUN_COMMAND_PERMISSION), 1,
            )
        }
        setContent {
            KaliTheme {
                App(homePresses)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        homePresses++
    }
}

@Composable
fun App(homeSignal: Int = 0) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val ctx = LocalContext.current

    // Apertou Home com o launcher já aberto: volta para a tela inicial
    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) tab = 0
    }

    // Se o app estiver configurado como tela inicial (HOME), o botão voltar
    // não deve fechar o app: volta para a aba Início.
    val isHomeApp = remember {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        ctx.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName == ctx.packageName
    }
    BackHandler(enabled = isHomeApp) {
        if (tab != 0) tab = 0
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = tab == 0, onClick = { tab = 0 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpookPink,
                        selectedTextColor = SpookPink,
                        indicatorColor = SpookPink.copy(alpha = 0.18f),
                    ),
                    icon = { Icon(Icons.Filled.Home, null) },
                    label = { Text("Início", fontSize = 10.sp) })
                NavigationBarItem(
                    selected = tab == 1, onClick = { tab = 1 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpookCyan,
                        selectedTextColor = SpookCyan,
                        indicatorColor = SpookCyan.copy(alpha = 0.18f),
                    ),
                    icon = { Icon(Icons.Filled.Build, null) },
                    label = { Text("Ferramentas", fontSize = 10.sp) })
                NavigationBarItem(
                    selected = tab == 2, onClick = { tab = 2 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpookOrange,
                        selectedTextColor = SpookOrange,
                        indicatorColor = SpookOrange.copy(alpha = 0.18f),
                    ),
                    icon = { Text(">_") },
                    label = { Text("Terminal", fontSize = 10.sp) })
                NavigationBarItem(
                    selected = tab == 3, onClick = { tab = 3 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpookLime,
                        selectedTextColor = SpookLime,
                        indicatorColor = SpookLime.copy(alpha = 0.18f),
                    ),
                    icon = { Icon(Icons.Filled.List, null) },
                    label = { Text("Relatórios", fontSize = 10.sp) })
                NavigationBarItem(
                    selected = tab == 4, onClick = { tab = 4 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpookViolet,
                        selectedTextColor = SpookViolet,
                        indicatorColor = SpookViolet.copy(alpha = 0.18f),
                    ),
                    icon = { Icon(Icons.Filled.Settings, null) },
                    label = { Text("Config", fontSize = 10.sp) })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen()
                1 -> ToolsScreen()
                2 -> TerminalScreen()
                3 -> RelatoriosScreen()
                else -> SettingsScreen()
            }
        }
    }
}
