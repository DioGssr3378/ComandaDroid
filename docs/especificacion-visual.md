# ESPECIFICACIÓN FUNCIONAL Y VISUAL DEL PROYECTO
## Aplicación móvil auxiliar de comandas
**Versión de planificación 1.0 — Referencia estética: Stoic**

---

# 1. Identidad y propósito del proyecto

Desarrollar una aplicación móvil nativa para Android destinada a funcionar como herramienta auxiliar de trabajo para camareros, permitiendo registrar, organizar, modificar, calcular y compartir comandas de manera rápida, intuitiva y completamente autónoma.

La aplicación debe combinar tres conceptos:

- La inmediatez de una aplicación de notas.
- La organización de un comandero profesional.
- La estética minimalista y moderna de Stoic.

Su propósito no es sustituir el TPV oficial del establecimiento, sino funcionar como una capa intermedia entre la recepción del pedido y su registro definitivo en el sistema del restaurante.

Debe resolver especialmente los problemas derivados de la falta de comanderos, la navegación lenta por catálogos de productos, las cancelaciones prematuras, la organización de mesas distribuidas en diferentes plantas y la necesidad de memorizar pedidos mientras se realizan otras tareas.

La aplicación estará inicialmente orientada al uso personal, sin servidores externos, cuentas obligatorias, suscripciones ni conexiones permanentes a internet.

---

# 2. Dirección artística y lenguaje visual

## 2.1. Concepto estético general

La interfaz estará inspirada directamente en el lenguaje visual de Stoic, tomando como referencia las capturas proporcionadas.

Sus principales características serán:

- Minimalismo monocromático.
- Fondos grisáceos ligeramente diferenciados del blanco puro.
- Tarjetas blancas sobre fondos grises en modo claro.
- Superficies oscuras diferenciadas en modo oscuro.
- Botones principales negros con texto blanco.
- Esquinas ampliamente redondeadas.
- Botones con forma de cápsula.
- Tipografía sans serif moderna y geométrica.
- Jerarquías visuales mediante tamaño, peso y contraste tipográfico.
- Iconografía sencilla, reconocible y consistente.
- Sombras extremadamente suaves, cuando sean necesarias.
- Ausencia de ornamentación innecesaria.
- Distribución limpia, equilibrada y agradable.

Se evitará la apariencia de un TPV tradicional, especialmente las interfaces con botones rectangulares pegados entre sí, colores excesivamente saturados, bordes gruesos, sombras antiguas y elementos visuales tridimensionales.

La aplicación debe transmitir la sensación de ser una herramienta moderna de productividad, no un programa administrativo antiguo trasladado a una pantalla táctil.

## 2.2. Adaptación funcional de la estética

No se copiará literalmente la distribución de las pantallas de bienvenida de Stoic.

Las pantallas de configuración inicial, estados vacíos y confirmaciones podrán tener una composición espaciosa, ilustraciones y grandes encabezados.

Las pantallas operativas, como el registro de productos y las comandas activas, tendrán una mayor densidad de información.

El espacio en blanco debe facilitar la lectura, no limitar innecesariamente la cantidad de productos visibles.

La aplicación debe evitar que el usuario tenga que desplazarse constantemente por listas donde únicamente aparecen cuatro o cinco productos.

---

# 3. Sistema de diseño visual

## 3.1. Paleta cromática

### Modo claro

| Elemento | Color propuesto |
|---|---|
| Fondo general | #F0F0F2 |
| Tarjetas y superficies | #FFFFFF |
| Texto principal | #171717 |
| Texto secundario | #737373 |
| Botones principales | #171717 |
| Texto sobre botón principal | #FFFFFF |
| Superficies seleccionadas | #171717 |
| Separadores | #DADADD |
| Elementos deshabilitados | #B8B8BD |
| Acento opcional | #7E92D5 |

### Modo oscuro

| Elemento | Color propuesto |
|---|---|
| Fondo general | #101012 |
| Tarjetas | #1C1C1F |
| Superficies elevadas | #27272B |
| Texto principal | #F5F5F5 |
| Texto secundario | #A5A5AA |
| Botones principales | #F5F5F5 |
| Texto sobre botón principal | #171717 |
| Separadores | #343438 |

### Colores semánticos

El color se utilizará únicamente cuando transmita información funcional.

- Ámbar: productos pendientes de registrar.
- Verde: productos registrados en el TPV.
- Azul: registro parcial o información operativa.
- Rojo: cancelaciones, errores y acciones destructivas.
- Gris: borradores, elementos archivados o deshabilitados.

Los estados también deberán identificarse mediante texto e iconos. No dependerán exclusivamente del color.

La paleta será predominantemente monocromática. Los colores de estado aparecerán en pequeños indicadores, iconos o etiquetas, no necesariamente en tarjetas completas.

Los códigos de color son una propuesta de diseño basada en las referencias visuales y podrán ajustarse durante el desarrollo.

## 3.2. Tipografía

Se utilizará una familia sans serif de aspecto moderno, limpio y ligeramente geométrico.

Fuentes de referencia:

- Manrope.
- Inter.
- Plus Jakarta Sans.
- DM Sans.

Se recomienda utilizar una sola familia tipográfica en toda la aplicación.

| Elemento | Tamaño orientativo |
|---|---|
| Encabezados de bienvenida | 32–36 sp |
| Títulos de pantalla | 26–30 sp |
| Número de mesa | 24–28 sp |
| Total de comanda | 30–36 sp |
| Títulos de sección | 18–20 sp |
| Nombre del producto | 15–17 sp |
| Texto general | 14–16 sp |
| Información secundaria | 12–14 sp |
| Etiquetas de navegación | 11–13 sp |

Los títulos tendrán un peso semibold o bold. Los textos descriptivos utilizarán un peso regular o medium.

Los importes monetarios y las cantidades utilizarán números tabulares para evitar movimientos visuales cuando cambien sus valores.

Se respetará la configuración de tamaño de fuente del dispositivo.

## 3.3. Geometría y esquinas

Las formas redondeadas serán uno de los elementos más reconocibles del proyecto.

| Componente | Radio orientativo |
|---|---|
| Tarjetas de comandas | 24 dp |
| Tarjetas de productos | 16–20 dp |
| Botones principales | Forma de cápsula |
| Botones secundarios | 18–24 dp |
| Barra de búsqueda | 24–28 dp |
| Ventanas inferiores | 28–32 dp |
| Etiquetas de filtros | Forma de cápsula |
| Controles de cantidad | Circulares |

Las esquinas redondeadas no deberán provocar que se desperdicie espacio operativo.

## 3.4. Espaciado

Se utilizará una escala de espaciado consistente basada en múltiplos de 4 y 8 dp.

- Margen lateral habitual: 16–20 dp.
- Separación entre tarjetas: 8–12 dp.
- Separación entre secciones: 16–24 dp.
- Relleno interno de tarjetas: 12–16 dp.
- Área táctil mínima: 48 × 48 dp.
- Altura habitual de botón principal: 54–60 dp.

Las pantallas operativas utilizarán márgenes más compactos que las pantallas de bienvenida.

## 3.5. Iconografía

Los iconos serán monocromáticos, simples y predominantemente lineales, con extremos redondeados y grosor consistente.

Iconos principales:

- Comandas: portapapeles.
- Carta: libro o cubiertos.
- Historial: reloj.
- Configuración: engranaje.
- Buscar: lupa.
- Añadir: símbolo más.
- Eliminar unidad: símbolo menos.
- Imprimir: impresora.
- Compartir: icono de compartir.
- Dividir cuenta: grupo de personas.
- Registrado: marca de verificación.
- Pendiente: reloj.
- Archivar: caja de archivo.
- Favoritos: estrella.
- Modificar: lápiz.
- Deshacer: flecha curva.
- Traspaso: intercambio de documentos.

Las acciones importantes combinarán icono y texto para evitar ambigüedades.

## 3.6. Animaciones y retroalimentación

Las animaciones deberán ser discretas, rápidas y funcionales.

- Transiciones aproximadas de 120–200 ms.
- Cambios suaves de color al seleccionar elementos.
- Aparición de ventanas inferiores mediante desplazamiento vertical.
- Retroalimentación háptica breve al añadir productos.
- Confirmación visual inmediata al modificar cantidades.
- Animación sutil al actualizar totales.
- Mensaje temporal con opción de deshacer al eliminar una línea.

No se utilizarán animaciones que bloqueen interacciones, pantallas de carga innecesarias ni efectos visuales que ralenticen el trabajo.

Se respetarán los ajustes de reducción de movimiento del dispositivo.

---

# 4. Componentes reutilizables de interfaz

## 4.1. Botón principal

Inspirado en los botones negros ovalados de Stoic.

Características:

- Fondo negro en modo claro.
- Fondo blanco en modo oscuro.
- Texto centrado.
- Tipografía semibold.
- Forma de cápsula.
- Altura aproximada de 56 dp.
- Posibilidad de incorporar un icono.

Ejemplos:

- Nueva comanda.
- Confirmar pedido.
- Añadir producto.
- Marcar como registrado.
- Compartir comanda.

Debe existir una acción principal claramente reconocible en cada pantalla.

## 4.2. Botones secundarios

Tendrán fondo blanco o gris suave en modo claro y superficies elevadas en modo oscuro.

Se utilizarán para acciones complementarias como dividir cuenta, imprimir, compartir o acceder a filtros.

## 4.3. Botones seleccionables

Inspirados en las opciones de selección de Stoic.

Un elemento no seleccionado tendrá fondo blanco y texto negro. Al seleccionarse, invertirá sus colores y tendrá fondo negro con texto blanco.

Se utilizarán en:

- Selección de zona.
- Filtros de comandas.
- Categorías.
- Modificadores.
- Modos de división.
- Formatos de exportación.

## 4.4. Tarjetas

Superficies blancas sobre fondo gris claro, con esquinas redondeadas y separación suficiente.

No tendrán bordes gruesos ni sombras exageradas.

Cada tarjeta agrupará información relacionada, permitiendo identificar inmediatamente qué datos pertenecen a una misma comanda o producto.

## 4.5. Ventanas inferiores

Las operaciones breves se mostrarán preferentemente mediante ventanas que emergen desde la parte inferior de la pantalla.

Se utilizarán para:

- Seleccionar mesa.
- Modificar cantidades.
- Añadir observaciones.
- Crear productos personalizados.
- Dividir cuentas.
- Exportar.
- Seleccionar formatos de impresión.
- Mostrar acciones adicionales.

Esto evitará abandonar innecesariamente la comanda actual y facilitará el uso con una sola mano.

---

# 5. Arquitectura general de navegación

La navegación principal estará organizada en cuatro pestañas:

**Comandas | Carta | Historial | Más**

La barra inferior tendrá una superficie limpia, iconos reconocibles y una indicación clara de la pestaña activa.

La selección podrá representarse mediante una pequeña cápsula contrastada alrededor del icono activo.

Durante la edición de una comanda, la navegación inferior general podrá ocultarse para dejar espacio a las acciones contextuales y al total del pedido.

La aplicación deberá conservar la posición, el estado y los datos de las pantallas al navegar entre ellas.

## Mapa de navegación

- Comandas
  - Nueva comanda.
  - Editar comanda.
  - Seleccionar mesa y zona.
  - Buscador de productos.
  - Editar línea.
  - Producto personalizado.
  - Modificadores.
  - División de cuenta.
  - Cambios y revisiones.
  - Traspaso.
  - Exportación e impresión.
- Carta
  - Buscador global.
  - Categorías.
  - Productos.
  - Favoritos.
  - Frecuentes.
  - Administración del catálogo.
- Historial
  - Comandas archivadas.
  - Comandas canceladas.
  - Detalle histórico.
  - Papelera.
- Más
  - Modo traspaso.
  - Configuración.
  - Gestión de datos.
  - Impresión.
  - Seguridad.
  - Estadísticas personales futuras.

---

# 6. Configuración inicial de la aplicación

## 6.1. Pantalla de bienvenida

La pantalla de bienvenida será la que conserve de manera más evidente la estética de Stoic.

Composición:

- Fondo gris claro.
- Nombre de la aplicación en minúsculas o mediante una identidad tipográfica sencilla.
- Ilustración monocromática de una libreta de pedidos, bandeja o ticket.
- Mensaje breve centrado.
- Botón negro ovalado en la parte inferior.

Texto sugerido:

**Tus pedidos, bajo control.**

Una forma más rápida de trabajar.

Botón: **Comenzar**

El nombre y logotipo definitivos se decidirán posteriormente.

## 6.2. Selección de zonas

Encabezado:

**¿Dónde trabajas habitualmente?**

Opciones grandes seleccionables:

- Planta inferior.
- Planta superior.
- Barra.
- Terraza.
- Otra zona.

Las zonas deberán poder personalizarse posteriormente.

La zona seleccionada podrá utilizarse como filtro predeterminado al comenzar la jornada.

## 6.3. Configuración de carta

Encabezado:

**Tu carta, siempre a mano.**

Opciones:

- Utilizar carta de La Revolcona.
- Crear un catálogo propio.
- Configurar más tarde.

El catálogo inicial incluirá los productos extraídos de la carta digital, previa comprobación de precios, variantes y consumiciones disponibles en el establecimiento.

## 6.4. Apariencia

Opciones:

- Claro.
- Oscuro.
- Según el dispositivo.

Se mostrarán pequeñas previsualizaciones de cada tema.

## 6.5. Finalización

Mensaje:

**Todo listo para tu próximo servicio.**

Botón principal:

**Empezar a trabajar**

La configuración inicial será breve, opcional y no volverá a aparecer durante el uso habitual.

No se solicitarán datos personales innecesarios, edad, correo electrónico ni registro de usuario.

---

# 7. Pantalla principal: Comandas

## 7.1. Objetivo

Permitir consultar todas las comandas activas, identificar pedidos pendientes y abrir una nueva comanda inmediatamente.

Será la pantalla predeterminada al iniciar la aplicación.

## 7.2. Encabezado

Título grande alineado a la izquierda:

**Comandas**

Debajo aparecerá un resumen discreto:

6 activas · 3 pendientes de registrar

A la derecha se situarán los iconos de búsqueda adicional, filtros y acciones generales, según el espacio disponible.

No habrá encabezados decorativos que ocupen una parte excesiva de la pantalla.

## 7.3. Barra de búsqueda

Barra redondeada de ancho completo.

Texto orientativo:

Buscar mesa o comanda...

Permitirá encontrar comandas por:

- Número de mesa.
- Zona.
- Identificador.
- Etiqueta personalizada.
- Producto contenido en la comanda.

## 7.4. Filtros rápidos

Filtros de estado:

- Todas.
- Pendientes.
- Parciales.
- Registradas.

Filtros de zona independientes:

- Todas las zonas.
- Abajo.
- Arriba.
- Barra.
- Terraza.

Las opciones seleccionadas utilizarán una cápsula negra con texto blanco en modo claro.

No será necesario navegar a otra pantalla para cambiar de planta.

## 7.5. Tarjetas de comandas

Las comandas podrán visualizarse mediante una cuadrícula de dos columnas, inspirada en las aplicaciones de notas.

Cada tarjeta mostrará:

- Número de mesa destacado.
- Zona.
- Estado de registro.
- Hora o tiempo transcurrido.
- Resumen de los productos.
- Cantidad de productos adicionales si no caben todos.
- Total estimado.
- Indicador de modificaciones pendientes, cuando corresponda.

Ejemplo:

**Mesa 18**

Planta inferior

2 × Mahou 1/3

1 × Calamares

**22,70 €**

Pendiente · 19:24

El número de mesa y el total serán los elementos tipográficos dominantes.

Las comandas sin mesa mostrarán un identificador temporal y el texto «Sin mesa asignada».

Se ofrecerá una vista alternativa de lista compacta para mostrar más información simultáneamente.

## 7.6. Acciones rápidas

Mediante un menú contextual accesible:

- Abrir.
- Cambiar mesa.
- Cambiar zona.
- Compartir.
- Imprimir.
- Duplicar.
- Marcar como registrada.
- Archivar.
- Cancelar localmente.

Las acciones destructivas tendrán protección mediante confirmación o posibilidad de deshacer.

No se podrá eliminar silenciosamente una comanda con productos ya registrados en el TPV.

## 7.7. Nueva comanda

En la parte inferior se situará una acción principal negra y ovalada:

**+ Nueva comanda**

Deberá ser accesible con el pulgar y permanecer visible durante el desplazamiento.

Al pulsarla, se abrirá directamente el editor, sin exigir previamente seleccionar mesa, zona o número de personas.

## 7.8. Estado vacío

Cuando no existan comandas activas, se mostrará una ilustración monocromática sencilla acompañada del mensaje:

**Todo bajo control.**

Todavía no tienes comandas activas.

Botón: Nueva comanda.

---

# 8. Pantalla de creación y edición de comandas

Esta será la pantalla más importante de la aplicación y la que deberá recibir mayor atención durante el desarrollo.

## 8.1. Encabezado

El encabezado mostrará:

- Flecha para regresar.
- Número de mesa o «Nueva comanda».
- Zona asignada.
- Estado de registro.
- Menú contextual.
- Indicador discreto de guardado.

Si todavía no existe una mesa asignada, aparecerá una cápsula:

**+ Asignar mesa**

El usuario podrá comenzar a introducir productos inmediatamente.

## 8.2. Buscador permanente

La barra de búsqueda estará situada inmediatamente debajo del encabezado.

Características:

- Fondo blanco o superficie contrastada.
- Esquinas redondeadas.
- Icono de lupa.
- Botón para limpiar la búsqueda.
- Autocorrección desactivada en este campo.
- Resultados actualizados mientras se escribe.

El buscador nunca deberá estar escondido dentro de un menú adicional.

Al seleccionar un producto, el usuario podrá conservar la búsqueda para añadir más unidades o limpiarla inmediatamente.

## 8.3. Accesos rápidos

Debajo del buscador existirán accesos mediante cápsulas:

- Favoritos.
- Frecuentes.
- Cervezas.
- Vinos.
- Cafés.
- Refrescos.
- Raciones.
- Más categorías.

Los productos frecuentes podrán fijarse manualmente.

El orden de los productos fijados no deberá cambiar automáticamente, para favorecer la memoria muscular del usuario.

## 8.4. Catálogo operativo

Los productos se representarán preferentemente mediante tarjetas compactas o filas, sin fotografías grandes.

Cada producto mostrará:

- Nombre.
- Variante o tamaño.
- Precio unitario.
- Botón de adición.
- Cantidad seleccionada, cuando exista.

Una pulsación sobre el producto lo añadirá al pedido.

Las variantes con precios diferentes serán distinguibles antes de añadirlas. Por ejemplo, Mahou 1/5 y Mahou 1/3 no podrán confundirse.

Se utilizará una distribución adaptable que permita mostrar una cantidad razonable de productos simultáneamente.

## 8.5. Pedido actual

La comanda estará compuesta por líneas independientes.

Cada línea incluirá:

- Nombre del producto.
- Cantidad.
- Precio unitario.
- Subtotal.
- Observaciones.
- Estado de registro.
- Controles de cantidad.

Ejemplo:

**Mahou 1/3**

3,90 € / unidad

[ − ] 2 [ + ]     7,80 €

Los botones de cantidad serán circulares, con áreas táctiles suficientemente grandes.

Si un producto tiene una observación, aparecerá debajo del nombre en texto secundario.

Dos productos iguales con modificadores diferentes deberán aparecer como líneas diferenciadas.

Ejemplo:

1 × Nestea

1 × Nestea · Sin hielo

No se deberán agrupar automáticamente como dos unidades idénticas.

## 8.6. Separación operativa

Cuando existan productos registrados y pendientes, la pantalla mostrará dos secciones claramente diferenciadas:

**Pendientes de registrar**

Productos que todavía deben introducirse en el TPV.

**Registrados en TPV**

Productos cuya introducción fue confirmada manualmente.

Los productos registrados no desaparecerán de la comanda, ya que siguen formando parte del cálculo total de la mesa.

## 8.7. Resumen inferior fijo

La parte inferior de la pantalla contendrá un panel persistente con:

- Cantidad de unidades.
- Total estimado.
- Indicador de precios pendientes.
- Acción principal contextual.
- Acceso a acciones complementarias.

Ejemplo:

4 productos · 6 unidades

**Total: 35,30 €**

Acción principal:

Confirmar pedido o Ver pendientes, según el estado.

Acciones secundarias:

- Dividir.
- Imprimir.
- Compartir.

El panel deberá adaptarse al teclado para evitar que este oculte las acciones imprescindibles.

## 8.8. Guardado automático

Cada modificación deberá almacenarse automáticamente.

El usuario podrá cerrar la aplicación, bloquear el teléfono o cambiar de pantalla sin perder el pedido.

No será necesario pulsar un botón de guardar cada vez que se añada un producto.

El botón de confirmar pedido representará un cambio de estado operativo, no el almacenamiento de los datos.

---

# 9. Selector de mesa y zona

La asignación de mesa se realizará preferentemente mediante una ventana inferior.

## Contenido

- Título: Asignar mesa.
- Campo numérico grande.
- Teclado numérico.
- Mesas recientes.
- Zonas disponibles.
- Opción de continuar sin mesa.

Las zonas tendrán el diseño de opciones seleccionables inspirado en Stoic:

- Planta inferior.
- Planta superior.
- Barra.
- Terraza.

La opción seleccionada invertirá sus colores.

## Reglas

- No es obligatorio asignar mesa al comenzar.
- Se podrá cambiar posteriormente.
- El número de mesa será independiente de la cantidad de productos.
- Cada comanda tendrá un identificador interno único.
- Una mesa reutilizada por otros clientes deberá generar una nueva comanda.
- Si existe otra comanda activa para esa misma mesa y zona, se ofrecerá abrirla o crear un pedido independiente de forma explícita.

---

# 10. Buscador inteligente y entrada rápida

El buscador será una funcionalidad central, no complementaria.

## Capacidades

- Buscar por nombre completo.
- Buscar por fragmentos del nombre.
- Ignorar mayúsculas y minúsculas.
- Ignorar tildes.
- Reconocer alias personalizados.
- Reconocer abreviaturas.
- Tolerar errores ortográficos pequeños.
- Buscar por categorías y variantes.
- Priorizar coincidencias exactas.
- Priorizar productos frecuentes entre coincidencias similares.

Ejemplos:

| Entrada | Resultado esperado |
|---|---|
| croq | Croquetas de jamón |
| tercio | Cervezas de 1/3 |
| ribera | Vinos Ribera del Duero |
| cort | Cortado |
| neste | Nestea |
| sin gluten | Cervezas sin gluten |
| zumo tom | Zumo de tomate |

Los alias ambiguos nunca deberán añadir automáticamente un producto incorrecto.

## Entrada rápida estructurada

En una fase posterior podrá incorporarse una entrada rápida que interprete expresiones como:

- 4 dobles.
- 2 cortados.
- 1 Nestea sin hielo.

El sistema mostrará una coincidencia para confirmar cuando exista ambigüedad.

Esta función deberá trabajar localmente, sin necesidad de inteligencia artificial en la nube.

## Resultados de búsqueda

Cada resultado incluirá el nombre, precio, variante y botón de adición.

La búsqueda utilizará el máximo espacio de pantalla disponible, evitando ventanas pequeñas con desplazamiento limitado.

Si no existen resultados:

**No encontramos ese producto.**

Acciones:

- Revisar búsqueda.
- Añadir producto personalizado.

---

# 11. Pantalla de carta

## Objetivo

Consultar y gestionar el catálogo de productos independientemente de las comandas activas.

## Encabezado

**Carta**

Texto secundario con el número de productos disponibles.

Barra de búsqueda permanente.

## Categorías

Las categorías se mostrarán mediante tarjetas redondeadas o filas agrupadas.

- Raciones y tapas.
- Carnes.
- Pescados.
- Embutidos y quesos.
- Postres.
- Cervezas.
- Vinos tintos.
- Vinos blancos.
- Cavas.
- Sangrías.
- Jerez y generosos.
- Cafés e infusiones.
- Refrescos.
- Zumos.
- Licores y combinados.
- Agua, pan y extras.
- Productos personalizados.

Las categorías utilizarán pequeños iconos monocromáticos, sin necesidad de fotografías.

La clasificación será editable.

## Detalle de producto

Al abrir un producto se mostrará:

- Nombre.
- Precio.
- Categoría.
- Variantes.
- Alias.
- Estado de disponibilidad.
- Fecha de última modificación del precio.
- Favorito.
- Acceso para añadir a una comanda.

## Administración del catálogo

Permitirá:

- Crear productos.
- Editar nombres.
- Cambiar precios.
- Añadir variantes.
- Configurar alias.
- Ocultar productos.
- Marcar productos como agotados.
- Restaurar disponibilidad.
- Organizar categorías.

La eliminación de un producto del catálogo no deberá borrar sus registros históricos.

Los productos duplicados de la carta digital deberán revisarse para evitar que una misma consumición aparezca innecesariamente varias veces, conservando las variantes legítimas.

---

# 12. Productos personalizados

Se abrirá una ventana inferior con el título:

**Añadir producto**

Campos:

- Nombre del producto.
- Cantidad.
- Precio unitario.
- Observaciones.
- Categoría opcional.
- Guardar también en el catálogo, opcionalmente.

El campo de precio utilizará teclado decimal.

La cantidad será modificable mediante botones circulares.

Botón principal:

**Añadir a comanda**

Si el precio no se conoce, se permitirá añadir el producto indicando expresamente:

Precio pendiente de confirmar.

Nunca se interpretará automáticamente un precio desconocido como 0 €.

Los totales incompletos deberán mostrarse como subtotales conocidos o estimaciones incompletas.

---

# 13. Edición de líneas y modificadores

Al pulsar una línea del pedido, se abrirá una ventana inferior.

## Encabezado

Nombre del producto en tipografía destacada.

Debajo, precio unitario y variante.

## Controles

- Cantidad.
- Precio manual, cuando corresponda.
- Observación libre.
- Modificadores rápidos.
- Estado de registro.
- Eliminar producto.

## Modificadores

Se representarán mediante cápsulas seleccionables inspiradas en Stoic.

Ejemplos para bebidas:

- Sin hielo.
- Con hielo.
- Con limón.
- Sin limón.
- Del tiempo.

Ejemplos para comida:

- Poco hecho.
- Al punto.
- Muy hecho.
- Sin cebolla.
- Sin salsa.
- Para compartir.
- Para llevar.

Los modificadores podrán personalizarse desde configuración.

Si solo una unidad de un producto requiere un modificador, deberá poder separarse de las demás sin volver a introducir el pedido completo.

Las observaciones relacionadas con alergias se identificarán de manera destacada y deberán comunicarse mediante el procedimiento oficial del restaurante.

La aplicación no certificará que un alimento sea seguro para una persona alérgica.

---

# 14. División de cuenta

Esta pantalla estará inspirada en las tarjetas de selección y los grandes valores tipográficos de Stoic.

## Encabezado

**Dividir cuenta**

En la parte superior se mostrará el total estimado mediante tipografía grande.

Ejemplo:

**87,50 €**

## Selección de modalidad

Dos opciones mediante cápsulas:

- A partes iguales.
- Por consumo.

## División equitativa

Tarjeta central con el número de personas.

Controles:

[ − ] 4 [ + ]

El número podrá introducirse directamente mediante teclado numérico.

El resultado aparecerá inmediatamente:

**21,87–21,88 € por persona**

Desglose:

- 2 personas: 21,88 €.
- 2 personas: 21,87 €.

El importe repartido deberá coincidir exactamente con el total original.

## División por consumo

Se crearán grupos identificados como Persona 1, Persona 2, etc.

Cada producto podrá asignarse a una persona o repartirse entre varias.

Se contemplarán cantidades parciales y platos compartidos.

La pantalla mostrará:

- Importe por persona.
- Productos asignados.
- Productos pendientes de asignar.
- Total restante.

No podrá considerarse completa una división que omita productos o que duplique sus importes.

La división será una herramienta de cálculo auxiliar, no un registro de pagos ni una operación fiscal.

Si existen precios desconocidos, se advertirá al usuario antes de presentar la división como definitiva.

---

# 15. Modo traspaso a compañero

## Objetivo

Permitir que otro camarero consulte y registre las comandas pendientes utilizando el TPV oficial, sin necesidad de entregarle acceso completo a la aplicación.

## Diseño

Pantalla simplificada de alto contraste.

Encabezado:

**Traspaso**

Texto secundario:

Pedidos pendientes de registrar.

Filtros por zona y mesa.

Cada tarjeta mostrará exclusivamente:

- Número de mesa.
- Zona.
- Productos pendientes.
- Cantidades.
- Observaciones.
- Modificaciones pendientes.
- Total correspondiente, si se conoce.

## Acciones

- Marcar unidades individuales como registradas.
- Marcar una línea completa.
- Marcar todos los pendientes de una comanda.
- Consultar una modificación.
- Imprimir o compartir.

La confirmación deberá realizarse después de introducir los productos en el TPV.

## Restricciones

Durante el modo traspaso no se podrá:

- Eliminar comandas.
- Modificar precios.
- Editar el catálogo.
- Acceder a copias de seguridad.
- Cambiar configuraciones.
- Consultar comandas no incluidas en el traspaso, si se activa esa restricción.

Podrá protegerse la salida del modo traspaso mediante PIN o autenticación local.

También podrá contemplarse la fijación de aplicaciones de Android como protección adicional del dispositivo.

---

# 16. Gestión de modificaciones y revisiones

## Objetivo

Evitar duplicar productos o perder cancelaciones cuando una comanda ya ha sido registrada total o parcialmente en el TPV.

## Antes del registro oficial

Los productos podrán añadirse, retirarse o modificarse libremente.

Los cambios no necesitarán permisos administrativos porque todavía afectan únicamente al borrador local.

## Después del registro oficial

Si el usuario modifica una unidad ya registrada, la aplicación conservará constancia del registro anterior.

Se generará una corrección pendiente.

Ejemplo:

**Mesa 18 — Modificación 03**

Añadir:

+ 1 × Mahou 1/3

Retirar:

− 1 × Nestea

Estas modificaciones deberán comunicarse y ejecutarse mediante el procedimiento oficial del restaurante.

Una retirada local no implica que el producto haya sido eliminado del TPV.

## Diseño visual

- Tarjetas blancas o superficies oscuras diferenciadas.
- Iconos de adición y retirada.
- Identificación de revisión.
- Fecha y hora.
- Estado de confirmación.
- Acciones para compartir o imprimir únicamente los cambios.

## Reglas

- Cada modificación relevante generará una revisión.
- Las revisiones compartidas conservarán su contenido original.
- Se identificará claramente una reimpresión.
- Los cambios posteriores no alterarán los documentos ya exportados.
- La aplicación podrá advertir que un documento pertenece a una revisión anterior.

---

# 17. Historial de comandas

## Encabezado

**Historial**

Barra de búsqueda.

Filtros:

- Hoy.
- Ayer.
- Esta semana.
- Este mes.
- Intervalo personalizado.
- Zona.
- Archivadas.
- Canceladas.

## Diseño

Las comandas se agruparán cronológicamente mediante encabezados de fecha.

Cada tarjeta contendrá:

- Mesa.
- Zona.
- Fecha.
- Hora.
- Total histórico.
- Estado.
- Cantidad de productos.

El diseño será más discreto que el de las comandas activas, ya que no necesita destacar acciones urgentes.

## Detalle histórico

Permitirá consultar:

- Productos originales.
- Precios históricos.
- Observaciones.
- Estado de registro.
- Revisiones.
- Cancelaciones.
- Exportaciones anteriores.

## Acciones

- Consultar.
- Duplicar como nueva comanda.
- Reabrir cuando corresponda al mismo servicio.
- Compartir.
- Imprimir.
- Enviar a papelera cuando sea permitido.

Duplicar una comanda generará un identificador nuevo y productos pendientes de registrar.

No heredará automáticamente el estado registrado de la comanda original.

---

# 18. Papelera y recuperación

Las comandas eliminadas localmente podrán almacenarse temporalmente en una papelera.

Al eliminar una línea o una comanda se mostrará una notificación inferior:

Producto eliminado. **Deshacer**

La recuperación será accesible sin navegar a configuraciones complejas.

Las comandas que contengan registros oficiales confirmados no podrán descartarse de manera que se pierda silenciosamente la constancia de dichos registros.

El plazo de conservación de la papelera podrá configurarse.

Las eliminaciones definitivas requerirán confirmación explícita.

---

# 19. Exportación, compartición e impresión

## Diseño de interfaz

Al seleccionar exportar se abrirá una ventana inferior.

Encabezado:

**Compartir comanda**

## Tipo de documento

Opciones seleccionables:

- Comanda completa.
- Productos pendientes.
- Modificación.
- Resumen de cuenta.

## Formato

- PDF estándar.
- A4.
- Ticket de 58 mm.
- Ticket de 80 mm.

## Vista previa

Se mostrará una previsualización monocromática similar a un ticket físico.

Información:

- Nombre del establecimiento.
- Mesa y zona.
- Identificador de comanda.
- Número de revisión.
- Fecha y hora.
- Cantidades.
- Nombres de productos.
- Observaciones.
- Precios, cuando corresponda.
- Total o subtotal conocido.
- Estado del registro.

Pie obligatorio:

**Comanda auxiliar — Documento interno no fiscal.**

## Acciones

- Compartir PDF.
- Guardar copia.
- Imprimir.
- Volver.

## Seguridad de exportación

Los documentos serán copias estáticas independientes de los registros originales.

La aplicación compartirá archivos mediante permisos temporales de lectura utilizando mecanismos seguros de Android.

No se compartirán:

- Bases de datos internas.
- Archivos ejecutables.
- Consultas SQL.
- Datos privados innecesarios.
- Archivos que permitan modificar directamente las comandas originales.

Los PDF no deberán incluir JavaScript, formularios activos ni contenido ejecutable.

La aplicación no aceptará PDFs de comandas como mecanismo para modificar pedidos internos.

Aunque un destinatario pueda editar una copia mediante herramientas externas, esa modificación no tendrá efecto sobre los datos originales de la aplicación.

La impresión directa dependerá de la compatibilidad de las impresoras disponibles y de la autorización del establecimiento.

Imprimir o compartir nunca marcará automáticamente una comanda como registrada.

---

# 20. Configuración

La pantalla de configuración seguirá especialmente el diseño de tarjetas agrupadas de Stoic.

Cada grupo tendrá un encabezado discreto y una tarjeta blanca con filas separadas mediante líneas finas.

## Apariencia

- Tema claro.
- Tema oscuro.
- Tema del sistema.
- Tamaño de texto.
- Densidad de tarjetas.
- Vista de lista o cuadrícula.
- Reducción de animaciones.

## Operativa

- Zona predeterminada.
- Gestión de zonas.
- Mesas recientes.
- Favoritos fijados.
- Orden de productos frecuentes.
- Alias de búsqueda.
- Modificadores rápidos.
- Vibración.
- Avisos de pedidos pendientes.
- Modo de uso con una mano.

## Catálogo

- Administrar productos.
- Administrar categorías.
- Actualizar precios.
- Importar catálogo mediante un formato estructurado validado.
- Restaurar disponibilidad.
- Revisar productos duplicados.

## Seguridad

- Bloqueo opcional de aplicación.
- PIN.
- Autenticación biométrica cuando esté disponible.
- Protección del modo traspaso.
- Restricciones de acceso.

## Datos

- Copias de seguridad.
- Restauración validada.
- Gestión del historial.
- Papelera.
- Eliminación definitiva de datos.

Las funciones de importación de catálogo y restauración serán operaciones específicas, separadas de la compartición de comandas y con validación estricta de formato y contenido.

## Impresión

- Formato predeterminado.
- Tamaño del ticket.
- Impresora preferida, si es compatible.
- Mostrar u ocultar precios.
- Vista previa.
- Opciones de reimpresión.

## Acerca de

- Versión de aplicación.
- Información del desarrollador.
- Política de almacenamiento local.
- Descripción del propósito auxiliar de la aplicación.

---

# 21. Estados y ciclo de vida de una comanda

## Borrador

Pedido que todavía se está tomando.

Permite modificaciones libres.

## Pendiente

Pedido confirmado por el cliente, todavía no registrado oficialmente.

Debe comunicarse mediante el procedimiento correspondiente del restaurante.

## Parcialmente registrada

Algunas unidades ya están registradas en el TPV y otras siguen pendientes.

## Registrada

Todas las unidades y modificaciones han sido confirmadas manualmente en el TPV.

Este estado no significa que la cuenta esté cobrada ni que la comida haya sido preparada o servida.

## Modificación pendiente

Existe una diferencia entre el pedido actual y lo registrado anteriormente en el sistema oficial.

## Archivada

Comanda cuyo servicio ha finalizado y que se conserva en el historial.

Si contiene registros o correcciones pendientes, la aplicación deberá advertirlo antes de permitir su archivo.

## Cancelada localmente

Comanda descartada antes de su registro oficial.

## Entregada al compañero

Se conservará como información adicional de traspaso, no como prueba de registro en el TPV.

Los estados de registro, traspaso y archivo deberán tratarse como dimensiones diferenciadas cuando sea necesario.

Una comanda puede haber sido compartida y continuar pendiente.

---

# 22. Reglas de negocio y tratamiento de datos

## Identificación

- Cada comanda tendrá un identificador único.
- El número de mesa no será la clave principal.
- Cada línea tendrá su propio identificador.
- Las zonas serán configurables.
- Los números de mesa podrán reutilizarse en servicios diferentes.

## Cantidades

- Se podrán registrar varias unidades.
- Las cantidades no podrán ser negativas.
- Una misma línea podrá contener unidades registradas y pendientes.
- Los modificadores diferentes generarán líneas diferenciadas.
- Las cancelaciones posteriores al registro se representarán mediante correcciones.

## Precios

- Los importes se almacenarán como céntimos enteros.
- No se utilizarán números de coma flotante para cálculos monetarios.
- Cada línea conservará el precio aplicado en el momento de su creación.
- Los cambios de catálogo no alterarán comandas históricas.
- Los precios desconocidos no equivaldrán a cero.
- Los totales serán estimaciones auxiliares que deberán concordar con el TPV oficial.

## Persistencia

- Guardado automático.
- Operaciones de base de datos transaccionales.
- Recuperación después del cierre inesperado de la aplicación.
- Conservación de los pedidos al reiniciar el teléfono.
- Historial de cambios relevantes.

## Registro en TPV

La aplicación no tendrá conocimiento automático del contenido del TPV.

Todo estado registrado dependerá de una confirmación humana.

No se inferirá el registro a partir de una impresión, exportación o entrega a un compañero.

---

# 23. Flujos operativos principales

## Flujo 1. Tomar un pedido

1. Abrir la aplicación.
2. Pulsar Nueva comanda.
3. Buscar o seleccionar un producto frecuente.
4. Añadir unidades.
5. Introducir observaciones.
6. Asignar mesa y zona cuando sea necesario.
7. Confirmar el pedido.
8. Registrar o comunicar el pedido mediante el procedimiento oficial.

## Flujo 2. Cliente cambia de opinión

1. Abrir la comanda.
2. Retirar el producto anterior.
3. Añadir el nuevo producto.
4. Actualizar cantidades.
5. Continuar el servicio.

Si los productos anteriores no estaban registrados, no se genera una cancelación oficial.

## Flujo 3. Registrar una comanda parcialmente

1. Abrir el pedido pendiente.
2. Introducir productos en el TPV.
3. Marcar las unidades correspondientes.
4. Conservar el resto como pendiente.

## Flujo 4. Traspasar al compañero

1. Abrir modo traspaso.
2. Seleccionar las comandas.
3. Entregar el teléfono o compartir una copia.
4. Registrar los productos en el TPV.
5. Confirmar manualmente las unidades registradas.

## Flujo 5. Dividir cuenta

1. Abrir comanda.
2. Pulsar Dividir.
3. Seleccionar modalidad.
4. Introducir número de personas o asignar consumos.
5. Consultar los importes.
6. Realizar el cobro mediante el sistema oficial.

## Flujo 6. Modificar un pedido registrado

1. Abrir comanda.
2. Realizar modificación.
3. Generar corrección pendiente.
4. Comunicarla al responsable o compañero.
5. Ejecutar el cambio mediante el TPV.
6. Confirmar la corrección.

## Flujo 7. Finalizar servicio

1. Comprobar si existen registros pendientes.
2. Revisar precios desconocidos.
3. Completar las operaciones oficiales.
4. Archivar la comanda.
5. Conservarla en el historial.

---

# 24. Arquitectura tecnológica propuesta

Sin comenzar todavía la programación, se establece la siguiente arquitectura inicial:

| Componente | Tecnología propuesta |
|---|---|
| Plataforma | Android |
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose |
| Sistema de diseño | Material 3 personalizado |
| Arquitectura | MVVM |
| Base de datos | SQLite mediante Room |
| Preferencias | DataStore |
| Exportación | PDF |
| Compartición | Android FileProvider |
| Impresión | Android Print Framework |
| Autenticación opcional | PIN y biometría local |
| Conexión a internet | No requerida |
| Servidor externo | Ninguno |

Material 3 se utilizará como base técnica para componentes, accesibilidad y comportamiento, pero deberá personalizarse visualmente para conseguir la estética monocromática, redondeada y minimalista de las referencias proporcionadas.

## Entidades principales

- Comanda.
- Línea de comanda.
- Producto.
- Variante.
- Categoría.
- Zona.
- Modificador.
- Alias.
- Registro de unidades.
- Revisión.
- Corrección.
- Exportación.
- Preferencias.

La arquitectura deberá mantener separadas la interfaz, las reglas de negocio y la persistencia de datos.

---

# 25. Seguridad y privacidad

La aplicación seguirá una filosofía de permisos mínimos.

No requerirá acceso injustificado a:

- Contactos.
- Ubicación.
- Micrófono.
- Cámara.
- Archivos personales.
- Identificadores publicitarios.

Los permisos adicionales de impresión o conexión con dispositivos se solicitarán únicamente cuando sean necesarios.

## Medidas

- Base de datos en almacenamiento privado.
- Consultas parametrizadas.
- Validación de campos y cantidades.
- Protección de importaciones y restauraciones.
- Exportaciones independientes del almacenamiento original.
- Permisos temporales de lectura.
- Eliminación periódica de archivos temporales.
- Protección opcional del modo traspaso.
- Copias de seguridad protegidas.
- Ausencia de datos personales de clientes innecesarios.
- Sin telemetría ni publicidad obligatoria.

La aplicación deberá utilizarse conforme a las normas internas del establecimiento.

No realizará modificaciones directas en el TPV, no emitirá facturas fiscales ni enviará automáticamente pedidos a cocina.

---

# 26. Optimización para condiciones reales de trabajo

La experiencia se diseñará teniendo en cuenta que el camarero puede:

- Estar de pie.
- Caminar entre mesas.
- Sujetar una bandeja.
- Utilizar el móvil con una sola mano.
- Trabajar con poca iluminación.
- Atender a varias personas simultáneamente.
- Recibir interrupciones.
- Tener poca batería.
- Carecer de conexión a internet.

Por tanto:

- Las acciones habituales estarán al alcance del pulgar.
- Los controles serán grandes.
- El contraste será elevado.
- La navegación será mínima.
- Las cantidades se modificarán sin abandonar la pantalla.
- Las búsquedas serán instantáneas.
- El teclado no ocultará información crítica.
- El estado del pedido se conservará ante interrupciones.
- Los botones frecuentes mantendrán posiciones estables.
- Los avisos serán discretos y no bloquearán operaciones normales.

La estética deberá mantenerse consistente tanto en pantallas compactas como en dispositivos de mayor tamaño.

---

# 27. Primera versión funcional — MVP

La primera versión incluirá:

- Sistema visual base.
- Modo claro y oscuro.
- CRUD de comandas.
- Asignación opcional de mesas y zonas.
- Catálogo inicial de productos.
- Buscador por nombres, variantes y alias.
- Cantidades y subtotales.
- Observaciones.
- Modificadores básicos.
- Productos personalizados.
- Guardado automático.
- Funcionamiento offline.
- Favoritos manuales.
- Historial básico.
- Estados por comanda, línea y cantidad.
- Correcciones de productos registrados.
- Recuperación básica de eliminaciones.
- División equitativa de cuenta.
- Modo traspaso básico.
- Exportación a PDF.
- Compartición segura.

El MVP deberá ser suficientemente completo para utilizarse durante un servicio real, sin depender de funciones futuras para conservar los pedidos o distinguir los productos registrados.

---

# 28. Segunda fase

Funciones de ampliación:

- División por consumo.
- Entrada rápida estructurada.
- Frecuentes automáticos.
- Impresión térmica directa.
- Configuración avanzada de tickets.
- Gestión avanzada de revisiones.
- Papelera completa.
- Copias de seguridad protegidas.
- Autenticación biométrica.
- Modo traspaso avanzado.
- Personalización de accesos rápidos.
- Gestión de mesas trasladadas o fusionadas.
- Estadísticas personales.
- Indicadores de tiempos de espera.
- Organización por jornadas.
- Importación avanzada de catálogos.

Las ampliaciones deberán respetar la misma arquitectura y lenguaje visual.

---

# 29. Funcionalidades fuera del alcance inicial

No se desarrollarán inicialmente:

- Facturación fiscal.
- Procesamiento de pagos.
- Conexión directa al TPV.
- Comunicación automática con cocina.
- Gestión empresarial de inventario.
- Control de empleados.
- Sistemas administrativos complejos.
- Sincronización multiusuario.
- Servidores externos.
- Suscripciones.
- Publicidad.
- Inteligencia artificial en la nube.
- Redes sociales.

Estas funciones no contribuyen directamente al objetivo inmediato del proyecto y aumentarían su complejidad.

---

# 30. Criterios de aceptación

La aplicación se considerará exitosa cuando cumpla los siguientes objetivos de diseño:

| Operación | Objetivo |
|---|---|
| Crear una comanda | Una pulsación desde inicio |
| Añadir producto frecuente | Una pulsación |
| Cambiar cantidad | Una pulsación |
| Encontrar producto | Menos de 3 segundos |
| Asignar mesa | Acceso inmediato |
| Consultar total | Visible permanentemente durante la edición |
| Dividir cuenta | Menos de 5 segundos |
| Guardar cambios | Automático |
| Recuperar pedido tras cierre | Automático |
| Gestionar comandas sin internet | Totalmente funcional |
| Consultar pendientes | Sin navegación innecesaria |

Los tiempos son metas de usabilidad que deberán verificarse mediante pruebas reales.

## Pruebas necesarias

- Pedidos de múltiples mesas simultáneamente.
- Productos con cantidades diferentes.
- Cancelaciones antes del registro.
- Cancelaciones después del registro.
- Registro parcial.
- Variantes con precios diferentes.
- Productos sin precio.
- División de importes con redondeos.
- Modificación de precios del catálogo.
- Cierre inesperado de aplicación.
- Reinicio del dispositivo.
- Funcionamiento sin internet.
- Exportaciones repetidas.
- Impresora desconectada.
- Pantallas pequeñas.
- Uso con una sola mano.
- Accesibilidad con fuentes ampliadas.

Se comparará la velocidad de registro con una aplicación de notas y con el método tradicional de papel.

---

# 31. Directrices obligatorias durante el desarrollo

1. No añadir funcionalidades que compliquen innecesariamente la experiencia.
2. No ocultar el buscador detrás de menús.
3. No obligar a seleccionar una mesa antes de registrar productos.
4. No utilizar fotografías grandes en el catálogo operativo.
5. No desperdiciar espacio en las pantallas de trabajo.
6. No depender de internet para las funciones esenciales.
7. No confundir guardar, confirmar, compartir, registrar y archivar.
8. No eliminar el historial de un producto registrado al modificarlo.
9. No actualizar retroactivamente los precios históricos.
10. No permitir que documentos compartidos modifiquen los datos internos.
11. No sacrificar accesibilidad por estética.
12. No utilizar animaciones que retrasen las interacciones.
13. Mantener coherencia tipográfica, cromática y geométrica.
14. Priorizar la rapidez sobre la decoración.
15. Mantener la separación respecto al TPV oficial.

---

# 32. Filosofía definitiva

La aplicación debe ser visualmente tranquila, pero operativamente rápida.

Debe transmitir la limpieza y claridad de Stoic, conservando la densidad de información y las herramientas necesarias para gestionar un restaurante durante una jornada de trabajo.

El usuario nunca deberá sentirse obligado a aprender una interfaz administrativa compleja.

Cada elemento visual deberá tener una finalidad.

Cada interacción deberá eliminar trabajo, no añadirlo.

Cada comanda deberá permanecer organizada, accesible y recuperable.

**La rapidez de una aplicación de notas.**

**La organización de un comandero profesional.**

**La claridad visual de Stoic.**

El TPV administra el restaurante.

Esta aplicación administra la jornada del camarero.