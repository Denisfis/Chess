package com.example.chess.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.chess.R

@Composable
fun WoodScreen(content: @Composable BoxScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_wood),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            content = content
        )
    }
}

@Composable
fun AssetButton(
    imageRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 250.dp
) {
    val painter = painterResource(imageRes)
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier
            .width(width)
            .aspectRatio(imageRatio(painter.intrinsicSize.width, painter.intrinsicSize.height))
            .clickable(onClick = onClick),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun FittedImage(
    imageRes: Int,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    width: Dp? = null,
    contentDescription: String? = null
) {
    val painter = painterResource(imageRes)
    val ratio = imageRatio(painter.intrinsicSize.width, painter.intrinsicSize.height)
    val sized = when {
        width != null -> Modifier.width(width).aspectRatio(ratio)
        height != null -> Modifier.height(height).aspectRatio(ratio)
        else -> Modifier.aspectRatio(ratio)
    }
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier.then(sized),
        contentScale = ContentScale.Fit
    )
}

private fun imageRatio(width: Float, height: Float): Float {
    return if (width.isFinite() && height.isFinite() && height > 0f) width / height else 1f
}
