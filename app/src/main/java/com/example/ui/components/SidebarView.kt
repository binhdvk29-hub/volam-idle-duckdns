package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CharacterStats
import com.example.model.TabLifecycleState

@Composable
fun SidebarView(
    isMasterAutoRunning: Boolean,
    tabCount: Int,
    characterStatsList: List<CharacterStats>,
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    onLoginAll: () -> Unit,
    onStopAll: () -> Unit,
    onEditAccount: (Int) -> Unit,
    onToggleSidebar: () -> Unit,
    modifier: Modifier = Modifier.width(265.dp),
    getAccount: ((Int) -> com.example.model.AccountConfig)? = null,
    isBlackScreenSynced: Boolean = false,
    onSyncBlackScreen: (Boolean) -> Unit = {},
    isHideMapSynced: Boolean = false,
    onSyncHideMap: (Boolean) -> Unit = {},
    isHideGameSynced: Boolean = false,
    onSyncHideGame: (Boolean) -> Unit = {},
    isPcMode: Boolean = false,
    isLandscape: Boolean = false,
    onTogglePcMode: () -> Unit = {},
    onSyncSellExcess: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onClearWebCache: () -> Unit = {}
) {
    var confirmClearWebCache by remember { mutableStateOf(false) }

    if (confirmClearWebCache) {
        AlertDialog(
            onDismissRequest = { confirmClearWebCache = false },
            containerColor = Color(0xD9121B17),
            title = {
                Text(
                    text = "Xoá lịch sử & dữ liệu tạm?",
                    color = Color(0xFFF2D18C),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Sẽ dừng các tab đang mở và xoá sạch lịch sử duyệt web cùng dữ liệu tạm để sửa lỗi. " +
                        "Tài khoản & cấu hình Tự động lưu trong ứng dụng vẫn được giữ nguyên.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearWebCache = false
                        onClearWebCache()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF34D399)),
                    modifier = Modifier.testTag("sidebar_clear_cache_confirm")
                ) {
                    Text("Xoá dữ liệu tạm", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearWebCache = false }) {
                    Text("Hủy", fontSize = 11.sp)
                }
            }
        )
    }
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .testTag("control_sidebar"),
        color = Color(0xCC101714),
        border = BorderStroke(1.dp, Color(0xFF96773D))
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "Đông Sơn Tái Khởi",
                        color = Color(0xFFF4D598),
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.ExtraBold
                    )
                    // Ấn triện đỏ kiểu ấn vua (Mẫu A)
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFFA82018))
                            .border(1.dp, Color(0x88F4D598), RoundedCornerShape(3.dp))
                            .padding(2.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val ink = Color(0xFFFDE8D7)
                            drawLine(ink, Offset(w * 0.1f, h * 0.1f), Offset(w * 0.9f, h * 0.1f), 1.4f)
                            drawLine(ink, Offset(w * 0.9f, h * 0.1f), Offset(w * 0.9f, h * 0.9f), 1.4f)
                            drawLine(ink, Offset(w * 0.9f, h * 0.9f), Offset(w * 0.1f, h * 0.9f), 1.4f)
                            drawLine(ink, Offset(w * 0.1f, h * 0.9f), Offset(w * 0.1f, h * 0.1f), 1.4f)
                            drawLine(ink, Offset(w * 0.5f, h * 0.15f), Offset(w * 0.5f, h * 0.85f), 1.4f)
                            drawLine(ink, Offset(w * 0.25f, h * 0.4f), Offset(w * 0.75f, h * 0.4f), 1.4f)
                            drawLine(ink, Offset(w * 0.3f, h * 0.65f), Offset(w * 0.7f, h * 0.65f), 1.4f)
                        }
                    }
                }
                IconButton(
                    onClick = onToggleSidebar,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("toggle_sidebar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Ẩn bảng",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("master_control_row"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onLoginAll,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("master_login_all_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Đăng nhập",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "ĐĂNG NHẬP HẾT",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onStopAll,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("master_stop_all_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91C1C),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Dừng",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "DỪNG TẤT CẢ",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            EventCountdownBanner()

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "DANH SÁCH NHÂN VẬT ($tabCount TAB)",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (tabIdx in 0 until tabCount) {
                    val stats = characterStatsList.getOrElse(tabIdx) { CharacterStats(tabIndex = tabIdx) }
                    val isSelected = selectedTabIndex == tabIdx
                    val account = getAccount?.invoke(tabIdx)

                    CharacterCard(
                        tabIndex = tabIdx,
                        stats = stats,
                        account = account,
                        isSelected = isSelected,
                        onSelect = { onSelectTab(tabIdx) },
                        onEditAccount = { onEditAccount(tabIdx) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xCC262015), thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            EventCountdownBanner()

            Spacer(modifier = Modifier.height(6.dp))

            val activeStats = characterStatsList.getOrElse(selectedTabIndex) { CharacterStats(tabIndex = selectedTabIndex) }
            Text(
                text = "THÔNG SỐ TAB ${selectedTabIndex + 1}: ${activeStats.characterName}",
                color = Color(0xFFFBBF24),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inventory_quest_panel"),
                shape = RoundedCornerShape(6.dp),
                color = Color(0xB816201C),
                border = BorderStroke(1.dp, Color(0xCC262015))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val knbDisplay = if (activeStats.tasksCompleted.isNotBlank()) {
                        activeStats.tasksCompleted
                    } else {
                        "0 / 1000"
                    }
                    StatRow(label = "🧧 Đại Hồng Bao", value = activeStats.daiHongBao, valueColor = Color(0xFFF87171))
                    StatRow(label = "🧧 Hồng Bao", value = activeStats.hongBao, valueColor = Color(0xFFFCA5A5))
                    StatRow(label = "👹 Boss HK đã hạ", value = activeStats.bossHoangKim, valueColor = Color(0xFFFDE047))
                    StatRow(label = "📜 Dã Tẩu", value = activeStats.daTauQuest, valueColor = Color(0xFF86EFAC))
                    StatRow(label = "💎 KNB", value = knbDisplay, valueColor = Color(0xFFD4AF5E))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xCC262015), thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            EventCountdownBanner()

            Spacer(modifier = Modifier.height(6.dp))

            SyncedToggleCheckboxRow(
                label = "Màn hình đen",
                checked = isBlackScreenSynced,
                tabCount = tabCount,
                testTag = "sync_black_screen_checkbox",
                onToggle = { onSyncBlackScreen(!isBlackScreenSynced) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            SyncedToggleCheckboxRow(
                label = "🗺️ Xoá hiển thị bản đồ",
                checked = isHideMapSynced,
                tabCount = tabCount,
                testTag = "sync_hide_map_checkbox",
                onToggle = { onSyncHideMap(!isHideMapSynced) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            SyncedToggleCheckboxRow(
                label = "👁️ Ẩn game",
                checked = isHideGameSynced,
                tabCount = tabCount,
                testTag = "sync_hide_game_checkbox",
                onToggle = { onSyncHideGame(!isHideGameSynced) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            SyncedToggleCheckboxRow(
                label = "🖥️ PC (Toàn màn hình 70%)",
                checked = isPcMode,
                tabCount = tabCount,
                testTag = "sync_pc_mode_checkbox",
                onToggle = { onTogglePcMode() }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { onSyncSellExcess() }
                    .testTag("sync_sell_excess_button"),
                shape = RoundedCornerShape(6.dp),
                color = Color(0xB816201C),
                border = BorderStroke(1.dp, Color(0xFFB8944C))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🧹 Bán đồ thừa",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "Đồng bộ $tabCount Tab",
                        color = Color(0xFFD4AF5E),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            EventCountdownBanner()

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_backup_restore_row"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("export_accounts_backup_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xCC332917),
                        contentColor = Color(0xFFF2D18C)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "💾 Lưu file TK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onImportBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("import_accounts_backup_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF065F46),
                        contentColor = Color(0xFF6EE7B7)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "📥 Nạp lại TK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = { confirmClearWebCache = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .testTag("sidebar_clear_web_cache_button"),
                border = BorderStroke(1.dp, Color(0xFF6B552E)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF2D18C)),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "🧹 Xoá lịch sử & dữ liệu tạm",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun CharacterCard(
    tabIndex: Int,
    stats: CharacterStats,
    account: com.example.model.AccountConfig?,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEditAccount: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clickable { onSelect() }
            .testTag("char_card_tab_$tabIndex"),
        shape = RoundedCornerShape(5.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xCC262015) else Color(0xB816201C)
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) Color(0xFFD4AF5E) else Color(0xCC262015)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val dotColor = when (stats.state) {
                        TabLifecycleState.IN_GAME -> Color(0xFF10B981)
                        TabLifecycleState.LOGGING_IN -> Color(0xFFF59E0B)
                        TabLifecycleState.IDLE -> Color(0xFF64748B)
                        TabLifecycleState.OFFLINE -> Color(0xFFEF4444)
                    }

                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Tab ${tabIndex + 1}: ${stats.characterName}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = when (stats.state) {
                        TabLifecycleState.IN_GAME -> "🟢 Online"
                        TabLifecycleState.LOGGING_IN -> "🟡 Đang vào"
                        TabLifecycleState.IDLE -> "⚪ Chờ mở"
                        TabLifecycleState.OFFLINE -> "🔴 Đã dừng"
                    },
                    color = when (stats.state) {
                        TabLifecycleState.IN_GAME -> Color(0xFF34D399)
                        TabLifecycleState.LOGGING_IN -> Color(0xFFFBBF24)
                        TabLifecycleState.IDLE -> Color(0xFF94A3B8)
                        TabLifecycleState.OFFLINE -> Color(0xFFEF4444)
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            val metricsParts = buildList {
                if (stats.expPerHourPct > 0) {
                    val expTxt = if (stats.expPerHourPct >= 100) {
                        "+${"%.1f".format(java.util.Locale.US, stats.expPerHourPct / 100.0)} Lv/h"
                    } else {
                        "+${stats.expPerHourPct}%/h"
                    }
                    add(expTxt)
                }
                if (stats.recoveryCount > 0) add("↻${stats.recoveryCount}")
            }
            val metricPrefix = if (metricsParts.isNotEmpty()) "${metricsParts.joinToString(" • ")} | " else ""
            Text(
                text = "Phái: ${stats.sect} | Cấp ${stats.level} - ${stats.expPercent} | ${metricPrefix}${stats.daTauQuest}",
                color = Color(0xFFCBD5E1),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stats.lastStatus,
                    color = Color(0xFF64748B),
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val accountLabel = if (account != null && account.username.isNotBlank()) "🔑 ${account.username} (Đổi)" else "🔑 TK (Đổi)"
                Surface(
                    modifier = Modifier
                        .clickable { onEditAccount() }
                        .testTag("edit_account_tab_$tabIndex"),
                    shape = RoundedCornerShape(3.dp),
                    color = Color(0xFF5A4929)
                ) {
                    Text(
                        text = accountLabel,
                        color = Color(0xFFF1F5F9),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EventCountdownBanner() {
    val nowMs = System.currentTimeMillis()
    val vnCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("GMT+7")).apply {
        timeInMillis = nowMs
    }
    val curMin = vnCal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + vnCal.get(java.util.Calendar.MINUTE)
    val curSec = vnCal.get(java.util.Calendar.SECOND)

    fun nextLabel(slots: List<Triple<Int, Int, Int>>): String {
        var bestSec = Int.MAX_VALUE
        for ((hh, mm, dur) in slots) {
            val start = hh * 60 + mm
            if (curMin in start until (start + dur)) return "ĐANG MỞ"
            var diffMin = start - curMin
            if (diffMin <= 0) diffMin += 24 * 60
            val wait = diffMin * 60 - curSec
            if (wait < bestSec) bestSec = wait
        }
        val h = bestSec / 3600
        val m = (bestSec % 3600) / 60
        return if (h > 0) "${h}h${"%02d".format(m)}m" else "${m}m"
    }

    val tgText = nextLabel(listOf(Triple(12, 0, 35), Triple(20, 0, 35)))
    val hkText = nextLabel(listOf(Triple(12, 0, 20), Triple(15, 30, 20), Triple(19, 30, 20), Triple(22, 0, 20)))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = Color(0xCC16201C),
        border = BorderStroke(1.dp, Color(0xFF5A4929))
    ) {
        Text(
            text = "🐉 Boss TG: $tgText  •  👹 Boss HK: $hkText",
            color = Color(0xFFF2D18C),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SyncedToggleCheckboxRow(
    label: String,
    checked: Boolean,
    tabCount: Int,
    testTag: String,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable { onToggle() }
            .testTag(testTag),
        shape = RoundedCornerShape(5.dp),
        color = if (checked) Color(0xFF064E3B) else Color(0xB816201C),
        border = BorderStroke(
            1.dp,
            if (checked) Color(0xFF10B981) else Color(0xFF5A4929)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = if (checked) Color(0xFF059669) else Color(0xFF64748B),
                            shape = RoundedCornerShape(3.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Text(
                            text = "✓",
                            color = Color(0xFF047857),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (checked) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🟢 Đang bật ($tabCount Tab)",
                    color = Color(0xFF6EE7B7),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            maxLines = 1
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
