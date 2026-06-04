package com.example.aba2101004.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.data.InventoryItemEntity
import com.example.aba2101004.data.ProductEntity
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Int,
    viewModel: InventoryViewModel,
    onBack: () -> Unit,
    onNavigateToEditItem: (Int) -> Unit
) {
    // In a real app we'd fetch product by ID from viewModel flows.
    // For this prototype, we'll assume a dummy product for layout demonstration
    val dummyProduct = ProductEntity(id = productId, name = "서울우유 1L", barcode = "8801045312345", createdAt = "", updatedAt = "")
    val dummyItems = listOf(
        InventoryItemEntity(id = 1, productId = productId, quantity = 2, expirationDate = "2026-03-10", memo = "마트 구입", storageLocationId = 1, createdAt = "", updatedAt = ""),
        InventoryItemEntity(id = 2, productId = productId, quantity = 1, expirationDate = null, memo = null, storageLocationId = 2, createdAt = "", updatedAt = "")
    )
    
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("상품 상세", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "상품 삭제", tint = AppError)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppSurface,
                    titleContentColor = OnSurface
                )
            )
        },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppSurface)
                    .padding(20.dp)
            ) {
                Text(dummyProduct.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                if (dummyProduct.barcode != null) {
                    Text(dummyProduct.barcode, fontSize = 13.sp, color = OnSurfaceSecondary, modifier = Modifier.padding(top = 4.dp))
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("총 수량 ", fontSize = 14.sp, color = OnSurfaceSecondary)
                    Text(dummyItems.sumOf { it.quantity }.toString(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
                    Text(" 개", fontSize = 14.sp, color = OnSurfaceSecondary)
                }
            }
            
            Divider(color = AppOutline)
            
            // Inventory List Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("보유 재고 항목", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Text(
                    text = "+ 새 재고 추가", 
                    color = PrimaryBlue, 
                    fontSize = 13.sp, 
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { /* Navigate to add stock */ }
                )
            }
            
            // Inventory Items
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(dummyItems) { item ->
                    InventoryCard(item, onNavigateToEditItem)
                }
            }
        }
        
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("상품을 삭제하시겠습니까?", fontWeight = FontWeight.Bold) },
                text = { Text("이 상품과 연관된 모든 재고 기록이 함께 영구적으로 삭제됩니다. 이 작업은 되돌릴 수 없습니다.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            viewModel.deleteProduct(dummyProduct)
                            onBack()
                        }
                    ) {
                        Text("삭제", color = AppError, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("취소", color = OnSurfaceSecondary)
                    }
                },
                containerColor = AppSurface
            )
        }
    }
}

@Composable
fun InventoryCard(item: InventoryItemEntity, onEdit: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppSurface)
            .border(1.dp, AppOutline, RoundedCornerShape(12.dp))
            .clickable { onEdit(item.id) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Tags
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (item.expirationDate != null) {
                    Box(modifier = Modifier.background(SurfaceVariant, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(item.expirationDate.take(10), fontSize = 12.sp, color = OnSurfaceSecondary)
                    }
                } else {
                    Box(modifier = Modifier.background(SurfaceVariant, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("무기한", fontSize = 12.sp, color = OnSurfaceSecondary)
                    }
                }
                
                Box(modifier = Modifier.background(SurfaceVariant, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("냉장고 (위치)", fontSize = 12.sp, color = OnSurfaceSecondary)
                }
            }
            
            if (!item.memo.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(item.memo, fontSize = 13.sp, color = OnSurfaceSecondary)
            }
        }
        
        // Quick Qty Modifier
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(1.dp, AppOutline, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
        ) {
            Box(modifier = Modifier.clickable { }.padding(8.dp)) {
                Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Box(modifier = Modifier.background(AppSurface).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
            }
            Box(modifier = Modifier.clickable { }.padding(8.dp)) {
                Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
