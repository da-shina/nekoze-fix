package com.nekozefix

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test: Android デバイス/エミュレータ上でのみ実行される。
 * アプリケーションID(パッケージ名)の配線確認として残す最小のスモークテスト。
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        assertEquals("com.nekozefix", appContext.packageName)
    }
}
