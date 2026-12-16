# Implementación del Hub Class Sniffer

Este documento describe cómo se implementó la detección de Hub Class en el visitor del framework, qué información extrae del árbol ANTLR y cómo convierte esa información en aromas.

## Idea y reglas del smell

Una Hub Class es una clase que muchas otras clases conocen. Esto puede concentrar dependencias en un solo lugar, aumentar el acoplamiento y hacer que los cambios en esa clase afecten a varias partes del sistema.

El sniffer busca referencias entrantes y cuenta las clases distintas que conocen a cada candidata. Considera asociaciones, agregaciones, composiciones, dependencias y el uso de una clase como tipo de atributo, parámetro o retorno. No cuenta herencia, implementación, autorreferencias ni relaciones salientes. Una misma clase cuenta una sola vez aunque la referencie de varias formas.

Una clase se reporta como Hub cuando la conocen al menos `max(minimo, ceil((N - 1) * porcentaje / 100))` clases, donde `N` es la cantidad de clases del diagrama. Por defecto `minimo` es 3 y `porcentaje` es 50, o sea `max(3, ceil((N - 1) / 2))`. Se genera un aroma por cada candidata que alcanza ese umbral.

## Responsabilidad de las funciones

- `createVisitor` crea el visitor que analiza el diagrama.
- `visitDiagram` coordina el análisis completo, calcula quién conoce a cada clase y genera los aromas de las que alcanzan el umbral.
- `visitClassDeclaration` registra cada clase y recoge referencias declaradas en sus atributos y métodos.
- `visitMemberExternal` recoge referencias de atributos o métodos declarados fuera del cuerpo de una clase.
- `visitRelationship` interpreta la dirección de las relaciones y omite herencia e implementación.
- `addMemberReferences` y `addTypeReferences` buscan referencias a clases en atributos, parámetros, retornos y tipos genéricos.
- `resolve` y `className` ayudan a identificar las clases referenciadas, incluyendo nombres y alias.

## Archivos modificados

- `src/main/java/oo2/redictado/sniffers/hubclass/HubClassSnifferVisitor.java`: contiene el recorrido y el cálculo de Hub Classes.
- `src/main/java/oo2/redictado/sniffers/hubclass/HubClassSniffer.java`: lee los parámetros `minimo` y `porcentaje`, con 3 y 50 por defecto, y revisa que estén en rango.
- `src/main/java/oo2/redictado/UmlSmellFinder.java`: registra `HubClassSniffer` en el catálogo con el constructor que recibe `SnifferParams`, para que se pueda seleccionar y configurar desde la línea de comandos.

El sniffer (`HubClassSniffer`) delega en `HubClassSnifferVisitor` y le pasa el mínimo y el porcentaje. Crea un visitor nuevo en cada análisis.

## Datos que reúne el visitor

Durante el recorrido se guardan cuatro estructuras:

- `classes`: cada nombre de clase declarado y su nodo `ClassDeclarationContext`. El nodo permite reportar el aroma en la línea de declaración.
- `aliases`: relaciona el alias declarado con el nombre real de la clase, por ejemplo `class "Cuenta Corriente" as CC`.
- `knownBy`: para cada clase candidata, un conjunto de clases que la conocen. El conjunto elimina las referencias repetidas de una misma clase.
- `references`: referencias pendientes con origen y destino. Se resuelven al final, cuando ya se conocen todas las declaraciones y alias del diagrama.

Guardar referencias pendientes hace que el resultado no dependa del orden del PlantUML: una relación puede aparecer antes de las declaraciones de sus extremos.

## Qué nodos visita

### Declaraciones de clase

`visitClassDeclaration` registra el nombre, el contexto de la declaración y, si existe, el alias. También examina los miembros del cuerpo de la clase para recoger referencias de tipos.

Se usa el nombre de la declaración como identidad interna. Si aparece un alias, las referencias escritas con ese alias se normalizan al mismo nombre.

### Atributos y métodos

Los miembros dentro de una clase se examinan desde `visitClassDeclaration`. `visitMemberExternal` cubre la sintaxis en que un miembro aparece fuera del cuerpo, por ejemplo `A : +crear() : H`.

De cada miembro se recopilan:

- Los tipos de atributos.
- Los tipos de parámetros de métodos.
- El tipo de retorno de métodos.
- Los tipos anidados en genéricos, como `H` en `List<H>`.

Una referencia solo se convierte en dependencia si el tipo se resuelve a una clase declarada en el diagrama.

### Relaciones

`visitRelationship` lee los dos extremos y el texto del token `ARROW`. Las flechas con `|` se descartan porque corresponden a generalización o implementación. Para el resto se mira qué hay en cada extremo de la flecha. La punta (`<` o `>`) señala a la clase conocida y el rombo (`o` o `*`) queda del lado de la clase que conoce. Por eso `A --> H` y `H <-- A` dicen lo mismo, que `A` conoce a `H`, y pasa igual con `A o-- H` y `H --o A`. Si la flecha tiene punta en los dos extremos, como `A <--> H`, se cuentan las dos direcciones. Si no tiene punta ni rombo, como `A -- H`, se lee de izquierda a derecha.

Esta regla conserva la dirección relevante para las relaciones entrantes: para decidir si `H` es Hub, se cuentan las referencias cuyo destino es `H`; sus relaciones salientes no aumentan ese conteo.

## Cálculo y reporte

Al terminar `visitChildren` en `visitDiagram`, se resuelven nombres y alias. Una referencia se agrega a `knownBy` solo si origen y destino están declarados y son clases distintas. Por eso:

- Una autorreferencia no cuenta.
- Varias relaciones o usos de tipos desde `A` hacia `H` cuentan como una sola clase conocedora.
- La herencia y la implementación no suman.
- Una referencia saliente desde la candidata no la hace Hub.

Con `N` declaraciones distintas, las otras clases son `N - 1` y se exige `max(minimo, ceil((N - 1) * porcentaje / 100))` clases conocedoras. El redondeo para arriba se hace con enteros, `((N - 1) * porcentaje + 99) / 100`, para no depender de decimales. Con los valores por defecto da `max(3, ceil((N - 1) / 2))`.

Por cada candidata que alcanza el umbral, el visitor llama a `smell` con el mensaje y el contexto de declaración. El framework agrega el nombre `HubClassSniffer` y el número de línea al `AromaReport`.

## Integración y ejecución

El catálogo de `UmlSmellFinder` registra el sniffer bajo el nombre `HubClassSniffer`. Se puede ejecutar solo con:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers HubClassSniffer \"documentation/Hub Class Sniffer/ejemplo.puml\""
```

También se ejecuta cuando se corre el catálogo completo, porque está registrado junto a los demás sniffers. En ese caso usa los valores por defecto.

Los parámetros van después del nombre, separados por `:`:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers HubClassSniffer:minimo=2:porcentaje=40 \"documentation/Hub Class Sniffer/ejemplo.puml\""
```

## Cobertura de pruebas existente

`src/test/java/oo2/redictado/sniffers/hubclass/HubClassSnifferTest.java` ya contiene casos para el umbral, relaciones dirigidas, dependencia, agregación, composición, atributos, parámetros, retornos, referencias repetidas, herencia, implementación, autorreferencias y relaciones salientes. También prueba los parámetros `minimo` y `porcentaje`: cada uno por separado, los dos juntos, sin parámetros y con valores inválidos.
