package com.example.chess.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.R
import com.example.chess.model.ChessBoard
import com.example.chess.model.ChessPiece
import com.example.chess.model.MoveHint
import com.example.chess.model.GameStatus
import com.example.chess.model.PieceColor
import com.example.chess.model.PieceType
import kotlinx.coroutines.delay

@Composable
fun GameScreen(timeMinutes: Int, onNavigateBack: () -> Unit) {
    val chessBoard = remember { ChessBoard() }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var whiteLeft by remember(timeMinutes) { mutableIntStateOf(timeMinutes * 60) }
    var blackLeft by remember(timeMinutes) { mutableIntStateOf(timeMinutes * 60) }
    var timedOut by remember { mutableStateOf(false) }
    val redraw = refreshTrigger

    LaunchedEffect(refreshTrigger) {
        if (chessBoard.gameState.status != GameStatus.IN_PROGRESS) return@LaunchedEffect
        if (chessBoard.gameState.promotionTarget != null) return@LaunchedEffect
        while (true) {
            delay(1000)
            if (chessBoard.gameState.currentTurn == PieceColor.WHITE) {
                if (whiteLeft <= 1) {
                    whiteLeft = 0
                    chessBoard.gameState.status = GameStatus.BLACK_WINS
                    timedOut = true
                    refreshTrigger++
                    return@LaunchedEffect
                }
                whiteLeft--
            } else {
                if (blackLeft <= 1) {
                    blackLeft = 0
                    chessBoard.gameState.status = GameStatus.WHITE_WINS
                    timedOut = true
                    refreshTrigger++
                    return@LaunchedEffect
                }
                blackLeft--
            }
        }
    }

    WoodScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerBar(
                pieces = chessBoard.gameState.countWhitePieces.toList(),
                timerRes = R.drawable.badge_timer_black,
                time = formatClock(blackLeft),
                redraw = redraw
            )
            Spacer(modifier = Modifier.height(6.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val side = minOf(maxWidth, maxHeight)
                BoardView(
                    chessBoard = chessBoard,
                    refreshTrigger = redraw,
                    onMove = { refreshTrigger++ },
                    modifier = Modifier.size(side)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            PlayerBar(
                pieces = chessBoard.gameState.countBlackPieces.toList(),
                timerRes = R.drawable.badge_timer_white,
                time = formatClock(whiteLeft),
                redraw = redraw
            )
            if (chessBoard.gameState.status == GameStatus.IN_PROGRESS) {
                Spacer(modifier = Modifier.height(8.dp))
                StatusPlaque(turn = chessBoard.gameState.currentTurn)
            }
            Spacer(modifier = Modifier.height(8.dp))
            AssetButton(
                imageRes = R.drawable.btn_back,
                contentDescription = "Back to Menu",
                onClick = onNavigateBack
            )
        }

        val finished = chessBoard.gameState.status != GameStatus.IN_PROGRESS
        if (finished && chessBoard.gameState.promotionTarget == null) {
            ResultDialog(
                status = chessBoard.gameState.status,
                timedOut = timedOut,
                onBack = onNavigateBack
            )
        }

        val promotionTarget = chessBoard.gameState.promotionTarget
        if (promotionTarget != null) {
            val (row, col) = promotionTarget
            val pawnColor = chessBoard.grid[row][col].piece?.color ?: PieceColor.WHITE
            PromotionDialog(
                pawnColor = pawnColor,
                onPieceSelected = { selectedType ->
                    chessBoard.promotePawn(selectedType)
                    refreshTrigger++
                }
            )
        }
    }
}

@Composable
private fun PlayerBar(pieces: List<ChessPiece>, timerRes: Int, time: String, redraw: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        CapturedTray(pieces = pieces, redraw = redraw)
        TimerBadge(imageRes = timerRes, label = time)
    }
}

@Composable
private fun TimerBadge(imageRes: Int, label: String) {
    Box(contentAlignment = Alignment.CenterEnd) {
        FittedImage(imageRes = imageRes, height = 70.dp)
        Text(
            text = label,
            color = Color(0xFF4A2E16),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(end = 36.dp)
        )
    }
}

@Composable
private fun CapturedTray(pieces: List<ChessPiece>, redraw: Int) {
    val shown = redraw
    Box(contentAlignment = Alignment.Center) {
        FittedImage(imageRes = R.drawable.panel_captured, height = 64.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            pieces.forEach { piece ->
                PieceImage(
                    type = piece.type,
                    color = piece.color,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        if (shown < 0) Spacer(Modifier.size(0.dp))
    }
}

@Composable
private fun StatusPlaque(turn: PieceColor) {
    val message = if (turn == PieceColor.WHITE) "WHITE" else "BLACK"
    Box(contentAlignment = Alignment.Center) {
        FittedImage(imageRes = R.drawable.badge_turn, height = 64.dp, contentDescription = message)
        Text(
            text = message,
            color = Color(0xFFF3D7A0),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 48.dp)
        )
    }
}

@Composable
fun BoardView(
    chessBoard: ChessBoard,
    refreshTrigger: Int,
    onMove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val hints = selectedCell?.let { (fromRow, fromCol) ->
        chessBoard.moveHints(fromRow, fromCol)
    }.orEmpty()
    val hintAt = hints.associateBy { it.row to it.col }

    Box(modifier = modifier.aspectRatio(1f)) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..7) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (col in 0..7) {
                        val redraw = refreshTrigger
                        val cell = chessBoard.grid[row][col]
                        val selected = selectedCell?.first == row && selectedCell?.second == col
                        val hint = hintAt[row to col]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    if (chessBoard.gameState.status != GameStatus.IN_PROGRESS) return@clickable
                                    if (chessBoard.gameState.promotionTarget != null) return@clickable

                                    if (selectedCell == null) {
                                        if (cell.piece != null && cell.piece!!.color == chessBoard.gameState.currentTurn) {
                                            selectedCell = Pair(row, col)
                                        }
                                    } else {
                                        val (fromRow, fromCol) = selectedCell!!
                                        if (cell.piece?.color == chessBoard.gameState.currentTurn &&
                                            !(fromRow == row && fromCol == col)
                                        ) {
                                            selectedCell = Pair(row, col)
                                            return@clickable
                                        }
                                        val success = chessBoard.movePiece(fromRow, fromCol, row, col)
                                        selectedCell = null
                                        if (success) onMove()
                                    }
                                },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Image(
                                painter = painterResource(
                                    if ((row + col) % 2 == 0) R.drawable.square_light else R.drawable.square_dark
                                ),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            val overlay = squareOverlay(selected, hint)
                            if (overlay != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(overlay)
                                )
                            }
                            if (redraw >= 0) {
                                cell.piece?.let { piece ->
                                    PieceImage(
                                        type = piece.type,
                                        color = piece.color,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 2.dp, vertical = 1.dp),
                                        alignment = Alignment.BottomCenter
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultDialog(status: GameStatus, timedOut: Boolean, onBack: () -> Unit) {
    val title = when (status) {
        GameStatus.WHITE_WINS -> "WHITE WINS"
        GameStatus.BLACK_WINS -> "BLACK WINS"
        GameStatus.DRAW -> "DRAW"
        GameStatus.IN_PROGRESS -> ""
    }
    val detail = when {
        status == GameStatus.DRAW -> "STALEMATE"
        timedOut -> "ON TIME"
        else -> "CHECKMATE"
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000)),
        contentAlignment = Alignment.Center
    ) {
        val dialogPainter = painterResource(R.drawable.dialog_panel)
        val dialogRatio = dialogPainter.intrinsicSize.width / dialogPainter.intrinsicSize.height
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(if (dialogRatio.isFinite() && dialogRatio > 0f) dialogRatio else 0.7f)
        ) {
            Image(
                painter = dialogPainter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = title,
                    color = Color(0xFF4A2E16),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = detail,
                    color = Color(0xFF4A2E16),
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp
                )
                AssetButton(
                    imageRes = R.drawable.btn_back,
                    contentDescription = "Back to Menu",
                    onClick = onBack,
                    width = 210.dp
                )
            }
        }
    }
}

@Composable
fun PromotionDialog(pawnColor: PieceColor, onPieceSelected: (PieceType) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000)),
        contentAlignment = Alignment.Center
    ) {
        val dialogPainter = painterResource(R.drawable.dialog_panel)
        val dialogRatio = dialogPainter.intrinsicSize.width / dialogPainter.intrinsicSize.height
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(if (dialogRatio.isFinite() && dialogRatio > 0f) dialogRatio else 0.7f)
        ) {
            Image(
                painter = dialogPainter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "Promote",
                    color = Color(0xFF4A2E16),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                listOf(
                    listOf(PieceType.QUEEN, PieceType.ROOK),
                    listOf(PieceType.BISHOP, PieceType.KNIGHT)
                ).forEach { rowTypes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowTypes.forEach { type ->
                            PieceImage(
                                type = type,
                                color = pawnColor,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clickable { onPieceSelected(type) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PieceImage(
    type: PieceType,
    color: PieceColor,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center
) {
    Image(
        painter = painterResource(pieceDrawable(type, color)),
        contentDescription = "${color.name} ${type.name}",
        modifier = modifier,
        contentScale = ContentScale.Fit,
        alignment = alignment
    )
}

private fun pieceDrawable(type: PieceType, color: PieceColor): Int {
    return when (color) {
        PieceColor.WHITE -> when (type) {
            PieceType.PAWN -> R.drawable.ic_white_pawn
            PieceType.ROOK -> R.drawable.ic_white_rook
            PieceType.KNIGHT -> R.drawable.ic_white_knight
            PieceType.BISHOP -> R.drawable.ic_white_bishop
            PieceType.QUEEN -> R.drawable.ic_white_queen
            PieceType.KING -> R.drawable.ic_white_king
        }
        PieceColor.BLACK -> when (type) {
            PieceType.PAWN -> R.drawable.ic_black_pawn
            PieceType.ROOK -> R.drawable.ic_black_rook
            PieceType.KNIGHT -> R.drawable.ic_black_knight
            PieceType.BISHOP -> R.drawable.ic_black_bishop
            PieceType.QUEEN -> R.drawable.ic_black_queen
            PieceType.KING -> R.drawable.ic_black_king
        }
    }
}

private fun squareOverlay(selected: Boolean, hint: MoveHint?): Color? {
    return when {
        selected -> Color(0x66FFE082)
        hint == null -> null
        hint.capture -> Color(0x99C62828)
        else -> Color(0x6643A047)
    }
}

private fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%d:%02d".format(safe / 60, safe % 60)
}
