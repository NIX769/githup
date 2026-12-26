package com.hubmobile.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.VerticalSplit
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 六色强调色：与 githup 网页层「设置 → 外观」同一套 */
private val ACCENTS = listOf(
    "蓝色" to Color(0xFF3482FF),
    "绿色" to Color(0xFF34C759),
    "橙色" to Color(0xFFFF7A1A),
    "紫色" to Color(0xFF8B5CF6),
    "粉色" to Color(0xFFFF5C9D),
    "青色" to Color(0xFF00B8D9),
)

/**
 * Compose 主界面：githup 的界面层换成官方 miuix 组件库。
 * 三个页：搜索（原生仓库列表）/ 外观（主题设置）/ 网页版（完整功能入口）。
 * 复杂页面（仓库详情、Issue、PR、Actions…）继续走原 WebView 壳，
 * 由这里点仓库卡片 / 「打开网页版」进入。
 */
class ComposeMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiuixApp() }
    }
}

@Composable
fun MiuixApp() {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("miuix_cfg", Context.MODE_PRIVATE) }
    var followSystem by remember { mutableStateOf(sp.getBoolean("follow", true)) }
    var dark by remember { mutableStateOf(sp.getBoolean("dark", false)) }
    var accentIdx by remember { mutableIntStateOf(sp.getInt("accent", 0)) }

    val mode = when {
        followSystem -> ColorSchemeMode.MonetSystem
        dark -> ColorSchemeMode.MonetDark
        else -> ColorSchemeMode.MonetLight
    }
    val controller = remember(mode, accentIdx) {
        ThemeController(mode, keyColor = ACCENTS[accentIdx].second)
    }

    MiuixTheme(controller = controller) {
        var tab by remember { mutableIntStateOf(0) }
        val titles = listOf("搜索", "外观", "网页版")
        Scaffold(
            topBar = { SmallTopAppBar(title = "githup · " + titles[tab]) },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0, onClick = { tab = 0 },
                        icon = MiuixIcons.Symbol.VerticalSplit.toImageVector(), label = "搜索",
                    )
                    NavigationBarItem(
                        selected = tab == 1, onClick = { tab = 1 },
                        icon = MiuixIcons.Symbol.Settings.toImageVector(), label = "外观",
                    )
                    NavigationBarItem(
                        selected = tab == 2, onClick = { tab = 2 },
                        icon = MiuixIcons.Symbol.Contacts.toImageVector(), label = "网页版",
                    )
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    0 -> SearchTab()
                    1 -> AppearanceTab(
                        followSystem = followSystem, dark = dark, accentIdx = accentIdx,
                        onFollow = { followSystem = it; sp.edit().putBoolean("follow", it).apply() },
                        onDark = { dark = it; sp.edit().putBoolean("dark", it).apply() },
                        onAccent = { accentIdx = it; sp.edit().putInt("accent", it).apply() },
                    )
                    else -> WebTab()
                }
            }
        }
    }
}

/** 搜索页：查询框 + 仓库卡片列表，点卡片进网页版对应仓库 */
@Composable
fun SearchTab() {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<RepoHit>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MiuixTheme.colorScheme.primaryVariant)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (query.isEmpty()) {
                    Text("搜索仓库，如 miuix", color = MiuixTheme.colorScheme.onPrimaryVariant)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    textStyle = TextStyle(color = MiuixTheme.colorScheme.onSurface, fontSize = 15.sp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(onClick = {
                if (query.isNotBlank() && !loading) {
                    loading = true
                    GitHubSearch.repos(query) { hits = it; loading = false }
                }
            }) { Text(if (loading) "…" else "搜索") }
        }

        LazyColumn(
            Modifier.fillMaxSize().padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(hits) { r ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/" + r.fullName))
                            i.setPackage(ctx.packageName)   // 留在本 App 的网页版里打开
                            try { ctx.startActivity(i) } catch (e: Exception) {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/" + r.fullName)))
                            }
                        },
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(r.fullName, style = MiuixTheme.textStyles.title3)
                        if (r.desc.isNotBlank()) {
                            Text(r.desc, style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                        Text(
                            (if (r.lang.isNotBlank()) r.lang + " · " else "") + "★ " + r.stars,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }
        }
    }
}

/** 外观页：深色三态 + 六色强调色，与网页层外观面板同规格 */
@Composable
fun AppearanceTab(
    followSystem: Boolean,
    dark: Boolean,
    accentIdx: Int,
    onFollow: (Boolean) -> Unit,
    onDark: (Boolean) -> Unit,
    onAccent: (Int) -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallTitle(text = "深色模式")
        Card {
            SwitchPreference(
                title = "跟随系统深色",
                summary = "开关时按系统的深浅色走",
                checked = followSystem,
                onCheckedChange = onFollow,
            )
            SwitchPreference(
                title = "深色模式",
                summary = "关闭「跟随系统」后才生效",
                checked = dark,
                onCheckedChange = onDark,
                enabled = !followSystem,
            )
        }
        SmallTitle(text = "强调色")
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("当前：" + ACCENTS[accentIdx].first)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ACCENTS.forEachIndexed { i, (_, c) ->
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (i == accentIdx) Modifier.border(
                                        2.5.dp, MiuixTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { onAccent(i) },
                        )
                    }
                }
            }
        }
    }
}

/** 网页版页：完整功能入口（仓库详情 / Issue / PR / Actions / 通知都在网页版） */
@Composable
fun WebTab() {
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallTitle(text = "完整功能")
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("仓库详情、Issue、PR、Actions、通知、翻译本页等完整功能在网页版里（逐步迁移到原生界面）。")
                Button(onClick = {
                    ctx.startActivity(Intent(ctx, MainActivity::class.java))
                }) { Text("打开网页版") }
            }
        }
    }
}
