# Hub Class Sniffer

Detecta clases conocidas por muchas otras clases en diagramas de clases PlantUML.

Una Hub Class es una clase a la que conocen y acceden muchas otras clases. Centraliza dependencias que no deberían estar todas en el mismo lugar, genera mucho acoplamiento y hace que cualquier cambio en ella pueda afectar a todas las clases que la conocen. El smell se fija solo en las dependencias entrantes, es decir, en quién conoce a la clase y no a quién conoce ella.

Una clase `A` conoce a una clase `H` si:

1. Tiene una relación hacia `H`: asociación (`A --> H`), agregación (`A o-- H`), composición (`A *-- H`) o dependencia (`A ..> H`).
2. Usa a `H` como tipo de un atributo, de un parámetro o del retorno de un método.

No se tienen en cuenta:

- La herencia (`H <|-- A` o `class A extends H`) ni la implementación de interfaces (`A ..|> H` o `class A implements H`). En patrones como Strategy, State o Composite es normal que muchas subclases hereden de la misma clase, y no queremos marcar esos casos.
- Las relaciones de una clase consigo misma.
- Las relaciones salientes: que `H` conozca a muchas clases no la convierte en Hub.

Para decidir si `H` es Hub se cuentan las clases distintas que la conocen, no cuántas veces la nombran. Ese número se compara con las otras clases del diagrama, sin contar a `H`:

- La tiene que conocer al menos la mitad de las otras clases. Si la mitad no da justa, se redondea para arriba.
- Nunca alcanza con menos de 3, aunque el diagrama sea chico. Que a una clase la conozcan una o dos clases es normal en cualquier diseño, por ejemplo una clase que comparten otras dos, y eso no es que la conozcan muchas. Con 3 deja de estar compartida entre un par y empieza a juntar dependencias. Sin este mínimo, en un diagrama de 4 clases alcanzaría con que la conozcan 2 para marcarla como Hub.

| Clases del diagrama | Otras clases | Mitad | Tienen que conocerla |
|---------------------|--------------|-------|----------------------|
| 4                   | 3            | 1,5   | 3 (nunca menos de 3) |
| 7                   | 6            | 3     | 3                    |
| 8                   | 7            | 3,5   | 4                    |
| 21                  | 20           | 10    | 10                   |

Con `N` como la cantidad total de clases del diagrama, la cuenta es `max(3, ceil((N - 1) / 2))`.

El mínimo de 3 solo cambia el resultado en diagramas de 5 clases o menos, porque desde 6 clases la mitad ya da 3 o más. Tampoco lo pusimos más alto, porque con un mínimo de 5, por ejemplo, en un diagrama de 5 clases no se podría detectar una Hub Class aunque la conozcan todas las demás.

Agrega un aroma por cada Hub Class, con la línea donde está declarada la clase. No reporta olores si ninguna clase llega a la cantidad necesaria.

[`ejemplo.puml`](./ejemplo.puml) tiene 8 clases, así que para ser Hub a una clase la tienen que conocer por lo menos 4. `Cliente` es una Hub Class porque la conocen 4 clases: `Pedido` y `Envio` por sus relaciones, `Factura` por un atributo y `Carrito` por un parámetro. `Producto` no es Hub porque la conocen solo 2 clases, `Pedido` y `Carrito`. `Libro` y `Disco` no suman porque heredan de ella:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers HubClassSniffer \"documentation/Hub Class Sniffer/ejemplo.puml\""
```

```text
[HubClassSniffer] line 4: Cliente es una Hub Class: la conocen 4 clases.
```

Si el diagrama no tiene Hub Classes, el reporte indica `The diagram smells good.`.

La mitad y el mínimo de 3 son los valores por defecto, y se pueden cambiar por consola con dos parámetros:

- `minimo`: la menor cantidad de clases que la tienen que conocer. Por defecto es 3 y tiene que ser al menos 1.
- `porcentaje`: qué parte de las otras clases la tiene que conocer. Por defecto es 50 (la mitad) y tiene que estar entre 0 y 100.

```bash
mvn -q compile exec:java -Dexec.args="--sniffers HubClassSniffer:minimo=2:porcentaje=40 \"documentation/Hub Class Sniffer/ejemplo.puml\""
```

Se puede pasar uno solo, y el otro queda con su valor por defecto. El porcentaje también se redondea para arriba. Por ejemplo, con `porcentaje=40` en un diagrama de 10 clases, el 40% de las otras 9 da 3,6, así que la tienen que conocer 4. La cuenta queda `max(minimo, ceil((N - 1) * porcentaje / 100))`. Un valor fuera de rango o un parámetro con otro nombre es un error.

La implementación del recorrido, las estructuras usadas para contar dependencias y el tratamiento de direcciones, tipos y alias se explica en [Implementación del Hub Class Sniffer](./Implementacion%20del%20Hub%20Class%20Sniffer.md).
