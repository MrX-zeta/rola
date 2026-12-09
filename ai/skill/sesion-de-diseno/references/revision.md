# Lista de revisión

1. `git fetch origin` y `git log --oneline origin/<rama> -15`: los commits que pide la tarea, en orden y atómicos.
2. Autoría: `git log -N --format=%B | grep -ci "co-authored\|claude\|generated with"` debe dar 0 si el dueño lo pidió.
3. Lee `ai/handoff/reporte.md` completo. Separa hechos comprobados, decisiones de Claude Code y dudas.
4. Verifica lo que puedas en lugar de creerlo: sumas (`sha256sum`), etiquetas (`git tag`, `git ls-remote --tags`), archivos que no deben rastrearse (`git ls-files | grep -E "\.jks|keystore|\.apk"`) y conteos de pruebas.
5. Capturas de `ai/handoff/capturas/` contra los nodos de Figma; anota qué diferencia gana.
6. Lo que se añadió sin pedirlo: decide si se queda y dilo en «Respuestas» de la tarea siguiente.
7. Lo que no se pudo probar pasa a `revisiones-pendientes.md` como tarea del dueño.
8. En una carpeta de Windows montada, los comandos lentos (grep recursivo, sumas de archivos grandes) pueden agotar el tiempo: busca en subcarpetas concretas y lanza un comando por vez.
