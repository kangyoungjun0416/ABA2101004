package com.example.aba2101004

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aba2101004.data.AppDatabase
import com.example.aba2101004.data.InventoryRepository
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.InventoryViewModelFactory
import com.example.aba2101004.ui.screens.*
import com.example.aba2101004.ui.theme.Aba2101004Theme
import com.example.aba2101004.ui.theme.AppSurface
import com.example.aba2101004.ui.theme.OnSurface
import com.example.aba2101004.ui.theme.OnSurfaceSecondary
import com.example.aba2101004.ui.theme.PrimaryLight
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = InventoryRepository(database.inventoryDao())
        
        enableEdgeToEdge()
        setContent {
            Aba2101004Theme {
                val navController = rememberNavController()
                val viewModel: InventoryViewModel = viewModel(factory = InventoryViewModelFactory(repository))
                
                val sheetState = rememberModalBottomSheetState()
                val scope = rememberCoroutineScope()
                var showBottomSheet by remember { mutableStateOf(false) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToScan = { navController.navigate("scan") },
                                onNavigateToAdd = { showBottomSheet = true },
                                onNavigateToDetail = { id -> navController.navigate("detail/$id") }
                            )
                        }
                        
                        composable("scan") {
                            BarcodeScanScreen(
                                onScanSuccess = { barcode -> 
                                    navController.navigate("add_product?barcode=$barcode")
                                },
                                onManualEntryClick = { navController.navigate("add_product") },
                                onClose = { navController.popBackStack() }
                            )
                        }
                        
                        composable(
                            "add_product?barcode={barcode}",
                            arguments = listOf(navArgument("barcode") { nullable = true; type = NavType.StringType })
                        ) { backStackEntry ->
                            val barcode = backStackEntry.arguments?.getString("barcode")
                            ProductFormScreen(
                                viewModel = viewModel,
                                scannedBarcode = barcode,
                                isExistingProduct = false, // In a real app we'd check if barcode exists first
                                existingProductName = null,
                                onSaveSuccess = { navController.navigate("home") { popUpTo(0) } },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        
                        composable(
                            "detail/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            ProductDetailScreen(
                                productId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToEditItem = { itemId -> navController.navigate("edit_item/$itemId") }
                            )
                        }
                        
                        composable(
                            "edit_item/{itemId}",
                            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                            InventoryItemEditScreen(
                                itemId = itemId,
                                viewModel = viewModel,
                                onSaveSuccess = { navController.popBackStack() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        
                        composable("search") {
                            SearchResultsScreen(
                                viewModel = viewModel,
                                onNavigateToDetail = { id -> navController.navigate("detail/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    
                    // 02 Registration Method Bottom Sheet
                    if (showBottomSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showBottomSheet = false },
                            sheetState = sheetState,
                            containerColor = AppSurface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp, 8.dp, 16.dp, 32.dp)
                            ) {
                                Text("상품 추가 방법", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                                if (!sheetState.isVisible) {
                                                    showBottomSheet = false
                                                    navController.navigate("scan")
                                                }
                                            }
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp).background(PrimaryLight, RoundedCornerShape(22.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📷", fontSize = 20.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("바코드 스캔 (추천)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
                                        Text("카메라로 바코드를 인식하여 등록", fontSize = 13.sp, color = OnSurfaceSecondary)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                                if (!sheetState.isVisible) {
                                                    showBottomSheet = false
                                                    navController.navigate("add_product")
                                                }
                                            }
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp).background(PrimaryLight, RoundedCornerShape(22.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✏️", fontSize = 20.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("직접 입력", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
                                        Text("바코드가 없는 상품 (농산물 등)", fontSize = 13.sp, color = OnSurfaceSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}