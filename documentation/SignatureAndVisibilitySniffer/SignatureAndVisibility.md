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

# ¿Cómo funciona nuestro visitor?
Para detectar correctamente variables públicas, variables sin visibilidad explicita, métodos sin tipo de retorno y variables sin tipo, nuestro visitor realiza dos recorridos al árbol de un diagrama.
En el primer recorrido nuestro visitor guarda en una variable set unsupportedClasses aquellas declaraciones de clases sobre las que decidimos no realizar una evaluación (aquellas que no sean clases concretas, abstractas o interfaces).
En el segundo recorrido se evalúan los miembros de las clases que nos interesan buscando la detección de variables y métodos que cumplan con lo definido en la heurística.
Agrega un aroma por cada detección.

[`cuenta.puml`](../SignatureAndVisibility/Examples/cuenta.puml) tiene tres variables públicas declaradas y tres que no poseen visibilidad:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibility/Examples/cuenta.puml"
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
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibility/Examples/biblioteca.puml"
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

[`pedido.puml`](../SignatureAndVisibility/Examples/pedido.puml) tiene cuatro variables públicas, tres variables sin visibilidad, tres variables sin tipo de retorno y dos métodos que no poseen tipo de retorno:

```bash
mvn -q compile exec:java -Dexec.args="--sniffers SignatureAndVisibilitySniffer documentation/SignatureAndVisibility/Examples/pedido.puml"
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

## Tests que deberían devolver que el diagrama contiene variables públicas dentro de una clase:
  1. class| interface| abstract Prueba{+ nombre : String}
  2. class| interface| abstract Prueba{+ int numero} 
  3. class| interface| abstract Prueba{+ saldo}
  4. class| interface| abstract Prueba{+ {static} contador : int }
  5. class| interface| abstract Prueba{+ lista : List<String>} 
  6. class| interface| abstract Prueba{+ ids : int[]} 

## Tests que deberían devolver que el diagrama contiene variables sin visibilidad explícita dentro de una clase: 
  1. class| interface| abstract Prueba{nombre : String}
  2. class| interface| abstract Prueba{String data} 
  3. class| interface| abstract Prueba{saldo} 
  4. class| interface| abstract Prueba{ {static} contador : int } 
  5. class| interface| abstract Prueba{lista : List<String>} 
  6. class| interface| abstract Prueba{ids : int[]} 

## Tests que deberían devolver que el diagrama contiene variables públicas definidas por fuera de la clase:
  1. class| interface| abstract Prueba
	Prueba : + alias : String
  2. class| interface| abstract Prueba
	Prueba : + alias
  3. class| interface| abstract Prueba
	Prueba : + String alias
  4. Cuenta : + alias : String 
  5. Prueba : + alias : String
	class| interface| abstract Prueba

## Tests que no deberían devolver nada:
  1. class| interface| abstract Prueba{- valor : int} 
  2. class| interface| abstract Prueba{# dato : int}
  3. class| interface| abstract Prueba{x : int }
  4. class| interface| abstract Prueba{+ getVariable() : int}
  5. class| interface| abstract Prueba : + getVariable()
  6. enum| entity| annotation| exception| metaclass| stereotype| protocol| struct Prueba{+ nombre : String}
  7. enum| entity| annotation| exception| metaclass| stereotype| protocol| struct Prueba
	Prueba : + alias : String
  8. Prueba : + alias : String
	enum| entity| annotation| exception| metaclass| stereotype| protocol| struct Prueba
  9. class| interface| abstract Prueba
	Prueba : + getVariable()
  10. class| interface| abstract Prueba
	Prueba : - alias : String
  11. class| interface| abstract Prueba
	Prueba : alias : String
  12. @startuml
	@enduml 
	Diagrama vacío.

## Tests que encuentren las variables públicas (aquellas con el símbolo asterisco a modo ilustrativo) e ignoren las que no.
  1. enum Estado
	class Cuenta
	Estado : + alias : String
	Cuenta : + alias : String *
  2. class Cuenta {
	+ saldo : double *
	- pin : int
	alias : String
	+ getSaldo() : double
  }
  3. class A {+x : int} *
	class B {-y : int}
	class C {+z : int} *
  4. class Cuenta {-saldo : double}
	note right of Cuenta
		+ saldo : double
	end note
