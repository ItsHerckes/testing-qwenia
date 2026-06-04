# Product Service - Microservicio CRUD

Microservicio de gestión de productos desarrollado con Spring Boot 3.2 y Java 17, implementando un CRUD completo RESTful.

## Arquitectura

Este microservicio sigue una arquitectura en capas:
- **Controller**: Maneja las peticiones HTTP
- **Service**: Contiene la lógica de negocio
- **Repository**: Gestiona el acceso a datos
- **Model/DTO**: Entidades y objetos de transferencia de datos

## Tecnologías

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (desarrollo) / MySQL (producción)
- Maven
- Lombok
- Spring Validation
- Spring Actuator

## endpoints API

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/products` | Obtener todos los productos |
| GET | `/api/products/{id}` | Obtener producto por ID |
| POST | `/api/products` | Crear nuevo producto |
| PUT | `/api/products/{id}` | Actualizar producto |
| DELETE | `/api/products/{id}` | Eliminar producto |
| GET | `/api/products/category/{category}` | Buscar por categoría |
| GET | `/api/products/search?name={name}` | Buscar por nombre |

## Compilación

```bash
cd product-service
mvn clean package -DskipTests
```

## Ejecución

```bash
java -jar target/product-service-1.0.0.jar
```

O con Maven:
```bash
mvn spring-boot:run
```

## Configuración

La configuración está en `src/main/resources/application.properties`:
- Puerto: 8080
- Base de datos H2 en memoria (desarrollo)
- Console H2 disponible en `/h2-console`

Para usar MySQL en producción, descomentar las líneas correspondientes en application.properties.

## Pruebas

```bash
mvn test
```

## Monitoreo

Endpoints de Actuator disponibles:
- `/actuator/health` - Estado del servicio
- `/actuator/info` - Información del servicio
- `/actuator/metrics` - Métricas

## Estructura del Proyecto

```
product-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/product/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── model/
│   │   │   ├── dto/
│   │   │   └── ProductServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/product/
├── pom.xml
└── README.md
```

## Despliegue con Docker

### Dockerfile

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
COPY target/product-service-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

### docker-compose.yml

```yaml
version: '3.8'
services:
  product-service:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/productdb
      - SPRING_DATASOURCE_USERNAME=root
      - SPRING_DATASOURCE_PASSWORD=rootpassword
    depends_on:
      - mysql
  
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: productdb
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"

volumes:
  mysql_data:
```

### Construir y ejecutar con Docker

```bash
# Construir imagen Docker
docker build -t product-service .

# Ejecutar con docker-compose
docker-compose up -d
```

## Ejemplos de Uso

### Crear Producto
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Gaming",
    "description": "Laptop para gaming de alta gama",
    "price": 1299.99,
    "stock": 10,
    "category": "Electrónica"
  }'
```

### Obtener Todos los Productos
```bash
curl http://localhost:8080/api/products
```

### Actualizar Producto
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Gaming Pro",
    "price": 1199.99,
    "stock": 15
  }'
```

### Eliminar Producto
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

## Licencia

MIT
