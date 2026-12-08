package com.tastyorder.lostfound

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tastyorder.lostfound.model.ItemStatus
import com.tastyorder.lostfound.model.LostItem
import com.tastyorder.lostfound.model.MockLostItemsRepository
import com.tastyorder.lostfound.ui.theme.TastyOrderTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TastyOrderTheme {
                TastyOrderLostFoundApp()
            }
        }
    }
}

private enum class MainTab(val title: String) {
    REGISTER("분실물등록"),
    LIST("분실물 목록 및 관리"),
    CALCULATOR("보관기한 계산기")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TastyOrderLostFoundApp() {
    val lostItems = remember {
        mutableStateListOf<LostItem>().apply {
            addAll(MockLostItemsRepository.initialItems())
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.REGISTER) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingSnackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingSnackbarMessage) {
        pendingSnackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            pendingSnackbarMessage = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(6.dp).size(20.dp)
                                )
                            }
                            Text(
                                text = "TastyOrder",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "메뉴",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("분실물 등록 화면") },
                                    leadingIcon = { Icon(Icons.Default.AddCircle, null) },
                                    onClick = {
                                        selectedTab = MainTab.REGISTER
                                        menuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("목록 및 관리 (${lostItems.size}건)") },
                                    leadingIcon = { Icon(Icons.Default.Inventory2, null) },
                                    onClick = {
                                        selectedTab = MainTab.LIST
                                        menuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("보관기한 계산기") },
                                    leadingIcon = { Icon(Icons.Default.Calculate, null) },
                                    onClick = {
                                        selectedTab = MainTab.CALCULATOR
                                        menuExpanded = false
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("모의 데이터 초기화") },
                                    leadingIcon = { Icon(Icons.Default.Refresh, null) },
                                    onClick = {
                                        lostItems.clear()
                                        lostItems.addAll(MockLostItemsRepository.initialItems())
                                        menuExpanded = false
                                        pendingSnackbarMessage = "모의 데이터가 초기화되었습니다."
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("앱 안내") },
                                    onClick = {
                                        menuExpanded = false
                                        showGuideDialog = true
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                PrimaryTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    MainTab.entries.forEach { tab ->
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            text = {
                                Text(
                                    text = tab.title,
                                    fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "제작자 : 정한열",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.REGISTER -> RegisterScreen(
                    onRegister = { itemName, category, location ->
                        val newItem = LostItem(
                            id = UUID.randomUUID().toString(),
                            itemName = itemName,
                            category = category,
                            location = location,
                            dateFound = LocalDate.now(),
                            retentionDays = 30,
                            isReturned = false
                        )
                        lostItems.add(0, newItem)
                        pendingSnackbarMessage = "분실물이 등록되었습니다. (상태: 보관중)"
                        selectedTab = MainTab.LIST
                    }
                )

                MainTab.LIST -> LostItemListScreen(
                    items = lostItems,
                    onToggleReturn = { target ->
                        val idx = lostItems.indexOfFirst { it.id == target.id }
                        if (idx >= 0) {
                            lostItems[idx] = target.copy(isReturned = !target.isReturned)
                        }
                    },
                    onDelete = { target ->
                        lostItems.removeAll { it.id == target.id }
                        pendingSnackbarMessage = "항목이 삭제되었습니다."
                    }
                )

                MainTab.CALCULATOR -> RetentionCalculatorScreen()
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("TastyOrder 분실물 관리 안내") },
            text = {
                Text(
                    "• 초기 버전은 외부 서버 연결 없이 앱 내부 모의 데이터로 동작합니다.\n" +
                    "• 개인정보 보호를 위해 이름·연락처·학번 입력칸은 제공하지 않습니다.\n" +
                    "• 경과일 = 기준일 - 습득일이며, 경과일이 보관 기한 이상이면 '이관대상'으로 표시됩니다."
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("확인")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegisterScreen(
    onRegister: (itemName: String, category: String, location: String) -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MockLostItemsRepository.categories.first()) }
    var location by remember { mutableStateOf("") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "습득물 신규 등록",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "물품명, 분류, 발견장소 3가지를 입력해 주세요. 등록 시 상태는 '보관중'으로 시작합니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("물품명") },
                    placeholder = { Text("예: 하늘색 무선 이어폰") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("분류") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        MockLostItemsRepository.categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("발견장소") },
                    placeholder = { Text("예: 중앙도서관 2층 로비") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "안내: 이름·연락처·학번 등 개인정보 입력칸은 제외되어 있습니다.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = {
                        if (itemName.isNotBlank() && location.isNotBlank()) {
                            onRegister(itemName.trim(), category, location.trim())
                            itemName = ""
                            location = ""
                        }
                    },
                    enabled = itemName.isNotBlank() && location.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("등록하기", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LostItemListScreen(
    items: List<LostItem>,
    onToggleReturn: (LostItem) -> Unit,
    onDelete: (LostItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("전체") }
    val statusFilters = listOf("전체", "보관중", "이관대상", "반환완료")

    val filteredItems = remember(items.toList(), searchQuery, selectedStatusFilter) {
        items.filter { item ->
            val matchesQuery = item.itemName.contains(searchQuery, ignoreCase = true) ||
                item.location.contains(searchQuery, ignoreCase = true)
            val statusLabel = item.computedStatus().label
            val matchesStatus = selectedStatusFilter == "전체" || statusLabel == selectedStatusFilter
            matchesQuery && matchesStatus
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("물품명 또는 발견장소 검색") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(statusFilters) { filter ->
                FilterChip(
                    selected = selectedStatusFilter == filter,
                    onClick = { selectedStatusFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "표시할 분실물이 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    LostItemCard(
                        item = item,
                        onToggleReturn = { onToggleReturn(item) },
                        onDelete = { onDelete(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LostItemCard(
    item: LostItem,
    onToggleReturn: () -> Unit,
    onDelete: () -> Unit
) {
    val status = item.computedStatus()
    val elapsed = item.elapsedDays()
    val remaining = item.remainingDays()
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    val (badgeBg, badgeText) = when (status) {
        ItemStatus.STORED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        ItemStatus.RETURNED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        ItemStatus.TRANSFER -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = status.label,
                        color = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = item.itemName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "발견장소: ${item.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "습득일: ${item.dateFound.format(formatter)} · 경과 ${elapsed}일 / 기한 ${item.retentionDays}일",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (status == ItemStatus.STORED) {
                Text(
                    text = "남은 일수: ${remaining}일",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onToggleReturn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (item.isReturned) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        contentColor = if (item.isReturned) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            Color.White
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (item.isReturned) "보관중으로 되돌리기" else "반환완료")
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "삭제",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun RetentionCalculatorScreen() {
    val todayStr = remember { LocalDate.now().toString() }
    var foundDateInput by remember { mutableStateOf(LocalDate.now().minusDays(10).toString()) }
    var referenceDateInput by remember { mutableStateOf(todayStr) }
    var retentionDaysInput by remember { mutableStateOf("30") }

    var resultText by remember { mutableStateOf<String?>(null) }
    var isTransferTarget by remember { mutableStateOf(false) }
    var elapsedResult by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "보관기한 계산기 (연습용)",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "습득일, 기준일, 보관 기한(일)을 입력하고 계산하기를 누르세요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = foundDateInput,
                    onValueChange = { foundDateInput = it },
                    label = { Text("습득일 (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = referenceDateInput,
                    onValueChange = { referenceDateInput = it },
                    label = { Text("기준일 (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = retentionDaysInput,
                    onValueChange = { retentionDaysInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("보관 기한(일)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Button(
                    onClick = {
                        try {
                            val found = LocalDate.parse(foundDateInput.trim())
                            val reference = LocalDate.parse(referenceDateInput.trim())
                            val retention = retentionDaysInput.toLongOrNull()
                            if (retention == null || retention <= 0) {
                                errorMessage = "보관 기한(일)은 1 이상의 숫자로 입력해 주세요."
                                return@Button
                            }
                            errorMessage = null
                            val elapsed = ChronoUnit.DAYS.between(found, reference)
                            elapsedResult = elapsed
                            if (elapsed >= retention) {
                                isTransferTarget = true
                                resultText = "이관대상"
                            } else {
                                isTransferTarget = false
                                val remaining = retention - elapsed
                                resultText = "보관중 (남은일수: ${remaining}일)"
                            }
                        } catch (_: Exception) {
                            errorMessage = "날짜 형식을 YYYY-MM-DD (예: 2026-12-06)로 입력해 주세요."
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("계산하기", fontWeight = FontWeight.Bold)
                }

                if (resultText != null && elapsedResult != null) {
                    Surface(
                        color = if (isTransferTarget) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "경과일: ${elapsedResult}일 (기준일 - 습득일)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "판정 결과: $resultText",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isTransferTarget) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
