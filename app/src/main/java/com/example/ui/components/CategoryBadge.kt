package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlaceCategory
import com.example.ui.theme.CatFavoritesColor

fun PlaceCategory.iconVector(): ImageVector = when (this) {
    PlaceCategory.CASTLES -> Icons.Rounded.Castle
    PlaceCategory.MOUNTAINS -> Icons.Rounded.ChangeHistory // Crisp mountain triangle peak
    PlaceCategory.HIKING -> Icons.Rounded.Hiking
    PlaceCategory.VIEWPOINTS -> Icons.Rounded.Visibility
    PlaceCategory.MUSEUMS -> Icons.Rounded.Museum
    PlaceCategory.NATURE -> Icons.Rounded.Forest
    PlaceCategory.LAKES_THERMAL -> Icons.Rounded.Waves
    PlaceCategory.ACTIVE -> Icons.AutoMirrored.Rounded.DirectionsRun
    PlaceCategory.SKI -> Icons.Rounded.AcUnit
    PlaceCategory.ACCOMMODATION -> Icons.Rounded.Hotel
    PlaceCategory.FOOD_WINE -> Icons.Rounded.Restaurant
    PlaceCategory.MUST_SEE -> Icons.Rounded.Star
}

@Composable
fun CategoryPinIcon(
    category: PlaceCategory,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isFavorite: Boolean = false,
    isSelected: Boolean = false
) {
    val bgColor = if (isFavorite && !isSelected) CatFavoritesColor else category.color
    val borderColor = if (isSelected) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.92f)
    val borderWidth = if (isSelected) 2.5.dp else 1.8.dp

    Box(
        modifier = modifier
            .size(size)
            .shadow(if (isSelected) 8.dp else 4.dp, CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isFavorite && !isSelected) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = "Favorite",
                tint = Color.White,
                modifier = Modifier.size(size * 0.56f)
            )
        } else if (category == PlaceCategory.MUSEUMS) {
            Text(
                text = "M",
                color = Color.White,
                fontSize = (size.value * 0.48f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        } else {
            Icon(
                imageVector = category.iconVector(),
                contentDescription = category.name,
                tint = Color.White,
                modifier = Modifier.size(size * 0.58f)
            )
        }
    }
}
