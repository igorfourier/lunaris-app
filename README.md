# Lunaris

Backend de reservas multi-tenant con Spring Boot.

## Stack

- Java 21
- Spring Boot 3.4.1
- MySQL 8 + Flyway
- JWT (access/refresh)
- Verificacion por email y SMS (Twilio Verify en prod)

## Requisitos

- Java 21
- Docker

## Arranque rapido (dev)

1. Levantar base de datos:

```bash
docker-compose up -d
```

2. Ejecutar la app:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

3. Verificar health:

```bash
curl http://localhost:8080/actuator/health
```

## Variables de entorno importantes

```bash
JWT_SECRET=your-secret

# Produccion
DATABASE_URL=jdbc:mysql://host:3306/lunaris_db
DATABASE_USERNAME=user
DATABASE_PASSWORD=pass
MAIL_HOST=smtp.example.com
MAIL_PORT=587
MAIL_USERNAME=mail_user
MAIL_PASSWORD=mail_pass
TWILIO_ACCOUNT_SID=ACxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
TWILIO_AUTH_TOKEN=xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
TWILIO_VERIFY_SERVICE_SID=VAxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
TWILIO_VERIFY_TEMPLATE_SID=HJxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx   # opcional
```

## Flujo de reserva con verificacion SMS

1. Crear cita:

```http
POST /api/public/{slug}/appointments
```

- Requiere customerPhone en formato E.164 (ejemplo: +34600111222).
- La cita queda en estado PENDING_PHONE_VERIFICATION.

2. Verificar codigo OTP:

```http
POST /api/public/appointments/{appointmentId}/verify
```

3. Reenviar codigo OTP:

```http
POST /api/public/appointments/{appointmentId}/resend-code
```

## Endpoints clave

- POST /api/auth/register
- POST /api/auth/login
- POST /api/auth/refresh
- GET /api/me
- POST /api/businesses
- POST /api/businesses/{businessId}/services
- POST /api/businesses/{businessId}/schedules
- GET /api/public/{slug}
- GET /api/public/{slug}/available-slots
- POST /api/public/{slug}/appointments
- POST /api/public/appointments/{appointmentId}/verify
- POST /api/public/appointments/{appointmentId}/resend-code
