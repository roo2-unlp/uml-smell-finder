# Duplicated Signature Sniffer

Detecta métodos con la misma firma en subclases de una misma superclase, cuando la superclase no declara ese método.

Si varias subclases declaran el mismo método y la superclase no lo conoce, no se las puede usar de forma polimórfica a través de la superclase. Suele indicar que ese método debería estar declarado en la superclase.

Agrega un aroma por cada firma duplicada, con la línea del método en la primera subclase, que es la que aparece primero con su herencia en el diagrama. Reporta cuando se cumplen las tres condiciones:

1. Una superclase tiene dos o más subclases directas.
2. Al menos dos de esas subclases declaran un método con la misma firma.
3. La superclase no declara ese método, ni concreto ni abstracto.

Dos firmas son iguales si coinciden el nombre, los tipos de los parámetros (cantidad y orden) y el tipo de retorno. Un método sin tipo de retorno cuenta como `void`. No importan los nombres de los parámetros, la visibilidad ni `{abstract}`/`{static}`. Los nombres y los tipos se comparan tal como están escritos: `Real` y `real` son tipos distintos.

Solo cuenta la herencia, escrita con `extends` o con flechas como `<|--` y `--|>`. No cuentan `implements`, `..|>`, composición, agregación ni asociación. Cada subclase se compara con su superclase directa: si una superclase indirecta ya declara el método, igual se reporta. Las clases con más de una superclase no se cuentan como subclases.

El sniffer no analiza las interfaces, escritas con `interface` o con el estereotipo `<<interface>>`. Una interfaz no cuenta como subclase ni como superclase.

[`ejemplo.puml`](./ejemplo.puml) tiene a `Auto` y `Moto` con dos métodos iguales que `Vehiculo` no declara. También declaran `frenar()`, pero ese método no se reporta porque `Vehiculo` lo declara como abstracto:

El ejemplo usa `./mvnw` (Maven Wrapper). Este script trae su propia versión de Maven, así que no hace falta instalar Maven en la máquina. Si Maven está instalado en el sistema, se puede usar `mvn` en lugar del wrapper.

Linux/macOS:

```bash
./mvnw -q compile exec:java -Dexec.args="--sniffers DuplicatedSignatureSniffer \"documentation/Duplicated Signature/ejemplo.puml\""
```

Windows (cmd):

```cmd
mvnw.cmd -q compile exec:java -Dexec.args="--sniffers DuplicatedSignatureSniffer ""documentation\Duplicated Signature\ejemplo.puml"""
```

Windows (cmd) con Maven instalado:

```cmd
mvn -q compile exec:java -Dexec.args="--sniffers DuplicatedSignatureSniffer ""documentation\Duplicated Signature\ejemplo.puml"""
```

```text
[DuplicatedSignatureSniffer] line 12: Firma duplicada: arrancarMotor() : void en Auto y Moto, y no está en Vehiculo
[DuplicatedSignatureSniffer] line 13: Firma duplicada: cargarCombustible(Real) : Real en Auto y Moto, y no está en Vehiculo
```

Si el diagrama no tiene firmas duplicadas, el reporte indica `The diagram smells good.`.

## Entorno y pruebas

Probado en Windows y Linux con:

- **Java:** 21 (o superior)
- **Maven:** 3.9.9 (instalado o mediante el wrapper `./mvnw` / `mvnw.cmd`)

Para correr los tests del sniffer, abrir una terminal dentro de la carpeta `uml-smell-finder` (la raíz del repositorio, donde están `pom.xml` y `mvnw`) y ejecutar:

Linux/macOS:

```bash
./mvnw test -Dtest=DuplicatedSignatureSnifferTest
```

Windows (cmd):

```cmd
mvnw.cmd test -Dtest=DuplicatedSignatureSnifferTest
```

Si Maven está instalado en el sistema se puede usar `mvn` en lugar del wrapper, y para correr toda la suite del proyecto alcanza con `./mvnw test` (o `mvnw.cmd test`).

Limitaciones:

- En `cargar(Real)` la gramática lee `Real` como el nombre del parámetro. El sniffer lo toma como el tipo, así que `cargar(monto)` y `cargar(importe)` cuentan como firmas distintas.
- `-obtener()` se lee mal, como un método llamado `btener`. Hay que escribir `- obtener()`. Lo mismo pasa con los nombres que empiezan con `x`.
- Los alias no se resuelven: `class "Cuenta Corriente" as CC` no se reconoce como la misma clase que `CC`.
- Los estereotipos en métodos, como `<<abstract>>` o `<<create>>`, dan error de sintaxis. Un método abstracto se escribe `+{abstract} arrancarMotor() : void`.
