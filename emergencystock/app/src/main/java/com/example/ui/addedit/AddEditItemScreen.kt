package com.example.ui.addedit

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.StockCategory
import com.example.domain.model.StockUnit
import com.example.domain.model.StorageLocation
import com.example.ui.components.BarcodeScannerModal
import com.example.ui.components.getCategoryColor
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.EmergencyOrange
import com.example.ui.theme.StatusExpired
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditItemScreen(
    itemId: Long,
    viewModel: AddEditItemViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showBarcodeModal by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is AddEditEvent.SaveSuccess -> {
                    Toast.makeText(context, "備蓄品を保存しました", Toast.LENGTH_SHORT).show()
                    onNavigateBack()
                }
                is AddEditEvent.DeleteSuccess -> {
                    Toast.makeText(context, "備蓄品を削除しました", Toast.LENGTH_SHORT).show()
                    onNavigateBack()
                }
                is AddEditEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val dateFormat = remember { SimpleDateFormat("yyyy年MM月dd日", Locale.JAPAN) }
    val formattedExpiry = remember(uiState.expiryDate) { dateFormat.format(Date(uiState.expiryDate)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "備蓄品を編集" else "新しい備蓄品を登録",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                },
                actions = {
                    if (uiState.isEditMode) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "削除する",
                                tint = StatusExpired
                            )
                        }
                    }
                    IconButton(
                        onClick = { showBarcodeModal = true },
                        modifier = Modifier.testTag("barcode_scan_header_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = "バーコードスキャン",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("キャンセル")
                    }
                    Button(
                        onClick = { viewModel.saveItem() },
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(2f)
                            .testTag("save_item_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isEditMode) "変更内容を保存する" else "この内容で登録する",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preset Quick Picks Carousel (When adding new item)
            if (!uiState.isEditMode) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.TipsAndUpdates,
                                contentDescription = null,
                                tint = EmergencyOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "定番の非常食・備蓄品からワンタップ入力",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickPresetChip("💧 保存水 2L (6本箱)", StockCategory.WATER, StockUnit.LITER, 12.0, 5) {
                                viewModel.applyPreset("保存水 2L (6本箱)", StockCategory.WATER, StockUnit.LITER, 12.0, 5)
                            }
                            QuickPresetChip("🍚 尾西のアルファ米", StockCategory.STAPLE, StockUnit.MEAL, 10.0, 5) {
                                viewModel.applyPreset("尾西のアルファ米 (白飯)", StockCategory.STAPLE, StockUnit.MEAL, 10.0, 5)
                            }
                            QuickPresetChip("🍜 カップ麺 (日清)", StockCategory.STAPLE, StockUnit.MEAL, 6.0, 1) {
                                viewModel.applyPreset("日清 カップヌードル", StockCategory.STAPLE, StockUnit.MEAL, 6.0, 1)
                            }
                            QuickPresetChip("🥫 さば水煮缶詰", StockCategory.SIDE_DISH, StockUnit.PIECE, 6.0, 3) {
                                viewModel.applyPreset("さば水煮缶", StockCategory.SIDE_DISH, StockUnit.PIECE, 6.0, 3)
                            }
                            QuickPresetChip("🍫 井村屋 えいようかん", StockCategory.SNACK, StockUnit.PIECE, 5.0, 5) {
                                viewModel.applyPreset("井村屋 えいようかん (5本入)", StockCategory.SNACK, StockUnit.PIECE, 5.0, 5)
                            }
                            QuickPresetChip("🚽 非常用携帯トイレ", StockCategory.OTHER, StockUnit.PIECE, 30.0, 10) {
                                viewModel.applyPreset("携帯簡易トイレ (30回分)", StockCategory.OTHER, StockUnit.PIECE, 30.0, 10)
                            }
                        }
                    }
                }
            }

            // Food Name Field
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.onNameChanged(it) },
                label = { Text("食品名・品名 (必須)") },
                placeholder = { Text("例: 尾西のアルファ米、サバ水煮缶、保存水2L") },
                isError = uiState.errorMessage != null,
                supportingText = {
                    uiState.errorMessage?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_name_input")
            )

            // Category Selection
            Column {
                Text(
                    text = "カテゴリ (必須)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StockCategory.entries.forEach { category ->
                        val isSelected = uiState.category == category
                        val categoryColor = getCategoryColor(category)
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onCategoryChanged(category) },
                            leadingIcon = {
                                Icon(
                                    imageVector = getCategoryIcon(category),
                                    contentDescription = null,
                                    tint = if (isSelected) categoryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(category.displayName) }
                        )
                    }
                }
            }

            // Quantity & Unit Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.quantityText,
                    onValueChange = { viewModel.onQuantityChanged(it) },
                    label = { Text("数量 (必須)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("item_quantity_input")
                )

                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "単位",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StockUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = uiState.unit == unit,
                                onClick = { viewModel.onUnitChanged(unit) },
                                label = { Text(unit.symbol) }
                            )
                        }
                    }
                }
            }

            // Expiry Date Selection Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "賞味期限 (必須)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formattedExpiry,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Button(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.testTag("open_date_picker_button")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("カレンダー")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "【ワンタップで期限を設定】",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { viewModel.onQuickExpiryPreset(0, 6) }) {
                            Text("半年後 (麺・パン)")
                        }
                        OutlinedButton(onClick = { viewModel.onQuickExpiryPreset(1) }) {
                            Text("1年後 (一般食品)")
                        }
                        OutlinedButton(onClick = { viewModel.onQuickExpiryPreset(3) }) {
                            Text("3年後 (缶詰/レトルト)")
                        }
                        OutlinedButton(onClick = { viewModel.onQuickExpiryPreset(5) }) {
                            Text("5年後 (長期保存水/米)")
                        }
                    }
                }
            }

            // Storage Location
            Column {
                Text(
                    text = "保管場所",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StorageLocation.entries.forEach { location ->
                        FilterChip(
                            selected = uiState.storageLocation == location.displayName,
                            onClick = { viewModel.onStorageLocationChanged(location.displayName) },
                            leadingIcon = {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(location.displayName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.storageLocation,
                    onValueChange = { viewModel.onStorageLocationChanged(it) },
                    placeholder = { Text("保管場所の詳細（例: キッチン床下収納、玄関リュック）") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Notes field
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text("メモ・備考 (任意)") },
                placeholder = { Text("例: 温めずに美味しい、子どもがお気に入り、アレルギー特定原材料不使用") },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = uiState.expiryDate
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                viewModel.onExpiryDateChanged(it)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("この日付に決定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("キャンセル")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        // Barcode Scanner Modal
        if (showBarcodeModal) {
            BarcodeScannerModal(
                onDismiss = { showBarcodeModal = false },
                onBarcodeScanned = { barcode ->
                    viewModel.onBarcodeScanned(barcode)
                    showBarcodeModal = false
                }
            )
        }

        // Delete Confirm Dialog
        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("備蓄品の削除確認", fontWeight = FontWeight.Bold) },
                text = { Text("この備蓄品を削除してもよろしいですか？") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteItem()
                            showDeleteConfirm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusExpired)
                    ) {
                        Text("削除する")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("キャンセル")
                    }
                }
            )
        }
    }
}

@Composable
private fun QuickPresetChip(
    label: String,
    category: StockCategory,
    unit: StockUnit,
    quantity: Double,
    years: Int,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = getCategoryIcon(category),
            contentDescription = null,
            tint = getCategoryColor(category),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp)
    }
}
