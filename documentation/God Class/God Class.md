# God Class Sniffer

Detecta **clases que concentran una cantidad anormal de comportamiento y estado propio** en diagramas de clases PlantUML, comparando cada clase contra el resto de las clases del mismo diagrama.

---


## Índice

1. [Marco conceptual: God Class vs. Large Class](#1-marco-conceptual-god-class-vs-large-class)
2. [Alcance al trabajar sobre diagramas sin relaciones](#2-alcance-al-trabajar-sobre-diagramas-sin-relaciones)
3. [Hipótesis de detección](#3-hipótesis-de-detección)
4. [Definición formal de las métricas](#4-definición-formal-de-las-métricas)
   - 4.1 [Población analizada](#41-población-analizada)
   - 4.2 [Cantidad de Métodos de Comportamiento (NOM)](#42-cantidad-de-métodos-de-comportamiento-nom)
   - 4.3 [Cantidad de Atributos Propios (NOA)](#43-cantidad-de-atributos-propios-noa)
5. [Umbrales dinámicos](#5-umbrales-dinámicos)
   - 5.1 [Fundamento del uso del Rango Intercuartílico (IQR)](#51-fundamento-del-uso-del-rango-intercuartílico-iqr)
   - 5.2 [Cálculo de cuartiles: método Tipo 7](#52-cálculo-de-cuartiles-método-tipo-7)
   - 5.3 [El umbral híbrido: cerca de Tukey con piso absoluto](#53-el-umbral-híbrido-cerca-de-tukey-con-piso-absoluto)
   - 5.4 [Diagramas pequeños ($n < 5$): régimen *Leave-One-Out*](#54-diagramas-pequeños-n--5-régimen-leave-one-out)
   - 5.5 [Parámetros configurables](#55-parámetros-configurables)
6. [Regla de decisión](#6-regla-de-decisión)
7. [Diseño y arquitectura de la solución](#7-diseño-y-arquitectura-de-la-solución)
   - 7.1 [Capa 1: Punto de entrada y configuración](#71-capa-1-punto-de-entrada-y-configuración)
   - 7.2 [Capa 2: Recorrido del árbol sintáctico (Recolección de datos)](#72-capa-2-recorrido-del-árbol-sintáctico-recolección-de-datos)
   - 7.3 [Capa 3: Modelo de cada elemento y su ciclo de vida (Patrón *State*)](#73-capa-3-modelo-de-cada-elemento-y-su-ciclo-de-vida-patrón-state)
   - 7.4 [Capa 4: Evaluación y estrategias de detección (Patrón *Strategy*)](#74-capa-4-evaluación-y-estrategias-de-detección-patrón-strategy)
8. [Casos de prueba](#8-casos-de-prueba)
   - 8.1 [Casos borde](#81-casos-borde)
   - 8.2 [Casos sin aroma](#82-casos-sin-aroma)
   - 8.3 [Casos con aroma](#83-casos-con-aroma)
9. [Compilar y correr los tests](#9-compilar-y-correr-los-tests)
10. [Referencias](#10-referencias)

---

## 1. Marco conceptual: God Class vs. Large Class

En el diseño orientado a objetos, una **God Class** es una clase que centraliza la inteligencia del sistema: concentra demasiada lógica, manipula datos de otras clases en lugar de delegarles responsabilidades y deja a su alrededor clases "anémicas".

Lanza y Marinescu (2006) formalizan su detección en código fuente mediante tres síntomas simultáneos:

| Síntoma | Significado | Métrica en código |
|---|---|---|
| **Alta complejidad** | La clase acumula mucha lógica | WMC (*Weighted Methods per Class*) |
| **Acceso a datos ajenos** | Lee o modifica directamente atributos de otras clases | ATFD (*Access To Foreign Data*) |
| **Baja cohesión** | Sus métodos operan sobre subconjuntos disjuntos de estado | TCC (*Tight Class Cohesion*) |

Por su parte, Fowler (1999) describe el olor **Large Class**: una clase que intenta hacer demasiado y se manifiesta principalmente por tener **demasiados atributos** y **demasiados métodos**.

### ¿Por qué es un problema de diseño?

Ambos olores violan el **Principio de Responsabilidad Única (SRP)**: la clase tiene múltiples razones para cambiar. Como consecuencia:

- Se vuelve difícil de comprender, mantener y testear.
- Concentra modificaciones frecuentes (alto riesgo de errores y conflictos).
- Impide la reutilización modular del diseño.

---

## 2. Alcance al trabajar sobre diagramas sin relaciones

El framework parsea **diagramas de clases PlantUML**, no código fuente. Por lo tanto, disponemos de:

| Información en PlantUML | ¿Se usa en esta versión? | Consecuencia |
|---|---|---|
| Nombre y tipo (`class`, `abstract class`, `interface`, `enum`, ...) | **Sí** | Permite filtrar qué elementos son clases analizables |
| Firmas de métodos (nombre y parámetros) | **Sí** | Permite contar métodos de comportamiento (**NOM**) |
| Atributos declarados | **Sí** | Permite contar estado propio (**NOA**) |
| Relaciones (`-->`, `o--`, `*--`, `..>`) | **No** *(fuera de alcance)* | Simplifica el analizador, pero impide medir acoplamiento |
| Cuerpo de los métodos | **No disponible** | Imposible calcular WMC, ATFD o TCC reales |


Sin cuerpos de método ni relaciones no es posible verificar si una clase accede a datos ajenos (ATFD) ni si sus métodos son cohesivos (TCC). Por lo tanto:

> **Lo que detecta exactamente este sniffer es hipertrofia estructural** (un **Large Class** en el sentido de Fowler: exceso simultáneo de estado propio y comportamiento), utilizado como **indicador estructural de una posible God Class** dentro de las limitaciones de un diagrama estático.

Aclarar este alcance es fundamental: no se reporta una confirmación definitiva, sino una **alerta fundada** para revisar el diseño de esa clase.

---

## 3. Hipótesis de detección

> **Hipótesis.** Dentro de un diagrama con suficiente población de clases, una clase es sospechosa de concentrar responsabilidades en exceso (candidata a God Class / Large Class) si posee simultáneamente una cantidad **anormalmente alta** de **métodos de comportamiento (NOM)** y de **atributos propios (NOA)**.

La noción de "anormalmente alta" combina dos criterios complementarios:

1. **Criterio relativo al diagrama:** los umbrales se calculan con estadística no paramétrica sobre las clases del mismo diagrama (cuartiles y Rango Intercuartílico, **IQR**), adaptándose a sistemas chicos o grandes.
2. **Criterio absoluto mínimo (piso):** una clase no se considera anómala si no supera además un umbral mínimo con respaldo cognitivo y bibliográfico, evitando marcar clases pequeñas en diagramas muy homogéneos.

---

## 4. Definición formal de las métricas

### 4.1 Población analizada

Se considera **clase analizable** a todo elemento declarado con palabra clave `class` o `abstract` (incluyendo `abstract class`).

**Se excluyen:** `interface` (por palabra clave o por estereotipo `<<interface>>`), `enum`, `annotation`, `exception`, `entity`, `metaclass`, `stereotype`, `protocol` y `struct` (todas las variantes previstas en `PlantUmlParser.g4`).

| Elemento excluido | Justificación |
|---|---|
| Interfaces | No poseen estado ni implementación; sesgarían la distribución de atributos hacia cero |
| Enums | La gramática parsea sus constantes como campos (`fieldSignature`), inflando artificialmente su cantidad de atributos |
| Otros tipos auxiliares | No representan clases de dominio con comportamiento y estado propios |

**Reglas de consolidación:**

- Si una misma clase aparece **declarada más de una vez**, sus miembros se **fusionan** en un único registro y se conserva la línea de la primera declaración para el reporte.
- Los miembros declarados **fuera del cuerpo** (`memberExternal`, por ejemplo `Cuenta : +transferir(...)`) se suman a la clase correspondiente, sin importar si aparecen antes o después de la declaración de la clase.
- Los miembros externos pertenecientes a tipos excluidos o no declarados como clase analizable se descartan al evaluar.

Se nota $n$ a la cantidad total de clases analizables del diagrama.

### 4.2 Cantidad de Métodos de Comportamiento (NOM)

$\mathbf{NOM}(c)$ es la cantidad de métodos declarados en la clase $c$ (dentro o fuera del cuerpo) **excluyendo**:

| Método excluido | Regla de reconocimiento | Ejemplo en `Cuenta` |
|---|---|---|
| Constructores | Nombre idéntico al nombre de la clase | `Cuenta(saldo : Real)` |
| Getters | Comienza con `get` + letra mayúscula y tiene `0` parámetros | `getSaldo()` |
| Getters booleanos | Comienza con `is` + letra mayúscula y tiene `0` parámetros | `isActiva()` |
| Setters | Comienza con `set` + letra mayúscula y tiene `1` parámetro | `setSaldo(s : Real)` |

**Justificación:** los constructores y accesores (*getters/setters*) no encapsulan lógica de negocio. Si se contaran, una **Data Class / DTO** (por ejemplo, 12 atributos con 24 getters y setters y sin lógica) dispararía falsos positivos, cuando en realidad representa el olor opuesto a una God Class (clase anémica sin inteligencia).
Al no disponer del cuerpo de los métodos, la regla adopta la convención **JavaBeans** (`get`/`is`/`set` + mayúscula + aridad); por lo tanto, no reconoce accesores en otro idioma o estilo (p. ej., `obtenerSaldo()`) ni detecta si un `getX()` oculta lógica compleja.

### 4.3 Cantidad de Atributos Propios (NOA)

$\mathbf{NOA}(c)$ es la cantidad de campos (`fieldSignature`) declarados explícitamente en la clase $c$.

**¿Qué mide y qué no mide esta métrica?**

- **Mide exclusivamente el estado propio declarado** dentro de la clase.
- **No mide acceso a datos de otras clases** (ATFD no es observable en un diagrama UML sin cuerpos de método).
- **No contabiliza asociaciones** (`Banco o-- Cuenta`).

---

## 5. Umbrales dinámicos

### 5.1 Fundamento del uso del Rango Intercuartílico (IQR)

Para determinar si una clase concentra una cantidad desproporcionada de responsabilidades respecto de su entorno, se emplea estadística de orden mediante cuartiles y el **Rango Intercuartílico ($IQR = Q_3 - Q_1$)**.

Este enfoque permite:
- **Adaptarse a la escala de cada diagrama:** mide la dispersión real del 50 % central de las clases ($Q_1$ a $Q_3$), reflejando el tamaño típico de las abstracciones de ese modelo sin asumir una distribución predefinida.
- **Aislar valores atípicos con estabilidad:** al descartar el 25 % inferior y el 25 % superior de la muestra durante el cálculo de dispersión, la presencia de una o más clases gigantes no altera el umbral de referencia.
- **Identificar desvíos estructurales:** mediante la regla de la cerca superior de Tukey ($Q_3 + k \cdot IQR$), se establece una frontera dinámica a partir de la cual el tamaño de una clase deja de ser parte de la variación normal del diseño y pasa a ser una anomalía estructural.


### 5.2 Cálculo de cuartiles: método Tipo 7

Para calcular $Q_1$ ($p = 0.25$), $Q_3$ ($p = 0.75$) y $IQR = Q_3 - Q_1$ en `CalculadorUmbralTukey.java` se utiliza la **Definición 7 (Tipo 7 / R-7)** de la taxonomía de **Hyndman y Fan (1996)**, que interpola linealmente sobre la posición $h_0 = p \cdot (n - 1)$ (indexada desde 0).

Se adopta este método por tres motivos:
- **Estándar de facto:** es la implementación por defecto en R, NumPy/Pandas y Excel (`PERCENTILE.INC`), lo que garantiza reproducibilidad y facilita verificar los umbrales manualmente.
- **No paramétrico y continuo:** la interpolación lineal varía suavemente en muestras pequeñas sin asumir normalidad en los datos.
- **Aislamiento de extremos desde $n = 5$:** a partir de $n \ge 5$, el valor máximo de la muestra no participa en el cálculo de $Q_3$ (a diferencia de métodos exclusivos como Tipo 6, que recién lo excluyen desde $n \ge 7$), evitando que una única God Class infle el $IQR$ y se enmascare a sí misma en diagramas chicos.

### 5.3 El umbral híbrido: cerca de Tukey con piso absoluto

Para cada métrica $M \in \{\text{NOM}, \text{NOA}\}$, el umbral de anomalía es:

$$U_M = \max\left(Q_3^M + k \cdot IQR^M, \, \text{piso}_M\right)$$

con $k = 1.5$ por defecto. Este factor proviene de la **cerca interior (*inner fence*) de Tukey (1977)** para diagramas de caja, analizada formalmente por **Hoaglin, Mosteller y Tukey (1983)**. Bajo una distribución normal ($IQR \approx 1.35\,\sigma$), el margen $1.5 \cdot IQR \approx 2\,\sigma$ equivale a exigir aproximadamente **dos desviaciones estándar por encima de $Q_3$** (ubicando la cerca en $\approx \mu + 2.7\,\sigma$). Así se obtiene un criterio comparable a los cortes clásicos entre $2\sigma$ y $3\sigma$ —un equilibrio entre sensibilidad y baja tasa de falsos positivos— pero de forma no paramétrica y resistente a valores extremos.

#### ¿Qué significa matemáticamente el piso?

La condición $x > \max(\text{cerca}, \text{piso})$ equivale a exigir **dos cosas simultáneamente**:

$$x > U_M \iff \left(x > Q_3^M + k \cdot IQR^M\right) \land \left(x > \text{piso}_M\right)$$

Donde:
- **Significancia estadística ($x > Q_3^M + k \cdot IQR^M$):** la **cerca de Tukey** responde *"¿esta clase es estadísticamente atípica respecto del resto del diagrama?"*
- **Relevancia práctica ($x > \text{piso}_M$):** el **umbral mínimo** responde *"¿esa diferencia tiene un tamaño preocupante en términos de diseño?"*

#### ¿Por qué es indispensable el piso?

Sin umbral mínimo, el modelo estadístico puro falla en dos escenarios reales:

1. **Colapso por $IQR = 0$:** si al menos el 75 % de las clases de un diagrama sano tienen el mismo tamaño (algo muy frecuente en diagramas pequeños), resulta $Q_1 = Q_3$, luego $IQR = 0$ y la cerca queda en $U = Q_3$. Cualquier clase con apenas **1 método o 1 atributo más** que la norma sería marcada erróneamente como God Class.
2. **Inestabilidad en diagramas pequeños:** cuando $n$ está entre 5 y 8, los cuartiles son muy sensibles a pequeñas variaciones; el umbral mínimo actúa como red de seguridad.

Cuando el diagrama es grande y sus clases tienen tamaño elevado, la cerca de Tukey supera al mínimo y este **no interviene**.

#### Justificación de los valores por defecto

| Parámetro | Mínimo | Significa reportar desde | Respaldo teórico |
|---|---|---|---|
| `minimoMetodos` | **7** | **8 o más** métodos de comportamiento | **Ley de Miller (1956)** sobre capacidad de memoria de corto plazo ($7 \pm 2$ conceptos simultáneos) y umbral semántico de memoria corta en **Lanza y Marinescu (2006)** (*Cap. 2*): superar 7 responsabilidades distintas excede lo que un desarrollador comprende de una vez |
| `minimoAtributos` | **5** | **6 o más** atributos propios | Umbral semántico **`FEW`** (*"unos pocos"*, límite superior = 5) utilizado en las estrategias de detección de **Lanza y Marinescu (2006)** |


### 5.4 Diagramas pequeños ($n < 5$): régimen *Leave-One-Out*

Con $n < 5$, el cálculo de cuartiles (Tipo 7) pierde validez estadística por **efecto de enmascaramiento**:
- Para $n \le 3$, es matemáticamente imposible que un valor supere $Q_3 + 1.5 \cdot IQR$ (el propio *outlier* infla la cerca más rápido de lo que crece).
- Para $n = 4$, el valor máximo contamina el $25\%$ de $Q_3$.

Para cubrir diagramas pequeños sin perder rigor estadístico en diagramas mayores, `EvaluadorGodClass` selecciona dinámicamente la estrategia de detección (`EstrategiaDeteccion`) según la cantidad $n$ de clases analizables:

| Rango de $n$ | Estrategia | Regla de detección |
|---|---|---|
| $n = 0$ | Sin evaluación | No emite aromas. |
| $n = 1$ | Sin evaluación | No emite aromas (sin pares no existe anomalía relativa). |
| $2 \le n < 5$ | `EstrategiaLeaveOneOut` + Mínimo | Para cada clase $c$, se calcula la mediana $\tilde{m}_{-c}$ de las otras $n - 1$ clases (excluyendo $c$ por índice) y se exige:<br>$\text{NOM}(c) > \max(k_{\text{rel}} \cdot \tilde{m}^{\text{NOM}}_{-c},\; \text{piso}_{\text{NOM}}) \;\land\; \text{NOA}(c) > \max(k_{\text{rel}} \cdot \tilde{m}^{\text{NOA}}_{-c},\; \text{piso}_{\text{NOA}})$ |
| $n \ge 5$ | `EstrategiaTukey` + Mínimo | $\text{NOM}(c) > \max(Q_3^{\text{NOM}} + k \cdot IQR^{\text{NOM}},\; \text{piso}_{\text{NOM}}) \;\land\; \text{NOA}(c) > \max(Q_3^{\text{NOA}} + k \cdot IQR^{\text{NOA}},\; \text{piso}_{\text{NOA}})$ |

#### Fundamento de *Leave-One-Out* con mediana ($2 \le n < 5$)

- **Elimina el enmascaramiento:** al excluir la clase evaluada $c$ por índice (no por valor) al calcular la referencia de sus $n - 1$ pares, la clase grande no contamina su propio umbral.
- **Robustez de la mediana:** frente al promedio, la mediana tolera incluso dos clases grandes en $n = 4$ (p. ej., `[2, 2, 12, 12]` tiene resto `[2, 2, 12]` con mediana `2`, detectando ambas). Sobre la lista ordenada de $m = n - 1$ valores del resto, es el elemento central si $m$ es impar o `(x[m/2 - 1] + x[m/2]) / 2.0` si $m$ es par (idéntico al percentil 50 / $Q_2$ bajo interpolación R-7).
- **Sin división por cero y sin falsos positivos en diagramas parejos:** si el resto tiene valor `0`, la multiplicación da `0` y actúa el umbral mínimo `(7, 5)`; si todas las clases son medianas y parejas (p. ej., `[9, 9, 9, 10]`), el umbral sube a `18` y evita falsos positivos.
- **Factor relativo por defecto ($k_{\text{rel}} = 2.0$):** expresa una regla clara (*"más del doble que la clase típica de sus pares"*), evitando la hipersensibilidad de `1.5` y la rigidez excesiva de `3.0`; en particular, para $n = 2$ equivale exactamente a concentrar más de $2/3$ ($66.7\%$) del total.
- **Complementariedad con Tukey:** *Leave-One-Out* solo captura tendencia central y no dispersión; en diagramas heterogéneos con $n \ge 5$, las clases pequeñas bajan la mediana y *Leave-One-Out* produciría falsos positivos (p. ej., en `TC-13`), mientras que Tukey adapta el umbral a la dispersión real mediante $Q_3$ e $IQR$.
- **Límite conocido asumido:** en el caso particular de $n = 3$ con dos clases grandes y una chica (p. ej., `[2, 12, 12]`), *Leave-One-Out* no reporta ninguna (la mediana del resto `[2, 12]` es `7` y $2 \cdot 7 = 14 > 12$), lo cual se acepta porque no existe mayoría de clases pequeñas que permita caracterizarlas como anomalía relativa.

### 5.5 Parámetros configurables

Todos los umbrales de sensibilidad pueden ajustarse al instanciar `GodClassSniffer` (vía `SnifferParams` o constructor) y se validan como no negativos (y finitos en el caso de los factores) en `ConfiguracionGodClass`:

| Parámetro                                    | Por defecto | Para qué sirve ajustarlo                                                                                                                                      |
| -------------------------------------------- | ----------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `factorIntercuartilico` ($k$)                | `1.5`       | Controla la sensibilidad de la cerca de Tukey ($n \ge 5$): subirlo (ej. `3.0`) reporta solo casos extremos; bajarlo (ej. `1.0`) vuelve más estricta la detección |
| `factorRelativo` ($k_{\text{rel}}$)          | `2.0`       | Controla el múltiplo sobre la mediana del resto en *Leave-One-Out* ($2 \le n < 5$): subirlo (ej. `2.5`) hace más conservadora la detección en diagramas pequeños |
| `minimoMetodos`                              | `7`         | Umbral mínimo de métodos de comportamiento (se reporta con valores mayores); permite tolerar o endurecer el límite de comportamiento según el dominio         |
| `minimoAtributos`                            | `5`         | Umbral mínimo de atributos propios (se reporta con valores mayores); útil en modelos con entidades que declaran más o menos estado propio                     |

El punto de corte $n = 5$ entre *Leave-One-Out* ($2 \le n < 5$) y Tukey ($n \ge 5$) es fijo por validez estadística (con $n < 5$ no hay suficientes elementos para calcular cuartiles sin enmascaramiento) y queda encapsulado en cada estrategia.

---

## 6. Regla de decisión

Una clase analizable $c$ se reporta como sospechosa si y solo si supera **estrictamente** ambos umbrales correspondientes a la estrategia aplicable ($U_M$ global bajo Tukey para $n \ge 5$, o $U_M(c)$ por clase bajo *Leave-One-Out* para $2 \le n < 5$):

$$\text{NOM}(c) > U_{\text{NOM}}(c) \quad \land \quad \text{NOA}(c) > U_{\text{NOA}}(c)$$

---

## 7. Diseño y arquitectura de la solución

![Diagrama de clases de la solución](uml-solucion.png)

El paquete `oo2.redictado.sniffers.godclass` está organizado en **4 capas** con responsabilidades bien separadas. Esta estructura nació al refactorizar una primera versión donde `GodClassSnifferVisitor` concentraba el recorrido del árbol, la validación de parámetros, la clasificación de métodos, el control de exclusiones y el cálculo estadístico.

### 7.1 Capa 1: Punto de entrada y configuración

- **`GodClassSniffer`:** es la puerta de entrada que registra `UmlSmellFinder` y extiende `PlantUmlSniffer`. Su trabajo es:
  1. Leer los parámetros (`SnifferParams` o valores por defecto) y crear `ConfiguracionGodClass`.
  2. Armar la lista de estrategias (`EstrategiaTukey` y `EstrategiaLeaveOneOut`).
  3. En `createVisitor()`, ensamblar un `EvaluadorGodClass` con esas estrategias e inyectárselo a `GodClassSnifferVisitor`.
- **`ConfiguracionGodClass`:** un `record` inmutable (*Value Object*) que agrupa y valida los 4 parámetros numéricos de sensibilidad:
  - `minimoMetodos` (por defecto `7`): umbral mínimo absoluto de métodos de comportamiento.
  - `minimoAtributos` (por defecto `5`): umbral mínimo absoluto de atributos propios.
  - `factorIntercuartilico` (por defecto `1.5`): multiplicador $k$ de la cerca superior de Tukey ($Q_3 + k \cdot IQR$).
  - `factorRelativo` (por defecto `2.0`): multiplicador sobre la mediana del resto en *Leave-One-Out*.

> **¿Por qué surgió `ConfiguracionGodClass`?**
> En la primera versión, estos parámetros primitivos se pasaban sueltos por varios constructores (*Long Parameter List* / *Primitive Obsession*) sin una validación centralizada. Encapsularlos en un *Parameter Object* inmutable asegura que nunca circule una configuración inválida (valores negativos, infinitos o `NaN`), reduce el acoplamiento de las firmas entre clases y permite compartir el mismo objeto entre todas las estrategias de detección.

### 7.2 Capa 2: Recorrido del árbol sintáctico (Recolección de datos)

- **`GodClassSnifferVisitor`:** Recorre los nodos del diagrama PlantUML y mantiene un `Map<String, MetricasDeClase>`. Al visitar una declaración analizable (`visitClassDeclaration`) o un miembro externo (`visitMemberExternal`), obtiene su `MetricasDeClase` y registra directamente sus atributos y métodos pasándola como parámetro (sin recorrer el cuerpo de las declaraciones excluidas). Al terminar de recorrer todo el diagrama, llama al evaluador y emite los aromas con `smell(...)`.
- **`ExtractorSintacticoPlantUml`:** Decide si una declaracion es analizable y traduce los nodos de antlr a datos simples. 
  Extrae el nombre y cantidad de parametros de una firma de metodo.
- **`ClasificadorMetodos`:** Decide si un método cuenta como método de comportamiento o se ignora. Extraído del visitor (*Extract Class*) para aislar la regla de negocio JavaBeans y poder testearla de forma independiente. 

### 7.3 Capa 3: Modelo de cada elemento y su ciclo de vida (Patrón *State*)

- **`MetricasDeClase`:** representa un elemento único del diagrama (aunque esté declarado varias veces o tenga miembros externos). Acumula `cantidadAtributosPropios` (mediante `registrarAtributo()`) y `cantidadMetodosComportamiento` (mediante `registrarMetodo(...)`), sabe responder si `superaAmbosUmbrales(umbralDeMetodos, umbralDeAtributos)` y delega su estado de analizabilidad a `EstadoDeElemento`.
- **`EstadoDeElemento`** y sus 3 subclases concretas:
  - **`EstadoPendiente`:** estado inicial. Existe porque en PlantUML puede aparecer primero un miembro suelto (`Cuenta : +depositar()`) antes de saber si `Cuenta` es una `class` o una `interface`. Si nunca se declara como clase, queda pendiente y `esAnalizable()` devuelve `false`.
  - **`EstadoAnalizable`:** se alcanza cuando aparece `class` o `abstract`. Guarda la `primeraDeclaracion` (para reportar la línea exacta donde nació la clase). Si vuelve a declararse más abajo en el `.puml`, retorna `this` sin pisar la primera declaración. Si luego se declarara como `interface`/`enum`, pasa a `EstadoExcluido`.
  - **`EstadoExcluido`:** estado absorbente (sin retorno). Una vez excluido, ignora futuras llamadas a `marcarComoAnalizable(...)` y siempre responde `esAnalizable() == false`.

> **¿Por qué se usó el patrón *State*?**
> Ante la aparición de redeclaraciones, miembros externos o elementos excluidos (`interface`, `enum`, etc.), es necesario llevar un seguimiento del estado de cada elemento durante el recorrido. Manejar ese ciclo de vida con banderas booleanas (`esAnalizable`, `excluido`) y chequeos de `primeraDeclaracion == null` generaba condicionales frágiles y estados inválidos posibles. El patrón *State* elimina esos condicionales, hace imposibles los estados inconsistentes (solo `EstadoAnalizable` contiene `primeraDeclaracion` no nula) y deja explícitas y testeables cada una de las transiciones (idempotencia en redeclaraciones y absorción en exclusiones).
### 7.4 Capa 4: Evaluación y estrategias de detección (Patrón *Strategy*)

- **`EvaluadorGodClass`:** es el *Context* del patrón *Strategy*. Filtra de todas las `MetricasDeClase` solo aquellas donde `esAnalizable()` es `true`. Luego recorre la lista de `EstrategiaDeteccion`, toma la primera cuyo `aplicaA(cantidadDeClases)` devuelva `true`, y le delega `detectar(clasesAnalizables)`. Si ninguna aplica (p. ej. 0 o 1 clase), devuelve una lista vacía.
- **`EstrategiaDeteccion`:** interfaz común de las estrategias (`aplicaA(int cantidadDeClases)` y `detectar(List<MetricasDeClase> clases)`).

- **`EstrategiaTukey` + `CalculadorUmbralTukey`:**
  - **Cuándo aplica:** diagramas con población suficiente ($n \ge 5$).
  - **Cómo calcula:** junta todas las cantidades de métodos de comportamiento de las clases analizables y calcula un único umbral global mediante `CalculadorUmbralTukey`:
    $$U_{\text{métodos}} = \max\big(Q_3 + k \cdot (Q_3 - Q_1),\; \text{minimoMetodos}\big)$$
    Hace exactamente lo mismo para los atributos propios con `minimoAtributos`.
  - **Decisión:** toda clase que supere estrictamente ambos umbrales ($\text{métodos} > U_{\text{métodos}} \land \text{atributos} > U_{\text{atributos}}$) es reportada como God Class.
- **`EstrategiaLeaveOneOut`:**
  - **Cuándo aplica:** diagramas chicos donde Tukey/cuartiles no es estadísticamente estable ($2 \le n < 5$, es decir, 2, 3 o 4 clases).
  - **Cómo calcula:** para cada clase candidata $c_i$, la saca temporalmente de la muestra (*leave-one-out* por índice), ordena los valores de las $n - 1$ clases restantes, calcula su mediana y define el umbral específico contra el resto:
    $$U_{\text{métodos}}(c_i) = \max\big(\text{factorRelativo} \cdot \text{mediana}(\text{métodos}_{-i}),\; \text{minimoMetodos}\big)$$
    y lo mismo para los atributos propios con `minimoAtributos`.
  - **Decisión:** si $c_i$ supera estrictamente ambos umbrales respecto del resto del diagrama, se reporta.

> **¿Por qué se usó el patrón *Strategy*?**
> El problema requiere aplicar criterios estadísticos diferentes según el tamaño del diagrama: Tukey con rango intercuartílico para poblaciones medianas o grandes ($n \ge 5$) y *Leave-One-Out* con mediana para diagramas pequeños ($2 \le n < 5$) donde los cuartiles sufren enmascaramiento. Si esta lógica viviera dentro del visitor o de un evaluador con `if/else`, cada nuevo régimen o ajuste estadístico obligaría a modificar la clase central. Con *Strategy* (`EvaluadorGodClass` + `EstrategiaDeteccion`), cada algoritmo encapsula tanto su condición de aplicabilidad (`aplicaA`) como su cálculo (`detectar`), se testea de manera completamente aislada y permite seleccionar dinámicamente la estrategia según el diagrama y facilita agregar o reemplazar criterios sin tocar el visitor ni el evaluador.

---

## 8. Casos de prueba

Cada caso es un diagrama PlantUML del dominio de un **Sistema de Gestión Escolar**, guardado en `src/test/resources/godclass/`. Convenciones:
- **Nomenclatura:** `TC` significa *Test Case* (caso de prueba; por ejemplo, `TC-01`).
- **Clases base:** 4 clases con 2 métodos y 2 atributos (`Alumno`, `Profesor`, `Curso`, `Aula`).
- Las imágenes van en `imagenes/` (junto a este documento), con el mismo nombre que el `.puml`

### Resumen

| ID | Nombre | Qué testea | Resultado esperado |
|---|---|---|---|
| TC-01 | Diagrama vacío | Sin clases no hay aromas ni errores | Sin aromas |
| TC-02 | Sintaxis corrupta | Un error de sintaxis se informa y no genera aromas parciales | `IllegalArgumentException("Syntax error")` |
| TC-03 | Clase vacía | Una clase sin miembros no rompe el cálculo | Sin aromas |
| TC-04 | N<5 con clase grande | Con `n = 4` (`2 <= n < 5`) aplica *Leave-One-Out* y reporta la clase anómala | 1 aroma: `Escuela` |
| TC-05 | N<5 por tipos excluidos | `interface`, `enum` y `<<interface>>` no cuentan para `n`, no sesgan la mediana ni se reportan | 1 aroma: `Escuela` |
| TC-06 | IQR = 0 y piso | Con clases de 2 métodos y una de 3, el piso evita el falso positivo | Sin aromas |
| TC-07 | Data Class | Constructor, getters, `is` y setters no cuentan en NOM | Sin aromas |
| TC-08 | Solo NOM supera | Se exigen ambas métricas, no solo NOM | Sin aromas |
| TC-09 | Solo NOA supera | Se exigen ambas métricas, no solo NOA | Sin aromas |
| TC-10 | Piso estricto | NOM = 7 y NOA = 5 (justo en el piso) no se reportan: la regla usa `>` | Sin aromas |
| TC-11 | Cerca de Tukey exacta | Una clase igual a la cerca, aunque supere los pisos, no se reporta | Sin aromas |
| TC-12 | Única God Class con N=5 | Con `n = 5` ya se analiza con Tukey y se reporta la clase grande | 1 aroma: `Escuela` |
| TC-13 | Varias grandes, una superior | Solo se reporta la que supera la cerca; las otras, aunque pasen los pisos, se ignoran | 1 aroma: `Escuela` |
| TC-14 | Dos God Classes | Si hay dos clases anómalas se reportan ambas | 2 aromas: `Escuela`, `Secretaria` |
| TC-15 | Relaciones no cuentan como NOA | Las asociaciones/composiciones etiquetadas no inflan NOA | Sin aromas |
| TC-16 | Única clase analizable con excluidos | Con `n = 1` analizable (más tipos excluidos) no se reporta aunque la clase sea grande | Sin aromas |
| TC-17 | Excluidos pequeños no sesgan mediana | Tipos excluidos chicos no bajan la mediana ni provocan falso positivo en diagrama pequeño | Sin aromas |
| TC-18 | Única God Class con N=2 | Con `n = 2` aplica *Leave-One-Out* y reporta la clase anómala | 1 aroma: `Escuela` |
| TC-19 | Miembros fuera del cuerpo | Miembros declarados con `Clase : miembro` se contabilizan y reportan en la línea de la clase | 1 aroma: `Escuela` |
| TC-20 | Factor relativo configurable | Aumentar `factorRelativo` por `SnifferParams` evita el reporte que ocurría por defecto | 1 aroma por defecto / Sin aromas con `2.5` |

### 8.1 Casos borde

#### TC-01: Diagrama vacío
**Qué testea:** que un diagrama sin clases no produzca aromas ni errores.
**Valores clave:** `n = 0`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc01_vacio.puml`


#### TC-02: Sintaxis corrupta
**Qué testea:** que un diagrama con sintaxis inválida (llave sin cerrar) se informe como error y no genere aromas parciales.
**Valores clave:** no aplica.
**Resultado esperado:** `IllegalArgumentException("Syntax error")`.
**Archivo:** `tc02_sintaxis_corrupta.puml`



#### TC-03: Clase vacía
**Qué testea:** que una clase sin atributos ni métodos no rompa el cálculo de métricas.
**Valores clave:** `n = 1`, `NOM = 0`, `NOA = 0`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc03_clase_vacia.puml`

![TC-03](imagenes/tc03_clase_vacia.png)

#### TC-16: Única clase analizable con tipos excluidos
**Qué testea:** que si al excluir `interface`, `enum` y `<<interface>>` queda una sola clase analizable (`n = 1`), no se reporte aroma aunque supere los mínimos absolutos.
**Valores clave:** 4 elementos declarados, `n = 1` analizable (`Escuela = (10, 8)`).
**Resultado esperado:** sin aromas.
**Archivo:** `tc16_unica_clase_analizable_con_excluidos.puml`

![TC-16](imagenes/tc16_unica_clase_analizable_con_excluidos.png)

### 8.2 Casos sin aroma

#### TC-06: IQR = 0 y piso
**Qué testea:** que el piso absoluto evite marcar una clase apenas mayor que el resto cuando la dispersión es nula.
**Valores clave:** `n = 5`; `NOM = [2,2,2,2,3]`, `NOA = [2,2,2,2,3]`; `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc06_iqr_cero_piso.puml`

![TC-06](imagenes/tc06_iqr_cero_piso.png)

#### TC-07: Data Class
**Qué testea:** que constructor, getters, `is` y setters no cuenten en NOM, para no marcar una clase anémica.
**Valores clave:** `n = 5`; `Alumno` con `NOM = 0` (18 miembros excluidos), `NOA = 8`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc07_data_class.puml`

![TC-07](imagenes/tc07_data_class.png)

#### TC-08: Solo NOM supera
**Qué testea:** que se exijan ambas métricas (`∧`) y no baste con NOM.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 12` (> 7), `NOA = 3` (≤ 5).
**Resultado esperado:** sin aromas.
**Archivo:** `tc08_solo_nom.puml`

![TC-08](imagenes/tc08_solo_nom.png)

#### TC-09: Solo NOA supera
**Qué testea:** que se exijan ambas métricas (`∧`) y no baste con NOA.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 3` (≤ 7), `NOA = 10` (> 5).
**Resultado esperado:** sin aromas.
**Archivo:** `tc09_solo_noa.puml`

![TC-09](imagenes/tc09_solo_noa.png)

#### TC-10: Piso estricto
**Qué testea:** que la comparación con el piso sea estricta (`>`): un valor igual al piso no se reporta.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 7`, `NOA = 5`; `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc10_piso_estricto.puml`

![TC-10](imagenes/tc10_piso_estricto.png)

#### TC-11: Cerca de Tukey exacta
**Qué testea:** que la cerca de Tukey se respete y sea estricta: `Escuela` supera ambos pisos pero queda igual a la cerca.
**Valores clave:** `n = 5`; `NOM = [2,3,4,5,8]`, `NOA = [1,1,2,3,6]`; `U = (8, 6)`; `Escuela = (8, 6)`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc11_cerca_tukey_exacta.puml`

![TC-11](imagenes/tc11_cerca_tukey_exacta.png)

#### TC-15: Relaciones no cuentan como NOA
**Qué testea:** que las relaciones UML (`*--`, `o--`, `-->`), incluso etiquetadas como roles de atributo (ej. `: -cursos`, `: -aulas`), no se contabilicen en NOA. `Escuela` supera NOM (8 > 7), tiene 5 atributos propios (= piso) y 4 relaciones salientes: si las relaciones sumaran a NOA tendría 9 (> 5) y dispararía un falso positivo.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 8` (> 7), `NOA = 5` (= piso, + 4 relaciones ignoradas); `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc15_relaciones_no_cuentan_noa.puml`

![TC-15](imagenes/tc15_relaciones_no_cuentan_noa.png)

#### TC-17: Excluidos pequeños no sesgan mediana
**Qué testea:** que los tipos excluidos (`interface`, `enum`, `<<interface>>`) con pocos miembros no bajen la mediana ni cambien de estrategia en un diagrama pequeño, evitando un falso positivo sobre `Escuela`.
**Valores clave:** 6 elementos declarados, `n = 3` analizables; `Escuela = (10, 8)`, `Alumno = (6, 5)`, `Profesor = (6, 5)`; mediana del resto `(6, 5)`; `U(Escuela) = (12, 10)`.
**Resultado esperado:** sin aromas.
**Archivo:** `tc17_excluidos_pequenos_no_sesgan_mediana.puml`

![TC-17](imagenes/tc17_excluidos_pequenos_no_sesgan_mediana.png)

### 8.3 Casos con aroma

#### TC-04: N<5 con clase grande
**Qué testea:** que con $2 \le n < 5$ se aplique el régimen *Leave-One-Out* y se detecte la clase que concentra responsabilidades respecto de sus pares.
**Valores clave:** `n = 4`; `Escuela` con `NOM = 12`, `NOA = 10`; resto `(2, 2)`; mediana del resto `(2, 2)`; `U(Escuela) = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** `tc04_n_menor_5_clase_grande.puml`

![TC-04](imagenes/tc04_n_menor_5_clase_grande.png)

#### TC-05: N<5 por tipos excluidos
**Qué testea:** que `interface`, `enum` y `<<interface>>` queden fuera de la población analizable: no se reportan ni sesgan el cálculo de la mediana del resto en *Leave-One-Out*.
**Valores clave:** 7 elementos declarados, `n = 4` analizables; `Escuela` con `NOM = 12`, `NOA = 10`; resto `(2, 2)`; `U(Escuela) = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** `tc05_n_menor_5_tipos_excluidos.puml`

![TC-05](imagenes/tc05_n_menor_5_tipos_excluidos.png)

#### TC-12: Única God Class con N=5
**Qué testea:** que `n = 5` ya se analice con Tukey y que una clase muy grande se reporte.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 12`, `NOA = 10`; `U = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** `tc12_n_5_unica_god_class.puml`

![TC-12](imagenes/tc12_n_5_unica_god_class.png)

#### TC-13: Varias grandes, una superior
**Qué testea:** que solo se reporte la clase que supera la cerca; `Profesor` y `Curso` pasan los pisos pero se ignoran.
**Valores clave:** `n = 9`; `Escuela = (16, 13)`, `Profesor = (9, 7)`, `Curso = (8, 6)`; `U = (15.5, 12)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** `tc13_varias_grandes_una_superior.puml`

![TC-13](imagenes/tc13_varias_grandes_una_superior.png)

#### TC-14: Dos God Classes
**Qué testea:** que, si hay más de una clase anómala, se reporten todas.
**Valores clave:** `n = 8`; `Escuela = (9, 7)`, `Secretaria = (10, 8)`, 6 clases `(2, 2)`; `U = (7, 5.125)`.
**Resultado esperado:** 2 aromas: `Escuela` y `Secretaria`.
**Archivo:** `tc14_dos_god_classes.puml`

![TC-14](imagenes/tc14_dos_god_classes.png)

#### TC-18: Única God Class con N=2
**Qué testea:** que con el mínimo de clases para *Leave-One-Out* (`n = 2`) se detecte la clase que concentra responsabilidades respecto de su única par.
**Valores clave:** `n = 2`; `Escuela = (8, 6)`, `Alumno = (1, 1)`; mediana del resto `(1, 1)`; `U(Escuela) = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** `tc18_n_2_unica_god_class.puml`

![TC-18](imagenes/tc18_n_2_unica_god_class.png)

#### TC-19: Miembros declarados fuera del cuerpo
**Qué testea:** que los atributos y métodos declarados con la sintaxis externa `Clase : miembro` se contabilicen igual que los declarados dentro del cuerpo de la clase y reporten la línea de declaración de la clase.
**Valores clave:** `n = 2`; `Escuela` sin cuerpo con `NOM = 8`, `NOA = 6` externos, `Alumno = (1, 1)`; `U(Escuela) = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela` (línea 2).
**Archivo:** `tc19_miembros_fuera_del_cuerpo.puml`

![TC-19](imagenes/tc19_miembros_fuera_del_cuerpo.png)

#### TC-20: Factor relativo configurable en Leave-One-Out
**Qué testea:** que el parámetro `factorRelativo` de `SnifferParams` controle el umbral multiplicativo en *Leave-One-Out*: con el valor por defecto (`2.0`) se reporta `Escuela`, y al subirlo a `2.5` deja de reportarse.
**Valores clave:** `n = 3`; `Escuela = (11, 9)`, `Alumno = (5, 4)`, `Profesor = (5, 4)`; mediana del resto `(5, 4)`; con `factorRelativo = 2.0` da `U = (10, 8)` (reporta) y con `2.5` da `U = (12.5, 10)` (sin aromas).
**Resultado esperado:** 1 aroma (`Escuela`) con configuración por defecto; sin aromas con `factorRelativo = 2.5`.
**Archivo:** `tc20_factor_relativo_leave_one_out.puml`

![TC-20](imagenes/tc20_factor_relativo_leave_one_out.png)

---

## 9. Compilar y correr los tests

Todos los comandos se ejecutan desde la raíz del proyecto. Se puede usar `./mvnw` en Linux/macOS, `mvnw.cmd` en Windows, o `mvn` si Maven está instalado localmente.

Para compilar el proyecto (incluyendo la generación del parser de ANTLR4) y ejecutar toda la suite de tests:

```bash
./mvnw test
```

Para ejecutar únicamente los tests del paquete `godclass`:

```bash
./mvnw test -Dtest="oo2.redictado.sniffers.godclass.*Test"
```

---

## 10. Referencias

- Fowler, M. (1999). *Refactoring: Improving the Design of Existing Code*. Addison-Wesley. (*Large Class*).
- Hoaglin, D. C., Mosteller, F., & Tukey, J. W. (Eds.). (1983). *Understanding Robust and Exploratory Data Analysis*. John Wiley & Sons. (Relación de $1.5 \cdot IQR$ con la distribución normal y $\sigma$).
- Hyndman, R. J., & Fan, Y. (1996). Sample quantiles in statistical packages. *The American Statistician*, 50(4), 361–365. (Definición Tipo 7 de cuantiles muestrales).
- Lanza, M., & Marinescu, R. (2006). *Object-Oriented Metrics in Practice*. Springer. (Estrategia de detección de God Class; umbrales estadísticos y semánticos).
- Miller, G. A. (1956). The magical number seven, plus or minus two: Some limits on our capacity for processing information. *Psychological Review*, 63(2), 81–97. (Respaldo cognitivo de `minimoMetodos = 7`).
- Tukey, J. W. (1977). *Exploratory Data Analysis*. Addison-Wesley. (Cercas de Tukey con $k = 1.5$).