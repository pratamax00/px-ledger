package com.pratamax.pxledger.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline icons per PX Suite ANDROID-ENGINEERING.md (no material-icons-extended).
 *
 * Satu gaya untuk semua: kanvas 24x24, garis 1.8, ujung & sambungan membulat, tanpa isian.
 * Jangan campur dengan `Icons.Filled.*` di layar — bentuk filled dan stroke terlihat beda.
 */
object PxIcons {

    private const val STROKE = 1.8f

    val Receipt: ImageVector by lazy {
        strokeIcon("Receipt") {
            strokePath {
                moveTo(6f, 3f)
                lineTo(18f, 3f)
                lineTo(18f, 21f)
                lineTo(15f, 19f)
                lineTo(12f, 21f)
                lineTo(9f, 19f)
                lineTo(6f, 21f)
                close()
                moveTo(9f, 8f)
                lineTo(15f, 8f)
                moveTo(9f, 12f)
                lineTo(15f, 12f)
                moveTo(9f, 16f)
                lineTo(12.5f, 16f)
            }
        }
    }

    val People: ImageVector by lazy {
        strokeIcon("People") {
            strokePath {
                moveTo(16f, 20f)
                verticalLineTo(18.5f)
                curveTo(16f, 16.6f, 14.4f, 15.2f, 12.5f, 15.2f)
                horizontalLineTo(6.5f)
                curveTo(4.6f, 15.2f, 3f, 16.6f, 3f, 18.5f)
                verticalLineTo(20f)
                moveTo(9.5f, 11.2f)
                curveTo(11.3f, 11.2f, 12.8f, 9.7f, 12.8f, 7.9f)
                curveTo(12.8f, 6.1f, 11.3f, 4.6f, 9.5f, 4.6f)
                curveTo(7.7f, 4.6f, 6.2f, 6.1f, 6.2f, 7.9f)
                curveTo(6.2f, 9.7f, 7.7f, 11.2f, 9.5f, 11.2f)
                close()
                moveTo(21f, 20f)
                verticalLineTo(18.5f)
                curveTo(21f, 16.9f, 20f, 15.6f, 18.4f, 15.3f)
                moveTo(15.6f, 4.8f)
                curveTo(17.2f, 5.2f, 18.4f, 6.5f, 18.4f, 7.9f)
                curveTo(18.4f, 9.3f, 17.2f, 10.6f, 15.6f, 11f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            strokePath {
                moveTo(12f, 15f)
                curveTo(13.7f, 15f, 15f, 13.7f, 15f, 12f)
                curveTo(15f, 10.3f, 13.7f, 9f, 12f, 9f)
                curveTo(10.3f, 9f, 9f, 10.3f, 9f, 12f)
                curveTo(9f, 13.7f, 10.3f, 15f, 12f, 15f)
                close()
                moveTo(12f, 3f)
                lineTo(12f, 5.2f)
                moveTo(12f, 18.8f)
                lineTo(12f, 21f)
                moveTo(3f, 12f)
                lineTo(5.2f, 12f)
                moveTo(18.8f, 12f)
                lineTo(21f, 12f)
                moveTo(5.6f, 5.6f)
                lineTo(7.2f, 7.2f)
                moveTo(16.8f, 16.8f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(16.8f, 7.2f)
                moveTo(7.2f, 16.8f)
                lineTo(5.6f, 18.4f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus") {
            strokePath {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("Edit") {
            strokePath {
                moveTo(4f, 20f)
                lineTo(4f, 16.5f)
                lineTo(15.5f, 5f)
                lineTo(19f, 8.5f)
                lineTo(7.5f, 20f)
                close()
                moveTo(13.5f, 7f)
                lineTo(17f, 10.5f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                moveTo(9.5f, 7f)
                verticalLineTo(4.8f)
                curveTo(9.5f, 4.4f, 9.9f, 4f, 10.3f, 4f)
                horizontalLineTo(13.7f)
                curveTo(14.1f, 4f, 14.5f, 4.4f, 14.5f, 4.8f)
                verticalLineTo(7f)
                moveTo(6.5f, 7f)
                lineTo(7.3f, 19.2f)
                curveTo(7.4f, 19.8f, 7.9f, 20.2f, 8.5f, 20.2f)
                horizontalLineTo(15.5f)
                curveTo(16.1f, 20.2f, 16.6f, 19.8f, 16.7f, 19.2f)
                lineTo(17.5f, 7f)
                moveTo(10.5f, 10.5f)
                verticalLineTo(16.5f)
                moveTo(13.5f, 10.5f)
                verticalLineTo(16.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            strokePath {
                moveTo(11f, 18f)
                curveTo(14.9f, 18f, 18f, 14.9f, 18f, 11f)
                curveTo(18f, 7.1f, 14.9f, 4f, 11f, 4f)
                curveTo(7.1f, 4f, 4f, 7.1f, 4f, 11f)
                curveTo(4f, 14.9f, 7.1f, 18f, 11f, 18f)
                close()
                moveTo(16f, 16f)
                lineTo(20.5f, 20.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            strokePath {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            strokePath {
                moveTo(20f, 12f)
                curveTo(20f, 16.4f, 16.4f, 20f, 12f, 20f)
                curveTo(7.6f, 20f, 4f, 16.4f, 4f, 12f)
                curveTo(4f, 7.6f, 7.6f, 4f, 12f, 4f)
                curveTo(15f, 4f, 17.5f, 5.1f, 19.2f, 6.9f)
                moveTo(20f, 3.5f)
                lineTo(20f, 7.5f)
                lineTo(16f, 7.5f)
            }
        }
    }

    val Chat: ImageVector by lazy {
        strokeIcon("Chat") {
            strokePath {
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
            strokePath {
                moveTo(3.5f, 7.5f)
                curveTo(3.5f, 6.4f, 4.4f, 5.5f, 5.5f, 5.5f)
                horizontalLineTo(18.5f)
                curveTo(19.6f, 5.5f, 20.5f, 6.4f, 20.5f, 7.5f)
                verticalLineTo(16.5f)
                curveTo(20.5f, 17.6f, 19.6f, 18.5f, 18.5f, 18.5f)
                horizontalLineTo(5.5f)
                curveTo(4.4f, 18.5f, 3.5f, 17.6f, 3.5f, 16.5f)
                close()
                moveTo(20.5f, 11f)
                horizontalLineTo(15.5f)
                curveTo(14.4f, 11f, 13.5f, 11.9f, 13.5f, 13f)
                curveTo(13.5f, 14.1f, 14.4f, 15f, 15.5f, 15f)
                horizontalLineTo(20.5f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            strokePath {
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
            strokePath {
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
            strokePath {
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

    val History: ImageVector by lazy {
        strokeIcon("History") {
            strokePath {
                moveTo(12f, 20f)
                curveTo(16.4f, 20f, 20f, 16.4f, 20f, 12f)
                curveTo(20f, 7.6f, 16.4f, 4f, 12f, 4f)
                curveTo(8.5f, 4f, 5.5f, 6.3f, 4.4f, 9.5f)
                moveTo(4f, 5.5f)
                lineTo(4.4f, 9.5f)
                lineTo(8.4f, 9.1f)
                moveTo(12f, 8f)
                verticalLineTo(12.2f)
                lineTo(15f, 14f)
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

    private fun ImageVector.Builder.strokePath(block: PathBuilder.() -> Unit) {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }
}
