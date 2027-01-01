package com.nekozefix.ui

import com.nekozefix.types.SkeletonGuide
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * PostureOverlayView の幾何計算（normalizePoint / AspectFit 補正）をテストする。
 * 表示専用ロジックであり、判定ロジックを持たない（SPEC-mod-ui-07, SPEC-mod-ui-10）。
 */
class PostureOverlayGeometryTest {

    private val guide = SkeletonGuide(
        leftEar = floatArrayOf(50.0f, 40.0f),
        rightEar = floatArrayOf(60.0f, 40.0f),
        leftShoulder = floatArrayOf(40.0f, 50.0f),
        rightShoulder = floatArrayOf(60.0f, 50.0f),
        referenceLine = floatArrayOf(40.0f, 50.0f, 60.0f, 50.0f),
        nearSideLine = floatArrayOf(40.0f, 50.0f, 50.0f, 40.0f),
        slouchAngleDegrees = 10.0f,
        earShoulderDistance = 15.0f,
    )

    @Test
    fun testAspectFitScales_ViewWiderThanBuffer_ScalesXDown() {
        // viewAR=2.0 > imageAR=1.333 → scaleX = imageAR/viewAR, scaleY = 1.0
        val (sx, sy) = PostureOverlayGeometry.aspectFitScales(imageAR = 4.0f / 3.0f, viewAR = 2.0f)
        assertEquals((4.0f / 3.0f) / 2.0f, sx, 1e-4f)
        assertEquals(1.0f, sy, 1e-4f)
    }

    @Test
    fun testAspectFitScales_ViewTallerThanBuffer_ScalesYDown() {
        // viewAR=0.5 < imageAR=1.333 → scaleX = 1.0, scaleY = viewAR/imageAR
        val (sx, sy) = PostureOverlayGeometry.aspectFitScales(imageAR = 4.0f / 3.0f, viewAR = 0.5f)
        assertEquals(1.0f, sx, 1e-4f)
        assertEquals(0.5f / (4.0f / 3.0f), sy, 1e-4f)
    }

    @Test
    fun testAspectFitScales_EqualAspect_NoScale() {
        val (sx, sy) = PostureOverlayGeometry.aspectFitScales(imageAR = 4.0f / 3.0f, viewAR = 4.0f / 3.0f)
        assertEquals(1.0f, sx, 1e-4f)
        assertEquals(1.0f, sy, 1e-4f)
    }

    @Test
    fun testNormalizePoint_CenterStaysCenter() {
        // 正方形ビュー（100x100）で (50,50) はピクセル (50,50)
        val p = PostureOverlayGeometry.normalizePoint(
            x = 50.0f, y = 50.0f,
            imageAR = 1.0f, viewAR = 1.0f,
            sizeW = 100.0f, sizeH = 100.0f,
        )
        assertEquals(50.0f, p.first, 1e-4f)
        assertEquals(50.0f, p.second, 1e-4f)
    }

    @Test
    fun testNormalizePoint_RotateClockwise90Degree() {
        // 90度時計回り回転ずれ補正：(x, y) → (y, 1-x)
        // imageAR=1.0, viewAR=1.0 の場合 sx=sy=1.0
        // x=0, y=0 → transposedX=0, transposedY=1 → pixel=(0, 100)
        val p1 = PostureOverlayGeometry.normalizePoint(
            x = 0.0f, y = 0.0f,
            imageAR = 1.0f, viewAR = 1.0f,
            sizeW = 100.0f, sizeH = 100.0f,
        )
        assertEquals(0.0f, p1.first, 1e-4f)
        assertEquals(100.0f, p1.second, 1e-4f)

        // x=100, y=100 → transposedX=1, transposedY=0 → pixel=(100, 0)
        val p2 = PostureOverlayGeometry.normalizePoint(
            x = 100.0f, y = 100.0f,
            imageAR = 1.0f, viewAR = 1.0f,
            sizeW = 100.0f, sizeH = 100.0f,
        )
        assertEquals(100.0f, p2.first, 1e-4f)
        assertEquals(0.0f, p2.second, 1e-4f)

        // x=50, y=50 → transposedX=0.5, transposedY=0.5 → pixel=(50, 50)
        val p3 = PostureOverlayGeometry.normalizePoint(
            x = 50.0f, y = 50.0f,
            imageAR = 1.0f, viewAR = 1.0f,
            sizeW = 100.0f, sizeH = 100.0f,
        )
        assertEquals(50.0f, p3.first, 1e-4f)
        assertEquals(50.0f, p3.second, 1e-4f)
    }

    @Test
    fun testNormalizePoint_AspectFitScalesWithOffset() {
        // ビューが横長（200x100, viewAR=2.0）、画像が 4:3（imageAR=1.333）
        // iOS 原典の normalizePoint に準拠：
        // sx = 1.333/2.0 = 0.6667, sy = 1.0
        // visionX = 0.5, visionY = 0.5
        // normX = 0.5 * 0.6667 + (1-0.6667)/2 = 0.5, normY = 0.5
        // pixelX = 0.5 * 200 = 100, pixelY = 0.5 * 100 = 50
        val p = PostureOverlayGeometry.normalizePoint(
            x = 50.0f, y = 50.0f,
            imageAR = 4.0f / 3.0f, viewAR = 2.0f,
            sizeW = 200.0f, sizeH = 100.0f,
        )
        assertEquals(100.0f, p.first, 0.01f)
        assertEquals(50.0f, p.second, 1e-4f)
    }

    @Test
    fun testSkeletonGuide_HasRequiredFields() {
        assertEquals(50.0f, guide.leftEar?.get(0))
        assertEquals(40.0f, guide.leftEar?.get(1))
        assertEquals(10.0f, guide.slouchAngleDegrees)
        assertEquals(15.0f, guide.earShoulderDistance)
    }
}
