package com.example.aba2101004.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.data.StorageLocationEntity
import com.example.aba2101004.ui.theme.AppOutline
import com.example.aba2101004.ui.theme.AppSurface
import com.example.aba2101004.ui.theme.OnSurface
import com.example.aba2101004.ui.theme.OnSurfaceSecondary

@Composable
fun LocationDropdown(
    locations: List<StorageLocationEntity>,
    selectedLocationName: String?,
    onLocationSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppSurface, RoundedCornerShape(8.dp))
                .border(1.5.dp, AppOutline, RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(14.dp)
        ) {
            Text(
                text = selectedLocationName ?: "보관 장소 선택 (선택)",
                color = if (selectedLocationName != null) OnSurface else OnSurfaceSecondary,
                fontSize = 15.sp
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(AppSurface)
        ) {
            locations.forEach { loc ->
                DropdownMenuItem(
                    text = { Text(loc.name, color = OnSurface) },
                    onClick = {
                        onLocationSelected(loc.name)
                        expanded = false
                    }
                )
            }
        }
    }
}
