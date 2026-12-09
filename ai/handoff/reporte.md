# Reporte · Tarea 16 · Rotación del teléfono y versión 1.0.2

**Estado:** esperando revisión · **Rama:** `development`

## Paso 0
- `docs: sesión de diseño tarea 16` (`2b7866d`) estaba en el log y la etiqueta `v1.0.1` existía.

## Parte A · Auditoría (emulador Pixel 7 Pro, girando en cada estado)
| Pantalla / estado | Qué pasó al girar |
|---|---|
| Onboarding (3 vistas) | Se conserva la página. La entrada de la vista 1 (abanico y play) y de la 3 (círculo, raya, tarjeta) se repite: `Animatable` con `remember` (por código). La letra de la vista 2 vuelve a la línea del diseño (es un bucle, no una entrada). En horizontal la ilustración se encoge mucho. |
| Permiso | Se conserva; el diálogo del sistema sobrevive. En horizontal la tarjeta queda cortada y la línea de privacidad no se ve (no hay scroll). |
| Inicio | Se conserva. La cascada se repite (`rememberRelojCascada` con `remember`). En horizontal la barra tapa los botones de la tarjeta. |
| Biblioteca (4 pestañas, scroll, abecedario) | Pestaña y scroll se conservan; la cascada no se repite (`desplegada` ya guardada). En horizontal el abecedario queda cortado abajo. |
| Álbum, artista, lista (abiertos desde Biblioteca) | La pantalla se conserva, pero **la barra marca «Inicio»** y luego tocar Biblioteca no vuelve a su raíz (restaura la hija). |
| Buscar (con texto) | Texto y resultados se conservan; la cascada de resultados se repite. Recientes: vienen de Room (sin probar con datos). |
| Reproduciendo | Sigue abierta; la música no se corta (mismo ítem, posición avanza). En horizontal la portada desborda y tapa el título. |
| Cola (scroll) | Se conserva con su scroll. Arrastrando: se cancela (permitido). |
| Letras siguiendo / no siguiendo | Se conservan abiertas. Si no se estaba siguiendo, al girar vuelve a seguir (`siguiendo` con `remember`). En horizontal solo caben dos líneas. |
| Hoja «Buscar letra» (opciones) | Se conserva. |
| «Cambiar letra» | Sin probar (necesita LRCLIB con resultados); su estado vive en el ViewModel. |
| Menú ⋮ de canción | **Se cierra** (`abierto` con `remember`). Igual en ⋮ de álbum/artista y de lista (por código). |
| Hoja «Añadir a una lista» | **Se cierra** (`eligiendo` con `remember`); si se giraba en «Nueva lista» desde esa hoja, se perdía a qué canción agregar (`paraAgregar`). |
| Hoja ordenar, temporizador, tema, agregar canciones | Se conservan (lo marcado en agregar también); en agregar canciones el scroll vuelve arriba. |
| Diálogos (crear lista, borrar letras) | Se conservan con el texto. |
| Ajustes, Licencias/Privacidad, Letras guardadas | Se conservan con su scroll. |
| Widget (app abierta) | La hoja de pasos usa `rememberSaveable`; «tiene widget» se recalcula al volver. Sin cambios. |
| Reproducción en todos los giros | Nunca se pausó, reinició ni cambió de canción. |

## Parte B · Qué se arregló
Spec Kit: `specs/015-rotacion/` (spec, clarify, plan, tasks y analyze; las 24 tareas están marcadas). La rotación sigue recreando la actividad (DEC-38, sin `configChanges`).
- **Pestaña en las pantallas hijas** (`da2a56a`): la barra toma la pestaña de la ruta real. Si no hay ruta, usa la última pestaña guardada con `rememberSaveable`. Tras girar en un álbum, la barra sigue marcando Biblioteca, y al tocarla vuelves a su raíz.
- **Hoja «Añadir a una lista»** (`da2a56a`): `eligiendo` y `paraAgregar` se guardan con un `Saver` de `ParaLista` (ids, detalle y grupo). Se cubre con 2 pruebas JUnit (`b036448`).
- **Menús ⋮** de canción, álbum, artista y lista (`b7b970d`): `abierto` usa `rememberSaveable`.
- **Letras sin seguir** (`9499541`): `siguiendo` se guarda. Al girar no vuelve a seguir sola.
- **Entradas animadas** (`a16c8e4`): `EntradaMostrada` guarda en qué actividad ya se mostró la entrada. Al recrearse por un giro no se repite la cascada de Inicio y Buscar, ni la entrada de la vista 1 y la 3 del onboarding. Con «Quitar animaciones» sigue sin haber ninguna. Tiene 3 pruebas JUnit.
  - Límite anotado en el código: si giras estando en otra pestaña, al volver a Inicio no hay cascada.
- **Scroll de «Agregar canciones»** (T009): en la auditoría parecía volver arriba. Verificado de nuevo: se conserva, sin cambio de código. La hoja sigue en «Girasoles» después de dos giros.
- La cola arrastrando se cancela al girar, como permite la tarea.

## Parte C · Diseño horizontal (no hay Figma horizontal: es mi propuesta)
- **Márgenes** (`c262a8b`): la raíz aplica los márgenes laterales de `safeDrawing`, así nada queda bajo el recorte de la cámara ni bajo la barra de gestos.
- **Barra inferior** (`c262a8b`): la mini tarjeta y la píldora van en una sola fila, y la tarjeta crece hasta donde empieza la píldora. Así se ahorra una fila entera de alto, que es lo que más falta en horizontal. La barra sigue abajo (sin `NavigationRail`, que está fuera de alcance).
- **Reproduciendo** (`38b221b`): carátula cuadrada a la izquierda, con el alto disponible. A la derecha van el encabezado arriba y los controles abajo (`SpaceBetween`). El corazón, el chip «Letra», el deslizar y el cerrar deslizando se reutilizan sin cambios.
- **Letras** (`38b221b`): las líneas ocupan el ancho y los controles (desfase, seguir) van en una columna de 360 dp a la derecha. En vertical apenas cabían dos líneas.
- **Biblioteca** (`f874879`): el título y los chips van en una fila, y los álbumes en 4 columnas en vez de 2. El abecedario se ajusta al alto: si no caben las 27 letras, escribe una de cada *n* y pone puntos en las demás. Arrastrar sigue recorriendo todas las letras.
- **Buscar** (`3ac027b`): el título y el campo van en una fila.
- **Onboarding y permiso** (`1a046cb`): la ilustración va a la izquierda y el texto a la derecha, con scroll si no cabe. Los puntos y «Empezar»/«Permitir» quedan siempre a la vista.
- **Álbum, artista, lista, Ajustes y sus hijas** (T022): reutilizan su diseño. Nada queda tapado ni deformado. En álbum y artista, la carátula grande llena la primera pantalla y el título aparece al desplazar. En una lista vacía, el botón «Agregar canciones» está bajo el pliegue y se alcanza desplazando.
- **Crítica de diseño** (skill `design-critique` sobre las capturas):
  - El hallazgo principal: en Biblioteca, Buscar y Ajustes, en horizontal solo se ven 2–3 filas, porque la barra inferior ocupa cerca de ¼ del alto.
  - El abecedario apretado se acepta.
  - El contraste y los 48 dp siguen como en vertical.
- Capturas: `ai/handoff/capturas/t16-*.png`. Son 12: las 3 vistas del onboarding, permiso, Reproduciendo, cola, letras, Biblioteca, Buscar y Ajustes en oscuro, más Reproduciendo y Biblioteca en claro.

## Parte D · Pruebas
| Suite | Resultado |
|---|---|
| `testDebugUnitTest` | **163**, 0 fallas (nuevas: 2 `ParaListaSaverTest` y 3 `EntradaMostradaTest`; el README decía 154, ya estaba atrasado) |
| `connectedDebugAndroidTest` (emulador Pixel 7 Pro, API 37) | **162**, 0 fallas; ver la nota |
| `lintDebug` | 0 errores, 11 avisos (todos previos: versiones de dependencias y AGP, `VectorRaster`, `ExportedService`, `UnusedResources ic_repeat_one`, `ModifierFactoryExtensionFunction`) |

- Pruebas nuevas instrumentadas:
  - `RotacionTest` (4):
    - la música sigue sin reiniciarse (mismo índice y posición que avanza);
    - la pestaña en una hija de Biblioteca, y tocarla vuelve a la raíz;
    - el texto de Buscar, el menú ⋮ y la hoja de listas;
    - la cola y la hoja de letra.
  - `OnboardingRotacionTest` (1): se conserva la página.
  - Auxiliar compartido `AudioDePrueba.kt`, que también usa `RestorePlaybackTest`.
- **Nota sobre la corrida:** en la corrida completa falló 1, `SettingsNavigationTest.elEngraneAbreAjustes…`. La causa fue un diálogo «System UI no responde» del emulador recién arrancado en frío: le quitaba el foco a la ventana y Espresso esperaba 10 s. Lo cerré con «Esperar» y la clase pasó 2/2. Antes, en el emulador degradado, `RestorePlaybackTest` falló de forma intermitente; sola pasaba 4/4, y en la corrida limpia pasó.
- Las pruebas pausan la música antes de girar: las barras «sonando» son una animación infinita y Compose nunca queda en reposo. La continuidad de la música se mide desde el `MediaController`, sin Compose.

## Parte E · Versión 1.0.2
- `versionCode` 3, `versionName` 1.0.2 (`59e83f7`). Notas en `docs/release/v1.0.2.md` y README actualizado (Instalar, Pruebas, Estado) en `ecff547`.
- **APK:** `app/build/outputs/apk/release/Rola-1.0.2.apk` (copia de `app-release.apk`). No se volvió a compilar `release` después.
  - Tamaño: 11 423 270 bytes (10.9 MB)
  - SHA-256: `d16ba950f7d147c65c865d5895517569f076c73b9bca84c54998cacb96b864bb`
  - Huella del certificado (apksigner): `c90439e5fc8e22039d5e27d39edf5c7f354e13392729fb41e3bf3a8730a305b1`, la misma de la 1.0.0 y la 1.0.1. `aapt2` confirma `versionCode='3' versionName='1.0.2'`.

## Lo que no pude probar
- **El Redmi:** no le instalé `perfil`. Apareció un momento en adb y luego se desconectó. Además, `perfil` va firmada con la llave de depuración y no se instala encima de la 1.0.x de release sin desinstalar, lo que borraría los datos. Brian puede instalarle directamente `Rola-1.0.2.apk`, que tiene la misma firma.
- **Letra del sistema grande en horizontal.**
- **«Cambiar letra»** al girar: necesita LRCLIB con resultados. Su estado vive en el ViewModel.
- **Recientes de Buscar** con datos al girar: vienen de Room, sin cambio de código.
- **El widget con la app abierta:** sin cambios. Su hoja de pasos ya usaba `rememberSaveable`.
- **`review-animations`:** no lo corrí. No cambié ninguna animación, solo cuándo se omite una entrada al recrear.
- El emulador tuvo dos ANR del sistema (`HardwareRenderer.setStopped`, sin código de la app) después de las pruebas instrumentadas; tras reiniciarlo no volvieron.

## Para la sesión de diseño (propuestas, no edito el grafo)
- **Figma horizontal:** dibujar lo que se implementó. Decidir si en horizontal Biblioteca, Buscar y Ajustes necesitan más filas: una mini tarjeta más baja, o el resumen «N canciones · orden» en la fila del título.
- **Álbum y artista en horizontal:** se podría limitar la carátula grande, o ponerla al lado como en Reproduciendo, para que el título se vea sin desplazar.
- **DEC-38:** anotar `EntradaMostrada`, que guarda la actividad, como la regla para que una entrada no se repita al girar.

## Parte F
(se completa abajo al terminar)

## Comandos de publicación (Brian)
```powershell
gh pr merge --merge
git switch main
git pull
git tag v1.0.2
git push origin v1.0.2
gh release create v1.0.2 app/build/outputs/apk/release/Rola-1.0.2.apk --title "Rola 1.0.2" --notes-file docs/release/v1.0.2.md
```
