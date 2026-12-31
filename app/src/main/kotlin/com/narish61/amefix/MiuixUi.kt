package com.narish61.amefix

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import com.kyant.backdrop.backdrops.LayerBackdrop as KyantLayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop as kyantLayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as rememberKyantLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.HomeFill
import top.yukonga.miuix.kmp.icon.symbol.InfoFill
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.MoreCircleFill
import top.yukonga.miuix.kmp.icon.symbol.SettingsFill
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * Miuix 界面（Compose）。逻辑全部复用 [MainActivity] 的现有方法，
 * 本文件只负责把四个页面用 Miuix 组件画出来。
 *
 * OS4 柔光玻璃悬浮底栏还是 OS3 经典贴底栏，由 [HyperOs.useGlass] 决定：
 * HyperOS 4 且高级材质开启才用玻璃效果，其余情况用经典风格。
 */
fun MainActivity.setMiuixContent(initialTab: Int) {
    setContent {
        MiuixApp(this, initialTab)
    }
}

/** Miuix 风格弹窗请求，由 MainActivity.showStyledDialog 转交过来。 */
class MiuixDialogRequest(
    val title: String,
    val message: String,
    val positiveText: String?,
    val positiveAction: Runnable?,
    val negativeText: String?,
    val negativeAction: Runnable?,
    val cancelable: Boolean,
)

private val miuixDialogState = mutableStateOf<MiuixDialogRequest?>(null)

/** Java 侧入口：把弹窗请求放进状态，Compose 侧用 WindowDialog 渲染。 */
fun showMiuixDialog(
    title: String,
    message: String,
    positiveText: String?,
    positiveAction: Runnable?,
    negativeText: String?,
    negativeAction: Runnable?,
    cancelable: Boolean,
) {
    miuixDialogState.value = MiuixDialogRequest(
        title, message, positiveText, positiveAction,
        negativeText, negativeAction, cancelable,
    )
}

@Composable
private fun MiuixDialogHost() {
    val request = miuixDialogState.value ?: return
    // 小米系统弹窗式配色：灰底（与卡片板块接近）、取消浅灰、确定蓝底白字。
    val dark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    WindowDialog(
        show = true,
        title = request.title,
        summary = request.message.ifEmpty { null },
        backgroundColor = if (dark) Color(0xFF2C2C2E) else Color(0xFFFFFFFF),
        onDismissRequest = {
            if (request.cancelable) {
                miuixDialogState.value = null
                request.negativeAction?.run()
            }
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (request.negativeText != null) {
                TextButton(
                    text = request.negativeText,
                    onClick = {
                        miuixDialogState.value = null
                        request.negativeAction?.run()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        color = if (dark) Color(0xFF48484A) else Color(0xFFF2F2F2),
                        textColor = MiuixTheme.colorScheme.onBackground,
                    ),
                )
            }
            if (request.positiveText != null) {
                TextButton(
                    text = request.positiveText,
                    onClick = {
                        miuixDialogState.value = null
                        request.positiveAction?.run()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        color = Color(0xFF3482FF),
                        textColor = Color.White,
                    ),
                )
            }
        }
    }
}

@Composable
private fun MiuixApp(host: MainActivity, initialTab: Int) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(Prefs.PREFS_PUBLIC, Context.MODE_PRIVATE)
    }
    val themeMode = remember { prefs.getInt(Prefs.KEY_THEME_MODE, 0) }
    val glass = remember { HyperOs.useGlass(context) }

    // Miuix 不取色：黑白灰标准配色（参考小米系统深色：纯黑底、深灰卡、白字、灰次要字），
    // 仅开关/强调保留系统蓝。
    val controller = remember(themeMode) {
        val mode = when (themeMode) {
            1 -> ColorSchemeMode.Dark
            2 -> ColorSchemeMode.Light
            else -> ColorSchemeMode.System
        }
        ThemeController(
            colorSchemeMode = mode,
            lightColors = lightColorScheme(
                primary = Color(0xFF3482FF),
                onPrimary = Color.White,
                background = Color(0xFFF2F2F2),
                onBackground = Color(0xFF000000),
                onBackgroundVariant = Color(0xFF8A8A8A),
                surface = Color(0xFFF2F2F2),
                onSurface = Color(0xFF000000),
                surfaceVariant = Color(0xFFE8E8E8),
                onSurfaceSecondary = Color(0xFF8A8A8A),
                onSurfaceVariantSummary = Color(0xFF8A8A8A),
                onSurfaceVariantActions = Color(0xFF8A8A8A),
                surfaceContainer = Color(0xFFFFFFFF),
                onSurfaceContainer = Color(0xFF000000),
                onSurfaceContainerVariant = Color(0xFF8A8A8A),
                surfaceContainerHigh = Color(0xFFFFFFFF),
                onSurfaceContainerHigh = Color(0xFF000000),
                surfaceContainerHighest = Color(0xFFFFFFFF),
                onSurfaceContainerHighest = Color(0xFF000000),
                secondaryContainer = Color(0xFFE8E8E8),
                onSecondaryContainer = Color(0xFF000000),
                dividerLine = Color(0xFFE0E0E0),
            ),
            darkColors = darkColorScheme(
                primary = Color(0xFF3482FF),
                onPrimary = Color.White,
                background = Color(0xFF000000),
                onBackground = Color(0xFFFFFFFF),
                onBackgroundVariant = Color(0xFF8E8E93),
                surface = Color(0xFF000000),
                onSurface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFF2C2C2E),
                onSurfaceSecondary = Color(0xFF8E8E93),
                onSurfaceVariantSummary = Color(0xFF8E8E93),
                onSurfaceVariantActions = Color(0xFF8E8E93),
                surfaceContainer = Color(0xFF242424),
                onSurfaceContainer = Color(0xFFFFFFFF),
                onSurfaceContainerVariant = Color(0xFF8E8E93),
                surfaceContainerHigh = Color(0xFF2C2C2E),
                onSurfaceContainerHigh = Color(0xFFFFFFFF),
                surfaceContainerHighest = Color(0xFF333333),
                onSurfaceContainerHighest = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFF2C2C2E),
                onSecondaryContainer = Color(0xFFFFFFFF),
                dividerLine = Color(0xFF333333),
            ),
        )
    }

    MiuixTheme(controller = controller) {
        MiuixRoot(host, initialTab, glass)
    }
}

@Composable
private fun MiuixRoot(host: MainActivity, initialTab: Int, glass: Boolean) {
    val pagerState = rememberPagerState(initialPage = initialTab) { 4 }
    val scope = rememberCoroutineScope()
    var showReferences by remember { mutableStateOf(false) }
    var scaffoldPadding by remember { mutableStateOf(PaddingValues(0.dp)) }
    val backdrop = if (glass) rememberLayerBackdrop() else null
    // Kyant0 液态玻璃底栏的采样源（与 Miuix 下拉菜单的 backdrop 分开记录同一内容）
    val kyantBackdrop = if (glass) rememberKyantLayerBackdrop() else null

    LaunchedEffect(pagerState.currentPage) {
        host.currentTab = pagerState.currentPage
    }
    BackHandler(enabled = showReferences) { showReferences = false }
    BackHandler(enabled = !showReferences && pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    val labels = listOf(
        stringResource(R.string.tab_home),
        stringResource(R.string.tab_more),
        stringResource(R.string.tab_settings),
        stringResource(R.string.tab_about),
    )
    val icons = remember {
        listOf(
            // 小米自带应用式实心填充图标
            MiuixIcons.Symbol.HomeFill.toImageVector(),
            MiuixIcons.Symbol.MoreCircleFill.toImageVector(),
            MiuixIcons.Symbol.SettingsFill.toImageVector(),
            MiuixIcons.Symbol.InfoFill.toImageVector(),
        )
    }

    // 引用页在 Scaffold 之外全屏覆盖（连底栏一起盖住），从右向左滑入。
    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        bottomBar = {
            if (glass && kyantBackdrop != null) {
                LiquidGlassNavigationBar(
                    labels = labels,
                    icons = icons,
                    selectedIndex = pagerState.currentPage,
                    onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
                    backdrop = kyantBackdrop,
                )
            } else {
                NavigationBar {
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            icon = icons[index],
                            label = label,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        scaffoldPadding = innerPadding
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface)
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                .then(
                    if (kyantBackdrop != null) Modifier.kyantLayerBackdrop(kyantBackdrop)
                    else Modifier,
                ),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> HomeTab(host, innerPadding, glass)
                    1 -> MoreTab(host, innerPadding, glass)
                    2 -> SettingsTab(host, innerPadding, glass, backdrop)
                    else -> AboutTab(host, innerPadding, glass) { showReferences = true }
                }
            }
        }
    }
    AnimatedVisibility(
        visible = showReferences,
        modifier = Modifier.fillMaxSize(),
        enter = slideInHorizontally(tween(280)) { it },
        exit = slideOutHorizontally(tween(240)) { it },
    ) {
        ReferencesPage(
            host,
            PaddingValues(top = scaffoldPadding.calculateTopPadding()),
            glass,
        ) { showReferences = false }
    }
    }
    MiuixDialogHost()
}


/**
 * OS4 模式液态玻璃底栏（Kyant0 AndroidLiquidGlass / backdrop 库）：
 * 悬浮胶囊实时采样背后内容，vibrancy + blur + lens 折射（带色散），
 * Highlight 高光、Shadow/InnerShadow 阴影，选中药丸弹簧滑动。
 * 低版本系统自动降级（blur 需 API 31+，lens 需 API 33+）。
 */
@Composable
private fun LiquidGlassNavigationBar(
    labels: List<String>,
    icons: List<ImageVector>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: KyantLayerBackdrop,
) {
    val darkBar = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val contentColor = MiuixTheme.colorScheme.onBackground
    val pillPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "liquidGlassPill",
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .height(64.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(percent = 50) },
                effects = {
                    vibrancy()
                    blur(2.dp.toPx())
                    lens(
                        refractionHeight = 24.dp.toPx(),
                        refractionAmount = 32.dp.toPx(),
                        depthEffect = true,
                        chromaticAberration = true,
                    )
                },
                highlight = { Highlight.Default },
                shadow = { Shadow.Default },
                innerShadow = { InnerShadow.Default },
                onDrawSurface = {
                    drawRect(
                        if (darkBar) Color.Black.copy(alpha = 0.28f)
                        else Color.White.copy(alpha = 0.32f),
                    )
                },
            ),
    ) {
        val itemWidth = maxWidth / labels.size
        // 选中药丸（弹簧滑动）
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (pillPosition * itemWidth.toPx()).roundToInt(),
                        y = 0,
                    )
                }
                .width(itemWidth)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (darkBar) Color.White.copy(alpha = 0.16f)
                    else Color.Black.copy(alpha = 0.07f),
                ),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
                    label = "liquidGlassIcon",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = icons[index],
                        contentDescription = label,
                        tint = contentColor.copy(alpha = if (selected) 1f else 0.55f),
                        modifier = Modifier.size(24.dp).scale(iconScale),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = contentColor.copy(alpha = if (selected) 1f else 0.55f),
                    )
                }
            }
        }
    }
}

/** 每秒刷新一次的 tick，用来同步 MainActivity 里的状态快照与偏好变化。 */
@Composable
private fun rememberTick(): Int {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tick++
        }
    }
    return tick
}

@Composable
private fun PageColumn(
    innerPadding: PaddingValues,
    glass: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                // 玻璃悬浮底栏浮在内容上方，底部多留一点空间
                bottom = innerPadding.calculateBottomPadding() + if (glass) 96.dp else 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        content()
    }
}

@Composable
private fun PageTitle(text: String, host: MainActivity? = null) {
    // 参考 HyperCeiler：右上角小图标行在上，大标题左对齐在其下
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(36.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (host != null) {
                IconButton(onClick = { host.confirmRestart() }) {
                    Icon(
                        imageVector = MiuixIcons.Symbol.Refresh.toImageVector(),
                        contentDescription = stringResource(R.string.btn_restart),
                        tint = MiuixTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = text,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onBackground,
        )
    }
}

/** 小米系统设置式分组：灰色小字标题在上方，下面一整块卡片装多行。 */
@Composable
private fun Group(title: String?, content: @Composable () -> Unit) {
    Column {
        if (title != null) {
            SmallTitle(
                text = title,
                textColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                insideMargin = PaddingValues(start = 4.dp, bottom = 8.dp),
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column { content() }
        }
    }
}

@Composable
private fun HomeTab(host: MainActivity, innerPadding: PaddingValues, glass: Boolean) {
    rememberTick()
    val ok = host.statusOk
    var masterOn by remember { mutableStateOf(host.masterOn) }
    LaunchedEffect(host.masterOn) { masterOn = host.masterOn }

    PageColumn(innerPadding, glass) {
        PageTitle("AMFix", host)

        Group(stringResource(R.string.group_status)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            if (ok) Color(0xFF36D167) else MiuixTheme.colorScheme.error,
                        ),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(
                        if (ok) R.string.status_active else R.string.status_inactive,
                    ),
                    fontSize = 16.sp,
                    color = if (ok) Color(0xFF36D167) else MiuixTheme.colorScheme.error,
                )
            }
            SwitchPreference(
                title = stringResource(R.string.home_switch_title),
                summary = stringResource(R.string.home_switch_subtitle),
                checked = masterOn,
                onCheckedChange = {
                    masterOn = it
                    host.onMasterChanged(it)
                },
            )
        }

        Group(stringResource(R.string.group_tips)) {
            Text(
                text = stringResource(R.string.tip_check) + "\n\n" +
                    stringResource(R.string.tip_usage),
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(16.dp),
            )
        }

        Group(stringResource(R.string.group_version)) {
            ArrowPreference(
                title = stringResource(R.string.home_module_version),
                summary = host.moduleVersionLabel(),
                endActions = {
                    if (host.updateAvailable) {
                        Text(
                            text = stringResource(R.string.home_update_badge),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF36D167),
                        )
                    }
                },
                onClick = {},
            )
            ArrowPreference(
                title = stringResource(R.string.home_am_version),
                summary = host.appleMusicVersionLabel(),
                onClick = {},
            )
            if (host.updateAvailable) {
                ArrowPreference(
                    title = stringResource(R.string.home_update_row),
                    titleColor = BasicComponentDefaults.titleColor(
                        color = MiuixTheme.colorScheme.primary,
                    ),
                    onClick = { host.checkUpdateCompose { } },
                )
            }
        }
    }
}


@Composable
private fun MoreTab(host: MainActivity, innerPadding: PaddingValues, glass: Boolean) {
    rememberTick()
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(Prefs.PREFS_PUBLIC, Context.MODE_PRIVATE)
    }
    val fontName = prefs.getString(Prefs.KEY_CUSTOM_FONT_NAME, "") ?: ""
    val fontPath = prefs.getString(Prefs.KEY_CUSTOM_FONT_PATH, "") ?: ""
    val picked = fontPath.isNotEmpty()
    val changed = prefs.getLong(Prefs.KEY_CUSTOM_FONT_CHANGED, 0L)
    val stopped = prefs.getLong(Prefs.KEY_FONT_STOPPED, 0L)
    val active = stopped >= changed

    PageColumn(innerPadding, glass) {
        PageTitle(stringResource(R.string.tab_more), host)

        Text(
            text = stringResource(R.string.more_tools_notice),
            fontSize = 13.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Group(stringResource(R.string.group_font)) {
            ArrowPreference(
                title = stringResource(R.string.custom_font_title),
                summary = when {
                    !picked -> stringResource(R.string.custom_font_subtitle)
                    fontName.isEmpty() -> stringResource(R.string.custom_font_subtitle_picked)
                    else -> fontName
                },
                endActions = {
                    if (picked) {
                        Text(
                            text = stringResource(
                                if (active) R.string.font_state_active
                                else R.string.font_state_pending,
                            ),
                            fontSize = 13.sp,
                            color = if (active) Color(0xFF36D167)
                            else Color(0xFFFFB21D),
                        )
                    }
                },
                onClick = { host.onCustomFontCardClicked() },
            )
            ArrowPreference(
                title = stringResource(R.string.restore_default_title),
                summary = stringResource(R.string.restore_default_subtitle),
                titleColor = BasicComponentDefaults.titleColor(
                    color = MiuixTheme.colorScheme.error,
                ),
                onClick = { host.showFontRestoreDialog() },
            )
        }
    }
}


@Composable
private fun SettingsTab(
    host: MainActivity,
    innerPadding: PaddingValues,
    glass: Boolean,
    backdrop: Backdrop?,
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(Prefs.PREFS_PUBLIC, Context.MODE_PRIVATE)
    }
    var themeMode by remember { mutableIntStateOf(prefs.getInt(Prefs.KEY_THEME_MODE, 0)) }
    var uiStyle by remember { mutableIntStateOf(prefs.getInt(Prefs.KEY_UI_STYLE, 0)) }

    PageColumn(innerPadding, glass) {
        PageTitle(stringResource(R.string.tab_settings))

        Group(stringResource(R.string.group_appearance)) {
            StyleDropdown(
                title = stringResource(R.string.settings_theme),
                items = listOf(
                    stringResource(R.string.settings_theme_system),
                    stringResource(R.string.settings_theme_dark),
                    stringResource(R.string.settings_theme_light),
                ),
                selectedIndex = themeMode,
                glass = glass,
                backdrop = backdrop,
                onSelectedIndexChange = {
                    themeMode = it
                    prefs.edit().putInt(Prefs.KEY_THEME_MODE, it).apply()
                    host.recreate()
                },
            )
            StyleDropdown(
                title = stringResource(R.string.settings_style),
                items = listOf(
                    stringResource(R.string.settings_style_you),
                    stringResource(R.string.settings_style_miuix),
                ),
                selectedIndex = uiStyle,
                glass = glass,
                backdrop = backdrop,
                onSelectedIndexChange = {
                    uiStyle = it
                    prefs.edit().putInt(Prefs.KEY_UI_STYLE, it).apply()
                    host.recreate()
                },
            )
        }

        Group(stringResource(R.string.group_other)) {
            ArrowPreference(
                title = stringResource(R.string.module_reset_title),
                summary = stringResource(R.string.module_reset_subtitle),
                titleColor = BasicComponentDefaults.titleColor(
                    color = MiuixTheme.colorScheme.error,
                ),
                onClick = { host.showModuleResetDialog() },
            )
        }

        Text(
            text = remember { HyperOs.diagnosticText(context) },
            fontSize = 12.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

/**
 * 下拉选择行：OS4 玻璃模式用 GlassDropdownPreference（毛玻璃弹窗+展开/收缩动画，
 * 背景模糊取自根布局的 layerBackdrop）；OS3 经典模式用 OverlayDropdownPreference。
 */
@Composable
private fun StyleDropdown(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    glass: Boolean,
    backdrop: Backdrop?,
    onSelectedIndexChange: (Int) -> Unit,
) {
    if (glass && backdrop != null) {
        GlassDropdownPreference(
            title = title,
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            backdrop = backdrop,
        )
    } else {
        OverlayDropdownPreference(
            title = title,
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    }
}


@Composable
private fun AboutTab(
    host: MainActivity,
    innerPadding: PaddingValues,
    glass: Boolean,
    onReferences: () -> Unit,
) {
    var updateState by remember { mutableStateOf<String?>(null) }

    PageColumn(innerPadding, glass) {
        PageTitle(stringResource(R.string.tab_about))

        Group(null) {
            Text(
                text = stringResource(
                    R.string.about_info,
                    host.moduleVersionName(),
                    host.moduleVersionCode(),
                ),
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onBackground,
                modifier = Modifier.padding(16.dp),
            )
        }

        Group(stringResource(R.string.group_other)) {
            ArrowPreference(
                title = stringResource(R.string.about_project),
                onClick = { host.openUrl(MainActivity.PROJECT_URL) },
            )
            ArrowPreference(
                title = stringResource(R.string.about_check_update),
                summary = when (updateState) {
                    "checking" -> stringResource(R.string.checking)
                    "failed" -> stringResource(R.string.check_failed)
                    "available" -> stringResource(R.string.update_available)
                    "uptodate" -> stringResource(R.string.up_to_date)
                    else -> null
                },
                onClick = {
                    host.checkUpdateCompose { state -> updateState = state }
                },
            )
            ArrowPreference(
                title = stringResource(R.string.about_references),
                onClick = onReferences,
            )
        }
    }
}


@Composable
private fun ReferencesPage(
    host: MainActivity,
    innerPadding: PaddingValues,
    glass: Boolean,
    onBack: () -> Unit,
) {
    val groups = listOf(
        "Apache-2.0" to listOf(
            Triple("AndroidX ViewPager2", "Google",
                "https://developer.android.com/jetpack/androidx/releases/viewpager2"),
            Triple("AndroidX RecyclerView", "Google",
                "https://developer.android.com/jetpack/androidx/releases/recyclerview"),
            Triple("AndroidX Core", "Google",
                "https://developer.android.com/jetpack/androidx/releases/core"),
            Triple("Xposed API", "rovo89",
                "https://github.com/rovo89/XposedBridge"),
            Triple("Miuix", "YuKongA",
                "https://github.com/YuKongA/miuix"),
            Triple("Android Liquid Glass", "Kyant0",
                "https://github.com/Kyant0/AndroidLiquidGlass"),
            Triple("Jetpack Compose", "Google",
                "https://developer.android.com/jetpack/compose"),
            Triple("Kotlin", "JetBrains",
                "https://kotlinlang.org"),
        ),
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 小米「更多连接」页排布：左上细 chevron 独占一行（右边留白），
            // 大标题在箭头下面，其下才是分组卡片。
            Column(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.offset(x = (-12).dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_thin_left),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onBackground,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_references),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                )
            }
            groups.forEach { (license, items) ->
                Group(license) {
                    items.forEach { (name, author, url) ->
                        ArrowPreference(
                            title = name,
                            summary = author,
                            onClick = { host.openUrl(url) },
                        )
                    }
                }
            }
        }
    }
}
