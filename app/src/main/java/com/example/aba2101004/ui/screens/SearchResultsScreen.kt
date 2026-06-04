package com.example.aba2101004.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.ui.InventoryViewModel
import com.example.aba2101004.ui.ProductWithQuantity
import com.example.aba2101004.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    viewModel: InventoryViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onBack: () -> Unit
) {
    val products by viewModel.productList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("상품명으로 검색", color = OnSurfaceSecondary) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                actions = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "지우기", tint = OnSurfaceSecondary)
                        }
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
            Divider(color = AppOutline)
            
            if (products.isEmpty() && searchQuery.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("'$searchQuery' 검색 결과가 없습니다.", fontSize = 16.sp, color = OnSurfaceSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    item {
                        Text(
                            text = "검색 결과 ${products.size}건",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OnSurfaceSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    items(products) { pwq ->
                        SearchResultCard(
                            item = pwq,
                            query = searchQuery,
                            onClick = { onNavigateToDetail(pwq.product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(item: ProductWithQuantity, query: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(AppSurface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Highlighted Text
            val annotatedString = buildAnnotatedString {
                val name = item.product.name
                val startIndex = name.indexOf(query, ignoreCase = true)
                if (startIndex >= 0 && query.isNotEmpty()) {
                    append(name.substring(0, startIndex))
                    withStyle(style = SpanStyle(background = WarningLight, color = WarningDark, fontWeight = FontWeight.Bold)) {
                        append(name.substring(startIndex, startIndex + query.length))
                    }
                    append(name.substring(startIndex + query.length))
                } else {
                    append(name)
                }
            }
            
            Text(annotatedString, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = OnSurface)
            
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("보관 장소", fontSize = 13.sp, color = OnSurfaceSecondary)
                Text(" · ", fontSize = 13.sp, color = OnSurfaceSecondary)
                Text("무기한", fontSize = 13.sp, color = OnSurfaceSecondary)
            }
        }
        Text("×${item.totalQuantity}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
    }
    Divider(color = AppOutline, modifier = Modifier.padding(start = 16.dp))
}
