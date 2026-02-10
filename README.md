###🏷️ Pricing Service – Spring Boot (Java 21) con Arquitectura Hexagonal
##📌 Descripción del proyecto

Este proyecto implementa un servicio REST en Spring Boot que permite consultar el precio final aplicable de un producto para una cadena (brand) en una fecha concreta, siguiendo las reglas del enunciado:

##🔎 Reglas de negocio

Filtrar por:

brandId
productId
applicationDate dentro del rango [startDate, endDate]
Si existen varias tarifas activas al mismo tiempo, se aplica la de mayor prioridad (priority).

Se devuelve:
Identificador de producto (productId)
Identificador de cadena (brandId)
Tarifa aplicada (priceList)
Fechas de vigencia (startDate, endDate)
Precio final (finalPrice)
Moneda (currency)

El servicio usa una base de datos en memoria H2 inicializada con los datos del enunciado y expone un endpoint REST para la consulta.

Incluye:

Tests unitarios del dominio
Tests de integración del repositorio JPA
Tests de integración del endpoint REST (MockMvc)
Tests E2E levantando Docker + Awaitility (opcionales)

##🧱 Arquitectura (Hexagonal / Ports & Adapters)

Se implementó arquitectura hexagonal para desacoplar:

#🧠 Dominio / Casos de uso

No dependen de Spring, Web, JPA ni de la base de datos.

#🔌 Puertos (Ports)

Interfaces que definen lo que el dominio necesita:
Puerto de entrada (Input Port): GetApplicablePriceQuery
Puerto de salida (Output Port): PriceQueryPort

#🔧 Adaptadores (Adapters)

Implementaciones técnicas:
Adapter IN (REST Controller) → HTTP
Adapter OUT (JPA/H2) → Persistencia

#📐 Diagrama conceptual
[ REST Controller ]
        |
        v
[ Input Port (GetApplicablePriceQuery) ]
        |
        v
[ Use Case (GetApplicablePriceUseCase) ]
        |
        v
[ Output Port (PriceQueryPort) ]
        |
        v
[ Adapter JPA (H2 / Spring Data JPA) ]

#✅ Ventajas del enfoque

El core del negocio no depende de Spring
La persistencia se puede cambiar (H2 → PostgreSQL, Mongo, API externa) sin tocar el dominio
Los tests del dominio son rápidos y aislados
Arquitectura preparada para crecer (eventos, caché, API remota, etc.)

#🧰 Tecnologías

Java 21
Spring Boot 3
Spring Web
Spring Data JPA
H2 Database
Maven
JUnit 5 + AssertJ
MockMvc
Awaitility (tests E2E)
Docker / Docker Compose

#📦 Requisitos

Para ejecutar el proyecto necesitas:

Java 21
Maven 3.9+
Docker Desktop (opcional, solo para IT E2E)
Puerto 8080 libre (o usar Docker en 18080)

#Comprobar versiones:

java -version
mvn -version
docker --version

#🚀 Cómo ejecutar el proyecto
▶️ Ejecutar en local (sin Docker)
mvn clean spring-boot:run


La API quedará disponible en:

http://localhost:8080

#🐳 Ejecutar con Docker
docker build -t pricing-service .
docker run -p 8080:8080 pricing-service

O con compose (para IT):

docker compose -f docker-compose.it.yml up --build

#🔌 Endpoint expuesto
GET /api/prices/apply

Parámetros
Parámetro	Tipo	Ejemplo
applicationDate	LocalDateTime	2020-06-14T16:00:00
productId	Long	35455
brandId	Long	1
🧪 Probar el endpoint
✅ Caso OK (devuelve tarifa)
curl "http://localhost:8080/api/prices/apply?applicationDate=2020-06-14T16:00:00&productId=35455&brandId=1"

Respuesta:

{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00",
  "endDate": "2020-06-14T18:30:00",
  "finalPrice": 25.45,
  "currency": "EUR"
}

❌ Caso KO (no existe precio → 404)
curl -i "http://localhost:8080/api/prices/apply?applicationDate=2019-01-01T00:00:00&productId=35455&brandId=1"

❌ Caso KO (fecha malformada → 400)
curl -i "http://localhost:8080/api/prices/apply?applicationDate=2020-06-14-16.00.00&productId=35455&brandId=1"

##🧪 Tests implementados
✔️ Tests Unitarios (Dominio / Use Case)

Se testea GetApplicablePriceUseCase

Se mockea el puerto de salida (PriceQueryPort)

No se levanta Spring ni DB

mvn test

✔️ Tests de Integración REST (MockMvc + H2)

Se valida el endpoint con H2 real

Se comprueban los 5 casos del enunciado + errores 400/404

mvn verify

✔️ Tests E2E con Docker + Awaitility (opcional)

Estos tests:

Levantan el servicio en Docker

Esperan a que esté listo con Awaitility

Llaman al endpoint real por HTTP

No se ejecutan por defecto.

mvn verify -Ddocker.it=true

🗄️ Base de datos

H2 en memoria

Inicializada automáticamente con:

src/main/resources/schema.sql
src/main/resources/data.sql


Perfil de test:

src/test/resources/application-test.yml

#⚠️ Errores comunes
❌ Error de YAML (could not find expected ':')

Revisa que application.yml use : y no =:

spring:
  application:
    name: pricing-service

#❌ Error de parámetros LocalDateTime

Asegúrate de:

@RequestParam(name = "applicationDate")
@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
LocalDateTime applicationDate


Y de compilar con -parameters en Maven.