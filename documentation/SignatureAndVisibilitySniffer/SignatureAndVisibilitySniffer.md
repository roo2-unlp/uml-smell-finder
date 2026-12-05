# Signature and Visibility Sniffer

Este sniffer detecta variables públicas, variables sin visibilidad declarada, métodos sin tipo de retorno y variables sin tipo sobre 3 variantes de classDeclaration: class, abstract e interface.

# Heurística

## Detectar variables públicas:

Una variable pública es un elemento de una clase concreta, abstracta o de una interfaz cuya visibilidad se representa con el símbolo ‘+’ anterior al nombre de la variable y no posee paréntesis: ‘+ variable’ es una variable pública siempre que se encuentre definida dentro de una clase (o clase abstracta o interfaz): class prueba{ \+ variable } o por fuera haciendo referencia a la misma: ‘prueba: \+ variable’. 
Formas posibles de definir variables públicas: 
@startuml
class Prueba {
  + String data
}

Prueba : + data2 : String 
@enduml

## Detectar variables sin visibilidad explícita:

Una variable sin visibilidad es un elemento de una clase concreta, abstracta o de una interfaz cuya visibilidad no es representada con ningún símbolo anterior al nombre de la variable y no posee paréntesis: ‘variable’ es una variable sin visibilidad explícita siempre que no posea símbolos inmediatamente anterior a la definición y se encuentre definida dentro de una clase: class prueba{ variable} o por fuera haciendo referencia a la misma: ‘prueba : variable’.  
Formas posibles de definir variables sin visibilidad explícita: 
@startuml
class Prueba {
  String data
}

Prueba : data2 : String 
@enduml

## Detectar variables sin tipo:

Una variable sin tipo es un elemento de una clase concreta, abstracta o de una interfaz que no posee paréntesis al final del nombre y que no tiene ningún tipo definido, ni inmediatamente antes del nombre ni después del nombre mediante ‘:’ y el tipo: ‘- variable’ es una variable sin tipo, mientras que ‘- int variable’ y ‘- variable : int’ no lo son. Un valor inicial no define el tipo: ‘- pin = 1234’ es una variable sin tipo. Se detecta tanto si está definida dentro de una clase: class prueba{ - variable } como por fuera haciendo referencia a la misma: ‘prueba : - variable’.
Formas posibles de definir variables sin tipo: 
@startuml
class Prueba {
  + data
}

Prueba : + data2
@enduml

## Detectar métodos sin tipo de retorno:

Un método sin tipo de retorno es un elemento de una clase concreta, abstracta o de una interfaz que posee paréntesis al final del nombre pero no tiene el tipo de retorno definido, ni inmediatamente antes del nombre ni después de los paréntesis mediante ‘:’ y el tipo: ‘- metodo()’ es un método sin tipo de retorno, mientras que ‘- int metodo()’ y ‘- metodo() : int’ no lo son. Los tipos de los parámetros no se tienen en cuenta: ‘+ calcular(int a, int b)’ es un método sin tipo de retorno. Se detecta tanto si está definido dentro de una clase: class prueba{ + metodo() } como por fuera haciendo referencia a la misma: ‘prueba : + metodo()’.
Formas posibles de definir métodos sin tipo de retorno: 
@startuml
class Prueba {
  + method()
}

Prueba : + method2()
@enduml

Un mismo elemento puede tener más de un problema a la vez: ‘+ saldo’ es una variable pública y además sin tipo, y ‘saldo’ es una variable sin visibilidad explícita y además sin tipo. En ese caso se agrega un aroma por cada problema, primero el de visibilidad y después el de tipo.

# ¿Cómo funciona nuestro visitor?
Para detectar correctamente variables públicas, variables sin visibilidad explicita, métodos sin tipo de retorno y variables sin tipo, nuestro visitor realiza dos recorridos al árbol de un diagrama.
En el primer recorrido nuestro visitor guarda en una variable set unsupportedClasses aquellas declaraciones de clases sobre las que decidimos no realizar una evaluación (aquellas que no sean clases concretas, abstractas o interfaces).
En el segundo recorrido se evalúan los miembros de las clases que nos interesan buscando la detección de variables y métodos que cumplan con lo definido en la heurística.
Agrega un aroma por cada detección.

## Probando el sniffer
Los tests y el sniffer han sido probados bajo las siguientes condiciones: 
Sistema operativo : Windows 11 (10.0, amd64)
Java: 22.0.2 (Oracle)
Maven: 3.9.11
Codificación / locale: UTF-8 / es_AR
Bajo estas condiciones, aseguramos que los comandos siguientes imprimirán lo que describe este documento.

### Analizar un diagrama
Se pueden analizar los diagramas puestos de ejemplos o agregar alguno en esa misma carpeta y ponerlo a prueba.
Si no encuentra olores, imprime 'The diagram smells good.'. Si los encuentra, imprime en qué línea encontró y qué olor es.

[`cuenta.puml`](../SignatureAndVisibility/Examples/cuenta.puml) tiene tres variables públicas declaradas y tres que no poseen visibilidad:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibilitySniffer/Examples/cuenta.puml"
```

```text
[SignatureAndVisibilitySniffer] line 3: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 5: The diagram has variables without visibility.
[SignatureAndVisibilitySniffer] line 9: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 10: The diagram has variables without visibility.
[SignatureAndVisibilitySniffer] line 13: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 14: The diagram has variables without visibility.
```

[`biblioteca.puml`](../SignatureAndVisibility/Examples/biblioteca.puml) tiene cuatro variables sin tipo declaradas y cinco métodos que no poseen tipo de retorno:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibilitySniffer/Examples/biblioteca.puml"
```

```text
[SignatureAndVisibilitySniffer] line 3: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 5: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 6: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 8: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 9: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 12: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 13: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 16: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 17: The diagram has methods without return type.
```

[`pedido.puml`](../SignatureAndVisibility/Examples/pedido.puml) tiene cuatro variables públicas, tres variables sin visibilidad, tres variables sin tipo y dos métodos que no poseen tipo de retorno:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibilitySniffer/Examples/pedido.puml"
```

```text
[SignatureAndVisibilitySniffer] line 3: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 4: The diagram has variables without visibility.
[SignatureAndVisibilitySniffer] line 5: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 5: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 6: The diagram has variables without visibility.
[SignatureAndVisibilitySniffer] line 6: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 9: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 12: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 13: The diagram has methods without return type.
[SignatureAndVisibilitySniffer] line 16: The diagram has public variables.
[SignatureAndVisibilitySniffer] line 16: The diagram has variables without type.
[SignatureAndVisibilitySniffer] line 17: The diagram has variables without visibility.
```

# Tests
Para compilar y correr todos los tests se utiliza:
```bash
mvn test
```
Al hacerlo, podrán encontrarse con dos tests fallando: UmlSmellFinderTest.testRunsAllTheSniffers, que falla porque espera un solo Sniffer (Print) y encuentra 2 (Signature and Visibility), y PlainTextFormatterTest.testOneLinePerAroma que falla en Windows por tomar el salto de línea \r\n.

Para compilar y correr los tests que prueban este sniffer: 
Desde la raíz del proyecto utilizando Maven:
```bash
mvn test -Dtest=SignatureAndVisibilityTest
```

Sin instalar Maven, utilizando el wrapper del repositorio: 
```bash/Linux/macOS
./mvnw test -Dtest=SignatureAndVisibilityTest
```
```powershell
.\mvnw.cmd test -Dtest=SignatureAndVisibilityTest
```

Notación: `class| interface| abstract| abstract class Prueba{...}` significa que el mismo diagrama se prueba con cada tipo de declaración. Los tests viven en `SignatureAndVisibilityTest`.

## Tests que deberían devolver que el diagrama contiene variables públicas dentro de una clase:
  1. class| interface| abstract| abstract class Prueba{+ nombre : String}
  2. class| interface| abstract| abstract class Prueba{+ int numero}
  3. class| interface| abstract| abstract class Prueba{+ saldo} (también devuelve variable sin tipo)
  4. class| interface| abstract| abstract class Prueba{+ {static} contador : int}
  5. class| interface| abstract| abstract class Prueba{+ lista : List<String>}
  6. class| interface| abstract| abstract class Prueba{+ ids : int[]}

## Tests que deberían devolver que el diagrama contiene variables sin visibilidad explícita dentro de una clase:
  1. class| interface| abstract| abstract class Prueba{nombre : String}
  2. class| interface| abstract| abstract class Prueba{String data}
  3. class| interface| abstract| abstract class Prueba{saldo} (también devuelve variable sin tipo)
  4. class| interface| abstract| abstract class Prueba{ {static} contador : int }
  5. class| interface| abstract| abstract class Prueba{lista : List<String>}
  6. class| interface| abstract| abstract class Prueba{ids : int[]}

## Tests que deberían devolver que el diagrama contiene variables públicas definidas por fuera de la clase:
  1. class| interface| abstract| abstract class Prueba
	Prueba : + alias : String
  2. class| interface| abstract| abstract class Prueba
	Prueba : + alias (también devuelve variable sin tipo)
  3. class| interface| abstract| abstract class Prueba
	Prueba : + String alias
  4. Cuenta : + alias : String (clase nunca declarada: se reporta igual)
  5. Prueba : + alias : String
	class| interface| abstract class Prueba (clase declarada después)
  6. class Prueba {- saldo : double}
	Prueba : + alias : String (clase con cuerpo; el olor es la línea externa)

## Tests que deberían devolver que el diagrama contiene variables sin visibilidad explícita definidas por fuera de la clase:
  1. class| interface| abstract| abstract class Prueba
	Prueba : alias : String
  2. class| interface| abstract| abstract class Prueba
	Prueba : alias (también devuelve variable sin tipo)
  3. class| interface| abstract| abstract class Prueba
	Prueba : String alias
  4. Cuenta : alias : String (clase nunca declarada: se reporta igual)
  5. Prueba : alias : String
	class| interface| abstract class Prueba (clase declarada después)
  6. class Prueba {- saldo : double}
	Prueba : alias : String (clase con cuerpo; el olor es la línea externa)

## Tests que deberían devolver que el diagrama contiene variables sin tipo dentro de una clase:
  1. class| interface| abstract| abstract class Prueba{- variable}
  2. class| interface| abstract| abstract class Prueba{# variable}
  3. class| interface| abstract| abstract class Prueba{~variable}
  4. class| interface| abstract| abstract class Prueba{- {static} contador}
  5. class| interface| abstract| abstract class Prueba{- pin = 1234}
  6. class| interface| abstract| abstract class Prueba{+ saldo} (también devuelve variable pública)
  7. class| interface| abstract| abstract class Prueba{saldo} (también devuelve variable sin visibilidad explícita)

## Tests que deberían devolver que el diagrama contiene variables sin tipo definidas por fuera de la clase:
  1. class| interface| abstract| abstract class Prueba
	Prueba : - alias
  2. class| interface| abstract| abstract class Prueba
	Prueba : - pin = 1234
  3. class| interface| abstract| abstract class Prueba
	Prueba : + alias (también devuelve variable pública)
  4. class| interface| abstract| abstract class Prueba
	Prueba : alias (también devuelve variable sin visibilidad explícita)
  5. Cuenta : - alias (clase nunca declarada: se reporta igual)
  6. Prueba : - alias
	class| interface| abstract class Prueba (clase declarada después)
  7. class Prueba {- saldo : double}
	Prueba : - alias (clase con cuerpo; el olor es la línea externa)

## Tests que deberían devolver que el diagrama contiene métodos sin tipo de retorno dentro de una clase:
  1. class| interface| abstract| abstract class Prueba{+ method()}
  2. class| interface| abstract| abstract class Prueba{- method()}
  3. class| interface| abstract| abstract class Prueba{# method()}
  4. class| interface| abstract| abstract class Prueba{calcular()}
  5. class| interface| abstract| abstract class Prueba{+ calcular(int a, int b)}
  6. class| interface| abstract| abstract class Prueba{+ setX(x : int)}
  7. class| interface| abstract| abstract class Prueba{+ setY(y)}
  8. class| interface| abstract| abstract class Prueba{+ {abstract} validar()}
  9. class| interface| abstract| abstract class Prueba{+ {static} crear()}

## Tests que deberían devolver que el diagrama contiene métodos sin tipo de retorno definidos por fuera de la clase:
  1. class| interface| abstract| abstract class Prueba
	Prueba : + method()
  2. class| interface| abstract| abstract class Prueba
	Prueba : metodo()
  3. class| interface| abstract| abstract class Prueba
	Prueba : + calcular(int a, int b)
  4. class
	Prueba : + getVariable() (no devuelve variable pública, pero sí método sin tipo de retorno)
  5. Cuenta : + method() (clase nunca declarada: se reporta igual)
  6. Prueba : + method()
	class| interface| abstract class Prueba (clase declarada después)
  7. class Prueba {- saldo : double}
	Prueba : + method() (clase con cuerpo; el olor es la línea externa)

## Tests que no deberían devolver nada:
  1. class Prueba{- valor : int}
  2. class Prueba{# dato : int}
  3. class Prueba{~ dato : int}
  4. class Prueba{- {static} contador : int}
  5. class Prueba{+ getVariable() : int}
  6. class Prueba{calcular() : double}
  7. class Prueba{int calcular()}
  8. class Prueba
	Prueba : + getVariable() : int
  9. class Prueba
	Prueba : calcular() : double
  10. class Prueba
	Prueba : - alias : String
  11. enum| entity| annotation| exception| metaclass| stereotype| protocol| struct Prueba{+ nombre : String
	alias : String}
  12. enum Prueba
	Prueba : + alias : String
  13. Prueba : + alias : String
	enum Prueba
  14. enum Prueba
	Prueba : alias : String
  15. Prueba : alias : String
	enum Prueba
  16. @startuml
	@enduml
	Diagrama vacío.
  17. class Prueba {
  }
	Clase con cuerpo vacío.

## Tests que deberían lanzar IllegalArgumentException:
  1. class Prueba { + saldo } (error de sintaxis: falta @startuml/@enduml)

## Tests que no deberían devolver variables sin tipo ni métodos sin tipo de retorno:
  1. class| interface| abstract| abstract class Prueba{- int variable}
  2. class| interface| abstract| abstract class Prueba{- lista : List<String>}
  3. class| interface| abstract| abstract class Prueba{- List<String> lista}
  4. class| interface| abstract| abstract class Prueba{- ids : int[]}
  5. class| interface| abstract| abstract class Prueba{- int[] ids}
  6. class| interface| abstract| abstract class Prueba{- pin : int = 1234}
  7. class| interface| abstract| abstract class Prueba{- setX(x) : void}
  8. class| interface| abstract| abstract class Prueba{+ void guardar(String ruta)}
  9. class| interface| abstract| abstract class Prueba{+ method() : void}
  10. class| interface| abstract| abstract class Prueba{+ List<String> listar()}
  11. class| interface| abstract| abstract class Prueba{+ listar() : List<String>}
  12. class| interface| abstract| abstract class Prueba{+ int[] ids()}
  13. class| interface| abstract| abstract class Prueba
	Prueba : - String alias
  14. class| interface| abstract| abstract class Prueba
	Prueba : + int method()
  15. enum| entity| annotation| exception| metaclass| stereotype| protocol| struct Prueba{- data
	+ metodo()}
  16. enum Prueba
	Prueba : - alias
  17. Prueba : - alias
	enum Prueba
  18. enum Prueba
	Prueba : + method()
  19. Prueba : + method()
	enum Prueba
  20. class| interface| abstract| abstract class Prueba{- nombre} (devuelve variable sin tipo, pero no método sin tipo de retorno)
  21. class| interface| abstract| abstract class Prueba{calcular()} (devuelve método sin tipo de retorno, pero no variable)

## Tests que encuentren las variables públicas (aquellas con el símbolo asterisco a modo ilustrativo) e ignoren las que no.
  1. enum Estado
	class Cuenta
	Estado : + alias : String
	Cuenta : + alias : String *
  2. class Cuenta {
	+saldo : double *
	-pin : int
	# alias : String
	+getSaldo() : double
  }
  3. class Cuenta {
	+saldo : double *
	+alias : String *
	+limite : int *
  }
  4. class Cuenta {
	+saldo : double *
	-pin : int
	alias : String (sin visibilidad, se reporta como otro olor)
	+getSaldo() : double
	+limite : int *
	codigo : String (sin visibilidad, se reporta como otro olor)
  }
  5. class A {+x : int} *
	class B {y : int}
	interface C {+z : int} *
	enum D {+q : int
	r : int}
  6. class Cuenta {
	+saldo : double *
	pin : int
  }
	Cuenta : + alias : String *
	Cuenta : codigo : int
	Cuenta : - limite : int
  7. class Cuenta {-saldo : double}
	note right of Cuenta
		+ saldo : double
		alias : String
	end note

## Tests que encuentren las variables sin visibilidad explícita (aquellas con el símbolo asterisco a modo ilustrativo) e ignoren las que no.
  1. enum Estado
	class Cuenta
	Estado : alias : String
	Cuenta : alias : String *
  2. class Cuenta {
	-saldo : double
	-pin : int
	alias : String *
	+getSaldo() : double
  }
  3. class Cuenta {
	saldo : double *
	alias : String *
	limite : int *
  }

## Tests que encuentren las variables sin tipo (aquellas con el símbolo asterisco a modo ilustrativo) e ignoren las que no.
  1. enum Estado
	class Cuenta
	Estado : - alias
	Cuenta : - alias *

## Tests que encuentren los métodos sin tipo de retorno (aquellos con el símbolo asterisco a modo ilustrativo) e ignoren los que no.
  1. enum Estado
	class Cuenta
	Estado : + method()
	Cuenta : + method() *

## Tests que encuentren los cuatro problemas en un mismo diagrama (aquellos con el símbolo asterisco a modo ilustrativo) e ignoren lo que no.
  1. class Cuenta {
	+saldo * (variable pública y sin tipo)
	alias * (variable sin visibilidad explícita y sin tipo)
	-pin : int
	+depositar(monto : double) * (método sin tipo de retorno)
	+getSaldo() : double
  }
	Cuenta : codigo : int * (variable sin visibilidad explícita)
	(6 olores en total, en orden de aparición)
  2. class A {- x} * (variable sin tipo)
	interface B {+calcular()} * (método sin tipo de retorno)
	enum C {y
	+listar()}
	D : + z * (variable pública y sin tipo)
	C : + w
	(4 olores en total)
  3. class Cuenta {
	-saldo : double
	-int pin
	# alias : List<String>
	+depositar(monto : double) : void
	+int getPin()
  }
	Cuenta : - codigo : int
	Cuenta : + getCodigo() : int
	(ningún olor)
  4. class Cuenta {-saldo : double}
	note right of Cuenta
		- alias
		+ calcular()
	end note
	(ningún olor: las notas se ignoran)