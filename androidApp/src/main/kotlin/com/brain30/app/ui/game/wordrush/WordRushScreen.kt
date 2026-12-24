package com.brain30.app.ui.game.wordrush

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brain30.app.game.wordrush.LetterTile
import com.brain30.app.game.wordrush.WordRushState
import com.brain30.app.game.wordrush.WordRushStatus

@Composable
fun WordRushScreen(
    viewModel: WordRushViewModel,
    onGameFinished: (score: Int, correctWords: Int) -> Unit = { _, _ -> },
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (state.status) {
            WordRushStatus.FINISHED -> {
                WordRushResultContent(
                    state = state,
                    onContinueClick = {
                        onGameFinished(state.score, state.correctWordsCount)
                    }
                )
            }
            else -> {
                WordRushPlayingContent(
                    state = state,
                    onLetterSelect = { tile -> viewModel.selectAvailableLetter(tile) },
                    onLetterRemove = { tile -> viewModel.removeSelectedLetter(tile) },
                    onShuffle = { viewModel.shuffleAvailableLetters() },
                    onClear = { viewModel.clearSelectedLetters() },
                    onBackClick = onBackClick
                )
            }
        }
    }
}

@Composable
private fun WordRushPlayingContent(
    state: WordRushState,
    onLetterSelect: (LetterTile) -> Unit,
    onLetterRemove: (LetterTile) -> Unit,
    onShuffle: () -> Unit,
    onClear: () -> Unit,
    onBackClick: () -> Unit
) {
    val currentItem = state.currentItem
    val targetLength = currentItem?.targetWord?.length ?: 5
    val progress = if (state.totalWords > 0) {
        (state.currentWordIndex + 1).toFloat() / state.totalWords.toFloat()
    } else 0f

    // Dynamic responsive tile scaling based on word length
    val tileSize = when {
        targetLength <= 5 -> 50.dp
        targetLength == 6 -> 42.dp
        targetLength == 7 -> 36.dp
        else -> 32.dp
    }
    val fontSize = when {
        targetLength <= 5 -> 22.sp
        targetLength == 6 -> 18.sp
        else -> 15.sp
    }
    val tileSpacing = when {
        targetLength <= 5 -> 8.dp
        targetLength <= 7 -> 5.dp
        else -> 3.dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBackClick,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("✕ Çık")
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "⭐ ${state.score} Puan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                val mins = state.timeElapsedSeconds / 60
                val secs = state.timeElapsedSeconds % 60
                val timeStr = String.format("%02d:%02d", mins, secs)
                Text(
                    text = "⏱️ $timeStr",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Kelime ${state.currentWordIndex + 1} / ${state.totalWords}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Text(
                text = "🔤 WordRush",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Category Hint Card
        if (currentItem != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 Kategori: ${currentItem.hintCategory}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Answer Slots (Placed Letters) - Dynamically Scaled
        Row(
            horizontalArrangement = Arrangement.spacedBy(tileSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until targetLength) {
                val tile = state.selectedLetters.getOrNull(i)
                val isWrong = state.isWrongAttempt

                val slotColor = when {
                    isWrong -> Color(0xFFB71C1C)
                    tile != null -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                }

                val borderColor = when {
                    isWrong -> Color(0xFFE57373)
                    tile != null -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                }

                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(slotColor)
                        .border(2.dp, borderColor, RoundedCornerShape(10.dp))
                        .clickable(enabled = tile != null) {
                            if (tile != null) onLetterRemove(tile)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (tile != null) {
                        Text(
                            text = "${tile.char}",
                            fontSize = fontSize,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Scrambled Letter Tiles Pool - Dynamically Scaled
        Text(
            text = "Harflere dokunarak kelimeyi oluştur:",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(tileSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            state.availableLetters.forEach { tile ->
                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                        .clickable { onLetterSelect(tile) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${tile.char}",
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Actions: Shuffle & Clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = onShuffle,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Text("🔀 Karıştır", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onClear,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.height(44.dp)
            ) {
                Text("🗑️ Temizle", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WordRushResultContent(
    state: WordRushState,
    onContinueClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎉 Süper!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "WordRush Oyunu Tamamlandı",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "Skor", value = "${state.score}")
                StatItem(label = "Kelime", value = "${state.correctWordsCount} / ${state.totalWords}")
                val mins = state.timeElapsedSeconds / 60
                val secs = state.timeElapsedSeconds % 60
                StatItem(label = "Süre", value = String.format("%02d:%02d", mins, secs))
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Devam Et ➔",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}
