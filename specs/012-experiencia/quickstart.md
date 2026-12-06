# Guía de comprobación: Experiencia y cierre

## Automáticas
- `.\gradlew :app:testDebugUnitTest`: corre `formatTotal`.
- `.\gradlew :app:connectedDebugAndroidTest`: corre `SearchRecentDaoTest`, `MigrationTest` 3→4, `LyricsScreenTest` (Cambiar letra), `PlayerSheetTest`/`QueueScreenTest` (cerrar deslizando) y `SearchScreenTest`.

## Manuales (emulador)
1. Abrir una letra de LRCLIB con desfase de duración y apagar el interruptor: «Cambiar letra» desaparece. Al encenderlo, vuelve (SC-001).
2. Abrir una lista de más de una hora: el total sale en «h min» (SC-002).
3. Cola y Letras: deslizar hacia abajo desde la barra superior cierra la capa. Reordenar desde el asa no la cierra. Con la letra desplazada, deslizar no la cierra (SC-003).
4. Al entrar a Buscar no sale el teclado. Buscar «mar», tocar una canción y borrar el texto: aparece en «Recientes». Probar × con «Deshacer» y «Borrar» con «Deshacer» (SC-004, SC-005).
