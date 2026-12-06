package com.example.slidingnumbers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class NumbersViewModel : ViewModel() {
    var numbers by mutableStateOf(listOf(1, 2, 3, 4, 5, 6, 7, 8, 0))
        private set

    var moves by mutableStateOf(0)
        private set

    val isSolved: Boolean
        get() = numbers == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    init {
        newPuzzle()
    }

    fun newPuzzle() {
        numbers = generatePuzzle()
        moves = 0
    }

    private fun generatePuzzle(): List<Int> {
        val puzzle = mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
        var emptyPosition = 8
        var previousEmpty = -1

        repeat (150) {
            val possibleMoves = puzzle.indices.filter { index ->

                index != emptyPosition &&
                        index != previousEmpty &&
                        isAdjacent(index, emptyPosition)
            }

            val selectedPosition = possibleMoves.random()

            puzzle[emptyPosition] = puzzle[selectedPosition]
            puzzle[selectedPosition] = 0

            previousEmpty = emptyPosition
            emptyPosition = selectedPosition
        }

        if (puzzle == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) {
            return generatePuzzle()
        }
        return puzzle
    }

    private fun isAdjacent(position1: Int, position2: Int): Boolean {
        val row1 = position1 / 3
        val col1 = position1 % 3

        val row2 = position2 / 3
        val col2 = position2 % 3

        return kotlin.math.abs(row1 - row2) +
                kotlin.math.abs(col1 - col2) == 1
    }

    fun moveTile(position: Int) {
        val emptyPosition = numbers.indexOf(0)

        if (isSolved) return
        if (!isAdjacent(position, emptyPosition)) return

        val updateNumbers = numbers.toMutableList()

        updateNumbers[emptyPosition] = updateNumbers[position]
        updateNumbers[position] = 0

        numbers = updateNumbers

        moves++
    }
}