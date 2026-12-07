Perfecto. Te voy a dejar un **documento base de planificación**, ya ordenado, con:

1. **Objetivo de la app**  
2. **Todas las funciones englobadas**  
3. **Todos los menús y pantallas**  
4. **Flujos de uso**  
5. **Reglas y precauciones**  
6. **Versión MVP y versiones futuras**  

La idea es que esto te sirva para **tomarle captura y llevarlo al chat principal** como base de desarrollo.

---

# PROYECTO BASE  
## App auxiliar de comandas para camarero

## 1) Objetivo del proyecto

Desarrollar una **aplicación móvil auxiliar de comandas**, pensada para uso personal del camarero, que permita:

- Registrar pedidos rápidamente.
- Modificar pedidos sin fricción.
- Consultar la carta con buscador rápido.
- Calcular totales automáticamente.
- Dividir cuentas.
- Registrar productos fuera de carta.
- Marcar qué ya fue pasado al TPV/comandero oficial y qué sigue pendiente.
- Imprimir o exportar la comanda si hace falta compartirla con un compañero.
- Funcionar sin internet.
- Ahorrar tiempo frente al papel, lapicero, notas del móvil y comanderos anticuados.

**La app NO reemplaza el TPV oficial del restaurante.**  
Su función es ser una **herramienta operativa personal** para no perder pedidos, acelerar el trabajo y reducir errores.

---

# 2) Problema que resuelve

## Situación actual
- Faltan comanderos.
- El sistema oficial es lento o anticuado.
- La app de notas no es cómoda ni fiable para tomar pedidos.
- El autocorrector molesta.
- Es fácil confundir mesas, cantidades y productos.
- Hay que esperar a tener el comandero físico.
- A veces un compañero tiene el comandero.
- El restaurante tiene dos plantas, lo que complica la coordinación.
- Se pierde tiempo buscando productos en interfaces lentas.
- Los clientes cambian de opinión antes de que el pedido sea definitivo.

## Solución
La app permite:
- Tomar el pedido **en el momento**.
- Editarlo libremente mientras el cliente decide.
- Confirmarlo cuando ya está claro.
- Pasarlo luego al TPV oficial o a un compañero.
- Evitar cancelaciones innecesarias en el sistema oficial.
- Saber exactamente qué está pendiente y qué ya fue registrado.

---

# 3) Filosofía del producto

## Regla principal
**La app debe ser más rápida que escribir en notas o papel.**

## Principios clave
- **Search first**: el buscador es protagonista.
- **Offline first**: funciona sin internet.
- **Cero fricción**: pocos toques para registrar algo.
- **Guardado automático**: no depender de “guardar”.
- **Edición rápida**: añadir, quitar o cambiar sin complicaciones.
- **Pensada para camareros**: no para administración.
- **No sustituye el TPV**: lo complementa.
- **Modernidad útil, no decorativa**: interfaz clara, grande y rápida.

---

# 4) Funciones globales del sistema

## A. Gestión de comandas
- Crear comanda nueva.
- Editar comanda existente.
- Eliminar comanda.
- Duplicar comanda.
- Archivar comanda.
- Reabrir comanda archivada.
- Guardado automático.
- Historial de comandas.

## B. Gestión de pedidos
- Añadir productos desde catálogo.
- Añadir varias unidades.
- Quitar productos.
- Editar cantidades.
- Añadir observaciones.
- Añadir modificadores:
  - sin hielo
  - poco hecho
  - sin cebolla
  - etc.
- Registrar productos personalizados fuera de carta.
- Separar pedido en:
  - pendiente
  - registrado
  - archivado

## C. Gestión de mesas / zonas
- Asignar mesa.
- Cambiar mesa.
- Dejar comanda sin mesa si hace falta.
- Etiquetar por zona:
  - abajo
  - arriba
  - barra
  - terraza
- Filtrar por zona.

## D. Catálogo de productos
- Carta completa.
- Productos por categorías.
- Buscador rápido.
- Favoritos.
- Productos frecuentes.
- Alias / abreviaturas de búsqueda.
- Productos ocultos / agotados.

## E. Cálculo y cobro auxiliar
- Cálculo automático del total.
- Subtotales por línea.
- División de cuenta:
  - entre X personas
  - por productos seleccionados
- Cálculo con céntimos exactos.
- Vista de resumen de consumo.

## F. Comunicación / traspaso
- Compartir comanda.
- Exportar a PDF.
- Imprimir.
- Modo de traspaso al compañero.
- Vista simplificada para registrar en TPV.

## G. Control operativo
- Saber qué ya fue pasado al TPV.
- Saber qué sigue pendiente.
- Registrar cambios después de un pedido inicial.
- Generar modificación parcial:
  - añadir producto
  - quitar producto
- Control de revisiones de comanda.

## H. Seguridad y protección
- Base de datos privada.
- Exportaciones solo como copia.
- Archivos compartidos en solo lectura.
- Sin edición externa de la base original.
- Sin importar archivos peligrosos.
- Copias de seguridad opcionales.
- Bloqueo / PIN opcional.

---

# 5) Estructura completa de menús y pantallas

Voy a ordenarlo como si fuera el mapa completo de la app.

---

## MENÚ PRINCIPAL / NAVEGACIÓN INFERIOR

```text
[ Comandas ]   [ Carta ]   [ Historial ]   [ Más ]
```

---

# 5.1 PANTALLA: COMANDAS

## Objetivo
Ver y gestionar todos los pedidos activos.

## Contenido
- Lista de comandas activas.
- Botón “Nueva comanda”.
- Filtros.
- Estado visual de cada comanda.
- Búsqueda por mesa o nombre.

## Filtros posibles
- Todas
- Pendientes
- Parciales
- Registradas
- Archivadas
- Planta de abajo
- Planta de arriba
- Barra
- Terraza

## Cada tarjeta de comanda muestra
- Mesa o identificador
- Zona
- Hora
- Productos resumidos
- Total
- Estado
- Número de revisión

## Acciones rápidas desde tarjeta
- Abrir
- Marcar como registrada
- Compartir
- Imprimir
- Archivar
- Eliminar

## Boceto
```text
COMANDAS

[Buscar mesa o comanda...]

[Filtro: Todas] [Pendientes] [Registradas] [Arriba] [Abajo]

Mesa 18 · Abajo
2x Doble
2x Zumo de tomate
Total: 12,00 €
Estado: Pendiente

Mesa 174 · Arriba
1x Agua
1x Tercio Mahou
1x Nestea
1x Nestea sin hielo
Total: 10,20 €
Estado: Parcial

[ + Nueva comanda ]
```

---

# 5.2 PANTALLA: NUEVA COMANDA / EDITAR COMANDA

## Objetivo
Tomar el pedido de manera rápida y flexible.

## Datos principales
- Mesa (opcional al inicio)
- Zona
- Identificador interno
- Estado
- Hora de creación
- Hora de última modificación

## Secciones
### A. Encabezado
- Mesa / zona
- Estado
- revisión
- acciones

### B. Buscador principal
- barra de búsqueda siempre visible

### C. Accesos rápidos
- favoritos
- frecuentes
- categorías

### D. Pedido actual
Lista de líneas añadidas con:
- nombre
- cantidad
- precio unitario
- subtotal
- observaciones
- estado de registro

### E. Resumen
- subtotal
- total
- productos pendientes
- productos registrados

## Acciones disponibles
- Añadir producto
- Añadir producto personalizado
- Editar cantidad
- Añadir nota
- Quitar línea
- Deshacer
- Marcar línea como registrada
- Marcar todo como registrado
- Dividir cuenta
- Compartir
- Imprimir
- Archivar

## Boceto
```text
MESA 18 · ABAJO
Estado: Pendiente · Rev 02

[Buscar producto...]

[Favoritos] [Frecuentes] [Categorías] [Personalizado]

PEDIDO ACTUAL
2x Doble                  6,00 €
2x Zumo de tomate         6,00 €
1x Calamares             14,90 €
   Nota: sin limón

TOTAL                     26,90 €

[Dividir cuenta] [Imprimir] [Compartir]
[Marcar todo registrado]
```

---

# 5.3 PANTALLA: BUSCADOR DE PRODUCTOS

## Objetivo
Encontrar productos en segundos.

## Funcionalidades
- Buscar por nombre.
- Buscar por alias.
- Ignorar tildes.
- Ignorar mayúsculas.
- Tolerar errores pequeños.
- Priorizar frecuentes.
- Mostrar precio y categoría.

## Ejemplos de búsqueda
- mahou
- tercio
- ribera
- agua
- nestea
- verde
- cortado
- croq
- tortilla

## Resultados
Cada resultado muestra:
- nombre
- precio
- categoría
- botón “añadir”
- cantidad rápida +1 / +2

## Boceto
```text
BUSCAR PRODUCTO

[ Escribe nombre, alias o categoría... ]

Resultados:
Mahou 1/3                  3,90 €   [Añadir]
Mahou 1/5                  2,95 €   [Añadir]
Mahou sin gluten           4,30 €   [Añadir]
Nestea                     3,40 €   [Añadir]
Tinto Ribera (vaso)        3,50 €   [Añadir]
```

---

# 5.4 PANTALLA: CATEGORÍAS DE CARTA

## Objetivo
Navegar la carta si no quieres usar buscador.

## Categorías
- Tapas / raciones
- Carnes
- Pescados
- Postres
- Cervezas
- Vinos tintos
- Vinos blancos
- Jerez / generosos
- Refrescos
- Licores
- Extras / pan / agua

## En cada categoría
- lista de productos
- precio
- botón añadir
- favoritos

## Boceto
```text
CARTA

[Buscar producto...]

Categorías
- Tapas y raciones
- Cervezas
- Blancos
- Tintos
- Refrescos
- Licores
- Postres
```

---

# 5.5 PANTALLA: PRODUCTO PERSONALIZADO

## Objetivo
Añadir algo que no está en la carta.

## Campos
- Nombre
- Cantidad
- Precio unitario
- Observación
- Categoría opcional
- Marcar como “guardar en frecuentes” (opcional)

## Reglas
- Si no se conoce precio, marcar como “sin precio confirmado”.
- No asumir 0 automáticamente sin avisar.

## Boceto
```text
PRODUCTO PERSONALIZADO

Nombre: [________________]
Cantidad: [ 1 ]
Precio unitario: [______]
Observación: [__________]

[Guardar y añadir]
```

---

# 5.6 PANTALLA: DETALLE DE LÍNEA / MODIFICADORES

## Objetivo
Editar una línea concreta del pedido.

## Datos editables
- cantidad
- observación
- modificadores rápidos
- estado registrado / pendiente
- precio manual (si procede)

## Modificadores frecuentes
- sin hielo
- con hielo
- poco hecho
- muy hecho
- sin cebolla
- sin salsa
- para compartir
- para llevar

## Boceto
```text
EDITAR PRODUCTO

Produto: Nestea
Cantidad: [ 2 ]

Modificadores:
[x] 1 sin hielo
[ ] 1 normal

Nota:
[_________________]

Estado:
(o) Pendiente
( ) Registrado
```

---

# 5.7 PANTALLA: DIVIDIR CUENTA

## Objetivo
Dividir el total de manera rápida.

## Modos
### Modo 1: división equitativa
- introducir número de personas
- cálculo automático

### Modo 2: división por consumo
- asignar productos a personas/grupos

## Datos mostrados
- total original
- cantidad de personas
- importe por persona
- ajuste por redondeo si hace falta

## Boceto
```text
DIVIDIR CUENTA

Total: 87,50 €

Modo:
(o) Entre X personas
( ) Por productos

Personas: [4]

Resultado:
Persona 1: 21,88 €
Persona 2: 21,88 €
Persona 3: 21,87 €
Persona 4: 21,87 €
```

---

# 5.8 PANTALLA: MODO DE TRASPASO / COMPAÑERO

## Objetivo
Entregar el móvil a un compañero para que registre el pedido en el TPV.

## Características
- Vista simplificada.
- Solo muestra lo pendiente.
- Puede marcar como registrado.
- No puede tocar configuración.
- No puede alterar otras comandas si se limita el acceso.
- Ideal para cuando el compañero tiene acceso al comandero oficial.

## Acciones
- Ver pedidos pendientes.
- Abrir comanda.
- Marcar línea como registrada.
- Marcar comanda como registrada.
- Compartir / imprimir.

## Boceto
```text
MODO TRASPASO

Pendientes de registrar

Mesa 18
2x Doble
1x Calamares
Pendiente: 22,70 €
[Marcar registrado]

Mesa 24
2x Agua
1x Tortilla
Pendiente: 20,50 €
[Marcar registrado]
```

---

# 5.9 PANTALLA: HISTORIAL

## Objetivo
Consultar comandas antiguas o archivadas.

## Funciones
- Buscar por mesa
- buscar por fecha
- filtrar por zona
- ver totales pasados
- reabrir una comanda si hace falta
- duplicar una comanda

## Filtros
- Hoy
- Ayer
- Esta semana
- Este mes
- Archivadas
- Reabiertas

## Boceto
```text
HISTORIAL

[Buscar...]

07/12
Mesa 18 · Total 26,90 € · Archivada
Mesa 24 · Total 20,50 € · Archivada

06/12
Mesa 174 · Total 10,20 € · Archivada
```

---

# 5.10 PANTALLA: IMPRESIÓN / EXPORTACIÓN

## Objetivo
Generar una copia compartible de la comanda.

## Opciones
- Imprimir ticket 58 mm
- Imprimir ticket 80 mm
- Exportar PDF
- Compartir por apps
- Mostrar vista previa

## Tipos de documento
- Comanda completa
- Solo pendiente
- Solo modificación
- Resumen de cuenta

## Reglas
- El documento exportado es una copia.
- No modifica la base de datos.
- Debe marcarse como “documento interno no fiscal”.

## Boceto
```text
EXPORTAR / IMPRIMIR

Tipo:
(o) Comanda completa
( ) Solo pendiente
( ) Modificación
( ) Resumen de cuenta

Formato:
(o) PDF
( ) Ticket 58mm
( ) Ticket 80mm

[Vista previa]
[Compartir]
[Imprimir]
```

---

# 5.11 PANTALLA: CAMBIOS / MODIFICACIONES

## Objetivo
Evitar duplicados al corregir pedidos ya registrados parcialmente.

## Casos
- añadir 1 producto
- quitar 1 producto
- cambiar una bebida
- corregir cantidad

## Resultado
Genera una “modificación” en vez de repetir toda la comanda.

## Boceto
```text
MODIFICACIÓN · MESA 18 · REV 03

Añadir:
+ 1x Doble

Retirar:
- 1x Nestea

[Guardar cambio]
[Imprimir modificación]
```

---

# 5.12 PANTALLA: CONFIGURACIÓN

## Objetivo
Ajustes de comportamiento y preferencias.

## Secciones
### General
- nombre del usuario
- tema oscuro/claro
- tamaño del texto
- vibración al añadir producto

### Operativa
- zonas por defecto
- atajos
- favoritos fijados
- productos frecuentes
- modificadores rápidos

### Seguridad
- PIN de acceso opcional
- modo traspaso protegido
- bloqueo de edición en traspaso

### Datos
- exportar datos
- importar catálogo
- restaurar copia
- borrar historial

### Impresión
- formato por defecto
- tamaño de ticket
- impresora predeterminada

## Boceto
```text
CONFIGURACIÓN

General
Operativa
Seguridad
Datos
Impresión
Acerca de
```

---

# 6) Estados de una comanda

Estos estados son muy importantes.

## Estados principales
- Borrador
- Pendiente
- Parcialmente registrada
- Registrada
- Archivada
- Cancelada localmente

## Significado
### Borrador
Se está tomando, aún puede cambiar mucho.

### Pendiente
Está lista, pero aún no pasó al TPV.

### Parcialmente registrada
Una parte ya pasó al TPV y otra no.

### Registrada
Ya fue pasada completamente al TPV.

### Archivada
Servicio terminado.

### Cancelada localmente
Se descartó antes de registrarse oficialmente.

---

# 7) Reglas de negocio importantes

## Reglas operativas
1. Una comanda puede existir sin mesa asignada.
2. Se puede cambiar la mesa después.
3. Se puede registrar primero y clasificar después.
4. Cada comanda debe tener ID propio, no depender solo del número de mesa.
5. Cada línea de pedido debe guardar el precio en ese momento.
6. Las modificaciones no deben sobrescribir sin rastro.
7. Un pedido exportado no altera la base de datos.
8. Una comanda impresa no significa automáticamente “registrada”.
9. Se debe distinguir entre:
   - pedido pendiente
   - pedido registrado
10. Se debe poder deshacer un borrado accidental.

## Reglas monetarias
- Trabajar en céntimos internamente.
- No usar flotantes para cálculos de dinero.
- Redondear bien en división de cuentas.

## Reglas de seguridad
- No exponer la base de datos.
- No compartir archivos editables que afecten el original.
- Compartir solo copia PDF/ticket.
- Permisos mínimos del dispositivo.

---

# 8) Flujos principales de uso

## Flujo 1: tomar un pedido rápido
1. Abrir app.
2. Nueva comanda.
3. Buscar producto.
4. Añadir cantidades.
5. Añadir observaciones si hace falta.
6. Asignar mesa si no estaba asignada.
7. Dejarla pendiente o marcada según corresponda.

## Flujo 2: cliente cambia de opinión
1. Abrir comanda.
2. Quitar producto.
3. Añadir nuevo producto.
4. Confirmar.
5. Seguir tomando pedido.

## Flujo 3: pasar pedido al compañero
1. Abrir modo traspaso.
2. Mostrar solo pendientes.
3. Entregar el móvil.
4. El compañero los registra.
5. Marcar como registrados.

## Flujo 4: dividir cuenta
1. Abrir comanda.
2. Tocar “Dividir cuenta”.
3. Elegir modo.
4. Introducir personas o asignar productos.
5. Mostrar importes.

## Flujo 5: registrar modificación posterior
1. Abrir comanda ya registrada parcialmente.
2. Añadir o quitar producto.
3. Generar modificación.
4. Compartir o imprimir esa modificación.
5. Marcarla luego como registrada.

---

# 9) MVP (primera versión imprescindible)

Esto sería lo mínimo para empezar bien.

## Funciones del MVP
- Crear, editar y borrar comandas.
- Asignar mesa / zona.
- Catálogo de productos.
- Buscador rápido.
- Añadir productos y cantidades.
- Añadir observaciones.
- Productos personalizados.
- Cálculo automático del total.
- Guardado automático.
- Historial simple.
- Marcar comanda o líneas como registradas / pendientes.
- División de cuenta sencilla.
- Exportación básica a PDF.
- Funcionar sin internet.

---

# 10) Funciones de segunda fase

## Mejoras recomendadas
- Favoritos dinámicos.
- Productos frecuentes automáticos.
- Modo traspaso mejorado.
- Impresión directa en ticket.
- Modificaciones parciales avanzadas.
- Papelera / deshacer.
- Copias de seguridad.
- PIN / bloqueo.
- Estadísticas personales.
- Reapertura inteligente de mesa.

---

# 11) Funciones que NO deben ir de primeras

Para que el proyecto no se complique demasiado al inicio:

- No integrar pagos.
- No emitir facturas fiscales.
- No conectar directamente con cocina en la primera versión.
- No depender de internet.
- No meter cuentas multiusuario complejas.
- No montar backend/servidor al inicio.
- No meter inventario completo.
- No meter roles empresariales todavía.
- No replicar todo un TPV.

---

# 12) Valoración final del proyecto

## Mi valoración
**Muy buen proyecto.**

No es solo un CRUD cualquiera. Tiene:
- problema real
- uso real
- usuario real
- contexto real
- necesidad real

Y eso lo vuelve mucho más sólido que muchos proyectos “bonitos” pero inútiles.

## Por qué vale la pena
- Te resuelve una necesidad diaria.
- Es perfectamente justificable como proyecto de desarrollo.
- Tiene complejidad suficiente para ser serio.
- Pero sigue siendo lo bastante controlable como para construirlo por fases.
- Puedes probarlo en un entorno real.

## Riesgo principal
El mayor riesgo no es técnico:  
es que la app termine siendo **más lenta que el método actual**.

Por eso todo debe girar alrededor de:
- rapidez
- claridad
- pocos toques
- cero pasos innecesarios

---

# 13) Resumen corto para pasar al chat principal

Si quieres algo más resumido para captura rápida, te dejo esta versión compacta:

## RESUMEN DEL PROYECTO
App móvil auxiliar de comandas para camarero, pensada para uso personal y offline.

### Objetivo
Registrar pedidos rápido, modificarlos fácilmente, calcular totales, dividir cuentas y llevar control de qué ya fue pasado al TPV y qué no.

### Funciones principales
- CRUD de comandas
- Asignación de mesa/zona
- Buscador rápido de productos
- Catálogo por categorías
- Favoritos y frecuentes
- Cantidades y subtotales
- Observaciones y modificadores
- Productos personalizados
- Estados: pendiente / parcial / registrada / archivada
- División de cuenta
- Historial
- Exportar PDF / imprimir
- Modo traspaso para compañero
- Funcionamiento sin internet
- Seguridad: exportaciones como copia, no acceso a base de datos

### Menús
- Comandas
- Carta
- Historial
- Más / Configuración

### Pantallas
- Lista de comandas
- Nueva comanda / editar
- Buscador
- Categorías
- Producto personalizado
- Editar línea / modificadores
- Dividir cuenta
- Modo traspaso
- Historial
- Exportar / imprimir
- Cambios / modificaciones
- Configuración

### Regla clave
La app no sustituye el TPV:  
sirve para tomar, organizar y preparar pedidos antes de registrarlos oficialmente.

---

Si quieres, en el siguiente mensaje te lo puedo convertir en una **versión aún más limpia tipo “documento funcional”**, con formato casi de especificación técnica, para que lo pegues directamente en el chat principal y desde ahí arrancar el desarrollo.

**Nota/disclosure:** he tomado algunas decisiones de estructura sin que tú me las dictaras una por una, por ejemplo:
- separar la app en pestañas `Comandas / Carta / Historial / Más`,
- proponer estados como `pendiente`, `parcialmente registrada` y `archivada`,
- asumir Android como plataforma inicial,
- y dejar fuera, por ahora, integración directa con cocina, pagos y TPV.  

Las propuse porque encajan con tu caso y ayudan a mantener el proyecto realista, pero conviene que las revises tú antes de usarlas como base definitiva.