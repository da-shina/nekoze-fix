package com.nekozefix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.nekozefix.types.DisplayedPosture

/// 姿勢オーバーレイビュー (SPEC-mod-ui-07)。
/// カメラプレビューの上に肩・耳・近側ライン・基準線・角度・距離ガイドをドットとラインで描画する。
/// 表示専用で判定ロジックを持たない（Domain 層の PostureAnalyzer への参照を持たない）。
@Composable
fun PostureOverlayView(
    skeletonGuide: SkeletonGuide = SkeletonGuide(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current

    Canvas(
        modifier = modifier.fillMaxSize(),
    ) {
        val size = size
        val viewAspect = size.width / size.height
        val bufferAspect = 4.0f / 3.0f

        // AspectFit 補正を計算（normalizePoint と同じロジック）
        val scaleX: Float
        val scaleY: Float
        val offsetX: Float
        val offsetY: Float

        if (viewAspect > bufferAspect) {
            scaleY = size.height / 100.0f
            scaleX = scaleY * bufferAspect / viewAspect
            offsetX = (size.width - (100.0f * scaleX * viewAspect / bufferAspect)) / 2.0f
            offsetY = 0.0f
        } else {
            scaleX = size.width / 100.0f
            scaleY = scaleX * viewAspect / bufferAspect
            offsetX = 0.0f
            offsetY = (size.height - (100.0f * scaleY / viewAspect * bufferAspect)) / 2.0f
        }

        fun toPx(x: Float, y: Float): Offset {
            return Offset(
                x * scaleX + offsetX,
                y * scaleY + offsetY,
            )
        }

        fun drawKeypoint(point: FloatArray?, color: Color) {
            point?.let { p ->
                val offset = toPx(p[0], p[1])
                drawCircle(
                    color = color,
                    radius = 8.dp.toPx(),
                    center = offset,
                )
            }
        }

        fun drawGuideLine(p1x: Float, p1y: Float, p2x: Float, p2y: Float, color: Color, strokeWidth: Float = 3f) {
            drawLine(
                color = color,
                strokeWidth = strokeWidth,
                start = toPx(p1x, p1y),
                end = toPx(p2x, p2y),
                cap = StrokeCap.Round,
            )
        }

        // 基準線（肩ライン）: [x1, y1, x2, y2]
        skeletonGuide.referenceLine?.let { line ->
            if (line.size >= 4) {
                drawGuideLine(line[0], line[1], line[2], line[3], Color.Gray)
            }
        }

        // 耳・肩ドット
        drawKeypoint(skeletonGuide.leftEar, Color.Red)
        drawKeypoint(skeletonGuide.rightEar, Color.Red)
        drawKeypoint(skeletonGuide.leftShoulder, Color.Green)
        drawKeypoint(skeletonGuide.rightShoulder, Color.Green)

        // 近側ライン（耳-肩）: [x1, y1, x2, y2]
        skeletonGuide.nearSideLine?.let { line ->
            if (line.size >= 4) {
                drawGuideLine(line[0], line[1], line[2], line[3], Color.Blue)
            }
        }
    }
}

/// 骨格ガイドデータ（キャリブレーション時の基準線と現在のキーポイント位置）。
data class SkeletonGuide(
    /** 左耳の正規化座標 (0-100)。 */
    val leftEar: FloatArray? = null,
    /** 右耳の正規化座標 (0-100)。 */
    val rightEar: FloatArray? = null,
    /** 左肩の正規化座標 (0-100)。 */
    val leftShoulder: FloatArray? = null,
    /** 右肩の正規化座標 (0-100)。 */
    val rightShoulder: FloatArray? = null,
    /** 基準線（キャリブレーション時の肩ライン）。[x1, y1, x2, y2]。 */
    val referenceLine: FloatArray? = null,
    /** 近側ライン（耳-肩）。[x1, y1, x2, y2]。 */
    val nearSideLine: FloatArray? = null,
    /** 猫背判定角度（度）。 */
    val slouchAngleDegrees: Float? = null,
    /** 耳-肩距離。 */
    val earShoulderDistance: Float? = null,
)

/** 表示モード。 */
enum class OverlayMode {
    REFERENCE, CURRENT
}

/** 現在の姿勢評決。 */
enum class OverlayPosture {
    GOOD, SLOUCH, NOT_DETECTED
}
