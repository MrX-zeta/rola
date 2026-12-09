package com.luis.rola.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import com.luis.rola.core.designsystem.RolaMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaIlustracion
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.acento
import com.luis.rola.core.designsystem.elevado
import com.luis.rola.core.designsystem.pill
import com.luis.rola.core.designsystem.rememberEntradaMostrada
import com.luis.rola.core.designsystem.timeSmall

// Ilustraciones decorativas de la bienvenida (FR-019): formas del tema con las medidas de Figma, sin semántica.

/**
 * SCR-02 (22:301): tres portadas en abanico y el botón reproducir. Se encoge si no cabe en 340 × 300 dp.
 * Mientras es la vista [activa] las portadas salen de apiladas al abanico y el botón entra con rebote; al deslizar,
 * cada una se adelanta distinto ([desplazamiento]: 0 en su sitio, ±1 a una página). Con [reduce], quieto en Figma.
 */
@Composable
internal fun PortadasEnAbanico(activa: Boolean, reduce: Boolean, desplazamiento: () -> Float, modifier: Modifier = Modifier) {
    val entrada = rememberEntradaMostrada() // tras girar no se repite (DEC-38)
    val abanico = remember { Animatable(if (reduce || entrada.alGirar) 1f else 0f) }
    val play = remember { Animatable(if (reduce || entrada.alGirar) 1f else 0f) }
    LaunchedEffect(activa, reduce) {
        if (reduce) return@LaunchedEffect
        if (!activa) { // fuera de pantalla: vuelve a apilarse para repetir la entrada al volver
            abanico.snapTo(0f)
            play.snapTo(0f)
            entrada.olvidar()
            return@LaunchedEffect
        }
        if (entrada.alGirar) {
            abanico.snapTo(1f)
            play.snapTo(1f)
            entrada.marcar()
            return@LaunchedEffect
        }
        entrada.marcar()
        withFrameNanos { } // al primer cuadro ya dibujado (DEC-28 `arranque_en_primer_cuadro`)
        launch {
            delay(RolaMotion.PLAY_RETRASO)
            play.animateTo(1f, spring(RolaMotion.PLAY_REBOTE, RolaMotion.PLAY_RIGIDEZ))
        }
        abanico.animateTo(1f, spring(RolaMotion.ABANICO_REBOTE, RolaMotion.ABANICO_RIGIDEZ))
    }
    // Desde el centro de la del frente (x 170) a cada lateral (x 99 y 241), Figma 22:301.
    val apilado = 71.dp
    val ancho = 340.dp
    fun Modifier.capa(lado: Int, k: Int) = graphicsLayer {
        val pose = poseAbanico(abanico.value)
        val paralaje = if (reduce) 0f else -desplazamiento().coerceIn(-1f, 1f) * RolaMotion.PARALAJE[k] * ancho.toPx()
        translationX = lado * pose.haciaElCentro * -apilado.toPx() + paralaje
        rotationZ = lado * pose.giro
        if (lado == 0) {
            scaleX = pose.escalaFrente
            scaleY = pose.escalaFrente
        }
    }
    Escalada(340.dp, 300.dp, modifier, { this[ProgresoAbanico] = { abanico.value } }) {
        Portada(150.dp, RolaIlustracion.azul, Modifier.offset(24.dp, 78.dp).capa(-1, 0)) { Barras(it) }
        Portada(150.dp, RolaIlustracion.verde, Modifier.offset(166.dp, 78.dp).capa(1, 2)) { CuartoDeAnillo(it) }
        Portada(196.dp, RolaIlustracion.naranja, Modifier.offset(72.dp, 36.dp).capa(0, 1)) { lado ->
            Box(Modifier.align(Alignment.Center).size(lado * 0.45f).background(RolaIlustracion.naranjaClaro, CircleShape))
        }
        Box(
            Modifier.offset(134.dp, 196.dp).capa(0, 1).graphicsLayer {
                val p = play.value
                val escala = RolaMotion.PLAY_DESDE + (1f - RolaMotion.PLAY_DESDE) * p
                scaleX = escala
                scaleY = escala
                alpha = p.coerceIn(0f, 1f)
            }.size(72.dp).acento(CircleShape).background(RolaTheme.colors.accent, CircleShape),
            Alignment.Center,
        ) { Icon(painterResource(R.drawable.ic_play), null, tint = RolaTheme.colors.onAccent) }
    }
}

private val LETRA = listOf(
    R.string.ejemplo_letra_1, R.string.ejemplo_letra_2, R.string.ejemplo_letra_3, R.string.ejemplo_letra_4,
    R.string.ejemplo_letra_5, R.string.ejemplo_letra_6, R.string.ejemplo_letra_7, R.string.ejemplo_letra_8,
)

/**
 * SCR-03 (22:348): tarjeta con una canción, su letra con la línea activa y los chips de origen.
 * Mientras es la vista [activa], la letra avanza una línea cada 2.2 s y el cronómetro cuenta; al salir se detienen
 * y vuelven al diseño (fuera de pantalla). Con [reduce], quieta como Figma. Todo decorativo: nada se anuncia.
 */
@Composable
internal fun TarjetaDeLetra(activa: Boolean, reduce: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val forma = MaterialTheme.shapes.large
    var linea by remember { mutableIntStateOf(LINEA_DISENO) }
    val segundos = remember { mutableIntStateOf(RolaMotion.CRONO_INICIO) }
    val ventana = remember { Animatable(1f) } // fundido al volver de la última línea a la primera
    LaunchedEffect(activa, reduce) {
        linea = LINEA_DISENO
        segundos.intValue = RolaMotion.CRONO_INICIO
        ventana.snapTo(1f)
        if (!activa || reduce) return@LaunchedEffect
        launch {
            while (true) {
                delay(1_000)
                segundos.intValue++
            }
        }
        while (true) {
            delay(RolaMotion.LETRA_LINEA)
            val siguiente = siguienteLinea(linea, LETRA.size)
            if (siguiente > linea) {
                linea = siguiente
            } else {
                ventana.animateTo(0f, tween(RolaMotion.LETRA_FUNDIDO, easing = RolaMotion.EaseInOut))
                linea = siguiente
                ventana.animateTo(1f, tween(RolaMotion.LETRA_FUNDIDO, easing = RolaMotion.EaseOut))
            }
        }
    }
    Column(
        modifier.clearAndSetSemantics {
            this[LineaActiva] = { linea }
            this[Segundos] = { segundos.intValue }
        }.padding(horizontal = RolaSpacing.xxl).widthIn(max = 348.dp).fillMaxWidth()
            .elevado(forma).background(c.surfaceContainer, forma)
            .padding(start = RolaSpacing.xl, end = RolaSpacing.xl, top = RolaSpacing.lg, bottom = RolaSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Portada(44.dp, RolaIlustracion.azul, relieve = false) { Barras(it) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.ejemplo_cancion), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface, maxLines = 1)
                Text(stringResource(R.string.ejemplo_artista), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1)
            }
            Crono(segundos)
        }
        Letra(linea, reduce) { ventana.value }
        Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs)) {
            val chip = MaterialTheme.shapes.pill
            Row(
                Modifier.background(c.primaryContainer, chip).padding(start = 10.dp, end = RolaSpacing.sm, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_lyrics), null, tint = c.onPrimaryContainer)
                Text(stringResource(R.string.letra_sincronizada), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimaryContainer)
            }
            Text(
                stringResource(R.string.letra_fuente),
                Modifier.border(1.dp, c.outline, chip).padding(horizontal = RolaSpacing.sm, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant,
            )
        }
    }
}

/** Segundos en `m:ss`; solo él se recompone cada segundo. */
@Composable
private fun Crono(segundos: State<Int>) =
    Text(textoCrono(segundos.value), style = MaterialTheme.typography.timeSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

/**
 * Ventana con la letra recortada al alto de sus cuatro líneas en el diseño (Figma 22:358, medido con la línea del
 * diseño activa): la anterior a [linea] queda arriba, con resorte. Se desplaza y se funde ([ventana]) al dibujar.
 */
@Composable
private fun Letra(linea: Int, reduce: Boolean, ventana: () -> Float) {
    val c = MaterialTheme.colorScheme
    val espacio = 10.dp
    val arriba = remember { IntArray(LETRA.size) }
    val alto = remember { IntArray(1) }
    val desplazado = remember { Animatable(0f) }
    LaunchedEffect(linea) {
        // La posición de la anterior no depende de cuál es la activa: ya está medida desde el cuadro previo.
        val meta = arriba[(linea - 1).coerceAtLeast(0)].toFloat()
        if (reduce || ventana() < 1f) desplazado.snapTo(meta) else desplazado.animateTo(meta, spring(RolaMotion.LETRA_REBOTE, RolaMotion.LETRA_RIGIDEZ))
    }
    Layout(
        content = {
            LETRA.forEachIndexed { k, texto ->
                val d = k - linea
                Text(
                    stringResource(texto),
                    style = if (d == 0) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                    color = if (d == 0) c.primary else c.onSurfaceVariant.copy(alpha = opacidadLinea(d)),
                )
            }
        },
        modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = ventana() }.clipToBounds(),
    ) { medibles, restricciones ->
        val lineas = medibles.map { it.measure(restricciones.copy(minHeight = 0, maxHeight = Constraints.Infinity)) }
        val hueco = espacio.roundToPx()
        var y = 0
        lineas.forEachIndexed { k, l ->
            arriba[k] = y
            y += l.height + hueco
        }
        if (linea == LINEA_DISENO) alto[0] = arriba[LINEA_DISENO + 3] - hueco
        layout(restricciones.maxWidth, alto[0]) {
            lineas.forEachIndexed { k, l -> l.placeWithLayer(0, arriba[k]) { translationY = -desplazado.value } }
        }
    }
}

/**
 * SCR-04 (22:406): wifi tachado y el ajuste de letras en línea apagado. El interruptor es decorativo (aclaración 2).
 * Al volverse la vista [activa]: entra el círculo, la raya se dibuja de arriba abajo y sube la tarjeta. Con [reduce],
 * ya terminado. Al salir vuelve al inicio (fuera de pantalla) para repetirlo.
 */
@Composable
internal fun SinConexion(activa: Boolean, reduce: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val entrada = rememberEntradaMostrada() // tras girar no se repite (DEC-38)
    val inicio = if (reduce || entrada.alGirar) 1f else 0f
    val circulo = remember { Animatable(inicio) }
    val raya = remember { Animatable(inicio) }
    val tarjeta = remember { Animatable(inicio) }
    LaunchedEffect(activa, reduce) {
        if (reduce) return@LaunchedEffect
        if (activa && entrada.alGirar) {
            listOf(circulo, raya, tarjeta).forEach { it.snapTo(1f) }
            entrada.marcar()
            return@LaunchedEffect
        }
        listOf(circulo, raya, tarjeta).forEach { it.snapTo(0f) }
        if (!activa) {
            entrada.olvidar()
            return@LaunchedEffect
        }
        entrada.marcar()
        circulo.animateTo(1f, tween(RolaMotion.WIFI_CIRCULO, easing = RolaMotion.EaseOut))
        delay(RolaMotion.WIFI_RAYA_RETRASO)
        raya.animateTo(1f, tween(RolaMotion.WIFI_RAYA, easing = RolaMotion.EaseInOut))
        tarjeta.animateTo(1f, tween(RolaMotion.WIFI_TARJETA, easing = RolaMotion.EaseOut))
    }
    Column(
        modifier.clearAndSetSemantics { this[ProgresoRaya] = { raya.value } }.padding(horizontal = RolaSpacing.xxl).widthIn(max = 348.dp),
        verticalArrangement = Arrangement.spacedBy(RolaSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.graphicsLayer {
                val escala = RolaMotion.WIFI_CIRCULO_DESDE + (1f - RolaMotion.WIFI_CIRCULO_DESDE) * circulo.value
                scaleX = escala
                scaleY = escala
                alpha = circulo.value
            }.size(148.dp).elevado(CircleShape).background(c.surfaceContainer, CircleShape),
            Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_wifi), null, tint = c.onSurfaceVariant)
            // Tachado de Figma (22:412): línea gruesa del color del círculo y encima la fina, de a hacia b.
            Canvas(Modifier.fillMaxSize()) {
                val p = raya.value
                if (p == 0f) return@Canvas
                val a = Offset(44.dp.toPx(), 40.dp.toPx())
                val b = a + (Offset(106.dp.toPx(), 112.dp.toPx()) - a) * p
                drawLine(c.surfaceContainer, a, b, 16.dp.toPx(), StrokeCap.Round)
                drawLine(c.onSurfaceVariant, a, b, 6.dp.toPx(), StrokeCap.Round)
            }
        }
        val forma = MaterialTheme.shapes.medium
        Row(
            Modifier.fillMaxWidth().graphicsLayer {
                translationY = (1f - tarjeta.value) * RolaMotion.WIFI_TARJETA_SUBIDA_DP.dp.toPx()
                alpha = tarjeta.value
            }.elevado(forma).background(c.surface, forma).padding(start = RolaSpacing.lg, end = RolaSpacing.md, top = RolaSpacing.md, bottom = RolaSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(RolaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.buscar_letras_en_linea), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = c.onSurface)
                Text(stringResource(R.string.buscar_letras_apagado), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            Switch(checked = false, onCheckedChange = null)
        }
    }
}

/** Encoge [contenido] (nunca agranda) si su alto natural no cabe, por ejemplo con letra del sistema grande (INV-06). */
@Composable
internal fun AjustarAlto(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) = Layout(contenido, modifier) { medibles, c ->
    val p = medibles.first().measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val escala = minOf(1f, c.maxHeight / p.height.toFloat())
    layout(c.maxWidth, c.maxHeight) {
        p.placeWithLayer((c.maxWidth - p.width) / 2, (c.maxHeight - p.height) / 2) { scaleX = escala; scaleY = escala }
    }
}

/** Dibuja [contenido] a su tamaño de Figma y lo encoge (nunca agranda) para que quepa. */
@Composable
private fun Escalada(ancho: Dp, alto: Dp, modifier: Modifier, semantica: SemanticsPropertyReceiver.() -> Unit, contenido: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(modifier.clearAndSetSemantics(semantica), Alignment.Center) {
        val escala = minOf(1f, maxWidth / ancho, maxHeight / alto)
        Box(Modifier.requiredSize(ancho, alto).graphicsLayer { scaleX = escala; scaleY = escala }, content = contenido)
    }
}

/** Portada de ejemplo (componente «Portada» 5:44): cuadrado de color con radio 7.5 % del lado. */
@Composable
private fun Portada(lado: Dp, color: Color, modifier: Modifier = Modifier, relieve: Boolean = true, dibujo: @Composable BoxScope.(Dp) -> Unit) {
    val forma = RoundedCornerShape(lado * 0.075f)
    Box(modifier.size(lado).then(if (relieve) Modifier.elevado(forma) else Modifier).background(color, forma)) { dibujo(lado) }
}

/** Tres barras de la portada azul (15 % de margen a los lados, 8.75 % de alto). */
@Composable
private fun BoxScope.Barras(lado: Dp) {
    listOf(.2875f, .45f, .6125f).forEach { arriba ->
        Box(
            Modifier.offset(lado * .15f, lado * arriba).size(lado * .7f, lado * .0875f)
                .background(RolaIlustracion.azulClaro, RoundedCornerShape(lado * .044f)),
        )
    }
}

/** Cuarto de anillo de la portada verde, con centro cerca de la esquina inferior derecha. */
@Composable
private fun CuartoDeAnillo(lado: Dp) = Canvas(Modifier.size(lado)) {
    val grosor = size.width * .3025f
    val radio = size.width * .399f
    val centro = Offset(size.width * .9f, size.height * .9f)
    drawArc(
        RolaIlustracion.verdeClaro, 180f, 90f, useCenter = false,
        topLeft = centro - Offset(radio, radio), size = Size(radio * 2, radio * 2), style = Stroke(grosor),
    )
}
