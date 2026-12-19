package com.nekozefix.ui

import com.nekozefix.types.DisplayedPosture

/// 姿勢オーバーレイビュー。
/// カメラプレビューの上に肩・耳・近側ライン・基準線・角度・距離ガイドを描画する。
/// 表示専用で判定ロジックを持たない（Domain 層の PostureAnalyzer への参照を持たない）。
class PostureOverlayView {

    /** 描画モード。 */
    enum class Mode {
        REFERENCE, CURRENT
    }

    /** 現在の表示モード。 */
    var mode: Mode = Mode.CURRENT
        private set

    /** 現在の姿勢評決。 */
    var posture: DisplayedPosture = DisplayedPosture.NOT_DETECTED
        private set

    /** 骨格ガイドデータ（キャリブレーション時の基準線と現在のキーポイント位置）。 */
    data class SkeletonGuide(
        /** 左耳の正規化座標 (0-100)。 */
        val leftEar: FloatArray? = null,
        /** 右耳の正規化座標 (0-100)。 */
        val rightEar: FloatArray? = null,
        /** 左肩の正規化座標 (0-100)。 */
        val leftShoulder: FloatArray? = null,
        /** 右肩の正規化座標 (0-100)。 */
        val rightShoulder: FloatArray? = null,
        /** 基準線（キャリブレーション時の肩ライン）。2 点 [(x1,y1),(x2,y2)]。 */
        val referenceLine: FloatArray? = null,
        /** 近側ライン（耳-肩）。2 点 [(x1,y1),(x2,y2)]。 */
        val nearSideLine: FloatArray? = null,
        /** 猫背判定角度（度）。 */
        val slouchAngleDegrees: Float? = null,
        /** 耳-肩距離。 */
        val earShoulderDistance: Float? = null,
    )

    /** 現在の骨格ガイドデータ。 */
    var skeletonGuide: SkeletonGuide = SkeletonGuide()
        private set

    /** オーバーレイを描画モードに設定する。 */
    fun setMode(newMode: Mode) {
        mode = newMode
    }

    /** 姿勢評決を更新して再描画をトリガーする。 */
    fun updatePosture(newPosture: DisplayedPosture) {
        posture = newPosture
    }

    /** 骨格ガイドデータを更新する。 */
    fun updateSkeletonGuide(guide: SkeletonGuide) {
        skeletonGuide = guide
    }

    /** 正規化座標（0-100）を画面ピクセルに変換する（AspectFit 補正適用）。 */
    fun normalizePoint(x: Float, y: Float, screenWidth: Int, screenHeight: Int): FloatArray {
        // AspectFit: カメラ映像のアスペクト比を維持して画面にフィットさせる。
        val viewAspect = screenWidth.toFloat() / screenHeight
        val bufferAspect = 4.0f / 3.0f // VGA640x480 プリセットのアスペクト比

        val scaleX: Float
        val scaleY: Float
        val offsetX: Float
        val offsetY: Float

        if (viewAspect > bufferAspect) {
            // 画面が広い: 高さいっぱいに表示し、左右にレターボックス
            scaleY = screenHeight.toFloat() / 100.0f
            scaleX = scaleY * bufferAspect / viewAspect
            offsetX = (screenWidth - (100.0f * scaleX * viewAspect / bufferAspect)) / 2.0f
            offsetY = 0.0f
        } else {
            // 画面が高い: 幅いっぱいに表示し、上下にレターボックス
            scaleX = screenWidth.toFloat() / 100.0f
            scaleY = scaleX * viewAspect / bufferAspect
            offsetX = 0.0f
            offsetY = (screenHeight - (100.0f * scaleY / viewAspect * bufferAspect)) / 2.0f
        }

        return floatArrayOf(
            x * scaleX + offsetX,
            y * scaleY + offsetY,
        )
    }
}
