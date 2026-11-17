package com.example.chess.model

import androidx.compose.runtime.mutableStateListOf

enum class GameStatus {
    IN_PROGRESS, WHITE_WINS, BLACK_WINS, DRAW
}

class GameState {
    var currentTurn: PieceColor = PieceColor.WHITE
    var status: GameStatus = GameStatus.IN_PROGRESS

    val countWhitePieces = mutableStateListOf<ChessPiece>()
    val countBlackPieces = mutableStateListOf<ChessPiece>()

    var enPassantTarget: Pair<Int, Int>? = null

    var promotionTarget: Pair<Int, Int>? = null

    fun switchTurn() {
        currentTurn = if (currentTurn == PieceColor.WHITE) PieceColor.BLACK else PieceColor.WHITE
    }

    fun addCountPiece(piece: ChessPiece) {
        if (piece.color == PieceColor.WHITE) {
            countWhitePieces.add(piece)
        } else {
            countBlackPieces.add(piece)
        }
    }
}