# HACOM Order Processor

Sistema de procesamiento de pedidos para Telco que integra gRPC, Akka Actors, MongoDB y SMPP para envío de SMS.

## 🚀 Características

- **gRPC**: Servicio para creación de pedidos
- **Akka Actors**: Procesamiento asíncrono de pedidos
- **MongoDB Reactive**: Almacenamiento de datos
- **SMPP**: Envío de notificaciones SMS
- **Spring WebFlux**: API REST reactiva
- **Spring Actuator**: Métricas y monitoreo
- **Log4j2**: Sistema de logging configurable

## 📋 Prerrequisitos

- Java 17 o superior
- MongoDB 4.4+
- Servidor SMPP (opcional para pruebas)
- Gradle 7.6+

## 🛠️ Instalación

1. **Clonar el repositorio**
   ```bash
   git clone <url-del-repositorio>
   cd hacom-order-processor