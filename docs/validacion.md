# Validación antes de utilizar comanda. durante el servicio

## Ejecutado en el entorno de creación

- Lectura de los dos documentos de planificación completos y carta original.
- Inspección de las imágenes de referencia proporcionadas; logo adaptado como recurso PNG transparente.
- Comprobación automática del catálogo contra cada combinación de nombre/tamaño/precio del TXT.
- Compilación y ejecución de la lógica de negocio aislada con Kotlin/JVM (18 comprobaciones). La anotación Serializable se sustituye por una definición de prueba; no valida serialización, Room ni Android.
- Revisión sintáctica preliminar del código Kotlin sin SDK. No sustituye un build Gradle.

## Pendiente en GitHub Actions

- Resolución de dependencias, generación de código Room/KAPT, compilación Compose, tests JUnit, lint, empaquetado del APK. No se ha ejecutado este workflow en el entorno de creación.

## Prueba manual en un teléfono Android

1. Instalar el APK de depuración, completar bienvenida y alternar temas. Probar omitir, cerrar y abrir. Validar logo, legibilidad, barras del sistema, pantalla pequeña, fuente ampliada.
2. Activar modo avión; crear dos comandas sin mesa y asignar números iguales en zonas diferentes. Detectar mesa duplicada activa; elegir abrir o mantener independiente.
3. Añadir 3 Mahou 1/3, confirmar pedido, registrar 1 unidad en TPV simulado, comprobar estado parcial. Reducir cantidad a cero: debe quedar retirada de 1, nunca borrar silenciosamente lo registrado. Confirmar retirada y revisar auditoría.
4. Añadir dos Nestea y separar uno sin hielo. Editar una línea registrada: verificar retirada de la versión antigua y alta de la nueva. Imprimir solo pendientes y comprobar cantidades.
5. Crear un cortado sin precio y otro producto con precio cero explícito. Confirmar aviso de subtotal incompleto. Cambiar precio de catálogo de Mahou y comprobar que la comanda original mantiene el precio histórico.
6. Dividir 87,50 € entre cuatro (21,88, 21,88, 21,87, 21,87). Dividir por consumo con un plato compartido, comprobar sumas y cantidad restante. Probar números inválidos.
7. Buscar con/sin tildes, alias, erratas pequeñas y variantes; ocultar/agotar producto, verificar que no aparece en editor. Comprobar que favoritos conservan su orden por ID.
8. Crear una comanda y pulsar rápidamente diez veces en producto; verificar guardado. Cerrar y reabrir tras indicador «Guardado automáticamente». Probar giro, cierre forzado y reinicio; comprobar integridad.
9. Confirmar pedido y abrir modo traspaso; un borrador no debe aparecer. Probar línea individual, unidad y todo; salir. Verificar que cambiar o imprimir no cambia automáticamente el registro en TPV.
10. Exportar A4, 58 mm y 80 mm, comprobar páginas, acentos, texto largo y observaciones. Compartir con lector PDF; no debe poder acceder a otros archivos de la app. Editar una copia externa, comprobar que el original no cambia.
11. Imprimir mediante servicio Android compatible. Probar impresora desconectada/cancelación del diálogo; no debe registrarse nada en TPV. Verificar ancho físico y salto de páginas.
12. Archivar con pendientes (advertencia), restaurar, duplicar y cancelar/purgar solo registros nunca confirmados. Probar deshacer sin alterar el baseline oficial.
13. Cronometrar 10 comandas idénticas en Samsung Notes y comanda.; contar toques y errores. Medir carga con varios cientos de comandas. Ajustar densidad y acceso de pulgar si es necesario.

No usar durante el servicio real hasta superar estas pruebas y obtener autorización del establecimiento para impresión y uso de datos.

## Referencias técnicas consultadas

- AGP 8.7, Gradle 8.9, JDK 17 y API 35: https://developer.android.com/build/releases/agp-8-7-0-release-notes
- Room 2.7.2: https://developer.android.com/jetpack/androidx/releases/room
- Compose KeyboardOptions: https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/KeyboardOptions
