package com.evolve.twiin.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KeyboardScreen(
    viewModel: KeyboardViewModel,
    onKeyPress: (Key) -> Unit,
    onTextInput: (String) -> Unit,
    onSuggestionClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E))
            .padding(8.dp)
    ) {
        // AI Suggestions Row
        if (uiState.suggestions.isNotEmpty() || uiState.isLoading) {
            SuggestionsRow(
                suggestions = uiState.suggestions,
                isLoading = uiState.isLoading,
                onSuggestionClick = onSuggestionClick,
                onSmartReplyClick = { viewModel.generateSmartReply() }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Keyboard Layout
        QwertyKeyboard(onKeyPress = onKeyPress)
    }
}

@Composable
fun SuggestionsRow(
    suggestions: List<String>,
    isLoading: Boolean,
    onSuggestionClick: (String) -> Unit,
    onSmartReplyClick: () -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Smart Reply Button
        item {
            SuggestionChip(
                text = "✨ Smart Reply",
                onClick = onSmartReplyClick,
                isSpecial = true
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFF00D9FF)
                    )
                }
            }
        } else {
            items(suggestions) { suggestion ->
                SuggestionChip(
                    text = suggestion,
                    onClick = { onSuggestionClick(suggestion) }
                )
            }
        }
    }
}

@Composable
fun SuggestionChip(
    text: String,
    onClick: () -> Unit,
    isSpecial: Boolean = false
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (isSpecial) Color(0xFF00D9FF) else Color(0xFF2D2D2D)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            color = if (isSpecial) Color.Black else Color.White,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}

@Composable
fun QwertyKeyboard(onKeyPress: (Key) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: Q-P
        KeyRow(
            keys = "QWERTYUIOP".toList(),
            onKeyPress = onKeyPress
        )

        // Row 2: A-L
        KeyRow(
            keys = "ASDFGHJKL".toList(),
            onKeyPress = onKeyPress
        )

        // Row 3: Z-M with backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton(
                text = "⌫",
                modifier = Modifier.weight(1.5f),
                onClick = { onKeyPress(Key.Backspace) }
            )
            "ZXCVBNM".forEach { char ->
                KeyButton(
                    text = char.toString(),
                    modifier = Modifier.weight(1f),
                    onClick = { onKeyPress(Key.Character(char.lowercaseChar())) }
                )
            }
            KeyButton(
                text = "⏎",
                modifier = Modifier.weight(1.5f),
                onClick = { onKeyPress(Key.Enter) }
            )
        }

        // Row 4: Space and controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton(
                text = "123",
                modifier = Modifier.weight(1f),
                onClick = { /* Switch to numbers */ }
            )
            KeyButton(
                text = "Space",
                modifier = Modifier.weight(4f),
                onClick = { onKeyPress(Key.Space) }
            )
            KeyButton(
                text = "Done",
                modifier = Modifier.weight(1f),
                onClick = { onKeyPress(Key.Done) }
            )
        }
    }
}

@Composable
fun KeyRow(
    keys: List<Char>,
    onKeyPress: (Key) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { char ->
            KeyButton(
                text = char.toString(),
                modifier = Modifier.weight(1f),
                onClick = { onKeyPress(Key.Character(char.lowercaseChar())) }
            )
        }
    }
}

@Composable
fun KeyButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF3D3D3D)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}
