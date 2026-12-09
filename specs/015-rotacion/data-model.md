# Modelo de datos: Rotación del teléfono

Sin cambios en Room ni en DataStore. Solo estado de pantalla guardado en la actividad:

| Estado | Dónde | Tipo guardado | Ciclo |
|---|---|---|---|
| Pestaña dueña (`ultima`) | `RolaNavHost` | `String` (ya existía) | Se actualiza solo con una ruta conocida |
| Menú ⋮ abierto | `SongMenu`, álbum, artista, lista | `Boolean` | Abrir → `true`; elegir o cerrar → `false` |
| Hoja «Añadir a una lista» (`eligiendo`) | `RolaNavHost` | `ParaLista?` vía `Saver` (`[LongArray ids, String detalle, Boolean grupo]`) | `null` = cerrada |
| Destino de «Nueva lista» (`paraAgregar`) | `RolaNavHost` | igual | Se borra al crear o cancelar |
| Seguimiento de la letra (`siguiendo`) | `LyricsScreen` | `Boolean` | `false` al arrastrar; `true` tras 4 s sin tocar |
| Entrada mostrada | cascada de Inicio y Buscar; vistas 1 y 3 del onboarding | `Int` (identidad de la actividad; 0 = nunca) | Se marca al empezar la entrada; si al componer es de otra actividad, la entrada salta al final |
