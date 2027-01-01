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
import com.nekozefix.types.SkeletonGuide

/// 姿勢オーバーレイビュー (SPEC-mod-ui-07)。
/// カメラプレビューの上に肩・耳・近側ライン・基準線・角度・距離ガイドをドットとラインで描画する。
/// 表示専用で判定ロジックを持たない（Domain 層の PostureAnalyzer への参照を持たない）。
@Composable
fun PostureOverlayView(
    skeletonGuide: SkeletonGuide = SkeletonGuide(),
    mode: OverlayMode = OverlayMode.CURRENT,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current

    Canvas(
        modifier = modifier.fillMaxSize(),
    ) {
        val size = size
        val isReference = mode == OverlayMode.REFERENCE

        fun keypointColor(base: Color): Color =
            if (isReference) base.copy(alpha = 0.5f) else base

        fun normalizePoint(x: Float, y: Float): Pair<Float, Float> =
            PostureOverlayGeometry.normalizePoint(
                x = x, y = y,
                imageAR = skeletonGuide.imageAspectRatio,
                viewAR = size.width / size.height,
                sizeW = size.width, sizeH = size.height,
            )

        fun drawGuideLine(p1x: Float, p1y: Float, p2x: Float, p2y: Float, color: Color, strokeWidth: Float = 3f) {
            val p1 = normalizePoint(p1x, p1y)
            val p2 = normalizePoint(p2x, p2y)
            drawLine(
                color = color,
                strokeWidth = strokeWidth,
                start = Offset(p1.first, p1.second),
                end = Offset(p2.first, p2.second),
                cap = StrokeCap.Round,
            )
        }

        fun drawKeypoint(point: FloatArray?, color: Color) {
            point?.let { p ->
                val (px, py) = normalizePoint(p[0], p[1])
                drawCircle(
                    color = color,
                    radius = 8.dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }

        fun drawReferenceLine(x1: Float, y1: Float, x2: Float, y2: Float) {
            val color = if (isReference) Color.Gray else Color.Green
            drawGuideLine(x1, y1, x2, y2, color, strokeWidth = 4f)
        }

        fun drawDistanceGuide(shoulderX: Float, shoulderY: Float, earX: Float, earY: Float, distance: Float) {
            val dotColor = if (isReference) Color.Gray else Color.Cyan
            val (px, py) = normalizePoint(earX, earY)
            drawCircle(
                color = dotColor,
                radius = 6.dp.toPx(),
                center = Offset(px, py),
            )
        }

        // 基準線（肩ライン）: [x1, y1, x2, y2]
        if (mode == OverlayMode.REFERENCE || mode == OverlayMode.CURRENT) {
            skeletonGuide.referenceLine?.let { line ->
                if (line.size >= 4) {
                    drawReferenceLine(line[0], line[1], line[2], line[3])
                }
            }
        }

        // 耳・肩ドット
        drawKeypoint(skeletonGuide.leftEar, keypointColor(Color.Red))
        drawKeypoint(skeletonGuide.rightEar, keypointColor(Color.Red))
        drawKeypoint(skeletonGuide.leftShoulder, keypointColor(Color.Green))
        drawKeypoint(skeletonGuide.rightShoulder, keypointColor(Color.Green))

        // 近側ライン（耳-肩）: [x1, y1, x2, y2]
        if (mode == OverlayMode.CURRENT) {
            skeletonGuide.nearSideLine?.let { line ->
                if (line.size >= 4) {
                    drawGuideLine(line[0], line[1], line[2], line[3], Color.Blue)
                }
            }

            // 距離ガイド：耳-肩距離の上限ドット
            val dist = skeletonGuide.earShoulderDistance
            if (dist != null && dist > 0) {
                val nearEar = skeletonGuide.leftEar ?: skeletonGuide.rightEar
                val nearShoulder = skeletonGuide.leftShoulder ?: skeletonGuide.rightShoulder
                if (nearEar != null && nearShoulder != null) {
                    drawDistanceGuide(nearShoulder[0], nearShoulder[1], nearEar[0], nearEar[1], dist)
                }
            }
        }
    }
}

/// 表示モード。
enum class OverlayMode {
    REFERENCE, CURRENT
}

/// 現在の姿勢評決。
enum class OverlayPosture {
    GOOD, SLOUCH, NOT_DETECTED
}

/// オーバーレイ描画の純粋幾何計算（SPEC-mod-ui-10）。
/// Vision 正規化座標を AspectFit 補正で画面ピクセルに変換し、オーバーレイ幾何を単一化する。
object PostureOverlayGeometry {

    /** 画像アスペクト比とビューアスペクト比から AspectFit 補正係数を返す。 */
    fun aspectFitScales(imageAR: Float, viewAR: Float): Pair<Float, Float> =
        if (viewAR > imageAR) {
            imageAR / viewAR to 1.0f
        } else if (viewAR < imageAR) {
            1.0f to viewAR / imageAR
        } else {
            1.0f to 1.0f
        }

    /**
     * ML Kit 正規化座標 (0-100) を AspectFit 補正で画面ピクセルに変換する。
     * 戻り値は (pixelX, pixelY)。Preview と ImageAnalysis に同じ setTargetRotation を設定済みのため、
     * ML Kit 座標は既に画面向きに補正済み。90度時計回り回転ずれを補正するため、(x, y) → (y, 1-x) を適用する。
     */
    fun normalizePoint(
        x: Float,
        y: Float,
        imageAR: Float,
        viewAR: Float,
        sizeW: Float,
        sizeH: Float,
    ): Pair<Float, Float> {
        val (sx, sy) = aspectFitScales(imageAR, viewAR)
        // 0-100 スケール → 0-1 スケールに変換。90度時計回り回転ずれ補正：(x, y) → (y, 1-x)
        val transposedX = y / 100.0f
        val transposedY = 1.0f - x / 100.0f
        val pixelX = transposedX * sx + (1.0f - sx) / 2.0f
        val pixelY = transposedY * sy + (1.0f - sy) / 2.0f
        return Pair(pixelX * sizeW, pixelY * sizeH)
    }
}
