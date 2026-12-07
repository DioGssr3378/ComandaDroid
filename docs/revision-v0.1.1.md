# Registro de revisión — comanda. 0.1.1

## Primera revisión: arquitectura y comportamiento

Se contrastaron los archivos centrales de la versión original con la rama `main` de ComandaDroid, incluida la corrección del workflow del SDK. Se revisaron las rutas de creación, edición, asignación, confirmación parcial, retirada, duplicación, archivo, restauración, cálculo y exportación. La actualización conserva el identificador de aplicación y los contratos de persistencia existentes. Se añadió la migración explícita de Room 1→2 y la carga diferenciada.

Correcciones introducidas durante la revisión:

- Deshacer una revisión diferencial reconstruye las líneas completas, en vez de reemplazar la comanda por el subconjunto de líneas alteradas.
- Las referencias de frecuencia se calculan con una tabla SQL auxiliar: no se pierde esta función por cargar solo pedidos activos.
- Los productos personalizados con nombre coincidente no se duplican; las denominaciones modificadas se conservan; los alias existentes se amplían sin repetirse al reejecutar la actualización.
- El vencimiento depende de la fecha de archivado y no de la creación. Se protege cualquier corrección o alta aún pendiente de confirmar.
- La recuperación de una pantalla histórica después de restaurar el estado busca el registro por UUID; si ya no existe, vuelve a la lista, en lugar de dejar una pantalla de carga permanente.
- El catálogo guarda variantes específicas y resuelve el precio de café antes de crear la línea. No se recalculan precios históricos.
- Se mantiene la configuración funcional del workflow anterior (SDK setup v4); se detectó el riesgo de firmas debug diferentes y se añadió una opción de firma persistente y una herramienta ADB de respaldo.

## Segunda revisión: verificación del conjunto final

- 16 archivos Kotlin/KTS analizados con el parser PSI de Kotlin: sin errores sintácticos. El parser local no verifica resolución de símbolos Android/Compose ni generación Room.
- 36/36 comprobaciones del dominio Kotlin/JVM aprobadas (anotación Serializable simulada en el smoke test). Incluye las 18 originales y pruebas nuevas de revisión diferencial, reconstrucción, conservación de precios/alias, vencimiento y variantes.
- 5/5 comprobaciones SQL aprobadas con SQLite de escritorio. Las consultas y las definiciones de columnas/índices se extraen del código Kotlin. Comprueba las páginas 30/30/5 y las reglas de eliminación en cascada.
- JSON válido, 153 identificadores únicos, 18 refrescos visibles, 17 variantes de café y 35 observaciones.
- XML y YAML analizados; `git diff --check` y sintaxis Bash sin errores.

## Pendiente antes de producción

No hay SDK Android ni Gradle en el entorno de creación, y la red no permite descargarlos. No se ha compilado el APK, ejecutado la prueba instrumentada Room, inspeccionado la interfaz compilada ni medido RAM/CPU. El procedimiento de backup ADB tampoco se ha probado contra el dispositivo del usuario. La prueba instrumentada de migración se incluye en el workflow manual `Probar migración Android`. La compilación habitual ejecuta los tests JUnit y lint. No se garantiza la ausencia de fugas de memoria o incompatibilidades hasta comprobarlas en Android.
