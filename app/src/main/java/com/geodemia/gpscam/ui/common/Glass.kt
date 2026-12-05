package com.geodemia.gpscam.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.geodemia.gpscam.ui.theme.GlassTokens

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    padding: PaddingValues = PaddingValues(16.dp),
    strong: Boolean = false,
    tint: Color = Color.Transparent,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (strong) GlassTokens.CardStrong else GlassTokens.Card
    Column(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color(0x14172B52),
                spotColor = Color(0x1A172B52)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (strong) 0.98f else 0.95f),
                        bg,
                        if (tint == Color.Transparent) GlassTokens.CardSoft else tint.copy(alpha = 0.18f)
                    )
                )
            )
            .border(1.dp, Brush.verticalGradient(listOf(GlassTokens.Highlight, GlassTokens.Border)), shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    color: Color = GlassTokens.CardStrong,
    border: Color = GlassTokens.BorderSoft,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color)
            .border(1.dp, border, shape),
        content = content
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
fun AmbientBackdrop(modifier: Modifier = Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.background)) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x247DAA64), Color.Transparent),
                        radius = 900f
                    )
                )
        )
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x12172B52), Color.Transparent),
                        radius = 1200f
                    )
                )
        )
    }
}
