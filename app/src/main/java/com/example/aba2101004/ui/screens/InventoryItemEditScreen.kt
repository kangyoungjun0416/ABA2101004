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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.components.LocationDropdown
import com.example.aba2101004.ui.components.QuantityStepper
import com.example.aba2101004.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemEditScreen(
    itemId: Int,
    viewModel: InventoryViewModel,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit
) {
    // Dummy state for preview logic
    var quantity by remember { mutableStateOf(2) }
    var expirationDate by remember { mutableStateOf("2026-03-10") }
    var isNoExpiration by remember { mutableStateOf(false) }
    var memo by remember { mutableStateOf("마트 구입") }
    var storageLocation by remember { mutableStateOf<String?>("냉장고") }
    
    val locations by viewModel.allStorageLocations.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("재고 항목 수정", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Handle single item delete */ }) {
                        Icon(Icons.Default.Delete, contentDescription = "삭제", tint = AppError)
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
                    onClick = onSaveSuccess,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("수정 완료", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
