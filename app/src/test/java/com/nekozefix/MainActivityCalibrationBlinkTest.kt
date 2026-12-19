package com.nekozefix

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * キャリブレーション画面のカメラ映像が一定時間おきに明滅する問題の回帰テスト。
 *
 * 原因: CalibrationScreen で key(refreshKey) が CameraPreview を包み、
 * かつ onPoseFrame がフレーム毎に onAction(refreshTick++) を呼んでいたため、
 * Compose がフレーム毎にサブツリーを破棄・再生成し、PreviewView の
 * サーフェス破棄と unbindAll+bindToLifecycle が繰り返されていた。
 *
 * Compose テスト基盤がないため、MainActivity.kt の結線契約を直接固定する:
 * - CameraPreview は key(refreshKey) ブロックの外にある
 * - CalibrationScreen の onPoseFrame ラムダは onAction() を呼ばない
 *   (画面更新は PoseFrameRouter.onUpdate 経由の間引き済み通知のみ)
 */
class MainActivityCalibrationBlinkTest {

    private fun mainActivitySource(): String {
        val candidates = listOf(
            File("src/main/java/com/nekozefix/MainActivity.kt"),
            File("app/src/main/java/com/nekozefix/MainActivity.kt"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("MainActivity.kt が見つかりません: ${candidates.map { it.absolutePath }}")
        return file.readText()
    }

    private fun calibrationScreenSource(src: String): String {
        val start = src.indexOf("private fun CalibrationScreen(")
        assertTrue(start >= 0, "CalibrationScreen が見つかりません")
        val end = src.indexOf("private fun MonitoringScreen(", start)
        return if (end >= 0) src.substring(start, end) else src.substring(start)
    }

    @Test
    fun testCalibrationScreen_CameraPreviewNotInsideRefreshKey_ボックス外() {
        val cal = calibrationScreenSource(mainActivitySource())
        val keyBlock = Regex("""key\(refreshKey\)\s*\{""").find(cal)
        if (keyBlock != null) {
            // key ブロックの範囲 (波括弧対応) を求め、その中に CameraPreview が無いことを確認する
            var depth = 0
            var blockEnd = -1
            for (i in keyBlock.range.first until cal.length) {
                when (cal[i]) {
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) {
                            blockEnd = i
                            break
                        }
                    }
                }
            }
            assertTrue(blockEnd > 0, "key(refreshKey) ブロックの終わりが特定できません")
            val inside = cal.substring(keyBlock.range.first, blockEnd)
            assertFalse(
                inside.contains("CameraPreview("),
                "CameraPreview は key(refreshKey) の中に入れてはいけない (フレーム毎に tick が進むと映像が明滅する)",
            )
        }
    }

    @Test
    fun testCalibrationScreen_OnPoseFrameDoesNotCallOnAction_フレーム毎tick防止() {
        val cal = calibrationScreenSource(mainActivitySource())
        val onPoseFrameLambda = Regex("""onPoseFrame\s*=\s*\{[^}]*\}""").find(cal)
        assertTrue(onPoseFrameLambda != null, "CalibrationScreen の onPoseFrame ラムダが見つかりません")
        assertFalse(
            onPoseFrameLambda!!.value.contains("onAction()"),
            "onPoseFrame はフレーム毎に onAction() を呼んではいけない (refreshTick が進み key が変わって映像が明滅する)。更新は PoseFrameRouter.onUpdate 経由にする",
        )
    }
}
