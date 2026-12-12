package com.pratamax.pxledger.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline icons per PX Suite ANDROID-ENGINEERING.md (no material-icons-extended).
 */
object PxIcons {

    val Receipt: ImageVector by lazy {
        strokeIcon("Receipt") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 3f)
                lineTo(19f, 3f)
                lineTo(19f, 21f)
                lineTo(16f, 19f)
                lineTo(14f, 21f)
                lineTo(12f, 19f)
                lineTo(10f, 21f)
                lineTo(8f, 19f)
                lineTo(5f, 21f)
                close()
                moveTo(8.5f, 8f)
                lineTo(15.5f, 8f)
                moveTo(8.5f, 12f)
                lineTo(15.5f, 12f)
                moveTo(8.5f, 16f)
                lineTo(12.5f, 16f)
            }
        }
    }

    val People: ImageVector by lazy {
        strokeIcon("People") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16f, 21f)
                verticalLineTo(19f)
                curveTo(16f, 16.8f, 14.2f, 15f, 12f, 15f)
                horizontalLineTo(6f)
                curveTo(3.8f, 15f, 2f, 16.8f, 2f, 19f)
                verticalLineTo(21f)
                moveTo(9f, 11f)
                curveTo(11.2f, 11f, 13f, 9.2f, 13f, 7f)
                curveTo(13f, 4.8f, 11.2f, 3f, 9f, 3f)
                curveTo(6.8f, 3f, 5f, 4.8f, 5f, 7f)
                curveTo(5f, 9.2f, 6.8f, 11f, 9f, 11f)
                close()
                moveTo(22f, 21f)
                verticalLineTo(19f)
                curveTo(22f, 17.2f, 20.8f, 15.7f, 19f, 15.2f)
                moveTo(16f, 3.2f)
                curveTo(17.8f, 3.7f, 19f, 5.2f, 19f, 7f)
                curveTo(19f, 8.8f, 17.8f, 10.3f, 16f, 10.8f)
            }
        }
    }

    val Chat: ImageVector by lazy {
        strokeIcon("Chat") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 11.5f)
                curveTo(21f, 16.2f, 17f, 20f, 12f, 20f)
                curveTo(10.5f, 20f, 9.1f, 19.6f, 7.9f, 19f)
                lineTo(3f, 20.5f)
                lineTo(4.5f, 15.8f)
                curveTo(3.6f, 14.5f, 3f, 13.1f, 3f, 11.5f)
                curveTo(3f, 6.8f, 7f, 3f, 12f, 3f)
                curveTo(17f, 3f, 21f, 6.8f, 21f, 11.5f)
                close()
            }
        }
    }

    val Wallet: ImageVector by lazy {
        strokeIcon("Wallet") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 7f)
                curveTo(3f, 5.9f, 3.9f, 5f, 5f, 5f)
                horizontalLineTo(19f)
                curveTo(20.1f, 5f, 21f, 5.9f, 21f, 7f)
                verticalLineTo(17f)
                curveTo(21f, 18.1f, 20.1f, 19f, 19f, 19f)
                horizontalLineTo(5f)
                curveTo(3.9f, 19f, 3f, 18.1f, 3f, 17f)
                close()
                moveTo(15f, 12f)
                horizontalLineTo(21f)
                moveTo(16.5f, 12f)
                horizontalLineTo(16.6f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                verticalLineTo(15f)
                moveTo(7f, 10f)
                lineTo(12f, 15f)
                lineTo(17f, 10f)
                moveTo(4f, 19f)
                horizontalLineTo(20f)
            }
        }
    }

    val Logout: ImageVector by lazy {
        strokeIcon("Logout") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                verticalLineTo(5f)
                curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
                horizontalLineTo(9f)
                moveTo(16f, 17f)
                lineTo(21f, 12f)
                lineTo(16f, 7f)
                moveTo(21f, 12f)
                horizontalLineTo(9f)
            }
        }
    }

    val Sort: ImageVector by lazy {
        strokeIcon("Sort") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4f)
                verticalLineTo(20f)
                moveTo(4f, 7f)
                lineTo(7f, 4f)
                lineTo(10f, 7f)
                moveTo(17f, 20f)
                verticalLineTo(4f)
                moveTo(14f, 17f)
                lineTo(17f, 20f)
                lineTo(20f, 17f)
            }
        }
    }

    private fun strokeIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
}
