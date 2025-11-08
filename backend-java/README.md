# OFBiz REST API Wrapper (Java/Spring Boot)

A comprehensive REST API wrapper for Apache OFBiz built with Spring Boot, enabling service discovery, metadata browsing, and service invocation through a modern web interface with Swagger documentation.

## Features

✅ **Service Discovery** - Automatically discover all available OFBiz services
✅ **Service Metadata** - View detailed information about each service including parameters, types, and descriptions
✅ **Service Invocation** - Execute OFBiz services via REST API with easy parameter management
✅ **Swagger Documentation** - Interactive API documentation at `/docs`
✅ **MongoDB Caching** - Service metadata caching for improved performance
✅ **SSL Support** - Handles self-signed certificates

## Technology Stack

- **Java 17** - Latest LTS version
- **Spring Boot 3.2.0** - Application framework
- **Spring Data MongoDB** - Database access
- **OkHttp** - HTTP client for OFBiz communication
- **Springdoc OpenAPI** - Swagger/OpenAPI documentation
- **Lombok** - Reduce boilerplate code
- **Maven** - Build tool

## Project Structure

```
backend-java/
├── pom.xml
├── src/main/
│   ├── java/com/ofbiz/wrapper/
│   │   ├── OfbizWrapperApplication.java
│   │   ├── client/
│   │   │   └── OFBizClient.java
│   │   ├── config/
│   │   │   ├── OFBizConfig.java
│   │   │   └── WebConfig.java
│   │   ├── controller/
│   │   │   └── OFBizServiceController.java
│   │   ├── model/
│   │   │   ├── OFBizService.java
│   │   │   ├── ServiceParameter.java
│   │   │   ├── ServiceInvocationRequest.java
│   │   │   ├── ServiceInvocationResponse.java
│   │   │   └── ConnectionStatus.java
│   │   ├── repository/
│   │   │   └── ServiceRepository.java
│   │   └── service/
│   │       └── OFBizServiceService.java
│   └── resources/
│       └── application.properties
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB (running on localhost:27017)
- OFBiz instance (running at https://localhost:8443)

## Installation & Setup

### 1. Install Java 17

```bash
# Check if Java 17 is installed
java -version

# If not, install OpenJDK 17
sudo apt update
sudo apt install openjdk-17-jdk
```

### 2. Install Maven

```bash
# Check if Maven is installed
mvn -version

# If not, install Maven
sudo apt install maven
```

### 3. Configure Application

Edit `src/main/resources/application.properties`:

```properties
# OFBiz Configuration
ofbiz.url=https://localhost:8443
ofbiz.username=admin
ofbiz.password=ofbiz
ofbiz.ssl.verify=false

# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/ofbiz_services_db
```

### 4. Build the Application

```bash
cd /app/backend-java
mvn clean package
```

### 5. Run the Application

```bash
# Run with Maven
mvn spring-boot:run

# Or run the JAR directly
java -jar target/ofbiz-rest-wrapper-1.0.0.jar
```

The application will start on **http://localhost:8001**

## API Endpoints

### Health Check
- `GET /api/` - Health check endpoint

### OFBiz Connection
- `GET /api/ofbiz/connection` - Test OFBiz connection

### Service Discovery
- `GET /api/ofbiz/services` - List all services
  - Query params: `refresh` (boolean), `search` (string)
- `POST /api/ofbiz/discover` - Refresh service cache

### Service Details
- `GET /api/ofbiz/services/{serviceName}` - Get service metadata
- `GET /api/ofbiz/services/{serviceName}/parameters` - Get service parameters

### Service Invocation
- `POST /api/ofbiz/services/{serviceName}/invoke` - Invoke a service
  - Body: `{"parameters": {"param1": "value1"}}`

## API Documentation

Interactive Swagger documentation is available at:
- **Swagger UI**: http://localhost:8001/docs
- **OpenAPI JSON**: http://localhost:8001/api-docs

## Configuration Properties

### Server Configuration
```properties
server.port=8001
```

### OFBiz Configuration
```properties
ofbiz.url=https://localhost:8443
ofbiz.username=admin
ofbiz.password=ofbiz
ofbiz.ssl.verify=false
ofbiz.connection.timeout=30
ofbiz.read.timeout=30
```

### MongoDB Configuration
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/ofbiz_services_db
```

### CORS Configuration
```properties
cors.allowed.origins=*
cors.allowed.methods=GET,POST,PUT,DELETE,OPTIONS
cors.allowed.headers=*
```

## Building for Production

```bash
# Create production build
mvn clean package -DskipTests

# The JAR will be created at:
target/ofbiz-rest-wrapper-1.0.0.jar

# Run in production
java -jar target/ofbiz-rest-wrapper-1.0.0.jar --spring.profiles.active=prod
```

## Development

### Hot Reload

Spring Boot DevTools is included for automatic restart on code changes.

### Running Tests

```bash
mvn test
```

### Code Quality

```bash
# Compile and verify
mvn clean verify
```

## Mock Services

When OFBiz is not reachable, the system provides mock services:
- createPerson
- updatePerson
- deletePerson
- getPartyInformation
- createCustomer

## Troubleshooting

### Connection Issues

1. **OFBiz not reachable**: Verify OFBiz is running at configured URL
2. **SSL errors**: Set `ofbiz.ssl.verify=false` for self-signed certificates
3. **Authentication errors**: Verify username/password in application.properties

### Build Issues

1. **Maven build fails**: Ensure Java 17 is installed and JAVA_HOME is set
2. **Dependency download fails**: Check internet connection and Maven settings

### Runtime Issues

1. **MongoDB connection error**: Ensure MongoDB is running
2. **Port already in use**: Change server.port in application.properties

## Logging

Logs are configured in application.properties:

```properties
logging.level.root=INFO
logging.level.com.ofbiz.wrapper=DEBUG
```

View logs in console or configure file logging:

```properties
logging.file.name=logs/ofbiz-wrapper.log
```

## Security Considerations

⚠️ **Production Recommendations:**

1. Enable SSL verification: `ofbiz.ssl.verify=true`
2. Use environment variables for credentials
3. Configure specific CORS origins
4. Add authentication to the REST API
5. Use HTTPS for the wrapper API

## Frontend Integration

The existing React frontend works with this Java backend without any changes, as it maintains the same API contract.

## License

This project is provided as-is for OFBiz service integration.
