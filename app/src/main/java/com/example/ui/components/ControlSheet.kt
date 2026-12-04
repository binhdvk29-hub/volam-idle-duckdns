package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.NetworkDataInfo
import com.example.model.TabLimits
import com.example.model.ViewLayoutMode
import java.util.Locale

private val SheetBg = Color(0xCC101815)
private val SheetBorder = Color(0xB818231E)
private val ChipIdleFill = Color(0xB818231E)
private val ChipIdleBorder = Color(0xFF7D6335)
private val ChipIdleText = Color(0xFFB8C2BA)
private val ChipSelectedFill = Color(0xFF1D4ED8)
private val ChipSelectedBorder = Color(0xFFD4AF5E)
private val Grabber = Color(0xFF7D6335)
private val TextMuted = Color(0xFFB8C2BA)
private val TextStrong = Color(0xFFE2E8F0)

@Composable
fun ControlSheet(
    isOpen: Boolean,
    tabIndex: Int,
    tabLabel: String,
    layoutMode: ViewLayoutMode,
    fps: Int,
    networkData: NetworkDataInfo,
    onOpenTab: () -> Unit,
    onReloadTab: () -> Unit,
    onStopTab: () -> Unit,
    onChangeLayoutMode: (ViewLayoutMode) -> Unit,
    onToggleFps: () -> Unit,
    onActivateSleepMode: () -> Unit,
    onOpenSidebar: () -> Unit,
    onResetNetworkStats: () -> Unit,
    onSyncAutoMode: (String) -> Unit,
    isAutoPilotOn: Boolean,
    onOpenAutoConfig: () -> Unit,
    tabCount: Int,
    maxTabCount: Int,
    isLowRam: Boolean,
    tabCountWarnShown: Boolean,
    hasBusyTabsInRange: (Int, Int) -> Boolean,
    onSetTabCount: (Int) -> Unit,
    onMarkTabCountWarned: () -> Unit,
    appVersionName: String,
    onDismiss: () -> Unit,
    onInteract: () -> Unit,
    hasDndPolicyAccess: Boolean = false,
    onOpenSleepWakeSetup: () -> Unit = {},
    isHideMap: Boolean = false,
    onToggleHideMap: () -> Unit = {},
    isHideGame: Boolean = false,
    onToggleHideGame: () -> Unit = {},
    isPcMode: Boolean = false,
    onTogglePcMode: () -> Unit = {},
    isUltraLightTab: Boolean = false,
    onToggleUltraLightTab: () -> Unit = {},
    tabZoomPercent: Int = 100,
    onChangeTabZoom: (Int) -> Unit = {},
    isTestChannel: Boolean = false,
    updateStatusLabel: String = "🔄 Cập nhật",
    updateBadgeSymbol: String? = null,
    onCheckUpdate: () -> Unit = {},
    gameLogs: List<String> = emptyList(),
    onClearGameLogs: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val maxSheetHeight = (configuration.screenHeightDp.dp * if (isLandscape) 0.72f else 0.46f)

    var lastSyncMode by remember { mutableStateOf<String?>(null) }
    var pendingGrow by remember { mutableStateOf<Int?>(null) }
    var pendingShrink by remember { mutableStateOf<Int?>(null) }
    var showLogDialog by remember { mutableStateOf(false) }
    var filterCurrentTabOnly by remember { mutableStateOf(true) }

    val dismissThresholdPx = with(LocalDensity.current) { 40.dp.toPx() }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val panelOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = if (isDragging) snap() else tween(140, easing = FastOutSlowInEasing),
        label = "control_sheet_drag"
    )

    LaunchedEffect(isOpen) {
        if (!isOpen) {
            dragOffset = 0f
            isDragging = false
        }
    }

    if (showLogDialog) {
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val tabPrefix = "[Tab ${tabIndex + 1}]"
        val visibleLogs: List<String> = remember(gameLogs, filterCurrentTabOnly, tabPrefix) {
            if (filterCurrentTabOnly) gameLogs.filter { it.contains(tabPrefix) } else gameLogs
        }
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            containerColor = Color(0xCC101815),
            titleContentColor = Color(0xFFFDE68A),
            textContentColor = TextStrong,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "📜 Nhật ký Auto (${visibleLogs.size} dòng)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SegmentButton(
                            label = "Tab ${tabIndex + 1}",
                            selected = filterCurrentTabOnly,
                            modifier = Modifier.weight(1f).height(28.dp),
                            onClick = { filterCurrentTabOnly = true }
                        )
                        SegmentButton(
                            label = "Tất cả",
                            selected = !filterCurrentTabOnly,
                            modifier = Modifier.weight(1f).height(28.dp),
                            onClick = { filterCurrentTabOnly = false }
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 340.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF020617))
                        .border(1.dp, Color(0xB818231E), RoundedCornerShape(6.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (visibleLogs.isEmpty()) {
                        Text(
                            text = "Chưa có nhật ký hoạt động nào.",
                            color = TextMuted,
                            fontSize = 10.5.sp
                        )
                    } else {
                        visibleLogs.forEach { line: String ->
                            val lineColor = when {
                                line.contains("[Loi", ignoreCase = true) || line.contains("chua dung duoc", ignoreCase = true) -> Color(0xFFFCA5A5)
                                line.contains("[QHT]", ignoreCase = true) -> Color(0xFFFDE68A)
                                line.contains("Leo Thap", ignoreCase = true) || line.contains("Leo Tháp", ignoreCase = true) -> Color(0xFF7DD3FC)
                                else -> TextStrong
                            }
                            Text(
                                text = line,
                                color = lineColor,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        val content = visibleLogs.joinToString("\n")
                        if (content.isNotEmpty()) {
                            val cm = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            cm?.setPrimaryClip(android.content.ClipData.newPlainText("vlm_logs", content))
                            android.widget.Toast.makeText(ctx, "Đã sao chép ${visibleLogs.size} dòng nhật ký", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("Sao chép", color = Color(0xFFD4AF5E), fontSize = 11.sp)
                    }
                    TextButton(onClick = { onClearGameLogs() }) {
                        Text("Xóa", color = Color(0xFFF87171), fontSize = 11.sp)
                    }
                    TextButton(onClick = { showLogDialog = false }) {
                        Text("Đóng", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                    }
                }
            }
        )
    }
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable(interactionSource = null, indication = null) {
                        onInteract()
                        onDismiss()
                    }
                    .testTag("control_sheet_scrim")
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInVertically(
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                initialOffsetY = { it }
            ),
            exit = slideOutVertically(
                animationSpec = tween(140, easing = FastOutLinearInEasing),
                targetOffsetY = { it }
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = panelOffset }
                    .testTag("control_sheet"),
                color = SheetBg,
                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                border = BorderStroke(1.dp, SheetBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(isOpen) {
                                detectVerticalDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = {
                                        isDragging = false
                                        if (dragOffset > dismissThresholdPx) {
                                            dragOffset = 0f
                                            onInteract()
                                            onDismiss()
                                        } else {
                                            dragOffset = 0f
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        dragOffset = 0f
                                    },
                                    onVerticalDrag = { _, dragAmount ->
                                        dragOffset = (dragOffset + dragAmount).coerceAtLeast(0f)
                                    }
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Grabber)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⚔️ Điều khiển nhanh",
                                    color = TextStrong,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tab ${tabIndex + 1}: $tabLabel",
                                    color = TextMuted,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ChipIdleFill)
                                    .border(1.dp, ChipIdleBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        onInteract()
                                        onDismiss()
                                    }
                                    .semantics { contentDescription = "Đóng bảng điều khiển" }
                                    .testTag("sheet_close_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Hàng 1: điều khiển per-tab (44dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SheetButton(
                            label = "▶ Mở",
                            fill = Color(0xFF15803D),
                            contentColor = Color.White,
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_open_tab"),
                            onClick = {
                                onInteract()
                                onOpenTab()
                            }
                        )
                        SheetIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Tải lại tab",
                            fill = Color(0xFF3B82F6),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_reload_tab"),
                            onClick = {
                                onInteract()
                                onReloadTab()
                            }
                        )
                        SheetIconButton(
                            icon = Icons.Default.Stop,
                            contentDescription = "Dừng tab",
                            fill = Color(0xFFB91C1C),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_stop_tab"),
                            onClick = {
                                onInteract()
                                onStopTab()
                            }
                        )
                    }

                    // Hàng 2: chế độ xem (40dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SegmentButton(
                            label = "⊞ 4 Dọc",
                            selected = layoutMode == ViewLayoutMode.FOUR_COLUMNS,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_view_four"),
                            onClick = {
                                onInteract()
                                onChangeLayoutMode(ViewLayoutMode.FOUR_COLUMNS)
                            }
                        )
                        SegmentButton(
                            label = "⊞ 2x2",
                            selected = layoutMode == ViewLayoutMode.TWO_BY_TWO,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_view_grid"),
                            onClick = {
                                onInteract()
                                onChangeLayoutMode(ViewLayoutMode.TWO_BY_TWO)
                            }
                        )
                        SegmentButton(
                            label = "🔲 1 Tab",
                            selected = layoutMode == ViewLayoutMode.SINGLE_TAB,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_view_single"),
                            onClick = {
                                onInteract()
                                onChangeLayoutMode(ViewLayoutMode.SINGLE_TAB)
                            }
                        )
                    }

                    // Hàng 3: SỐ TAB 1..8
                    TabCountStepper(
                        tabCount = tabCount,
                        maxTabCount = maxTabCount,
                        isLowRam = isLowRam,
                        onRequestIncrease = {
                            onInteract()
                            val next = tabCount + 1
                            if (next <= maxTabCount) {
                                if (next > TabLimits.RECOMMENDED_MAX && !tabCountWarnShown) {
                                    pendingGrow = next
                                } else {
                                    onSetTabCount(next)
                                }
                            }
                        },
                        onRequestDecrease = {
                            onInteract()
                            val next = tabCount - 1
                            if (next >= TabLimits.MIN) {
                                if (hasBusyTabsInRange(next, tabCount)) {
                                    pendingShrink = next
                                } else {
                                    onSetTabCount(next)
                                }
                            }
                        }
                    )

                    // Hàng 4: FPS + Treo máy
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SheetButton(
                            label = "⚡ ${fps}FPS",
                            fill = if (fps == 30) Color(0xFF78350F) else ChipIdleFill,
                            contentColor = if (fps == 30) Color(0xFFFDE68A) else TextStrong,
                            borderColor = if (fps == 30) Color(0xFFD97706) else Color(0xFF5A4929),
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_fps_toggle"),
                            onClick = {
                                onInteract()
                                onToggleFps()
                            }
                        )
                        SheetButton(
                            label = if (hasDndPolicyAccess) "🌙 Treo máy · 🔕" else "🌙 Treo máy",
                            fill = Color(0xFF312E81),
                            contentColor = Color(0xFFE0E7FF),
                            borderColor = Color(0xFF6366F1),
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_sleep_button"),
                            onClick = {
                                onInteract()
                                onActivateSleepMode()
                            }
                        )
                        val wakeSettingsShape = RoundedCornerShape(6.dp)
                        val cdWakeSettings = stringResource(R.string.cd_sleep_wake_settings)
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(40.dp)
                                .clip(wakeSettingsShape)
                                .background(
                                    if (hasDndPolicyAccess) Color(0xFF064E3B) else Color(0xFF78350F)
                                )
                                .border(
                                    1.dp,
                                    if (hasDndPolicyAccess) Color(0xFF10B981) else Color(0xFFD97706),
                                    wakeSettingsShape
                                )
                                .clickable(role = Role.Button) {
                                    onInteract()
                                    onOpenSleepWakeSetup()
                                }
                                .semantics { contentDescription = cdWakeSettings }
                                .testTag("sheet_sleep_settings_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (hasDndPolicyAccess) "🔕" else "⚙️",
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Hàng 4b: Tối ưu hiển thị (Xoá bản đồ + Ẩn game)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("sheet_render_opt_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SegmentButton(
                            label = if (isHideMap) "🗺️ Xoá hiển thị bản đồ: ĐANG BẬT" else "🗺️ Xoá hiển thị bản đồ",
                            selected = isHideMap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("sheet_hide_map_toggle"),
                            onClick = {
                                onInteract()
                                onToggleHideMap()
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("sheet_hide_game_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SegmentButton(
                            label = if (isHideGame) "👁️ Ẩn game: ĐANG BẬT" else "👁️ Ẩn game",
                            selected = isHideGame,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("sheet_hide_game_toggle"),
                            onClick = {
                                onInteract()
                                onToggleHideGame()
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("sheet_pc_mode_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val pcLabel = if (isPcMode) {
                            "🖥️ PC: ĐANG BẬT (Toàn màn hình 70%)"
                        } else {
                            "🖥️ PC (Toàn màn hình 70%)"
                        }
                        SegmentButton(
                            label = pcLabel,
                            selected = isPcMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("sheet_pc_mode_toggle"),
                            onClick = {
                                onInteract()
                                onTogglePcMode()
                            }
                        )
                    }

                    // Hàng 5: lưu lượng mạng + reset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF022C22))
                                .border(1.dp, Color(0xFF065F46), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "📶 ${networkData.totalBytesFormatted} (↓${networkData.downloadSpeedFormatted})",
                                color = Color(0xFF34D399),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF022C22))
                                .border(1.dp, Color(0xFF065F46), RoundedCornerShape(6.dp))
                                .clickable {
                                    onInteract()
                                    onResetNetworkStats()
                                }
                                .padding(horizontal = 10.dp)
                                .semantics { contentDescription = "Reset mạng" }
                                .testTag("sheet_network_reset"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Reset",
                                    color = Color(0xFF34D399),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Hàng 6: đồng bộ chế độ Auto cho mọi tab
                    Text(
                        text = "ĐỒNG BỘ AUTO CẢ $tabCount TAB",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .testTag("sheet_sync_mode_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SegmentButton(
                            label = "📜 Nhiệm Vụ",
                            selected = lastSyncMode == "Nhiệm Vụ",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_sync_quest"),
                            onClick = {
                                onInteract()
                                lastSyncMode = "Nhiệm Vụ"
                                onSyncAutoMode("Nhiệm Vụ")
                            }
                        )
                        SegmentButton(
                            label = "⚔️ Phó Bản",
                            selected = lastSyncMode == "Phó Bản",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_sync_dungeon"),
                            onClick = {
                                onInteract()
                                lastSyncMode = "Phó Bản"
                                onSyncAutoMode("Phó Bản")
                            }
                        )
                        SegmentButton(
                            label = "🔥 Luyện Công",
                            selected = lastSyncMode == "Luyện Công",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_sync_grind"),
                            onClick = {
                                onInteract()
                                lastSyncMode = "Luyện Công"
                                onSyncAutoMode("Luyện Công")
                            }
                        )
                    }

                    // Hàng 7: 🤖 Tự động
                    SheetButton(
                        label = if (isAutoPilotOn) {
                            "🤖 Tự động (Tab ${tabIndex + 1}) · 🟢 ĐANG BẬT"
                        } else {
                            "🤖 Tự động (Tab ${tabIndex + 1}) · ⚪ Đang tắt"
                        },
                        fill = if (isAutoPilotOn) Color(0xFF064E3B) else Color(0xFF78350F),
                        contentColor = Color.White,
                        borderColor = if (isAutoPilotOn) Color(0xFF10B981) else null,
                        fontSize = 10.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("sheet_auto_config"),
                        onClick = {
                            onInteract()
                            onOpenAutoConfig()
                        }
                    )

                    // Hàng 7b: ⚡ Siêu nhẹ (riêng từng tab - 1 tích chọn)
                    SheetButton(
                        label = if (isUltraLightTab) {
                            "⚡ Siêu nhẹ (Tab ${tabIndex + 1}) · 🟢 ĐANG BẬT"
                        } else {
                            "⚡ Siêu nhẹ (Tab ${tabIndex + 1}) · ⚪ Đang tắt"
                        },
                        fill = if (isUltraLightTab) Color(0xFF0E7490) else Color(0xB818231E),
                        contentColor = Color.White,
                        borderColor = if (isUltraLightTab) Color(0xFFD4AF5E) else Color(0xFF7D6335),
                        fontSize = 10.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("sheet_ultra_light_tab"),
                        onClick = {
                            onInteract()
                            onToggleUltraLightTab()
                        }
                    )

                    // Hàng 7c: 🔍 Zoom % nhanh cho tab đang chọn
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("sheet_zoom_row"),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍 Zoom T${tabIndex + 1}",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        SheetButton(
                            label = "−",
                            fill = ChipIdleFill,
                            contentColor = TextStrong,
                            borderColor = ChipIdleBorder,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .width(36.dp)
                                .height(36.dp)
                                .testTag("sheet_zoom_minus"),
                            onClick = {
                                onInteract()
                                onChangeTabZoom((tabZoomPercent - 5).coerceIn(30, 150))
                            }
                        )
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xD6121B17))
                                .border(1.dp, if (tabZoomPercent != 100) Color(0xFF10B981) else ChipIdleBorder, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$tabZoomPercent%",
                                color = if (tabZoomPercent != 100) Color(0xFF6EE7B7) else TextStrong,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.testTag("sheet_zoom_value")
                            )
                        }
                        SheetButton(
                            label = "+",
                            fill = ChipIdleFill,
                            contentColor = TextStrong,
                            borderColor = ChipIdleBorder,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .width(36.dp)
                                .height(36.dp)
                                .testTag("sheet_zoom_plus"),
                            onClick = {
                                onInteract()
                                onChangeTabZoom((tabZoomPercent + 5).coerceIn(30, 150))
                            }
                        )
                        SegmentButton(
                            label = "70%",
                            selected = tabZoomPercent == 70,
                            modifier = Modifier
                                .width(40.dp)
                                .height(36.dp)
                                .testTag("sheet_zoom_70"),
                            onClick = {
                                onInteract()
                                onChangeTabZoom(70)
                            }
                        )
                        SegmentButton(
                            label = "100%",
                            selected = tabZoomPercent == 100,
                            modifier = Modifier
                                .width(44.dp)
                                .height(36.dp)
                                .testTag("sheet_zoom_100"),
                            onClick = {
                                onInteract()
                                onChangeTabZoom(100)
                            }
                        )
                    }

                    // Hàng 8: mở bảng điều khiển (drawer)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SheetButton(
                            label = "☰ Bảng điều khiển",
                            fill = ChipIdleFill,
                            contentColor = TextStrong,
                            borderColor = ChipIdleBorder,
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("sheet_sidebar_button"),
                            onClick = {
                                onInteract()
                                onOpenSidebar()
                            }
                        )
                        SheetButton(
                            label = if (gameLogs.isEmpty()) "📜 Nhật ký" else "📜 Nhật ký (${gameLogs.size})",
                            fill = Color(0xB818231E),
                            contentColor = Color(0xFFFDE68A),
                            borderColor = Color(0xFFCA8A04),
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("sheet_logs_button"),
                            onClick = {
                                onInteract()
                                showLogDialog = true
                            }
                        )
                    }

                    // Hàng 9: phiên bản + kênh cập nhật độc lập (TEST / CHÍNH)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("sheet_version_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xCC101815))
                                .border(1.dp, ChipIdleBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            val chTag = if (isTestChannel) " [TEST]" else " [CHÍNH]"
                            Text(
                                text = "📦 v$appVersionName$chTag",
                                color = if (isTestChannel) Color(0xFFFBBF24) else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val hasAlertBadge = !updateBadgeSymbol.isNullOrBlank()
                        val updateShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(updateShape)
                                .background(if (hasAlertBadge && updateBadgeSymbol == "!") Color(0xFF7F1D1D) else Color(0xFF1E3A5F))
                                .border(
                                    1.dp,
                                    if (hasAlertBadge && updateBadgeSymbol == "!") Color(0xFFFBBF24) else Color(0xFF8C6928),
                                    updateShape
                                )
                                .clickable(role = Role.Button) {
                                    onInteract()
                                    onCheckUpdate()
                                }
                                .padding(horizontal = 10.dp)
                                .testTag("sheet_check_update_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = updateStatusLabel,
                                    color = if (hasAlertBadge && updateBadgeSymbol == "!") Color(0xFFFDE68A) else Color(0xFF7DD3FC),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (hasAlertBadge) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(if (updateBadgeSymbol == "⬇") Color(0xFF0284C7) else Color(0xFFDC2626))
                                            .border(1.dp, Color(0xFFFDE68A), CircleShape)
                                            .testTag("sheet_update_badge"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = updateBadgeSymbol!!,
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingGrow?.let { next ->
        AlertDialog(
            onDismissRequest = { pendingGrow = null },
            text = {
                Text(
                    text = stringResource(
                        R.string.tab_count_confirm_grow,
                        next,
                        String.format(Locale.US, "%.1f", next * 0.3),
                        next * 50
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingGrow = null
                        onInteract()
                        onMarkTabCountWarned()
                        onSetTabCount(next)
                    },
                    modifier = Modifier.testTag("tab_count_grow_ok")
                ) {
                    Text(text = stringResource(R.string.tab_count_confirm_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingGrow = null }) {
                    Text(text = stringResource(R.string.tab_count_confirm_cancel))
                }
            }
        )
    }

    pendingShrink?.let { next ->
        AlertDialog(
            onDismissRequest = { pendingShrink = null },
            text = {
                Text(
                    text = stringResource(
                        R.string.tab_count_confirm_shrink,
                        next,
                        next + 1,
                        tabCount
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingShrink = null
                        onInteract()
                        onSetTabCount(next)
                    },
                    modifier = Modifier.testTag("tab_count_shrink_ok")
                ) {
                    Text(text = stringResource(R.string.tab_count_confirm_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingShrink = null }) {
                    Text(text = stringResource(R.string.tab_count_confirm_cancel))
                }
            }
        )
    }
}

@Composable
private fun TabCountStepper(
    tabCount: Int,
    maxTabCount: Int,
    isLowRam: Boolean,
    onRequestIncrease: () -> Unit,
    onRequestDecrease: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .testTag("sheet_tab_count_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.tab_count_label),
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            StepButton(
                label = "−",
                enabled = tabCount > TabLimits.MIN,
                contentDescription = stringResource(R.string.cd_tab_count_decrease),
                testTag = "sheet_tab_count_minus",
                onClick = onRequestDecrease
            )

            Text(
                text = tabCount.toString(),
                color = TextStrong,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(26.dp)
                    .testTag("sheet_tab_count_value")
            )

            StepButton(
                label = "+",
                enabled = tabCount < maxTabCount,
                contentDescription = stringResource(R.string.cd_tab_count_increase),
                testTag = "sheet_tab_count_plus",
                onClick = onRequestIncrease
            )
        }

        if (tabCount > TabLimits.RECOMMENDED_MAX) {
            Text(
                text = stringResource(R.string.tab_count_warn_inline),
                color = Color(0xFFFCD34D),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.testTag("sheet_tab_count_warning")
            )
        }

        if (isLowRam && tabCount >= maxTabCount) {
            Text(
                text = stringResource(R.string.tab_count_low_ram_block),
                color = Color(0xFFFCA5A5),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.testTag("sheet_tab_count_low_ram")
            )
        }
    }

}

@Composable
private fun StepButton(
    label: String,
    enabled: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(40.dp)
            .clip(shape)
            .background(if (enabled) ChipIdleFill else Color(0xFF111827))
            .border(1.dp, if (enabled) ChipIdleBorder else Color(0xFF1F2937), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) TextStrong else Color(0xFF5A4929),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun SheetButton(
    label: String,
    fill: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    fontSize: TextUnit = 10.5.sp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, shape) else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SheetIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    fill: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SegmentButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) ChipSelectedFill else ChipIdleFill)
            .border(1.dp, if (selected) ChipSelectedBorder else ChipIdleBorder, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else ChipIdleText,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
