# Frontend-Backend Integration Guide

## Overview

The Angular webapp (`webapp/`) is designed to work seamlessly with the Spring Boot backend (`src/`). Follow this guide to set up both services for local development and production.

## Local Development Setup

### Prerequisites
- Node.js 18+ and npm
- Java 11+ and Maven
- Docker (optional, for database containers)

### Step 1: Start the Backend (Spring Boot)

```bash
# Navigate to the project root
cd ai-personal-learning-agent

# Build the backend
mvn clean package -DskipTests

# Run the Spring Boot application
mvn spring-boot:run
# or
java -jar target/ai-personal-learning-agent-0.0.1-SNAPSHOT.jar
```

The backend will be available at: `http://localhost:8080`

### Step 2: Configure CORS in Spring Boot

Add the following to your `SecurityConfig.java` to allow requests from the Angular app:

```java
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            // ... other config
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200", "http://localhost:4300"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### Step 3: Start the Frontend (Angular)

```bash
# Navigate to webapp folder
cd webapp

# Install dependencies (first time only)
npm install

# Start development server
npm start

# Navigate to http://localhost:4200 in your browser
```

The dev server will automatically reload when you make changes.

## API Endpoints

The frontend communicates with the backend through the following endpoints:

### Courses API
```
GET    /api/courses              - Get all courses
GET    /api/courses/{id}         - Get specific course
POST   /api/courses              - Create course
PUT    /api/courses/{id}         - Update course
DELETE /api/courses/{id}         - Delete course
```

### Topics API
```
GET    /api/topics/course/{courseId}  - Get topics for course
GET    /api/topics/{topicId}          - Get specific topic
POST   /api/topics                    - Create topic
PUT    /api/topics/{topicId}          - Update topic
DELETE /api/topics/{topicId}          - Delete topic
```

### Content API
```
GET    /api/content/topic/{topicId}   - Get content for topic
GET    /api/content/{contentId}       - Get specific content
POST   /api/content                   - Create content
PUT    /api/content/{contentId}       - Update content
DELETE /api/content/{contentId}       - Delete content
```

### Sessions API
```
POST   /api/sessions              - Create session
GET    /api/sessions/{sessionId}  - Get session
GET    /api/sessions/user/{userId} - Get user sessions
PUT    /api/sessions/{sessionId}  - Update session
DELETE /api/sessions/{sessionId}  - Delete session
```

### Users API
```
GET    /api/users/me              - Get current user
GET    /api/users/{userId}        - Get user by ID
PUT    /api/users/{userId}        - Update user
GET    /api/users                 - Get all users (admin)
```

## Environment Configuration

### Development Environment

**Frontend** (`webapp/src/environments/environment.ts`):
```typescript
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api'
};
```

**Backend** (`src/main/resources/application.properties`):
```properties
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/learning_agent
spring.datasource.username=postgres
spring.datasource.password=password
```

### Production Environment

**Frontend** (`webapp/src/environments/environment.prod.ts`):
```typescript
export const environment = {
  production: true,
  apiBaseUrl: '/api'
};
```

**Backend** (Docker/K8s deployment):
- Uses environment variables for sensitive configuration
- CORS configured for specific domain
- API served under `/api` path

## Docker Deployment

### Build Docker Images

```bash
# Backend
cd ai-personal-learning-agent
docker build -f Dockerfile -t ai-learning-agent-backend:latest .

# Frontend
cd webapp
docker build -f Dockerfile -t ai-learning-agent-webapp:latest .
```

### Docker Compose (Optional)

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: learning_agent
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"

  milvus:
    image: milvusdb/milvus:latest
    ports:
      - "19530:19530"
      - "9091:9091"

  backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/learning_agent
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: password
    depends_on:
      - postgres
      - milvus

  webapp:
    build: ./webapp
    ports:
      - "4200:80"
    depends_on:
      - backend
```

Run with:
```bash
docker-compose up -d
```

## Kubernetes Deployment

Use the provided K8s manifests:

```bash
# Apply database configs
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/milvus.yaml

# Apply app config
kubectl apply -f k8s/app.yaml
```

## Troubleshooting

### CORS Errors
- Check that backend CORS configuration includes the frontend origin
- Verify frontend environment API URL matches backend URL
- Check browser console for exact error message

### API Connection Errors
- Ensure backend is running: `curl http://localhost:8080/api/courses`
- Check frontend network tab in browser dev tools
- Verify firewall isn't blocking ports 8080 or 4200

### Database Connection Errors
- Verify PostgreSQL is running on localhost:5432
- Check database credentials in Spring Boot properties
- Ensure database tables are created (JPA will auto-create if `spring.jpa.hibernate.ddl-auto=create-drop`)

### Module Not Found Errors
```bash
# Clear node_modules and reinstall
cd webapp
rm -rf node_modules package-lock.json
npm install
npm start
```

## Development Workflow

1. **Start containers** (if using Docker):
   ```bash
   docker-compose up -d
   ```

2. **Start backend**:
   ```bash
   mvn spring-boot:run
   ```

3. **Start frontend** (in another terminal):
   ```bash
   cd webapp && npm start
   ```

4. **Access application**:
   - Frontend: `http://localhost:4200`
   - Backend: `http://localhost:8080`
   - API Documentation: `http://localhost:8080/swagger-ui.html` (if Swagger enabled)

## Testing the Integration

1. **Login** (if authentication is implemented)
2. **Navigate to Dashboard** - should load courses from backend
3. **View Courses** - table should populate with data from `/api/courses`
4. **Create Session** - should call `/api/sessions`
5. **Check browser DevTools** (Network tab) to verify API calls

## Performance Optimization

### Frontend
- Enable production build: `npm run build-prod`
- Use lazy loading for routes
- Implement caching strategies

### Backend
- Use connection pooling
- Implement database indexing
- Cache frequent queries

## Additional Resources

- [Angular Documentation](https://angular.io/docs)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Angular Material Documentation](https://material.angular.io)
- [RxJS Documentation](https://rxjs.dev)

## Support & Next Steps

- Implement authentication (OAuth2/JWT)
- Add error logging and monitoring
- Set up CI/CD pipeline
- Implement automated testing
- Deploy to cloud platform (AWS, GCP, Azure)
