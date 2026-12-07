# comanda.

**Tus pedidos, bajo control.** Comandero auxiliar Android, offline y de uso personal. Versión de desarrollo `0.1.1` (actualización de catálogo, rendimiento y persistencia). No sustituye el TPV ni emite documentos fiscales.

## Si ya tienes ComandaDroid instalado

Consulta **[la guía de actualización 0.1.1](docs/actualizacion-v0.1.1.md)** antes de sustituir tu APK. Esta versión introduce una migración Room 1→2 y retención de 48 h de archivadas sin pendientes. No desinstales la anterior sin copia: GitHub puede generar APK debug con firmas distintas. Se incluye un respaldo local por ADB y una firma estable opcional. Para el repositorio existente, superpón los archivos de la actualización en su raíz, sin crear otro proyecto. Conserva los cambios propios y compila con el workflow habitual.

## Compilar en GitHub (sin instalar Android Studio)

1. Crea un repositorio nuevo **vacío**, preferiblemente privado, llamado `comanda-android`.
2. Extrae el ZIP. Sube el contenido de la carpeta `comanda-android` a la raíz del repositorio, incluyendo `.github/workflows/android.yml` (la carpeta es oculta). No subas el ZIP como único archivo.
3. En GitHub entra en **Actions → Compilar y probar Android**. El primer push inicia automáticamente la ejecución; también puedes pulsar **Run workflow**.
4. Si el workflow termina en verde, descarga el artefacto **comanda-debug** desde la parte inferior de la ejecución. Extrae `app-debug.apk` del ZIP del artefacto.
5. En tu teléfono Android, abre el APK y permite la instalación desde esa fuente si Android lo solicita. Es una APK de depuración, para pruebas personales; no una publicación oficial.

Con Git desde la terminal (sustituye TU_USUARIO por tu cuenta):

```bash
cd comanda-android
git init
git add .
git commit -m "Primera versión de comanda"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/comanda-android.git
git push -u origin main
```

La acción utiliza Java 17, Gradle 8.9, Android SDK 35, ejecuta tests JUnit, lint y compila el APK. No necesita secretos ni servidor propio. Si falla, consulta el paso rojo y conserva el log; los informes se suben como artefacto cuando existen.

## Android Studio / compilación local

- JDK 17; SDK Android 35; Gradle 8.9; Android Gradle Plugin 8.7.3; Kotlin 2.0.21.
- Android mínimo 8.0 (API 26); probado aquí únicamente el dominio con Kotlin/JVM, **no la app instalada**.
- El ZIP no contiene Gradle Wrapper binario porque el entorno de creación no dispone de Gradle ni acceso a su distribución. La CI instala Gradle de forma explícita. Si tienes Gradle 8.9 local, ejecuta `./tools/bootstrap-wrapper.sh` para generarlo, y versiona `gradlew`, `gradlew.bat` y `gradle/wrapper/`.
- Abre la raíz como proyecto en Android Studio, sincroniza y ejecuta `app` en un emulador o teléfono. O, con Gradle instalado y el SDK configurado:

```bash
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Funciones implementadas en el código

- Bienvenida opcional, selección de zona y apariencia; diseño monocromático inspirado en las referencias, logo proporcionado integrado; modo claro, oscuro y del sistema.
- Cuatro pestañas: Comandas, Carta, Historial, Más. Lista o cuadrícula, filtros por estado, zona y fecha; creación directa, mesas opcionales, detección de mesas activas, duplicación, archivo, cancelación, papelera/restauración y eliminación definitiva limitada.
- Editor con buscador siempre accesible, tolerancia a tildes/alias/erratas pequeñas, categorías, favoritos, frecuentes por uso y modo de vista rápida del pedido. Cantidades, precio histórico, observaciones, modificadores, separación de unidades y productos fuera de carta. Advertencia si la nota contiene una referencia a alergias; no sustituye el protocolo oficial.
- Estados por unidad: cantidades deseadas frente a cantidades confirmadas manualmente en TPV. Los cambios sobre líneas registradas conservan el estado anterior y generan altas/retiradas. Historial de revisiones con antes/después, deshacer la última modificación de líneas si no cambia lo confirmado en TPV. No se pueden cancelar o purgar pedidos con constancia de registro.
- Total calculado con céntimos enteros y aviso de precios desconocidos. División equitativa con resto exacto y por consumo, incluyendo unidades compartidas, cantidades sin asignar e importes restantes.
- Traspaso básico: solo pedidos confirmados con cambios pendientes, filtro por zona/mesa, confirmación manual de línea, una unidad o todas. No concede acceso desde otra aplicación. No es un control de seguridad con PIN.
- PDF estático, vista previa textual, compartir, guardar copia mediante selector de Android e imprimir mediante Android Print Framework; formatos A4, ticket 58/80 mm, cuatro tipos de documento. El PDF de traspaso solo muestra pendientes/correcciones. Las exportaciones no registran nada en el TPV.
- Persistencia privada Room/SQLite; DataStore para preferencias; operaciones de escritura serializadas y guardado automático. Sin backend, sin internet, sin permisos de ubicación/contactos/micrófono/cámara. FileProvider limitado al directorio temporal de exportaciones, permiso URI de lectura, sin importación de comandas ni acceso a la base desde los PDF.

## Catálogo

`app/src/main/assets/catalog.json` es la semilla inicial. `docs/carta-original.txt` conserva el fichero fuente completo: 108 filas de productos, 110 variantes/precios explícitos al expandir tamaños. Se eliminan dos repeticiones exactas de la jarra de sangría, quedando 108 entradas con precio del listado original. Se conservan las denominaciones distintas que podrían ser equivalentes (por ejemplo, cerveza genérica y Mahou): requieren revisión en el TPV. Se crean seis accesos individuales de refrescos/zumos nombrados expresamente en la carta con el precio de su categoría, más ocho referencias sin precio tomadas de las notas/especificación. La versión 0.1.0 contenía 122 registros. La semilla 0.1.1 incluye 153 registros (149 visibles), 18 refrescos, un Café principal y 17 preparaciones, con observaciones agrupadas. Los favoritos iniciales son editables. La cifra de una instalación migrada puede variar si contiene productos personalizados.

El precio común del Café y el Mosto quedan pendientes de confirmar. Las nuevas variedades de refresco usan los 3,40 € genéricos de la carta como referencia provisional. No se añaden cervezas de barril. Comprueba los precios y las variantes con el establecimiento antes de utilizar los totales con clientes. Editar el catálogo no cambia los precios de las comandas existentes.

## Arquitectura

```text
comanda-android/
├── .github/workflows/android.yml    # CI, tests, lint, APK
├── app/
│   ├── build.gradle.kts
│   ├── schemas/                     # exportaciones de esquema Room
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/catalog.json
│       │   ├── res/                 # logo, tema, FileProvider
│       │   └── java/es/comanda/app/
│       │       ├── MainActivity.kt
│       │       ├── domain/Models.kt # lógica pura, búsqueda, precios, revisiones
│       │       ├── data/            # Room, repositorio, ViewModel, DataStore
│       │       ├── ui/              # tema, componentes, navegación y pantallas
│       │       └── export/          # PDF, impresión, compartir
│       └── test/                    # pruebas JUnit
├── docs/                            # especificaciones originales y verificación
├── tools/                           # wrapper opcional y smoke tests
└── settings.gradle.kts
```

Decisión de arquitectura: un agregado JSON por comanda en una fila Room (líneas y auditoría se guardan juntas atómicamente), y un registro separado por producto. Es suficiente para un único camarero y simplifica las escrituras. No es una base normalizada para explotación empresarial; si el volumen crece, migrar a tablas de líneas/revisiones y añadir migraciones verificadas. En v0.1.1 se utilizan revisiones diferenciales, índices SQL, paginación de 30 y recuentos agregados de frecuentes. La medición real de rendimiento y almacenamiento continúa pendiente.

## Estado y límites conocidos

Es **código fuente actualizado**, no un APK compilado ni una aplicación validada en un restaurante. Las comprobaciones locales de dominio y SQL están documentadas en `docs/pruebas-locales-v0.1.1.txt` y `docs/pruebas-sqlite-v0.1.1.txt`. Los tests JUnit, la prueba instrumentada de migración, el procesador de Room, Compose, la instalación y la impresión real aún deben validarse en CI y teléfono. No se simula un resultado de compilación. No hay Gradle Wrapper binario en esta entrega. La integración con impresoras depende del servicio/driver Android y el tamaño físico de papel; los tickets PDF tienen páginas de altura fija y pueden paginarse. La vista previa muestra el contenido textual, no una rasterización de cada página. El PDF compartido es una copia de lectura desde la app; terceros pueden modificar su propia copia, no la base interna.

No están implementadas aún: PIN/biometría, copias de seguridad y restauración protegidas desde la interfaz (sí se incluye herramienta ADB para debug), importación de catálogo, editor avanzado de categorías/alias múltiples estructurados, elegir catálogo vacío durante onboarding, entrada rápida de frases, orden manual individual de favoritos, configuración de modificadores, registro persistente de exportaciones/reimpresiones, limpieza configurable de papelera, notificaciones de espera, filtros de fecha personalizados, traslado/fusión de mesas, estadísticas, impresión térmica directa ESC/POS, roles, pago o integración fiscal. El ajuste de texto sigue el sistema Android; no se incluye un tamaño de fuente independiente ni una familia tipográfica externa. El modo traspaso básico permite volver sin PIN, y el reparto por consumo se calcula en la ventana, no registra pagos ni persiste asignaciones. Los datos se eliminan al desinstalar y las archivadas elegibles caducan a las 48 horas; no usar como única fuente de pedidos importantes. El guardado confirma el commit antes de mostrar los datos; un proceso destruido durante una escritura aún no confirmada puede perderla. No se ha medido todavía la velocidad real frente a Samsung Notes.

Consulta `docs/validacion.md` para el plan de pruebas y `docs/especificacion-visual.md` / `docs/especificacion-funcional.md` para la planificación íntegra.
