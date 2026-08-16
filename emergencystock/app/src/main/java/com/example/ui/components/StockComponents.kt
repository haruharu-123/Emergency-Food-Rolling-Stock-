package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockCategory
import com.example.domain.model.StockItem
import com.example.domain.model.StockTarget
import com.example.ui.theme.EmergencyOrange
import com.example.ui.theme.FoodGold
import com.example.ui.theme.PreparednessTeal
import com.example.ui.theme.StatusExpired
import com.example.ui.theme.StatusExpiredContainerLight
import com.example.ui.theme.StatusExpiring30D
import com.example.ui.theme.StatusExpiring30DContainerLight
import com.example.ui.theme.StatusExpiring7D
import com.example.ui.theme.StatusExpiring7DContainerLight
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSafeContainerLight
import com.example.ui.theme.WaterBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun getCategoryIcon(category: StockCategory): ImageVector {
    return when (category) {
        StockCategory.WATER -> Icons.Filled.WaterDrop
        StockCategory.STAPLE -> Icons.Filled.Fastfood
        StockCategory.SIDE_DISH -> Icons.Filled.Restaurant
        StockCategory.SNACK -> Icons.Filled.Cookie
        StockCategory.OTHER -> Icons.Filled.Inventory
    }
}

@Composable
fun getCategoryColor(category: StockCategory): Color {
    return when (category) {
        StockCategory.WATER -> WaterBlue
        StockCategory.STAPLE -> EmergencyOrange
        StockCategory.SIDE_DISH -> FoodGold
        StockCategory.SNACK -> Color(0xFFD946EF)
        StockCategory.OTHER -> PreparednessTeal
    }
}

@Composable
fun CircularProgressGauge(
    percentage: Int,
    survivalDays: Double,
    targetDays: Int,
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    strokeWidth: Dp = 14.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "gauge_anim"
    )

    val gaugeColor = when {
        percentage >= 100 -> StatusSafe
        percentage >= 70 -> EmergencyOrange
        percentage >= 40 -> StatusExpiring7D
        else -> StatusExpired
    }

    val adviceText = when {
        percentage >= 100 -> "✨ 目標達成！安心の備えです"
        percentage >= 70 -> "👍 あと少し！買い足しで万全に"
        percentage >= 40 -> "⚠️ お水や主食の補充をおすすめします"
        else -> "🚨 備蓄が不足しています。まず3日分から"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // Background arc
            drawCircle(
                color = Color.LightGray.copy(alpha = 0.25f),
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Foreground progress arc
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        gaugeColor.copy(alpha = 0.85f),
                        gaugeColor
                    )
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "備蓄達成度",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "$percentage",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = gaugeColor
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = gaugeColor,
                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = "約 ${survivalDays}日分 (目標 ${targetDays}日)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun ExpiryBadge(
    item: StockItem,
    modifier: Modifier = Modifier
) {
    val status = item.getExpiryStatus()
    val days = item.daysUntilExpiry()

    val (bgColor, textColor, text, icon) = when (status) {
        ExpiryStatus.EXPIRED -> {
            val daysAgo = -days
            Tuple4(
                StatusExpiredContainerLight,
                StatusExpired,
                "🚨 期限切れ (${daysAgo}日前)",
                Icons.Filled.Error
            )
        }
        ExpiryStatus.EXPIRING_SOON_7D -> {
            Tuple4(
                StatusExpiring7DContainerLight,
                StatusExpiring7D,
                "⚠️ あと ${days}日 (今週消費)",
                Icons.Filled.Warning
            )
        }
        ExpiryStatus.EXPIRING_SOON_30D -> {
            Tuple4(
                StatusExpiring30DContainerLight,
                StatusExpiring30D,
                "⏰ あと ${days}日 (今月消費)",
                Icons.Filled.Warning
            )
        }
        ExpiryStatus.EXPIRING_SOON_90D -> {
            Tuple4(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant,
                "🗓️ あと ${days}日",
                Icons.Filled.CheckCircle
            )
        }
        ExpiryStatus.SAFE -> {
            val months = days / 30
            val label = if (months > 12) "✅ あと ${months / 12}年以上" else "✅ あと ${months}ヶ月"
            Tuple4(
                StatusSafeContainerLight,
                StatusSafe,
                label,
                Icons.Filled.CheckCircle
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun StockItemCard(
    item: StockItem,
    onItemClick: () -> Unit,
    onQuickAdd: () -> Unit,
    onQuickConsume: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColor(item.category)
    val categoryIcon = getCategoryIcon(item.category)
    val dateFormat = remember { SimpleDateFormat("yyyy年MM月dd日", Locale.JAPAN) }
    val formattedExpiry = remember(item.expiryDate) { dateFormat.format(Date(item.expiryDate)) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .testTag("stock_item_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category Icon Capsule
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = item.category.displayName,
                        tint = categoryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "保管場所: ${item.storageLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                ExpiryBadge(item = item)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "賞味期限: $formattedExpiry",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.notes.isNotBlank()) {
                        Text(
                            text = "メモ: ${item.notes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Quick Quantity Adjuster (+ / -) with Japanese Labels
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    IconButton(
                        onClick = onQuickConsume,
                        modifier = Modifier.size(30.dp).testTag("quick_minus_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "1つ消費する (食べる)",
                            tint = StatusExpired,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = if (item.quantity % 1.0 == 0.0) "${item.quantity.toInt()} ${item.unit.symbol}" else "${item.quantity} ${item.unit.symbol}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    IconButton(
                        onClick = onQuickAdd,
                        modifier = Modifier.size(30.dp).testTag("quick_plus_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "1つ補充する (買い足し)",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TargetSettingsDialog(
    target: StockTarget,
    onDismiss: () -> Unit,
    onSave: (StockTarget) -> Unit
) {
    var familyMembers by remember { mutableIntStateOf(target.familyMembers) }
    var targetDays by remember { mutableIntStateOf(target.targetDays) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Category,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("家族の備蓄目標を設定", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "内閣府・消防庁の防災基準に基づき、家族人数と日数から「命をつなぐ必要備蓄量」を自動計算します。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Family count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "家族の人数",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmergencyOrange.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${familyMembers} 人分",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmergencyOrange,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Slider(
                    value = familyMembers.toFloat(),
                    onValueChange = { familyMembers = it.toInt() },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = EmergencyOrange, activeTrackColor = EmergencyOrange)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Target Days
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "備蓄目標日数",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "※推奨: 命をつなぐ最低3日〜推奨7日分",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PreparednessTeal.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${targetDays} 日分",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PreparednessTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Slider(
                    value = targetDays.toFloat(),
                    onValueChange = { targetDays = it.toInt() },
                    valueRange = 3f..14f,
                    steps = 10,
                    colors = SliderDefaults.colors(thumbColor = PreparednessTeal, activeTrackColor = PreparednessTeal)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Calculation breakdown summary preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "【必要な備蓄の目安（自動計算）】",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💧 飲料水・調理水: ${familyMembers * targetDays * 3} リットル (1人1日3L)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "🍚 ごはん・主食: ${familyMembers * targetDays * 3} 食分 (1人1日3食)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "🥫 おかず・缶詰: ${familyMembers * targetDays * 3} 品 (1人1日3品)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        target.copy(
                            familyMembers = familyMembers,
                            targetDays = targetDays
                        )
                    )
                },
                modifier = Modifier.testTag("save_target_button")
            ) {
                Text("この設定で保存する")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}

@Composable
fun BarcodeScannerModal(
    onDismiss: () -> Unit,
    onBarcodeScanned: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("バーコード簡単入力", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(70.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "非常食のJANコードをスキャン",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "パッケージのバーコードを読み取ると、商品名・カテゴリ・賞味期限の目安が自動で入力されます。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "【ワンタップでお試し入力】",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { onBarcodeScanned("4970088140201") }, // アルファ米
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🍚 アルファ米", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { onBarcodeScanned("4901234567890") }, // 保存水
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("💧 保存水2L", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onBarcodeScanned("4901006111669") }, // えいようかん
                modifier = Modifier.testTag("scan_sample_button")
            ) {
                Text("えいようかんをスキャン")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("閉じる")
            }
        }
    )
}
