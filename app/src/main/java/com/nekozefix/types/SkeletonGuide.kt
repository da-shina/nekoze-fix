package com.nekozefix.types

/// 骨格ガイドデータ（キャリブレーション時の基準線と現在のキーポイント位置）。
/// 座標は正規化座標 0-100 (x: 左→右, y: 上→下、ML Kit 由来)。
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
    /** 基準方向（画像座標系、y下向き）。[dx, dy]。原典の referenceVector 相当。 */
    val referenceUp: FloatArray? = null,
    /** 猫背判定角度（度）。 */
    val slouchAngleDegrees: Float? = null,
    /** 耳-肩距離（正規化座標単位）。 */
    val earShoulderDistance: Float? = null,
    /** プレビュー画像のアスペクト比（AspectFit 補正用）。 */
    val imageAspectRatio: Float = 4.0f / 3.0f,
)
