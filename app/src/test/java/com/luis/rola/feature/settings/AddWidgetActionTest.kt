package com.luis.rola.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AddWidgetActionTest {

    @Test
    fun `con widget no pide otro, sin soporte da los pasos y si no lo pide`() {
        assertEquals(AddWidgetAction.ALREADY, addWidgetAction(hasWidget = true, pinSupported = true))
        assertEquals(AddWidgetAction.ALREADY, addWidgetAction(hasWidget = true, pinSupported = false))
        assertEquals(AddWidgetAction.STEPS, addWidgetAction(hasWidget = false, pinSupported = false))
        assertEquals(AddWidgetAction.PIN, addWidgetAction(hasWidget = false, pinSupported = true))
    }
}
