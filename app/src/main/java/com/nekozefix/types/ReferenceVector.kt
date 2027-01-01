package com.nekozefix.types

/// 重力基準ベクトルと、肩ライン・画像垂直の代替基準を保持する値オブジェクト。
/// BR1.9: 全配列は正確に 3 要素を持つ。
data class ReferenceVector(
    val id: String,
    val gravity: FloatArray,
    val shoulderLine: FloatArray,
    val imageVertical: FloatArray
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(gravity.size == 3) {
            "gravity must have exactly 3 elements, got ${gravity.size}"
        }
        require(shoulderLine.size == 3) {
            "shoulderLine must have exactly 3 elements, got ${shoulderLine.size}"
        }
        require(imageVertical.size == 3) {
            "imageVertical must have exactly 3 elements, got ${imageVertical.size}"
        }
    }
}
