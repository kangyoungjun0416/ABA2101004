package com.example.aba2101004.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aba2101004.ui.theme.AppOutline
import com.example.aba2101004.ui.theme.AppSurface
import com.example.aba2101004.ui.theme.OnSurface
import com.example.aba2101004.ui.theme.SurfaceVariant

@Composable
fun QuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .border(1.5.dp, AppOutline, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minus Button
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(48.dp)
                .background(SurfaceVariant)
                .clickable {
                    if (quantity > 0) onQuantityChange(quantity - 1)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "-", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = OnSurface)
        }

        // Value Input
        BasicTextField(
            value = quantity.toString(),
            onValueChange = { newValue ->
                val newInt = newValue.toIntOrNull()
                if (newInt != null && newInt >= 0) {
                    onQuantityChange(newInt)
                } else if (newValue.isEmpty()) {
                    onQuantityChange(0)
                }
            },
            textStyle = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .width(64.dp)
                .height(48.dp)
                .background(AppSurface)
                .border(1.5.dp, AppOutline),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.background(AppSurface)
                ) {
                    innerTextField()
                }
            }
        )

        // Plus Button
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(48.dp)
                .background(SurfaceVariant)
                .clickable {
                    onQuantityChange(quantity + 1)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "+", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = OnSurface)
        }
    }
}
