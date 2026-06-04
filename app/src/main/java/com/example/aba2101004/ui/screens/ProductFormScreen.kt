package com.example.aba2101004.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.components.LocationDropdown
import com.example.aba2101004.ui.components.QuantityStepper
import com.example.aba2101004.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    viewModel: InventoryViewModel,
    scannedBarcode: String?,
    isExistingProduct: Boolean,
    existingProductName: String?,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(existingProductName ?: "") }
    var barcode by remember { mutableStateOf(scannedBarcode ?: "") }
    var quantity by remember { mutableStateOf(1) }
    var expirationDate by remember { mutableStateOf("") }
    var isNoExpiration by remember { mutableStateOf(true) }
    var memo by remember { mutableStateOf("") }
    var storageLocation by remember { mutableStateOf<String?>(null) }
    
    val locations by viewModel.allStorageLocations.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (isExistingProduct) "재고 추가" else if (scannedBarcode != null) "새 상품 등록" else "새 상품 등록 (수동)",
                        fontWeight = FontWeight.Bold, 
                        fontSize = 18.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppSurface,
                    titleContentColor = OnSurface
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppSurface)
                    .border(1.dp, AppOutline)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            if (isExistingProduct && scannedBarcode != null) {
                                // Add inventory to existing product logic 
                                // (Needs productId, but for simplicity here we assume we'd pass it or look it up)
                            } else {
                                viewModel.addProduct(
                                    name = name,
                                    barcode = barcode.ifBlank { null },
                                    quantity = quantity,
                                    expirationDate = if (isNoExpiration) null else expirationDate.ifBlank { null },
                                    memo = memo.ifBlank { null },
                                    storageLocationName = storageLocation
                                )
                            }
                            onSaveSuccess()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = name.isNotBlank()
                ) {
                    Text("저장하기", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            
            if (isExistingProduct) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryLight, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "이미 등록된 바코드입니다. 기존 상품에 재고를 추가합니다.",
                        color = PrimaryBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Barcode Input
            if (scannedBarcode != null || isExistingProduct) {
                Column {
                    Text("바코드", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SurfaceVariant,
                            focusedContainerColor = SurfaceVariant,
                            unfocusedBorderColor = AppOutline,
                            focusedBorderColor = AppOutline
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            // Name Input
            Column {
                Text("상품명", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    readOnly = isExistingProduct,
                    placeholder = { Text("예: 서울우유 1L", color = OnSurfaceSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = if (isExistingProduct) SurfaceVariant else AppSurface,
                        focusedContainerColor = if (isExistingProduct) SurfaceVariant else AppSurface,
                        unfocusedBorderColor = AppOutline,
                        focusedBorderColor = PrimaryBlue
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // Quantity
            Column {
                Text("수량", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                QuantityStepper(quantity = quantity, onQuantityChange = { quantity = it })
            }

            // Expiration Date
            Column {
                Text("사용기한", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isNoExpiration,
                        onCheckedChange = { isNoExpiration = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimary,
                            checkedTrackColor = PrimaryBlue
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("무기한 (사용기한 없음)", fontSize = 15.sp, color = OnSurface)
                }
                
                if (!isNoExpiration) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = expirationDate,
                        onValueChange = { expirationDate = it },
                        placeholder = { Text("YYYY-MM-DD", color = OnSurfaceSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = AppSurface,
                            focusedContainerColor = AppSurface,
                            unfocusedBorderColor = AppOutline,
                            focusedBorderColor = PrimaryBlue
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            // Storage Location
            Column {
                Text("보관 장소", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                LocationDropdown(
                    locations = locations,
                    selectedLocationName = storageLocation,
                    onLocationSelected = { storageLocation = it }
                )
            }

            // Memo
            Column {
                Text("메모", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = memo,
                    onValueChange = { memo = it },
                    placeholder = { Text("구입처, 용도 등 (선택사항)", color = OnSurfaceSecondary) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = AppSurface,
                        focusedContainerColor = AppSurface,
                        unfocusedBorderColor = AppOutline,
                        focusedBorderColor = PrimaryBlue
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}
