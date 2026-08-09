
Backend (Spring Boot) README - Enhanced version
-----------------------------------------------
This backend includes a permissive CORS configuration for local development so the frontend running on another port can call it.

Run instructions:
1. Create PostgreSQL database `crime_db` and update application.properties if necessary.
2. From backend folder:
   mvn clean package
   mvn spring-boot:run
Seeded users:
 - admin@example.com / Admin@123 (ADMIN)
 - user@example.com  / User@123  (USER)
