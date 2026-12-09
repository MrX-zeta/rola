# Investigación: Rotación del teléfono

## 1. ¿Cómo no repetir una entrada al girar, pero sí al volver a la pantalla?
- **Decisión**: guardar con `rememberSaveable` la identidad de la actividad en que se mostró la entrada. Si al componer la guardada existe y es de **otra** actividad, la pantalla viene de un giro: la entrada salta a su final. Si es de la misma actividad (salir y volver a la pestaña, o volver a una vista del onboarding), se repite como hoy.
- **Por qué**: `rememberSaveable` sobrevive igual al giro que a salir y volver dentro del NavHost (este último guarda el estado de la pestaña); la actividad es lo único que cambia solo en el giro.
- **Alternativas**: un `Boolean` guardado (dejaba de repetir la cascada al volver a Inicio, un cambio no pedido); borrar la marca en `onDispose` si no `isChangingConfigurations` (depende del orden en que Compose descarta y guarda, frágil); un ViewModel (sobrevive también a volver a la pestaña).

## 2. ¿Dónde se pierde la pestaña dueña?
- **Hallazgo**: `RolaNavHost` toma la ruta `null` del primer cuadro como Inicio; al recrear, Inicio es «raíz» y sobrescribe la pestaña guardada (`ultima`). Luego tocar Biblioteca restaura su pila (la hija), y parece que no responde.
- **Decisión**: con ruta `null`, la pestaña es la guardada.

## 3. ¿Cómo guardar `ParaLista`?
- **Decisión**: `Saver<ParaLista?, Any>` que guarda `[LongArray, String, Boolean]` y devuelve `null` cuando no hay hoja (no se guarda nada).
- **Alternativas**: `@Parcelize` (pide el plugin, una dependencia de compilación nueva).

## 4. Barra inferior en horizontal
- **Decisión**: mini tarjeta y píldora en una sola fila (tarjeta con peso, píldora con su ancho). Sin canción, la píldora queda centrada como hoy.
- **Por qué**: en horizontal sobran ancho y faltan ≈ 410 dp de alto; apiladas ocupaban un tercio del alto. La píldora y la tarjeta no cambian de tamaño, así que sus objetivos siguen ≥ 48 dp.
- **Alternativas**: `NavigationRail` (fuera de alcance, FR-017); achicar la tarjeta (pierde el tamaño de la carátula y del botón).

## 5. Abecedario en horizontal
- **Decisión**: el alto de cada letra es `min(17 dp, alto disponible / 27)`; si es menor que 17 dp, las letras en posición impar se dibujan como punto. El salto sigue contando por la posición del dedo, así que toda letra se alcanza.
- **Alternativas**: scroll dentro del abecedario (no se ve entero); quitarlo en horizontal (DEC-05 lo pide).

## 6. ¿Cómo saber que la pantalla está en horizontal?
- **Decisión**: `LocalConfiguration.current.orientation == ORIENTATION_LANDSCAPE`.
- **Por qué**: DEC-38 y la tarea hablan de orientación de teléfono; tabletas y plegables quedan fuera, así que no hace falta una clase de tamaño de ventana.

## 7. Márgenes del sistema
- **Decisión**: en la raíz, `windowInsetsPadding(WindowInsets.safeDrawing.only(Horizontal))`; consume esos márgenes, así los `navigationBarsPadding()` de adentro no los suman de nuevo. Arriba y abajo siguen como hoy.

## 8. Pruebas de recreación
- **Decisión**: `ActivityScenario.launch(MainActivity)` + `recreate()` con la app real (precedente: `SettingsNavigationTest`, `RestorePlaybackTest`), con canciones WAV propias en `Music/RolaPrueba`. Onboarding: `createAndroidComposeRule<ComponentActivity>`, `scenario.recreate()` y volver a poner el contenido en la actividad nueva.
