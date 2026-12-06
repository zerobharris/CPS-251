package com.example.slidingnumbers

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlidingNumbersScreen(
    viewModel: NumbersViewModel = viewModel()
) {

    val numbers = viewModel.numbers
    val moves = viewModel.moves
    val isSolved = viewModel.isSolved

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Sliding Number Puzzle")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) {
        innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isSolved) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Puzzle Solved!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "You solved it in $moves moves!",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                StatCard(
                    label = "Moves",
                    value = moves.toString()
                )

                Spacer(modifier = Modifier.width(32.dp))

                StatCard(
                    label = "Status",
                    value = if (isSolved) "Solved!" else "Playing"
                )
            }

            Button(
                onClick = {
                    viewModel.newPuzzle()
                },
                modifier = Modifier.fillMaxWidth(0.6f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "New Puzzle",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.size(320.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                userScrollEnabled = false
            ) {
                itemsIndexed(numbers) { index, number ->

                    NumberTile(
                        number = number,
                        index = index,
                        numbers = numbers,
                        onMove = {
                            viewModel.moveTile(index)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NumberTile(
    number: Int,
    index: Int,
    numbers: List<Int>,
    onMove: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false)}

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val titleScale by animateFloatAsState(
        targetValue = if (isDragging) 0.9f else 1f,
        label = "Tile Scale"
    )

    if (number == 0) {
        Box(
            modifier = Modifier.size(90.dp)
        )
    } else {

        Card(
            modifier = Modifier
                .size(90.dp)
                .graphicsLayer {
                    scaleX = titleScale
                    scaleY = titleScale
                }
                .pointerInput(index, numbers) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragX = 0f
                            dragY = 0f
                        },

                        onDrag = { change, dragAmount ->
                            change.consume()

                            dragX += dragAmount.x
                            dragY += dragAmount.y
                        },

                        onDragEnd = {
                            val emptyPosition = numbers.indexOf(0)

                            val row = index / 3
                            val col = index % 3

                            val emptyRow = emptyPosition / 3
                            val emptyCol = emptyPosition % 3

                            val movedTowardEmpty = when {
                                emptyRow == row && emptyCol < col ->
                                    dragX < -20f

                                emptyRow == row && emptyCol > col ->
                                    dragX > 20f

                                emptyCol == col && emptyRow < row ->
                                    dragY < -20f

                                emptyCol == col && emptyRow > row ->
                                    dragY > 20f

                                else -> false
                            }

                            if (movedTowardEmpty) {
                                onMove()
                            }
                            isDragging = false
                        },

                        onDragCancel = {
                            isDragging = false
                        }
                    )
                },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3F2FD)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isDragging) 2.dp else 6.dp
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String
) {

    Card(
        modifier = Modifier.width(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}