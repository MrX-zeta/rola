# Glance trae WorkManager 2.7.1: su regla guarda la clase pero no el constructor, y R8 lo quita.
# Sin él, WorkManager no crea OverwritingInputMerger y el widget se queda cargando. Corregido en work-runtime 2.10.
-keepclassmembers class * extends androidx.work.InputMerger { public <init>(); }
