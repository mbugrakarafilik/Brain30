package com.brain30.app.ui.game.squarefill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.brain30.app.game.squarefill.CrosswordCell
import com.brain30.app.game.squarefill.SquareFillState
import com.brain30.app.game.squarefill.SquareFillStatus

@Composable
fun SquareFillScreen(
    viewModel: SquareFillViewModel,
    onGameFinished: (score: Int, totalWords: Int) -> Unit = { _, _ -> },
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (state.status) {
            SquareFillStatus.FINISHED -> {
                SquareFillResultContent(
                    state = state,
                    onContinueClick = {
                        onGameFinished(state.score, state.totalWords)
                    }
                )
            }
            else -> {
                SquareFillPlayingContent(
                    state = state,
                    onCellClick = { r, c -> viewModel.selectCell(r, c) },
                    onKeyPress = { char -> viewModel.inputLetter(char) },
                    onDeletePress = { viewModel.deleteLetter() },
                    onBackClick = onBackClick
                )
            }
        }
    }
}

@Composable
private fun SquareFillPlayingContent(
    state: SquareFillState,
    onCellClick: (Int, Int) -> Unit,
    onKeyPress: (Char) -> Unit,
    onDeletePress: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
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
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "✅ ${state.completedWordIds.size}/${state.totalWords} Kelime",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "🔲 Mini Kare Bulmaca (6 Kelime)",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Clue Banner
        if (state.activeClue != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = state.activeClue!!,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else {
            Text(
                text = "Boş karelere dokun ve kelimeleri tamamla!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interconnected Crossword Grid
        CrosswordGridView(
            grid = state.grid,
            selectedRow = state.selectedRow,
            selectedCol = state.selectedCol,
            onCellClick = onCellClick
        )

        Spacer(modifier = Modifier.weight(1f))

        // On-screen Turkish Keyboard
        TurkishKeyboard(
            onKeyPress = onKeyPress,
            onDeletePress = onDeletePress
        )
    }
}

@Composable
private fun CrosswordGridView(
    grid: List<List<CrosswordCell>>,
    selectedRow: Int?,
    selectedCol: Int?,
    onCellClick: (Int, Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            grid.forEachIndexed { r, rowList ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowList.forEachIndexed { c, cell ->
                        val isSelected = (selectedRow == r && selectedCol == c)
                        CrosswordCellBox(
                            cell = cell,
                            isSelected = isSelected,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            onClick = { onCellClick(r, c) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrosswordCellBox(
    cell: CrosswordCell,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (cell.isBlocked) {
        Box(modifier = modifier)
    } else {
        val backgroundColor = when {
            cell.isCorrectInWord -> Color(0xFF1B5E20).copy(alpha = 0.85f)
            cell.isWrongInWord -> Color(0xFFB71C1C).copy(alpha = 0.75f)
            cell.isPreFilled -> MaterialTheme.colorScheme.primaryContainer
            isSelected -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        }

        val borderColor = when {
            cell.isCorrectInWord -> Color(0xFF81C784)
            cell.isWrongInWord -> Color(0xFFE57373)
            isSelected -> MaterialTheme.colorScheme.secondary
            cell.isPreFilled -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        }

        val textColor = when {
            cell.isCorrectInWord -> Color.White
            cell.isWrongInWord -> Color.White
            cell.isPreFilled -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurface
        }

        Box(
            modifier = modifier
                .clip(RoundedCornerShape(6.dp))
                .background(backgroundColor)
                .border(if (isSelected || cell.isCorrectInWord || cell.isWrongInWord) 2.dp else 1.dp, borderColor, RoundedCornerShape(6.dp))
                .clickable(enabled = cell.isEditable) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            val charToShow = cell.displayChar
            if (charToShow != null) {
                Text(
                    text = "$charToShow",
                    fontSize = 16.sp,
                    fontWeight = if (cell.isPreFilled || cell.isCorrectInWord) FontWeight.Black else FontWeight.Bold,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TurkishKeyboard(
    onKeyPress: (Char) -> Unit,
    onDeletePress: () -> Unit
) {
    val row1 = listOf('A', 'B', 'C', 'Ç', 'D', 'E', 'F', 'G', 'Ğ', 'H')
    val row2 = listOf('I', 'İ', 'J', 'K', 'L', 'M', 'N', 'O', 'Ö', 'P')
    val row3 = listOf('R', 'S', 'Ş', 'T', 'U', 'Ü', 'V', 'Y', 'Z')

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            row1.forEach { char ->
                KeyButton(text = "$char", modifier = Modifier.weight(1f)) { onKeyPress(char) }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            row2.forEach { char ->
                KeyButton(text = "$char", modifier = Modifier.weight(1f)) { onKeyPress(char) }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            row3.forEach { char ->
                KeyButton(text = "$char", modifier = Modifier.weight(1f)) { onKeyPress(char) }
            }
            KeyButton(text = "⌫", modifier = Modifier.weight(1.5f), color = MaterialTheme.colorScheme.errorContainer) {
                onDeletePress()
            }
        }
    }
}

@Composable
private fun KeyButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = color,
        tonalElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SquareFillResultContent(
    state: SquareFillState,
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
                text = "🎉 Mükemmel!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Mini Kare Bulmaca Tamamlandı",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "Skor", value = "${state.score}")
                StatItem(label = "Kelime", value = "${state.totalWords} Kelime")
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
