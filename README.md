# Library Management System
Needs JDK 17+, Maven, MySQL 8.

    export DB_PASSWORD=... JWT_SECRET=<32+ random chars> ADMIN_PASSWORD=...
    mvn test
    mvn spring-boot:run

Open http://localhost:8080 (librarian: admin@library.local).
Google login: create an OAuth web client with redirect URI
http://localhost:8080/login/oauth2/code/google, export GOOGLE_CLIENT_ID and
GOOGLE_CLIENT_SECRET, then run with -Dspring-boot.run.profiles=google

API: POST /api/auth/register {name,email,password}; POST /api/auth/login {email,password};
GET /api/books; GET /api/loans/mine; POST /api/loans {copyId,memberId} (admin);
POST /api/loans/{id}/return (admin). Send `Authorization: Bearer <token>`.
Overdue CSV (admin, browser session): /admin/overdue.csv

| Topic | Where |
|---|---|
| SQL | schema.sql (keys, index, unique open-loan constraint) |
| JDBC | OverdueReportDao |
| JPA/Hibernate | model, repo |
| Servlet / JSP | OverdueServlet / books.jsp |
| Spring Core | constructor injection, AppConfig, FinePolicy |
| MVC | web -> service -> repo |
| Security, JWT, OAuth | SecurityConfig, ApiController |
| AOP | LoggingAspect |
