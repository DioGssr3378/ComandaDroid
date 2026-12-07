# Actualización 0.1.1 — catálogo, rendimiento y persistencia

## Instalación segura

Esta entrega conserva el package `es.comanda.app`, la base `comanda.db`, las claves DataStore y los identificadores existentes. `versionCode` sube de 1 a 2; Room sube de 1 a 2. La migración no utiliza `fallbackToDestructiveMigration`. La primera apertura convierte el esquema y el historial de las órdenes existentes. Las aperturas siguientes cargan únicamente las comandas activas y el catálogo, más recuentos agregados de frecuencia.

**Antes de actualizar el APK que ya tienes instalado:**

1. Asegúrate de que la app indique «Guardado automáticamente», no «Guardando…».
2. Si tienes Android Platform Tools (`adb`) y depuración USB activada, crea una copia local de la instalación debug anterior. La herramienta detiene la aplicación, copia las bases y archivos internos, y valida la estructura del TAR y SQLite mediante `PRAGMA quick_check`. No la subas a GitHub.

   ```bash
   bash tools/backup-adb.sh backup "$HOME/comanda-antes-0.1.1.tar"
   ```

3. Compila en GitHub con **Compilar y probar Android**. Descarga `comanda-debug`. Si conservas la misma firma, instala encima (sin desinstalar):

   ```bash
   adb install -r app-debug.apk
   ```

4. Si Android indica `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, no desinstales sin tener una copia válida. Los APK debug de runners efímeros pueden usar claves distintas; la clave privada no se puede recuperar del APK. Si conservas la clave original, úsala en la compilación. Si no, el respaldo y la restauración por `adb run-as` solo son posibles si ambos APK son debuggables y el dispositivo permite `run-as`. Tras comprobar la copia, una instalación nueva debe restaurarse **antes de abrir la aplicación por primera vez**:

   ```bash
   # Solo si la instalación anterior debe sustituirse por diferencia de firma,
   # y la copia ha sido validada. Desinstalar elimina los datos locales.
   adb uninstall es.comanda.app
   adb install app-debug.apk
   bash tools/backup-adb.sh restore "$HOME/comanda-antes-0.1.1.tar"
   ```

   La herramienta rechaza restaurar sobre una instalación que ya contiene `comanda.db`. Después abre la app y verifica pedidos, catálogo y preferencias. Conserva el respaldo. No se ha ejecutado esta herramienta contra el teléfono del usuario; úsala primero en una instalación de prueba si puedes.

### Firma estable para próximas compilaciones

El workflow principal admite el secreto opcional `COMANDA_DEBUG_KEYSTORE_B64`. Si posees la clave debug original (alias `androiddebugkey`, contraseñas debug habituales `android`), puedes usar esa. Si no, genera una clave **nueva para próximas versiones**; no permitirá actualizar directamente APK firmados con una clave anterior distinta. Guarda el fichero original fuera del repositorio y no lo compartas.

```bash
keytool -genkeypair -v -keystore "$HOME/comanda-debug.keystore" -storetype JKS -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Comanda Debug'
base64 -w0 "$HOME/comanda-debug.keystore" > "$HOME/comanda-debug.b64"
```

En GitHub: Settings → Secrets and variables → Actions → New repository secret. Nombre `COMANDA_DEBUG_KEYSTORE_B64`, valor: contenido del fichero `.b64`. El workflow lo restaura de forma privada antes de Gradle. No lo pegues en archivos del repositorio ni en logs. Una firma debug no sustituye un procedimiento de firma de publicación.

## Catálogo y selector de café

- 18 refrescos independientes solicitados. El importe de 3,40 € procede de la categoría de refrescos de la carta digital y se usa como referencia provisional para las nuevas variedades; el Mosto permanece sin precio confirmado. Los precios que el usuario ya personalizó se conservan. Se mantienen los identificadores antiguos de Coca-Cola y Nestea cuando son reconocibles.
- Producto principal `Café`, con 17 preparaciones: el Café bombón repetido se deduplica; crema de orujo y Baileys se separan. Los tres cafés preexistentes mantienen sus IDs si no se habían renombrado a otro producto. Los cafés comparten el precio de `Café` si no tienen uno propio. Configúralo en Carta → Café. Una preparación con precio propio conserva ese importe; útil para cafés con licor. No se inventan los precios del café.
- El selector inferior muestra dos columnas, 35 observaciones agrupadas, nota libre, cantidad y botón fijo. Las opciones incompatibles dentro de un mismo grupo se sustituyen. Las observaciones forman parte de la línea de comanda y del PDF. Buscar una preparación concreta permite añadirla directamente; sus observaciones se pueden editar después.
- Se ocultan (no se eliminan) los antiguos `Doble` y `Doble sin alcohol limón` de cerveza, y los genéricos de refresco/Schweppes que han sido sustituidos por variantes. No se añaden cervezas de barril; las referencias de botella se mantienen. El Café doble sigue disponible.
- La actualización de catálogo se ejecuta una sola vez (meta `catalog_version=2`). No reinstala el catálogo sobre tus ediciones. Si se detecta un producto nuevo ya creado con nombre y categoría compatibles, se conserva su ID. Nombres personalizados ambiguos se dejan intactos, por lo que puede convenir revisar duplicados manualmente en Carta.

## Persistencia, rendimiento y seguridad

- Room v2 incorpora metadatos indexados de mesa, zona, fechas, estado, actividad y vencimiento. Se conservan las tablas originales y la carga del agregado JSON. Una tabla `order_usage` mantiene recuentos por producto y comanda con eliminación en cascada, de modo que frecuentes no necesita deserializar pedidos archivados.
- La migración 1→2 añade columnas e índices, transforma las revisiones antiguas y reconstruye recuentos, todo dentro de la transacción de Room. No toca DataStore. Los importes de líneas históricas no dependen de la carta actual. Se siguen usando identificadores UUID y céntimos enteros.
- El historial se lee desde SQLite en páginas de 30, con filtros aplicados antes de paginar. Se consulta al abrir la pestaña; al salir se libera la página. El primer arranque de la actualización sí debe recorrer las órdenes previas una vez para migrarlas.
- Las revisiones almacenan únicamente líneas alteradas, sus posiciones y cambios de metadatos cuando los hay. Se puede aplicar o invertir cada cambio y reconstruir las líneas de un pedido, incluso si una línea fue eliminada o cambió de posición. Las revisiones de v1 no contenían snapshots de mesa/zona y esos metadatos antiguos no se pueden reconstruir retroactivamente. El agregado aún se guarda como una transacción JSON, no es una base completamente normalizada de líneas/revisiones.
- Retención automática: 48 horas desde el momento de archivar. Se eliminan definitivamente solo las archivadas sin altas/retiradas pendientes. Las activas, canceladas, papelera y archivadas con pendientes no se purgan. Las órdenes que ya estaban archivadas al migrar reciben un margen nuevo de 48 horas (v1 no tenía fecha de archivo explícita). La limpieza se ejecuta en arranque, al consultar el historial y cada minuto mientras el proceso de la app esté vivo; no hay servicio permanente que despierte el teléfono. Si está cerrada, se ejecuta al volver a abrir. No afecta al TPV ni a copias PDF externas.
- LazyColumn/LazyVerticalGrid con claves de IDs estables; las líneas del editor ocupan el ancho completo. `remember` conserva índices de búsqueda, resultados de filtros, cálculos, agrupaciones y totales hasta que cambien las entradas. `derivedStateOf` evita actualizar el botón de vuelta al inicio en cada píxel de scroll. Modelos `val` y transformaciones copy-on-write con colecciones de solo lectura por contrato; no se afirma que todas las colecciones sean persistentes/inmutables a nivel de runtime. Nombres, alias y categorías se normalizan al construir el índice, no por cada tecla. Persistencia y PDF usan IO; los cambios de negocio se calculan en Default. La cola de escrituras serializada tiene un límite de 256 y comunica errores explícitos si no puede aceptar cambios. Una sola instancia Room por proceso usa el contexto de aplicación. Se limpian PDF temporales con más de 24 horas.
- No se cambia el bloqueo de papelera para comandas con registros TPV, ni las reglas de altas/retiradas, ni los permisos de exportación. Las correcciones mantienen la distinción entre cantidad solicitada y registrada.

## Validación

- Ejecutar `bash tools/test-domain.sh` (Kotlin/JVM; la anotación Serializable se sustituye por un stub únicamente en esta prueba).
- Ejecutar `python3 tools/test-sqlite.py` (SQL real extraído del fuente, SQLite de escritorio). Comprueba DDL, índices, paginación, búsqueda, retención y cascadas.
- En GitHub **Compilar y probar Android** ejecuta JUnit, lint y assembleDebug. La CI publica los esquemas Room generados como `esquemas-room`; conserva el esquema v2 en `app/schemas/` antes de futuras migraciones. Se ha añadido **Probar migración Android**, manual, que ejecuta la prueba instrumentada sobre un emulador API 35. No se ha ejecutado aquí: no hay Android SDK ni Gradle y la red del entorno no permite obtenerlos.
- Antes de usar durante un servicio real: comprueba que la instalación actualiza sin perder datos, abre una comanda histórica, crea/reutiliza mesa, edita café, divide una cuenta, confirma una línea y una retirada, archiva/reabre y comprueba exportación. Verifica los precios reales. Mide consumo de RAM y recomposiciones en Android Studio; no se han certificado ausencia de memory leaks ni tiempos de respuesta.
