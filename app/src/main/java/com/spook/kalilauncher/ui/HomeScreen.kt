package com.spook.kalilauncher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.content.pm.ApplicationInfo
import android.os.BatteryManager
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.spook.kalilauncher.KaliCommands
import com.spook.kalilauncher.LauncherPrefs
import com.spook.kalilauncher.TermuxBridge
import com.spook.kalilauncher.ToolCatalog
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class AppEntry(
    val label: String,
    val pkg: String,
    val icon: ImageBitmap?,
    val system: Boolean = false,
)

/** Minúsculas sem acentos, para busca/ordenação/seções funcionarem em pt-BR. */
private fun norm(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale.getDefault())

private data class QuickAction(val tipo: Int, val label: String, val cmd: String, val color: Color)

/** Cores em ciclo para as letras da grade. */
private val paletaSecao = listOf(SpookPink, SpookCyan, SpookOrange, SpookViolet, SpookLime)

private fun carregarApps(ctx: Context): List<AppEntry> {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .mapNotNull { ri ->
            val ai = ri.activityInfo ?: return@mapNotNull null
            if (ai.packageName == ctx.packageName) return@mapNotNull null
            val icon = try {
                ai.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
            } catch (e: Exception) {
                null
            }
            val system = (ai.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0
            AppEntry(ai.loadLabel(pm).toString(), ai.packageName, icon, system)
        }
        .distinctBy { it.pkg }
        .sortedBy { norm(it.label) }
}

/**
 * Apps do dock. Sem [custom], usa o padrão do sistema (telefone, SMS,
 * câmera, navegador); com [custom], usa a lista salva nas preferências.
 */
private fun carregarDock(ctx: Context, custom: List<String>? = null): List<AppEntry> {
    val pm = ctx.packageManager
    fun alvo(intent: Intent): String? =
        pm.resolveActivity(intent, 0)?.activityInfo?.packageName

    val pkgs = custom ?: listOf(
        alvo(Intent(Intent.ACTION_DIAL)),
        alvo(Intent(Intent.ACTION_VIEW, Uri.parse("sms:"))),
        alvo(Intent(MediaStore.ACTION_IMAGE_CAPTURE)),
        alvo(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))),
    ).filterNotNull().distinct()

    return pkgs.mapNotNull { pkg ->
        val launch = pm.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
        val ai = launch.resolveActivityInfo(pm, 0) ?: return@mapNotNull null
        val icon = try {
            ai.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
        } catch (e: Exception) {
            null
        }
        val system = (ai.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0
        AppEntry(ai.loadLabel(pm).toString(), pkg, icon, system)
    }
}

private fun abrirApp(ctx: Context, pkg: String) {
    val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return
    ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun abrirInfoApp(ctx: Context, pkg: String) {
    val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    ctx.startActivity(i)
}

/** Abre o desinstalador do sistema (ele pede confirmação; apps de sistema não aparecem aqui). */
private fun desinstalarApp(ctx: Context, pkg: String) {
    val i = Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    ctx.startActivity(i)
}

private fun nivelBateria(i: Intent?): Int {
    val lvl = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (lvl >= 0 && scale > 0) lvl * 100 / scale else -1
}

@Composable
private fun Bateria(): Pair<Int, Boolean> {
    val ctx = LocalContext.current
    var pct by remember { mutableIntStateOf(-1) }
    var carregando by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val receptor = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                pct = nivelBateria(i)
                val st = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                carregando = st == BatteryManager.BATTERY_STATUS_CHARGING ||
                    st == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        ContextCompat.registerReceiver(
            ctx, receptor, IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_EXPORTED,
        )
        onDispose { ctx.unregisterReceiver(receptor) }
    }
    return pct to carregando
}

@Composable
private fun Relogio(h24: Boolean) {
    var agora by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            agora = Date()
            // Espera até a virada do próximo minuto (relógio nunca atrasado)
            val ms = System.currentTimeMillis()
            delay(60_000 - (ms % 60_000) + 50)
        }
    }
    val padrao = if (h24) "HH:mm" else "hh:mm a"
    val hora = remember(agora, h24) { SimpleDateFormat(padrao, Locale.getDefault()).format(agora) }
    val data = remember(agora) {
        SimpleDateFormat("EEE, dd 'de' MMMM", Locale("pt", "BR")).format(agora)
    }
    val (bateria, carregando) = Bateria()
    val corBateria = when {
        bateria < 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        bateria <= 15 -> SpookError
        bateria <= 40 -> SpookOrange
        else -> SpookCyan
    }

    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                hora,
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    brush = Brush.horizontalGradient(
                        listOf(SpookPink, SpookViolet, SpookCyan)
                    ),
                ),
            )
            Text(
                data.replaceFirstChar { it.uppercase() },
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (bateria >= 0) {
            val rotulo = if (carregando) "⚡ $bateria% · carregando" else "🔋 $bateria%"
            Text(rotulo, fontSize = 13.sp, color = corBateria)
        }
    }
}

@Composable
private fun MolduraIcone(
    icon: ImageBitmap?,
    label: String,
    tamanho: Dp,
    raio: Dp,
    redondo: Boolean = false,
) {
    val shape = if (redondo) CircleShape else RoundedCornerShape(raio)
    Box(
        Modifier
            .size(tamanho)
            .clip(shape)
            .background(Color(0xFF0B0A12))
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(SpookPink, SpookViolet, SpookCyan)),
                shape,
            )
            .padding(if (redondo) 3.dp else 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Image(icon, label, modifier = Modifier.fillMaxSize())
        } else {
            Text("?", fontFamily = MonoFont, fontSize = 22.sp, color = SpookPink)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IconeApp(
    app: AppEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    compacto: Boolean = false,
) {
    val tam = if (compacto) 44.dp else 52.dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = if (compacto) 4.dp else 8.dp),
    ) {
        MolduraIcone(
            icon = app.icon,
            label = app.label,
            tamanho = tam,
            raio = if (compacto) 13.dp else 16.dp,
        )
        if (!compacto) {
            Spacer(Modifier.height(6.dp))
            Text(
                app.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AtalhoKali(a: QuickAction) {
    val ctx = LocalContext.current
    Surface(
        onClick = { TermuxBridge.run(ctx, a.cmd) },
        shape = RoundedCornerShape(18.dp),
        color = a.color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, a.color.copy(alpha = 0.45f)),
    ) {
        Column(
            Modifier.width(76.dp).padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SpookIcone(a.tipo, a.color)
            Spacer(Modifier.height(4.dp))
            Text(
                a.label,
                fontSize = 11.sp,
                color = a.color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var info by remember { mutableStateOf<AppEntry?>(null) }

    // Recarrega a lista sempre que a home volta ao primeiro plano
    // (app instalado, removido ou atualizado enquanto estava fora).
    val lifecycle = (ctx as? ComponentActivity)?.lifecycle
    DisposableEffect(lifecycle) {
        if (lifecycle == null) return@DisposableEffect onDispose { }
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    // Apps ocultos / dock customizado / mostrar ocultos (lidos das prefs;
    // a tela é remontada ao voltar da aba Config, então relê sempre aqui)
    var hidden by remember { mutableStateOf(LauncherPrefs.hidden(ctx)) }
    var dockCustom by remember { mutableStateOf(LauncherPrefs.dock(ctx)) }
    val showHidden = remember { LauncherPrefs.showHidden(ctx) }
    var favorites by remember { mutableStateOf(LauncherPrefs.favorites(ctx)) }
    val colunas = remember { LauncherPrefs.columns(ctx) }
    val ordenacao = remember { LauncherPrefs.sortMode(ctx) }
    var uso by remember { mutableStateOf(LauncherPrefs.usage(ctx)) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Voltar com busca aberta limpa a busca em vez de sair do launcher
    BackHandler(enabled = query.isNotEmpty()) { query = "" }

    // Abre um app registrando o uso (para a ordenação "mais usados")
    fun abrir(app: AppEntry) {
        LauncherPrefs.registerUse(ctx, app.pkg)
        uso = LauncherPrefs.usage(ctx)
        abrirApp(ctx, app.pkg)
    }

    // Carrega apps e ícones fora da thread principal (evita jank/ANR)
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var dock by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    LaunchedEffect(refresh, dockCustom) {
        carregando = true
        val a = withContext(Dispatchers.IO) { carregarApps(ctx) }
        val d = withContext(Dispatchers.IO) { carregarDock(ctx, dockCustom) }
        apps = a
        dock = d
        carregando = false
    }

    val filtrados = remember(query, apps, dock, hidden, showHidden) {
        val dockPkgs = dock.map { it.pkg }.toSet()
        val base = apps.filter { it.pkg !in dockPkgs } // dock não duplica na grade
        val visiveis = if (showHidden) base else base.filter { it.pkg !in hidden }
        val q = norm(query.trim())
        if (q.isBlank()) visiveis
        else visiveis.filter { norm(it.label).contains(q) || norm(it.pkg).contains(q) }
    }

    // Apps fixados no topo da home (respeita ocultos)
    val favApps = remember(favorites, apps, hidden, showHidden) {
        apps.filter { it.pkg in favorites && (showHidden || it.pkg !in hidden) }
    }

    // Busca também nas ferramentas do Kali (executa no Termux)
    val ferramentas = remember(query) {
        val q = norm(query.trim())
        if (q.isBlank()) emptyList()
        else ToolCatalog.categories.flatMap { it.tools }
            .filter {
                norm(it.name).contains(q) || norm(it.desc).contains(q) || norm(it.pkg).contains(q)
            }
            .distinctBy { it.name }
            .take(8)
    }

    val atalhos = listOf(
        QuickAction(0, "Shell", KaliCommands.openShell(), SpookPink),
        QuickAction(1, "Root", KaliCommands.openRootShell(), SpookOrange),
        QuickAction(2, "KeX", KaliCommands.kexStart(), SpookCyan),
        QuickAction(3, "Parar", KaliCommands.kexStop(), SpookError),
        QuickAction(4, "Update", KaliCommands.update(), SpookViolet),
        QuickAction(5, "Listas", KaliCommands.wordlists(), SpookLime),
    )

    // Grade: alfabética com letras de seção (estilo gaveta da Xiaomi) ou
    // por mais usados. Sem acentos: "Árvore" cai em A, símbolos em #.
    val grupos: List<Pair<String, List<AppEntry>>> =
        if (ordenacao == "uso") {
            listOf("★" to filtrados.sortedByDescending { uso[it.pkg] ?: 0 })
        } else {
            filtrados
                .groupBy {
                    val c = norm(it.label).firstOrNull()?.uppercaseChar()
                    if (c != null && c in 'A'..'Z') c.toString() else "#"
                }
                .entries
                .sortedBy { if (it.key == "#") "{" else it.key }
                .map { it.key to it.value }
        }

    // Índice da 1ª linha (item do LazyColumn) de cada seção, para o índice
    // alfabético lateral. Soma os itens fixos antes das seções: relógio,
    // busca, atalhos, fixados?, cabeçalho Apps, aviso vazio?
    val secoesIdx = mutableMapOf<String, Int>()
    run {
        var acc = 4 +
            (if (query.isBlank() && favApps.isNotEmpty()) 1 else 0) +
            (if (carregando || filtrados.isEmpty()) 1 else 0)
        grupos.forEach { (letra, lista) ->
            secoesIdx[letra] = acc
            acc += 1 + ((lista.size + colunas - 1) / colunas)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B0F1D), SpookBackground, Color(0xFF101826))
                )
            ),
    ) {
        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("buscar apps ou ferramentas...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, "limpar")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        // Enter: abre o 1º app; se só houver ferramenta, executa no Kali
                        val app = filtrados.firstOrNull()
                        if (app != null) abrir(app)
                        else ferramentas.firstOrNull()?.let {
                            TermuxBridge.run(ctx, KaliCommands.runTool(it.bin))
                        }
                    }),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(atalhos.size) { i -> AtalhoKali(atalhos[i]) }
                }
            }

            // Fixados no topo (só sem busca ativa)
            if (query.isBlank() && favApps.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            "★ fixados",
                            fontSize = 10.sp,
                            fontFamily = PixelFont,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                        ) {
                            items(favApps.size) { i ->
                                val app = favApps[i]
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(64.dp)
                                        .combinedClickable(
                                            onClick = { abrir(app) },
                                            onLongClick = { info = app },
                                        ),
                                ) {
                                MolduraIcone(
                                    icon = app.icon,
                                    label = app.label,
                                    tamanho = 48.dp,
                                    raio = 14.dp,
                                )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        app.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Apps · ${filtrados.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = SpookCyan,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { refresh++ }) {
                        Icon(Icons.Filled.Refresh, "recarregar")
                    }
                }
            }

            if (carregando) {
                item {
                    Text(
                        "carregando apps...",
                        fontSize = 12.sp, fontFamily = MonoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            } else if (filtrados.isEmpty()) {
                item {
                    Text(
                        if (query.isBlank()) "nenhum app para mostrar"
                        else "nada para \"$query\"",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }

            grupos.forEach { (letra, lista) ->
                item(key = "letra_$letra") {
                    Text(
                        letra,
                        fontSize = 10.sp,
                        fontFamily = PixelFont,
                        color = if (ordenacao == "uso") SpookPink
                        else paletaSecao[letra.first().code % paletaSecao.size],
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                    )
                }
                lista.chunked(colunas).forEachIndexed { idx, linha ->
                    item(key = "linha_${letra}_$idx") {
                        Row(Modifier.fillMaxWidth()) {
                            linha.forEach { app ->
                                Box(Modifier.weight(1f)) {
                                    IconeApp(
                                        app,
                                        onClick = { abrir(app) },
                                        onLongClick = { info = app },
                                    )
                                }
                            }
                            repeat(colunas - linha.size) { Box(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // Ferramentas do Kali que batem com a busca
            if (ferramentas.isNotEmpty()) {
                item {
                    Text(
                        "Ferramentas Kali · ${ferramentas.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = SpookOrange,
                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                    )
                }
                ferramentas.forEach { t ->
                    item(key = "tool_${t.name}") {
                        Card(
                            onClick = { TermuxBridge.run(ctx, KaliCommands.runTool(t.bin)) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("▶", color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(t.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        t.desc,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    t.pkg,
                                    fontSize = 10.sp,
                                    fontFamily = MonoFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Segure um app para ver detalhes.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }

            // Índice alfabético lateral: toque na letra para pular à seção
            if (!carregando && ordenacao != "uso" && secoesIdx.isNotEmpty()) {
                Column(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    secoesIdx.keys.forEach { letra ->
                        Text(
                            letra,
                            fontSize = 8.sp,
                            fontFamily = PixelFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    secoesIdx[letra]?.let { alvo ->
                                        scope.launch { listState.animateScrollToItem(alvo) }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }

        // Dock fixo (telefone, SMS, câmera, navegador padrão)
        if (dock.isNotEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    // Linha neon no topo do dock
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SpookPink, SpookCyan, SpookOrange)
                                )
                            ),
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        dock.forEach { app ->
                            Box(Modifier.weight(1f)) {
                                IconeApp(
                                    app,
                                    onClick = { abrir(app) },
                                    onLongClick = { info = app },
                                    compacto = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    info?.let { app ->
        val noDock = dock.any { it.pkg == app.pkg }
        val estaOculto = app.pkg in hidden
        val fixado = app.pkg in favorites
        AlertDialog(
            onDismissRequest = { info = null },
            icon = {
                if (app.icon != null) {
                    Image(
                        app.icon, app.label,
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
                    )
                }
            },
            title = { Text(app.label) },
            text = {
                Column {
                    Text(app.pkg, fontSize = 12.sp, fontFamily = MonoFont)
                    Text(
                        "usado ${uso[app.pkg] ?: 0}×",
                        fontSize = 12.sp,
                        fontFamily = MonoFont,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        val novo = favorites.toMutableSet()
                        if (fixado) novo.remove(app.pkg) else novo.add(app.pkg)
                        LauncherPrefs.setFavorites(ctx, novo)
                        favorites = novo
                        info = null
                    }) { Text(if (fixado) "Tirar dos fixados" else "Fixar no topo") }
                    TextButton(onClick = {
                        val atual = (dockCustom ?: dock.map { it.pkg }).toMutableList()
                        if (noDock) {
                            atual.remove(app.pkg)
                            LauncherPrefs.setDock(ctx, atual)
                            dockCustom = atual
                        } else if (atual.size >= 5) {
                            Toast.makeText(ctx, "Dock cheio (máx. 5 apps)", Toast.LENGTH_SHORT).show()
                        } else {
                            atual.add(app.pkg)
                            LauncherPrefs.setDock(ctx, atual)
                            dockCustom = atual
                        }
                        info = null
                    }) { Text(if (noDock) "Remover do dock" else "Fixar no dock") }
                    TextButton(onClick = {
                        val novo = hidden.toMutableSet()
                        if (estaOculto) novo.remove(app.pkg) else novo.add(app.pkg)
                        LauncherPrefs.setHidden(ctx, novo)
                        hidden = novo
                        info = null
                    }) { Text(if (estaOculto) "Mostrar na grade" else "Ocultar da grade") }
                    if (!app.system) {
                        TextButton(onClick = {
                            desinstalarApp(ctx, app.pkg)
                            info = null
                        }) { Text("Desinstalar") }
                    }
                    TextButton(onClick = {
                        abrirInfoApp(ctx, app.pkg)
                        info = null
                    }) { Text("Info do app") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    abrir(app)
                    info = null
                }) { Text("Abrir") }
            },
            dismissButton = {
                TextButton(onClick = { info = null }) { Text("Fechar") }
            },
        )
    }
}
