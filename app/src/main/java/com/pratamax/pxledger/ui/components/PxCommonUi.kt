package com.pratamax.pxledger.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.updater.ReleaseInfo
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxStr

@Composable
fun PxMonogramCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 62f
        val sy = size.height / 44f
        fun px(x: Float) = (x - 23f) * sx
        fun py(y: Float) = (y - 32f) * sy

        val pPath = Path().apply {
            fillType = PathFillType.EvenOdd
            moveTo(px(24f), py(33f))
            lineTo(px(44f), py(33f))
            cubicTo(px(51.5f), py(33f), px(55f), py(37.5f), px(55f), py(44.5f))
            cubicTo(px(55f), py(51.5f), px(51.5f), py(56f), px(44f), py(56f))
            lineTo(px(33f), py(56f))
            lineTo(px(33f), py(75f))
            lineTo(px(24f), py(75f))
            close()

            moveTo(px(33f), py(40.5f))
            lineTo(px(42.5f), py(40.5f))
            cubicTo(px(45.5f), py(40.5f), px(46.8f), py(42f), px(46.8f), py(44.5f))
            cubicTo(px(46.8f), py(47f), px(45.5f), py(48.5f), px(42.5f), py(48.5f))
            lineTo(px(33f), py(48.5f))
            close()
        }
        val xMain = Path().apply {
            moveTo(px(55f), py(33f))
            lineTo(px(64.5f), py(33f))
            lineTo(px(84f), py(75f))
            lineTo(px(74.5f), py(75f))
            close()
        }
        val xTopWing = Path().apply {
            moveTo(px(74.5f), py(33f))
            lineTo(px(84f), py(33f))
            lineTo(px(75.8f), py(50.6f))
            lineTo(px(71.1f), py(40.3f))
            close()
        }
        val xBotWing = Path().apply {
            moveTo(px(63.2f), py(57.4f))
            lineTo(px(67.9f), py(67.7f))
            lineTo(px(64.5f), py(75f))
            lineTo(px(55f), py(75f))
            close()
        }
        drawPath(pPath, color = Color.White)
        drawPath(xMain, color = Color.White)
        drawPath(xTopWing, color = Color(0xFFD4D4D8))
        drawPath(xBotWing, color = Color(0xFFD4D4D8))
    }
}

/**
 * 1:1 Compact Header Logo per PX Suite BRAND-GUIDELINES.md (42dp x 42dp, radius 11dp).
 *
 * Proporsi & posisi disamakan persis dengan `ic_launcher_foreground.xml` dan `PxSplashLogo`:
 * bingkai tipis di dalam kotak hitam, monogram PX di atas, wordmark `LEDGER` di bawah.
 */
@Composable
fun PxCompactLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PxMonogramCanvas(modifier = Modifier.size(width = 24.dp, height = 16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "LEDGER",
                fontSize = 5.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                lineHeight = 6.sp,
                color = Color(0xFFD4D4D8)
            )
        }
    }
}

/**
 * 1:1 Splash / Login Brand Box per PX Suite BRAND-GUIDELINES.md (92dp x 92dp, radius 22dp).
 */
@Composable
fun PxSplashLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Black)
            .border(1.2.dp, Color(0xFF262626), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PxMonogramCanvas(modifier = Modifier.size(width = 56.dp, height = 40.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "LEDGER",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.6.sp,
                color = Color(0xFFD4D4D8)
            )
        }
    }
}

@Composable
fun PxSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PxColors.Background),
        contentAlignment = Alignment.Center
    ) {
        PxSplashLogo()
    }
}

/**
 * In-flow update banner placed below header (never overlapping title/search/actions).
 */
@Composable
fun FloatingUpdateBanner(
    release: ReleaseInfo,
    isDownloading: Boolean,
    progress: Float,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = PxColors.SurfaceElevated,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${PxStr.updateAvailable} ${release.tagName}",
                        color = PxColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (release.changelog.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = release.changelog,
                            color = PxColors.TextSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!isDownloading) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = PxIcons.Close,
                            contentDescription = null,
                            tint = PxColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isDownloading) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PxColors.RunningGreen,
                    trackColor = PxColors.Border
                )
            } else if (!release.apkDownloadUrl.isNullOrBlank()) {
                Button(
                    onClick = onDownload,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.Primary,
                        contentColor = PxColors.OnPrimary
                    ),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = PxIcons.Download,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(PxStr.updateDownload, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}