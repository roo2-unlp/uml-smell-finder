# God Class Sniffer

Detecta **clases que concentran una cantidad anormal de comportamiento y estado propio** en diagramas de clases PlantUML, comparando cada clase contra el resto de las clases del mismo diagrama.

---

## Índice

1. [Marco conceptual: God Class vs. Large Class](#1-marco-conceptual-god-class-vs-large-class)
2. [Alcance al trabajar sobre diagramas sin relaciones](#2-alcance-al-trabajar-sobre-diagramas-sin-relaciones)
3. [Hipótesis de detección](#3-hipótesis-de-detección)
4. [Definición formal de las métricas](#4-definición-formal-de-las-métricas)
   - 4.1 [Población analizada](#41-población-analizada)
   - 4.2 [NOM: Número de Métodos de Comportamiento](#42-nom-número-de-métodos-de-comportamiento)
   - 4.3 [NOA: Número de Atributos Propios](#43-noa-número-de-atributos-propios)
5. [Umbrales dinámicos](#5-umbrales-dinámicos)
   - 5.1 [Fundamento del uso del Rango Intercuartílico (IQR)](#51-fundamento-del-uso-del-rango-intercuartílico-iqr)
   - 5.2 [Cálculo de cuartiles: método Tipo 7](#52-cálculo-de-cuartiles-método-tipo-7)
   - 5.3 [El umbral híbrido: cerca de Tukey con piso absoluto](#53-el-umbral-híbrido-cerca-de-tukey-con-piso-absoluto)
   - 5.4 [Tamaño mínimo por defecto del diagrama](#54-tamaño-mínimo-por-defecto-del-diagrama)
   - 5.5 [Parámetros configurables](#55-parámetros-configurables)
6. [Regla de decisión](#6-regla-de-decisión)
7. [Casos de prueba](#7-casos-de-prueba)
8. [Referencias](#8-referencias)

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

**Se excluyen:** `interface` (por palabra clave o por estereotipo `<<interface>>`), `enum`, `annotation`, `exception`, `entity`, `metaclass`, `stereotype`, `protocol` y `struct` (todas las variantes previstas en [`PlantUmlParser.g4`](../../src/main/antlr4/oo2/redictado/plantuml/antlr4/PlantUmlParser.g4)).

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

### 4.2 NOM: Número de Métodos de Comportamiento

$\mathbf{NOM}(c)$ es la cantidad de métodos declarados en la clase $c$ (dentro o fuera del cuerpo) **excluyendo**:

| Método excluido | Regla de reconocimiento | Ejemplo en `Cuenta` |
|---|---|---|
| Constructores | Nombre idéntico al nombre de la clase | `Cuenta(saldo : Real)` |
| Getters | Comienza con `get` + letra mayúscula y tiene `0` parámetros | `getSaldo()` |
| Getters booleanos | Comienza con `is` + letra mayúscula y tiene `0` parámetros | `isActiva()` |
| Setters | Comienza con `set` + letra mayúscula y tiene `1` parámetro | `setSaldo(s : Real)` |

**Justificación:** los constructores y accesores (*getters/setters*) no encapsulan lógica de negocio. Si se contaran, una **Data Class / DTO** (por ejemplo, 12 atributos con 24 getters y setters y sin lógica) dispararía falsos positivos, cuando en realidad representa el olor opuesto a una God Class (clase anémica sin inteligencia).
Al no disponer del cuerpo de los métodos, la regla adopta la convención **JavaBeans** (`get`/`is`/`set` + mayúscula + aridad); por lo tanto, no reconoce accesores en otro idioma o estilo (p. ej., `obtenerSaldo()`) ni detecta si un `getX()` oculta lógica compleja.

### 4.3 NOA: Número de Atributos Propios

$\mathbf{NOA}(c)$ es la cantidad de campos (`fieldSignature`) declarados explícitamente en la clase $c$.

**¿Qué mide y qué no mide NOA?**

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

Para calcular $Q_1$ ($p = 0.25$), $Q_3$ ($p = 0.75$) y $IQR = Q_3 - Q_1$ en [`CalculadorUmbralTukey.java`](../../src/main/java/oo2/redictado/sniffers/godclass/CalculadorUmbralTukey.java) se utiliza la **Definición 7 (Tipo 7 / R-7)** de la taxonomía de **Hyndman y Fan (1996)**, que interpola linealmente sobre la posición $h_0 = p \cdot (n - 1)$ (indexada desde 0).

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
- **Relevancia práctica ($x > \text{piso}_M$):** el **piso** responde *"¿esa diferencia tiene un tamaño preocupante en términos de diseño?"*

#### ¿Por qué es indispensable el piso?

Sin piso, el modelo estadístico puro falla en dos escenarios reales:

1. **Colapso por $IQR = 0$:** si al menos el 75 % de las clases de un diagrama sano tienen el mismo tamaño (algo muy frecuente en diagramas pequeños), resulta $Q_1 = Q_3$, luego $IQR = 0$ y la cerca queda en $U = Q_3$. Cualquier clase con apenas **1 método o 1 atributo más** que la norma sería marcada erróneamente como God Class.
2. **Inestabilidad en diagramas pequeños:** cuando $n$ está entre 5 y 8, los cuartiles son muy sensibles a pequeñas variaciones; el piso actúa como red de seguridad.

Cuando el diagrama es grande y sus clases tienen tamaño elevado, la cerca de Tukey supera al piso y este **no interviene**.

#### Justificación de los valores por defecto

| Parámetro | Piso | Significa reportar desde | Respaldo teórico |
|---|---|---|---|
| `minMethods` | **7** | **8 o más** métodos de comportamiento | **Ley de Miller (1956)** sobre capacidad de memoria de corto plazo ($7 \pm 2$ conceptos simultáneos) y umbral semántico de memoria corta en **Lanza y Marinescu (2006)** (*Cap. 2*): superar 7 responsabilidades distintas excede lo que un desarrollador comprende de una vez |
| `minAttributes` | **5** | **6 o más** atributos propios | Umbral semántico **`FEW`** (*"unos pocos"*, límite superior = 5) utilizado en las estrategias de detección de **Lanza y Marinescu (2006)** |


### 5.4 Tamaño mínimo por defecto del diagrama

Si $n < 5$ (parámetro `minClasses`), el sniffer **no emite ningún aroma**. Con menos de 5 clases, calcular cuartiles carece de sustento estadístico y además no se cumple el mínimo necesario para que el método Tipo 7 excluya los valores extremos del cálculo de $Q_1$ y $Q_3$.

### 5.5 Parámetros configurables

Todos los umbrales pueden ajustarse al instanciar [`GodClassSniffer`](../../src/main/java/oo2/redictado/sniffers/godclass/GodClassSniffer.java) (vía `SnifferParams` o constructor) y se validan como no negativos en [`ConfiguracionGodClass`](../../src/main/java/oo2/redictado/sniffers/godclass/ConfiguracionGodClass.java):

| Parámetro         | Por defecto | Para qué sirve ajustarlo                                                                                                                         |
| ----------------- | ----------- | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| `iqrFactor` ($k$) | `1.5`       | Controla la sensibilidad de la cerca de Tukey: subirlo (ej. 3.0) reporta solo casos extremos; bajarlo (ej. 1.0) vuelve más estricta la detección |
| `minMethods`      | `7`         | Piso mínimo de **NOM** (se reporta con valores mayores); permite tolerar o endurecer el límite de comportamiento según el dominio                |
| `minAttributes`   | `5`         | Piso mínimo de **NOA** (se reporta con valores mayores); útil en modelos con entidades que declaran más o menos estado propio                    |
| `minClasses`      | `5`         | Cantidad mínima de clases analizables para activar el análisis estadístico del diagrama                                                          |

---

## 6. Regla de decisión

Una clase analizable $c$ se reporta como sospechosa si y solo si supera **estrictamente** ambos umbrales:

$$\text{NOM}(c) > U_{\text{NOM}} \quad \land \quad \text{NOA}(c) > U_{\text{NOA}}$$

---

## 7. Casos de prueba

Cada caso es un diagrama PlantUML del dominio de un **Sistema de Gestión Escolar**, guardado en [`src/test/resources/godclass/`](../../src/test/resources/godclass/). Convenciones:
- **Clases base:** 4 clases con 2 métodos y 2 atributos (`Alumno`, `Profesor`, `Curso`, `Aula`).
- Las imágenes van en `imagenes/` (junto a este documento), con el mismo nombre que el `.puml`.

### Resumen

| ID | Nombre | Qué testea | Resultado esperado |
|---|---|---|---|
| TC-01 | Diagrama vacío | Sin clases no hay aromas ni errores | Sin aromas |
| TC-02 | Sintaxis corrupta | Un error de sintaxis se informa y no genera aromas parciales | `IllegalArgumentException("Syntax error")` |
| TC-03 | Clase vacía | Una clase sin miembros no rompe el cálculo | Sin aromas |
| TC-04 | N<5 con clase grande | Con `n < 5` no se emite ningún aroma, aunque haya una clase enorme | Sin aromas |
| TC-05 | N<5 por tipos excluidos | `interface`, `enum` y `<<interface>>` no cuentan para `n` | Sin aromas |
| TC-06 | IQR = 0 y piso | Con clases de 2 métodos y una de 3, el piso evita el falso positivo | Sin aromas |
| TC-07 | Data Class | Constructor, getters, `is` y setters no cuentan en NOM | Sin aromas |
| TC-08 | Solo NOM supera | Se exigen ambas métricas, no solo NOM | Sin aromas |
| TC-09 | Solo NOA supera | Se exigen ambas métricas, no solo NOA | Sin aromas |
| TC-10 | Piso estricto | NOM = 7 y NOA = 5 (justo en el piso) no se reportan: la regla usa `>` | Sin aromas |
| TC-11 | Cerca de Tukey exacta | Una clase igual a la cerca, aunque supere los pisos, no se reporta | Sin aromas |
| TC-12 | Única God Class con N=5 | Con `n = 5` ya se analiza y se reporta la clase grande | 1 aroma: `Escuela` |
| TC-13 | Varias grandes, una superior | Solo se reporta la que supera la cerca; las otras, aunque pasen los pisos, se ignoran | 1 aroma: `Escuela` |
| TC-14 | Dos God Classes | Si hay dos clases anómalas se reportan ambas | 2 aromas: `Escuela`, `Secretaria` |
| TC-15 | Relaciones no cuentan como NOA | Las asociaciones/composiciones etiquetadas no inflan NOA | Sin aromas |

### 7.1 Casos borde

#### TC-01: Diagrama vacío
**Qué testea:** que un diagrama sin clases no produzca aromas ni errores.
**Valores clave:** `n = 0`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc01_vacio.puml`](../../src/test/resources/godclass/tc01_vacio.puml)


#### TC-02: Sintaxis corrupta
**Qué testea:** que un diagrama con sintaxis inválida (llave sin cerrar) se informe como error y no genere aromas parciales.
**Valores clave:** no aplica.
**Resultado esperado:** `IllegalArgumentException("Syntax error")`.
**Archivo:** [`tc02_sintaxis_corrupta.puml`](../../src/test/resources/godclass/tc02_sintaxis_corrupta.puml)



#### TC-03: Clase vacía
**Qué testea:** que una clase sin atributos ni métodos no rompa el cálculo de métricas.
**Valores clave:** `n = 1`, `NOM = 0`, `NOA = 0`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc03_clase_vacia.puml`](../../src/test/resources/godclass/tc03_clase_vacia.puml)

![TC-03](imagenes/tc03_clase_vacia.png)

### 7.2 Casos sin aroma

#### TC-04: N<5 con clase grande
**Qué testea:** que el tamaño mínimo (`n < 5`) se valide antes de evaluar las clases.
**Valores clave:** `n = 4`; `Escuela` con `NOM = 12`, `NOA = 10`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc04_n_menor_5_clase_grande.puml`](../../src/test/resources/godclass/tc04_n_menor_5_clase_grande.puml)

![TC-04](imagenes/tc04_n_menor_5_clase_grande.png)

#### TC-05: N<5 por tipos excluidos
**Qué testea:** que `n` cuente solo clases analizables: `interface`, `enum` y `<<interface>>` quedan afuera.
**Valores clave:** 7 elementos declarados, `n = 4`; `Escuela` con `NOM = 12`, `NOA = 10`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc05_n_menor_5_tipos_excluidos.puml`](../../src/test/resources/godclass/tc05_n_menor_5_tipos_excluidos.puml)

![TC-05](imagenes/tc05_n_menor_5_tipos_excluidos.png)

#### TC-06: IQR = 0 y piso
**Qué testea:** que el piso absoluto evite marcar una clase apenas mayor que el resto cuando la dispersión es nula.
**Valores clave:** `n = 5`; `NOM = [2,2,2,2,3]`, `NOA = [2,2,2,2,3]`; `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc06_iqr_cero_piso.puml`](../../src/test/resources/godclass/tc06_iqr_cero_piso.puml)

![TC-06](imagenes/tc06_iqr_cero_piso.png)

#### TC-07: Data Class
**Qué testea:** que constructor, getters, `is` y setters no cuenten en NOM, para no marcar una clase anémica.
**Valores clave:** `n = 5`; `Alumno` con `NOM = 0` (18 miembros excluidos), `NOA = 8`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc07_data_class.puml`](../../src/test/resources/godclass/tc07_data_class.puml)

![TC-07](imagenes/tc07_data_class.png)

#### TC-08: Solo NOM supera
**Qué testea:** que se exijan ambas métricas (`∧`) y no baste con NOM.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 12` (> 7), `NOA = 3` (≤ 5).
**Resultado esperado:** sin aromas.
**Archivo:** [`tc08_solo_nom.puml`](../../src/test/resources/godclass/tc08_solo_nom.puml)

![TC-08](imagenes/tc08_solo_nom.png)

#### TC-09: Solo NOA supera
**Qué testea:** que se exijan ambas métricas (`∧`) y no baste con NOA.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 3` (≤ 7), `NOA = 10` (> 5).
**Resultado esperado:** sin aromas.
**Archivo:** [`tc09_solo_noa.puml`](../../src/test/resources/godclass/tc09_solo_noa.puml)

![TC-09](imagenes/tc09_solo_noa.png)

#### TC-10: Piso estricto
**Qué testea:** que la comparación con el piso sea estricta (`>`): un valor igual al piso no se reporta.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 7`, `NOA = 5`; `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc10_piso_estricto.puml`](../../src/test/resources/godclass/tc10_piso_estricto.puml)

![TC-10](imagenes/tc10_piso_estricto.png)

#### TC-11: Cerca de Tukey exacta
**Qué testea:** que la cerca de Tukey se respete y sea estricta: `Escuela` supera ambos pisos pero queda igual a la cerca.
**Valores clave:** `n = 5`; `NOM = [2,3,4,5,8]`, `NOA = [1,1,2,3,6]`; `U = (8, 6)`; `Escuela = (8, 6)`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc11_cerca_tukey_exacta.puml`](../../src/test/resources/godclass/tc11_cerca_tukey_exacta.puml)

![TC-11](imagenes/tc11_cerca_tukey_exacta.png)

#### TC-15: Relaciones no cuentan como NOA
**Qué testea:** que las relaciones UML (`*--`, `o--`, `-->`), incluso etiquetadas como roles de atributo (ej. `: -cursos`, `: -aulas`), no se contabilicen en NOA. `Escuela` supera NOM (8 > 7), tiene 5 atributos propios (= piso) y 4 relaciones salientes: si las relaciones sumaran a NOA tendría 9 (> 5) y dispararía un falso positivo.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 8` (> 7), `NOA = 5` (= piso, + 4 relaciones ignoradas); `U = (7, 5)`.
**Resultado esperado:** sin aromas.
**Archivo:** [`tc15_relaciones_no_cuentan_noa.puml`](../../src/test/resources/godclass/tc15_relaciones_no_cuentan_noa.puml)

![TC-15](imagenes/tc15_relaciones_no_cuentan_noa.png)

### 7.3 Casos con aroma

#### TC-12: Única God Class con N=5
**Qué testea:** que `n = 5` ya se analice y que una clase muy grande se reporte.
**Valores clave:** `n = 5`; `Escuela` con `NOM = 12`, `NOA = 10`; `U = (7, 5)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** [`tc12_n_5_unica_god_class.puml`](../../src/test/resources/godclass/tc12_n_5_unica_god_class.puml)

![TC-12](imagenes/tc12_n_5_unica_god_class.png)

#### TC-13: Varias grandes, una superior
**Qué testea:** que solo se reporte la clase que supera la cerca; `Profesor` y `Curso` pasan los pisos pero se ignoran.
**Valores clave:** `n = 9`; `Escuela = (16, 13)`, `Profesor = (9, 7)`, `Curso = (8, 6)`; `U = (15.5, 12)`.
**Resultado esperado:** 1 aroma: `Escuela`.
**Archivo:** [`tc13_varias_grandes_una_superior.puml`](../../src/test/resources/godclass/tc13_varias_grandes_una_superior.puml)

![TC-13](imagenes/tc13_varias_grandes_una_superior.png)

#### TC-14: Dos God Classes
**Qué testea:** que, si hay más de una clase anómala, se reporten todas.
**Valores clave:** `n = 8`; `Escuela = (9, 7)`, `Secretaria = (10, 8)`, 6 clases `(2, 2)`; `U = (7, 5.125)`.
**Resultado esperado:** 2 aromas: `Escuela` y `Secretaria`.
**Archivo:** [`tc14_dos_god_classes.puml`](../../src/test/resources/godclass/tc14_dos_god_classes.puml)

![TC-14](imagenes/tc14_dos_god_classes.png)

---

## 8. Referencias

- Fowler, M. (1999). *Refactoring: Improving the Design of Existing Code*. Addison-Wesley. (*Large Class*).
- Hoaglin, D. C., Mosteller, F., & Tukey, J. W. (Eds.). (1983). *Understanding Robust and Exploratory Data Analysis*. John Wiley & Sons. (Relación de $1.5 \cdot IQR$ con la distribución normal y $\sigma$).
- Hyndman, R. J., & Fan, Y. (1996). Sample quantiles in statistical packages. *The American Statistician*, 50(4), 361–365. (Definición Tipo 7 de cuantiles muestrales).
- Lanza, M., & Marinescu, R. (2006). *Object-Oriented Metrics in Practice*. Springer. (Estrategia de detección de God Class; umbrales estadísticos y semánticos).
- Miller, G. A. (1956). The magical number seven, plus or minus two: Some limits on our capacity for processing information. *Psychological Review*, 63(2), 81–97. (Respaldo cognitivo de `minMethods = 7`).
- Tukey, J. W. (1977). *Exploratory Data Analysis*. Addison-Wesley. (Cercas de Tukey con $k = 1.5$).