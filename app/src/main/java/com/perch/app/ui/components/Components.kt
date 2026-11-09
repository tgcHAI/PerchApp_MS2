@file:OptIn(ExperimentalMaterial3Api::class)

package com.perch.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perch.app.data.Member
import com.perch.app.data.TaskStatus
import com.perch.app.ui.theme.PerchColors

@Composable
fun PerchTopBar(title: String, onBack: () -> Unit, centered: Boolean = true, actions: @Composable () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PerchColors.Ink)
        }
        if (centered) {
            Text(
                title,
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PerchColors.Ink
            )
        } else {
            Text(
                title,
                modifier = Modifier.padding(start = 52.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PerchColors.Ink
            )
        }
        Box(Modifier.align(Alignment.CenterEnd)) { actions() }
    }
}

@Composable
fun Avatar(member: Member, size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(member.color)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            member.initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp
        )
    }
}

@Composable
fun AvatarStack(members: List<Member>, size: Dp = 30.dp, max: Int = 4) {
    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        members.take(max).forEach { Avatar(it, size) }
    }
}

@Composable
fun PerchProgressBar(progress: Float, trackColor: Color = PerchColors.Track, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(CircleShape)
                .background(PerchColors.Green)
        )
    }
}

@Composable
fun Chip(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(6.dp), color = background, modifier = modifier) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = foreground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
    }
}

/** Background / text colors for a status chip. */
fun TaskStatus.chipColors(): Pair<Color, Color> = when (this) {
    TaskStatus.IN_PROGRESS -> PerchColors.OrangeTint to PerchColors.Orange
    TaskStatus.DONE -> PerchColors.GreenTint to PerchColors.Green
    else -> PerchColors.Slate to PerchColors.Muted
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = PerchColors.Green,
            contentColor = Color.White,
            disabledContainerColor = PerchColors.Green.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    container: Color = Color.Transparent
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.5.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = container, contentColor = color)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = PerchColors.Muted,
        letterSpacing = 0.6.sp
    )
}

@Composable
fun perchFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = PerchColors.RedTint,
    focusedBorderColor = PerchColors.Green,
    unfocusedBorderColor = PerchColors.Border,
    errorBorderColor = PerchColors.Red,
    cursorColor = PerchColors.Green
)

@Composable
fun PerchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = PerchColors.Muted) },
        singleLine = true,
        isError = isError,
        shape = RoundedCornerShape(12.dp),
        colors = perchFieldColors()
    )
}
