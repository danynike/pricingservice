# Pricing Service – Spring Boot (Java 21) con Arquitectura Hexagonal
##📌 Descripción del proyecto

Este proyecto implementa un servicio REST en Spring Boot que permite consultar el precio final aplicable de un producto para una cadena (brand) en una fecha concreta, siguiendo las reglas del enunciado:

Filtrar por:

brandId
productId
applicationDate dentro del rango [startDate, endDate]

Si existen varias tarifas activas al mismo tiempo, se aplica la de mayor prioridad (priority).
Se devuelve:

Identificador de producto
Identificador de cadena
Tarifa aplicada (priceList)
Fechas de vigencia
Precio final
Moneda

El servicio usa una base de datos en memoria H2 inicializada con los datos de ejemplo y expone un endpoint REST para la consulta.
Incluye tests unitarios, tests de integración del repositorio JPA y tests de integración del endpoint REST.

#🧱 Arquitectura (Hexagonal / Ports & Adapters)

Se implementó arquitectura hexagonal para desacoplar:

Dominio / Casos de uso
No dependen de Spring, Web, JPA ni de la base de datos.

Puertos (Ports)
Interfaces que definen lo que el dominio necesita:

Puerto de entrada (Input Port): GetApplicablePriceQuery

Puerto de salida (Output Port): PriceQueryPort

Adaptadores (Adapters)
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
La persistencia se puede cambiar (H2 → PostgreSQL, Mongo, API externa, cache) sin tocar el dominio
Los tests del dominio son rápidos y aislados
Arquitectura preparada para crecer

##🧪 Tests implementados
✔️ Tests Unitarios (Dominio / Use Case)
Se testea el caso de uso GetApplicablePriceUseCase
Se mockea el puerto de salida (PriceQueryPort)
No se levanta Spring ni base de datos
