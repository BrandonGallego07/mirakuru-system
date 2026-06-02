# 🏹 Mirakuru Tracking System
### Equipo de Oliver Queen — Base de Operaciones Starling City

> *"No quiero un sistema que funcione solo hoy. Lo necesito escalable, mantenible y desacoplado."*  
> — Felicity Smoak

Sistema de rastreo, clasificación y gestión de individuos afectados por el suero Mirakuru. Desarrollado aplicando **Domain Driven Design (DDD)**, principios **SOLID** y **Arquitectura Hexagonal**, expuesto mediante una **API REST con Spring Boot**.

---

## 📋 Tabla de Contenido

- [Contexto del Dominio](#contexto-del-dominio)
- [Arquitectura del Sistema](#arquitectura-del-sistema)
- [Modelado del Dominio (DDD)](#modelado-del-dominio-ddd)
- [Principios SOLID aplicados](#principios-solid-aplicados)
- [Arquitectura Hexagonal](#arquitectura-hexagonal)
- [API REST - Endpoints](#api-rest---endpoints)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Cómo ejecutar](#cómo-ejecutar)
- [Ejemplos de uso](#ejemplos-de-uso)
- [Decisiones de diseño justificadas](#decisiones-de-diseño-justificadas)

---

## Contexto del Dominio

Slade Wilson ha expandido el suero Mirakuru, generando individuos con fuerza aumentada y comportamiento impredecible. El sistema debe permitir al equipo de Oliver Queen:

- **Identificar y rastrear** individuos afectados por Mirakuru.
- **Clasificar amenazas** según nivel de riesgo (BAJO, MEDIO, ALTO, CRÍTICO).
- **Coordinar misiones** priorizando objetivos con base en reglas claras.
- **Integrar información** de múltiples fuentes externas (sin romper el dominio).

---

## Arquitectura del Sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                       INFRAESTRUCTURA                           │
│                                                                  │
│   ┌─────────────────────┐     ┌──────────────────────────────┐  │
│   │  Adaptador Primario │     │    Adaptador Secundario      │  │
│   │   REST (HTTP)       │     │   JPA Repository (H2/SQL)    │  │
│   │  AfectadoController │     │  AfectadoRepositorioAdaptador│  │
│   └──────────┬──────────┘     └───────────────┬──────────────┘  │
│              │                                 │                  │
│   ╔══════════▼═════════════════════════════════▼══════════════╗  │
│   ║                   APLICACIÓN                              ║  │
│   ║           AfectadoServicioAplicacion                      ║  │
│   ║        (Casos de Uso / Puerto de Entrada)                 ║  │
│   ╚══════════════════════════════╦═════════════════════════════╝  │
│                                  │                               │
│   ╔══════════════════════════════▼═════════════════════════════╗  │
│   ║                     DOMINIO                               ║  │
│   ║   Afectado | NivelRiesgo | Ubicacion | AfectadoId        ║  │
│   ║   ClasificadorRiesgoServicio                             ║  │
│   ║   AfectadoRepositorioPuerto (interfaz/puerto)            ║  │
│   ╚═══════════════════════════════════════════════════════════╝  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Modelado del Dominio (DDD)

### Entidades

#### `Afectado` — Aggregate Root
La entidad principal del sistema. Es el **Aggregate Root** del bounded context de rastreo de amenazas.

**¿Por qué es el Aggregate Root?**
- Toda operación que modifique el estado de un afectado (neutralizar, escalar riesgo, actualizar ubicación) pasa obligatoriamente por esta clase.
- Garantiza que las invariantes del dominio siempre se cumplan.
- Ninguna entidad externa puede modificar el estado del afectado sin pasar por sus métodos públicos.

**Invariantes protegidas:**
- Un afectado siempre nace en estado `ACTIVO`.
- No se puede bajar el nivel de riesgo con `escalarRiesgo()`.
- Solo se puede actualizar la ubicación de amenazas vigentes.
- Solo se puede neutralizar un afectado que sea amenaza vigente.

### Objetos de Valor (Value Objects)

#### `NivelRiesgo` (enum)
Representa el nivel de peligrosidad del individuo.

**¿Por qué es un Value Object?**
- No tiene identidad propia: `NivelRiesgo.ALTO` es `NivelRiesgo.ALTO` en cualquier contexto.
- Es inmutable: no cambia. Lo que cambia es el nivel del *afectado*, no el concepto de nivel.
- Se compara por valor, no por referencia.

**Niveles:**
| Nivel | Descripción |
|-------|-------------|
| BAJO | Comportamiento alterado leve |
| MEDIO | Agresividad moderada, requiere táctica |
| ALTO | Fuerza severa, peligro inminente |
| CRÍTICO | Mirakuru en fase terminal, amenaza masiva |

#### `Ubicacion`
Encapsula las coordenadas y zona geográfica del afectado.

**¿Por qué es un Value Object?**
- Dos ubicaciones con los mismos datos son la misma ubicación (igualdad por valor).
- Es inmutable: si cambia la ubicación, se crea una nueva instancia.
- Encapsula su propia validación (coordenadas válidas, sector no vacío).

#### `AfectadoId`
Representa la identidad única del Afectado.

**¿Por qué modelar el ID como Value Object y no como String/Long?**
- Mayor expresividad: `AfectadoId` vs `String` (¿qué string exactamente?).
- Protege contra mezclar IDs de distintas entidades por error.
- La generación del ID vive en el dominio, no en infraestructura (factory method `AfectadoId.nuevo()`).

#### `EstadoAfectado` (enum)
Estados del ciclo de vida del afectado.

| Estado | Descripción |
|--------|-------------|
| ACTIVO | Amenaza vigente en campo |
| NEUTRALIZADO | Contenido por el equipo |
| EN_TRATAMIENTO | Recibiendo antídoto |
| DESAPARECIDO | Ubicación desconocida |
| FALLECIDO | Sin signos vitales confirmados |

### Servicios de Dominio

#### `ClasificadorRiesgoServicio`
Lógica de clasificación de riesgo que no pertenece naturalmente a ninguna entidad.

**¿Por qué es un Servicio de Dominio y no un método de `Afectado`?**
- Requiere múltiples parámetros de contexto (dosis, comportamiento, confirmación de exposición) que no son estado interno del afectado.
- La lógica puede evolucionar independientemente de la entidad.
- Evita que `Afectado` viole SRP al mezclar estado con algoritmos de clasificación.
- Es **stateless** (sin estado propio), característica clave de los servicios de dominio.

**Reglas de clasificación:**
```
- Sin exposición confirmada         → BAJO
- 3+ dosis                          → CRÍTICO
- 2 dosis + comportamiento agresor  → ALTO
- 2 dosis sin agresión             → MEDIO
- 1 dosis + comportamiento agresor  → MEDIO
- 1 dosis sin agresión             → BAJO
```

### Puertos (Interfaces de Dominio)

#### `AfectadoRepositorioPuerto`
Puerto de salida que define lo que el dominio necesita para persistencia.

**¿Por qué es fundamental?**
- El dominio define el *contrato* (qué operaciones necesita).
- La infraestructura implementa ese contrato (cómo lo hace con JPA, MongoDB, etc.).
- El dominio nunca importa nada de `javax.persistence` o Spring Data.

---

## Principios SOLID aplicados

### S — Single Responsibility Principle (SRP)
Cada clase tiene una única razón para cambiar:

| Clase | Única responsabilidad |
|-------|----------------------|
| `Afectado` | Estado y reglas de negocio del afectado |
| `ClasificadorRiesgoServicio` | Algoritmo de clasificación de riesgo |
| `AfectadoServicioAplicacion` | Orquestar casos de uso |
| `AfectadoController` | Traducir HTTP ↔ comandos de aplicación |
| `AfectadoRepositorioAdaptador` | Persistir usando JPA |
| `AfectadoMapper` | Convertir entre entidad JPA y entidad de dominio |
| `GlobalExceptionHandler` | Traducir excepciones a respuestas HTTP |

### O — Open/Closed Principle (OCP)
- `NivelRiesgo` puede tener nuevos valores sin modificar la lógica de clasificación.
- Nuevos adaptadores (MongoDB, REST externo) pueden implementar `AfectadoRepositorioPuerto` sin tocar el dominio.
- `GlobalExceptionHandler` puede manejar nuevas excepciones con nuevos métodos `@ExceptionHandler`, sin modificar los existentes.

### L — Liskov Substitution Principle (LSP)
- `AfectadoRepositorioAdaptador` puede reemplazarse por cualquier otra implementación de `AfectadoRepositorioPuerto` sin que el servicio de aplicación falle. Demostrado en los tests con Mockito.

### I — Interface Segregation Principle (ISP)
- `AfectadoRepositorioPuerto` solo expone los métodos que el dominio realmente necesita. No hereda de `JpaRepository` ni de ninguna interfaz con 20 métodos genéricos innecesarios.

### D — Dependency Inversion Principle (DIP)
- `AfectadoServicioAplicacion` depende de `AfectadoRepositorioPuerto` (abstracción), no de `AfectadoRepositorioAdaptador` (implementación concreta).
- `AfectadoController` depende de `AfectadoServicioAplicacion`, no de detalles de implementación.
- Spring inyecta las dependencias concretas en tiempo de ejecución.

---

## Arquitectura Hexagonal

### Puertos y Adaptadores

#### Puerto de Entrada (Inbound Port)
`AfectadoServicioAplicacion` — define los casos de uso disponibles. Los adaptadores primarios (controladores REST) llaman a este puerto.

#### Puerto de Salida (Outbound Port)
`AfectadoRepositorioPuerto` — define lo que el dominio necesita del exterior. El adaptador secundario (`AfectadoRepositorioAdaptador`) implementa este puerto.

#### Adaptador Primario
`AfectadoController` — traduce peticiones HTTP a llamadas al servicio de aplicación.

#### Adaptador Secundario
`AfectadoRepositorioAdaptador` — implementa el puerto de repositorio usando Spring Data JPA.

### ¿Por qué Hexagonal?
Si Felicity decide mañana:
- **Cambiar la base de datos**: solo se reemplaza `AfectadoRepositorioAdaptador`. El dominio no cambia.
- **Agregar una CLI**: se crea un nuevo adaptador primario CLI. El dominio no cambia.
- **Exponer GraphQL**: se crea un adaptador GraphQL. El dominio no cambia.
- **Consumir una API externa**: se crea un adaptador de API externa que implementa el puerto. El dominio no cambia.

---

## API REST - Endpoints

### Base URL: `http://localhost:8080`

### `POST /api/afectados`
Registra un nuevo individuo afectado por Mirakuru.

**Request Body:**
```json
{
  "nombre": "Victor Reyes",
  "alias": "El Tanque",
  "edadAproximada": 32,
  "nivelRiesgo": "ALTO",
  "sector": "The Glades",
  "ciudad": "Star City",
  "latitud": 40.7128,
  "longitud": -74.0060,
  "descripcionFisica": "1.95m, constitución atlética extrema, cicatrices en cuello",
  "dosisEstimadas": 2
}
```

**Response 201 Created:**
```json
{
  "id": "a3f2c1d4-...",
  "nombre": "Victor Reyes",
  "alias": "El Tanque",
  "nivelRiesgo": "ALTO",
  "descripcionNivelRiesgo": "Fuerza aumentada severa, peligro inminente para civiles",
  "estado": "ACTIVO",
  "esPrioritario": true,
  ...
}
```

---

### `GET /api/afectados/{id}`
Consulta la información de un afectado específico.

**Response 200 OK** — misma estructura que el POST.  
**Response 404 Not Found** si el ID no existe.

---

### `GET /api/afectados`
Obtiene el listado completo de afectados registrados.

**Response 200 OK:**
```json
[
  { "id": "...", "nombre": "...", ... },
  { "id": "...", "nombre": "...", ... }
]
```

---

### `PUT /api/afectados/{id}`
Actualiza la información de un afectado existente.

**Request Body:** mismo formato que el POST.  
**Response 200 OK** con la información actualizada.  
**Response 404** si no existe. **Response 422** si viola una regla de negocio.

---

### `GET /api/afectados/amenazas-activas` *(endpoint adicional)*
Retorna solo los afectados cuyo estado es ACTIVO o DESAPARECIDO.

---

### Códigos de respuesta

| Código | Significado |
|--------|------------|
| 200 | Operación exitosa |
| 201 | Afectado registrado exitosamente |
| 400 | Datos de entrada inválidos |
| 404 | Afectado no encontrado |
| 422 | Violación de regla de negocio del dominio |

---

## Estructura del Proyecto

```
src/main/java/com/oliverteam/mirakuru/
│
├── domain/                          ← Núcleo del sistema (no depende de nada externo)
│   ├── model/
│   │   └── Afectado.java            ← Aggregate Root con reglas de negocio
│   ├── valueobjects/
│   │   ├── AfectadoId.java          ← Identidad tipada
│   │   ├── NivelRiesgo.java         ← Clasificación de riesgo
│   │   ├── EstadoAfectado.java      ← Ciclo de vida
│   │   └── Ubicacion.java           ← Ubicación geográfica
│   ├── services/
│   │   └── ClasificadorRiesgoServicio.java  ← Servicio de dominio
│   ├── ports/
│   │   └── AfectadoRepositorioPuerto.java   ← Puerto de salida
│   └── exceptions/
│       ├── AfectadoException.java
│       └── AfectadoNoEncontradoException.java
│
├── application/                     ← Casos de uso (orquesta el dominio)
│   ├── usecases/
│   │   └── AfectadoServicioAplicacion.java
│   └── dto/
│       ├── RegistrarAfectadoComando.java
│       ├── ActualizarAfectadoComando.java
│       └── AfectadoRespuesta.java
│
└── infrastructure/                  ← Detalles técnicos (cambiables sin tocar el dominio)
    ├── persistence/
    │   ├── entity/AfectadoEntidad.java      ← Entidad JPA (NO es la de dominio)
    │   ├── mapper/AfectadoMapper.java       ← Convierte JPA ↔ Dominio
    │   └── repository/
    │       ├── AfectadoJpaRepository.java   ← Spring Data JPA
    │       └── AfectadoRepositorioAdaptador.java  ← Implementa el puerto
    └── rest/
        ├── controller/
        │   ├── AfectadoController.java      ← Adaptador HTTP
        │   └── GlobalExceptionHandler.java
        └── dto/
            ├── RegistrarAfectadoRequest.java
            └── ActualizarAfectadoRequest.java
```

---

## Cómo ejecutar

### Requisitos
- Java 17+
- Maven 3.8+

### Pasos

```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/mirakuru-system.git
cd mirakuru-system

# 2. Compilar y ejecutar tests
mvn test

# 3. Levantar la aplicación
mvn spring-boot:run

# La API queda disponible en: http://localhost:8080
# Consola H2 (base de datos): http://localhost:8080/h2-console
#   URL JDBC: jdbc:h2:mem:mirakurudb | User: sa | Password: (vacío)
```

---

## Ejemplos de uso

### Registrar un afectado
```bash
curl -X POST http://localhost:8080/api/afectados \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Victor Reyes",
    "alias": "El Tanque",
    "edadAproximada": 32,
    "nivelRiesgo": "ALTO",
    "sector": "The Glades",
    "ciudad": "Star City",
    "latitud": 40.7128,
    "longitud": -74.0060,
    "descripcionFisica": "1.95m, cicatrices en cuello y brazos",
    "dosisEstimadas": 2
  }'
```

### Consultar todos los afectados
```bash
curl http://localhost:8080/api/afectados
```

### Consultar un afectado por ID
```bash
curl http://localhost:8080/api/afectados/{id}
```

### Actualizar un afectado
```bash
curl -X PUT http://localhost:8080/api/afectados/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Victor Reyes",
    "alias": "El Tanque",
    "edadAproximada": 32,
    "nivelRiesgo": "CRITICO",
    "sector": "Puerto Industrial",
    "ciudad": "Star City",
    "latitud": 40.75,
    "longitud": -74.01,
    "descripcionFisica": "Inestable, riesgo masivo",
    "dosisEstimadas": 3
  }'
```

---

## Decisiones de diseño justificadas

### ¿Por qué dos entidades separadas: `Afectado` (dominio) y `AfectadoEntidad` (JPA)?

Si usáramos una sola clase para ambas cosas, tendríamos:
- Anotaciones `@Entity`, `@Column` mezcladas con lógica de negocio.
- El dominio dependería de JPA (violación de DIP y Arquitectura Hexagonal).
- Cambiar de base de datos implicaría tocar la clase de dominio.

Con la separación: el dominio es puro Java, sin dependencias externas. La entidad JPA es solo un mecanismo de persistencia.

### ¿Por qué `AfectadoId` y no un simple `String` o `Long`?

Un `Long` id no dice nada. `AfectadoId` es semánticamente claro, previene pasar el ID de una entidad donde se esperaba el ID de otra, y encapsula la lógica de generación (UUID). Esto es **DDD táctico aplicado correctamente**.

### ¿Por qué el factory method `Afectado.registrar()` en vez de un constructor público?

El constructor privado + factory method garantiza que **ningún objeto `Afectado` pueda nacer en un estado inválido**. Es el patrón de "construcción controlada" de DDD. El constructor público permitiría crear afectados sin nombre, con edad negativa, sin ubicación, etc.

### ¿Por qué `record` para los DTOs?

Los `record` de Java son inmutables por diseño. Un DTO de entrada o salida nunca debería mutar después de crearse. Además, generan automáticamente `equals()`, `hashCode()` y `toString()`, reduciendo boilerplate.

### ¿Por qué 422 y no 400 para errores de dominio?

- **400 Bad Request**: el formato o la sintaxis de la petición es inválida.  
- **422 Unprocessable Entity**: la petición es sintácticamente correcta, pero viola una regla de negocio.

Ejemplo: intentar neutralizar un afectado ya neutralizado es semánticamente válido (el JSON está bien) pero viola una regla del dominio → 422.

---

## Tecnologías

| Tecnología | Versión | Rol |
|-----------|---------|-----|
| Java | 17 | Lenguaje |
| Spring Boot | 3.2.0 | Framework web y contexto |
| Spring Data JPA | 3.2.0 | Adaptador de persistencia |
| H2 Database | Runtime | Base de datos en memoria |
| Jakarta Validation | 3.x | Validación de entradas REST |
| JUnit 5 | 5.x | Tests unitarios |
| Mockito | 5.x | Mocks para tests de puertos |
| Maven | 3.8+ | Gestión de dependencias |

---

*Desarrollado para el Examen Parcial — Curso de Arquitectura de Software*  
*Equipo de Oliver Queen — Starling City Operations*  
*"The city is mine to protect." 🏹*
