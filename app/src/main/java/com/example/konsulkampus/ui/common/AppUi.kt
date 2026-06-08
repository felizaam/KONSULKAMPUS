package com.example.konsulkampus.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppColor {
    val Background = Color(0xFFF7F8FF)
    val Primary = Color(0xFF4F6CFF)
    val Secondary = Color(0xFF7C5CFF)
    val TextDark = Color(0xFF1F2937)
    val TextGray = Color(0xFF6B7280)
    val Border = Color(0xFFE5E7EB)

    val SuccessBg = Color(0xFFE8FFF3)
    val SuccessText = Color(0xFF16A34A)

    val WarningBg = Color(0xFFFFF7E6)
    val WarningText = Color(0xFFF59E0B)

    val SoftBlue = Color(0xFFEAF0FF)
    val SoftPurple = Color(0xFFF1EDFF)
    val SoftGreen = Color(0xFFE8FFF3)
    val SoftOrange = Color(0xFFFFF3E8)
}

@Composable
fun PageTitle(
    title: String,
    subtitle: String? = null
) {
    Column {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AppColor.TextDark
        )

        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = AppColor.TextGray,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun StatusBadge(
    text: String,
    type: String
) {
    val bgColor = when (type) {
        "success" -> AppColor.SuccessBg
        "warning" -> AppColor.WarningBg
        else -> AppColor.SoftBlue
    }

    val textColor = when (type) {
        "success" -> AppColor.SuccessText
        "warning" -> AppColor.WarningText
        else -> AppColor.Primary
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = bgColor
        ),
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColor.Primary
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SectionLabel(
    text: String
) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = AppColor.TextDark
    )
}