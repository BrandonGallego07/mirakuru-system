# Mirakuru Tracking System

Este proyecto es un sistema de rastreo, clasificación y gestión de individuos afectados. Está desarrollado aplicando **Domain-Driven Design (DDD)** táctico, principios **SOLID** y **Arquitectura Hexagonal (Puertos y Adaptadores)**, expuesto mediante una API REST con **Spring Boot**.

## Arquitectura del Sistema
El proyecto está estructurado de manera desacoplada para garantizar que el dominio de negocio sea independiente de los detalles tecnológicos de la infraestructura:
* **Domain (Dominio):** Contiene el núcleo del negocio (clases puras de Java, sin dependencias de frameworks). Incluye el Aggregate Root (`Afectado`), Objetos de Valor (`Ubicacion`, `NivelRiesgo`, `EstadoAfectado`, `AfectadoId`), servicios de dominio (`ClasificadorRiesgoServicio`) y los puertos de salida (`AfectadoRepositorioPuerto`).
* **Application (Aplicación):** Orquesta los casos de uso del sistema a través de `AfectadoServicioAplicacion` implementando los comandos y respuestas (DTOs).
* **Infrastructure (Infraestructura):** Contiene los detalles técnicos y adaptadores. Incluye el controlador REST (`AfectadoController`), el manejo global de excepciones, y el adaptador de persistencia (`AfectadoRepositorioAdaptador`) que se comunica con la base de datos a través de Spring Data JPA.

## Decisiones de Diseño Justificadas
1. **Separación de Entidades:** Se utilizan dos clases distintas: `Afectado` (Dominio) y `AfectadoEntidad` (Persistencia JPA). Esto evita que el dominio dependa de anotaciones de base de datos o de frameworks externos (DIP).
2. **Value Objects:** Conceptos como `Ubicacion` e `Id` están encapsulados en objetos inmutables para asegurar que contengan sus propias validaciones y reglas semánticas.
3. **Manejo de Errores:** Se implementa un mapeo claro de estados HTTP. Los errores de sintaxis devuelven `400 Bad Request`, mientras que las violaciones directas a las reglas del negocio del dominio devuelven `422 Unprocessable Entity`.

## Cómo Ejecutar la Aplicación

### Requisitos
* Java 17 o superior
* Maven 3.8+

### Pasos
1. Abrir el proyecto en NetBeans u otro IDE compatible.
2. Limpiar y compilar el proyecto (*Clean and Build*).
3. Iniciar la aplicación ejecutando el comando: `mvn spring-boot:run`

El servidor web local se levantará en el puerto `8080`.

## Base de Datos (Consola H2)
La aplicación utiliza una base de datos **H2 en memoria** temporal que se genera de forma limpia en cada ejecución.
* **Consola de acceso:** http://localhost:8080/h2-console
* **JDBC URL:** jdbc:h2:mem:mirakurudb
* **Usuario:** SA (sin contraseña).

## Endpoints Principales de la API
* **`POST /afectados`** - Registra un nuevo individuo en el sistema pasando un JSON con sus datos en el Body.
* **`GET /afectados`** - Lista todos los registros actuales almacenados en la base de datos en memoria.
* **`GET /afectados/{id}`** - Consulta el detalle de un individuo específico mediante su ID.
* **`PUT /afectados/{id}`** - Actualiza la información o el estado de un registro existente
