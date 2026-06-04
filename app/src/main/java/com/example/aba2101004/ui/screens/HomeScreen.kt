package com.example.aba2101004.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.ui.ExpirationStatus
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.ProductWithQuantity
import com.example.aba2101004.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: InventoryViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val products by viewModel.productList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("우리집 재고", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                actions = {
                    IconButton(onClick = { /* Navigate to settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "설정", tint = OnSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppSurface,
                    titleContentColor = OnSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = PrimaryBlue,
                contentColor = OnPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 16.dp, end = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "상품 추가", modifier = Modifier.size(28.dp))
            }
        },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            
            // Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppSurface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceVariant, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = "검색", tint = OnSurfaceSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "상품명으로 검색" else searchQuery,
                        color = if (searchQuery.isEmpty()) OnSurfaceSecondary else OnSurface,
                        fontSize = 15.sp,
                        modifier = Modifier.clickable { /* Navigate to search screen */ }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onNavigateToScan,
                    modifier = Modifier
                        .size(44.dp)
                        .background(PrimaryBlue, CircleShape)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "바코드 스캔 검색", tint = OnPrimary)
                }
            }

            if (products.isEmpty()) {
                // Empty State
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("등록된 상품이 없습니다.", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("우측 하단 + 버튼을 눌러 상품을 추가해보세요.", fontSize = 14.sp, color = OnSurfaceSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // Expiration Alerts Section (Placeholder logic for layout matching)
                    val expiredOrWarning = products.filter { it.status != ExpirationStatus.NORMAL }
                    if (expiredOrWarning.isNotEmpty()) {
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⚠", color = AppError, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("사용기한 주의", color = AppError, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                expiredOrWarning.forEach { pwq ->
                                    AlertCard(pwq)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    // Product List Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("전체 상품", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                            Text(products.size.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }

                    // Products
                    items(products) { pwq ->
                        ProductCard(pwq, onClick = { onNavigateToDetail(pwq.product.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun AlertCard(item: ProductWithQuantity) {
    val isExpired = item.status == ExpirationStatus.EXPIRED
    val borderColor = if (isExpired) AppError else AppWarning
    val bgColor = AppSurface
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(width = 1.dp, color = AppOutline, shape = RoundedCornerShape(12.dp))
            .padding(start = 4.dp) // Left border simulation
            .background(borderColor)
            .padding(start = 1.dp) // Reset background
            .background(bgColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
            Text("저장 위치 · ${item.totalQuantity}개", fontSize = 13.sp, color = OnSurfaceSecondary)
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Box(
                modifier = Modifier
                    .background(
                        if (isExpired) ErrorLight else WarningLight,
                        RoundedCornerShape(50)
                    )
                    .border(
                        1.dp,
                        if (isExpired) ErrorBorder else WarningBorder,
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isExpired) "기한 만료" else "D-2",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpired) AppError else WarningDark
                )
            }
        }
    }
}

@Composable
fun ProductCard(item: ProductWithQuantity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppSurface)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("보관 장소", fontSize = 13.sp, color = OnSurfaceSecondary)
                Text(" · ", fontSize = 13.sp, color = OnSurfaceSecondary)
                Text(
                    text = "무기한", 
                    fontSize = 13.sp, 
                    color = OnSurfaceSecondary
                )
            }
        }
        Text("×${item.totalQuantity}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
    }
}
