package com.nekozefix.ui

/// アイドルフェーズのスプラッシュ画面 (FR1.1)。
/// 「Calibration 開始」ボタンを持ち、タップ時に onStart コールバックを通知する。
class SplashView {

    /** 開始ボタンのデータテストID (テストオートメーション用)。 */
    val startButtonDataTestId = "btn-start-calibration"

    /** 開始ボタンタップ時に呼ばれるコールバック。未設定でも例外にならない。 */
    var onStart: (() -> Unit)? = null

    /** 開始ボタンがタップされた。 */
    fun onStartClicked() {
        onStart?.invoke()
    }
}
