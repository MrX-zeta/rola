package com.luis.rola.feature.widget

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

// Medidas de Figma 112:3470.
class WidgetLayoutTest {

    @Test
    fun `completo achica la caratula al bajar el ancho`() {
        assertEquals(WidgetLayout(false, 122.dp), widgetLayout(360.dp, 150.dp))
        assertEquals(WidgetLayout(false, 86.dp), widgetLayout(280.dp, 150.dp))
        assertEquals(WidgetLayout(false, 122.dp), widgetLayout(400.dp, 223.dp))
    }

    @Test
    fun `mediano con caratula de 60 y 52`() {
        assertEquals(WidgetLayout(true, 60.dp), widgetLayout(360.dp, 84.dp))
        assertEquals(WidgetLayout(true, 52.dp), widgetLayout(280.dp, 84.dp))
    }

    @Test
    fun `muy angosto o bajo no pasa de los minimos`() {
        assertEquals(WidgetLayout(false, 56.dp), widgetLayout(200.dp, 150.dp))
        assertEquals(WidgetLayout(true, 44.dp), widgetLayout(200.dp, 50.dp))
    }

    @Test
    fun laTarjetaNoPasaDeDosFilas() {
        assertEquals(86.dp, altoTarjeta(86.dp))
        assertEquals(223.dp, altoTarjeta(223.dp))
        assertEquals(230.dp, altoTarjeta(335.dp))
    }
}
