# Online Course Certification System (Full-stack starter)

A runnable educational full-stack project with Spring Boot REST APIs, JPA/Hibernate, MySQL, and a Bootstrap/JavaScript frontend served by Spring Boot.

## Requirements
- Java 17 or later
- Maven 3.6+
- MySQL 8+

## Configure MySQL
Create a MySQL user/database if needed. The application URL creates the database automatically:
`online_course_certification`

Default connection settings in `src/main/resources/application.properties`:
- username: `root`
- password: blank

If your MySQL password is different, set environment variables before running:
- Windows CMD: `set DB_USERNAME=root` and `set DB_PASSWORD=your_password`
- PowerShell: `$env:DB_USERNAME="root"` and `$env:DB_PASSWORD="your_password"`

You can also edit `spring.datasource.username` and `spring.datasource.password` in `application.properties`.

## Run in Eclipse
1. Extract the ZIP.
2. Eclipse: **File > Import > Existing Maven Projects**.
3. Select the extracted `online-course-certification` folder and click Finish.
4. Wait for Maven dependencies to download.
5. Open `OnlineCourseCertificationApplication.java`.
6. Right-click > **Run As > Java Application**.
7. Wait for `Started OnlineCourseCertificationApplication`.

## Run with Maven
`mvn spring-boot:run`

## Open the website
`http://localhost:8080/`

REST API base: `http://localhost:8080/api`

## Demo admin account
- Email: `admin@example.com`
- Password: `Admin@123`

This demo account is seeded for classroom demonstration. The current sample does not implement role-based authorization/JWT, so do not deploy it publicly as-is.

## Main API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register student |
| POST | `/api/auth/login` | Login |
| GET | `/api/courses` | List active courses |
| POST | `/api/admin/courses` | Create course |
| POST | `/api/admin/courses/{courseId}/modules` | Create module |
| GET | `/api/courses/{courseId}/modules` | List modules |
| POST | `/api/admin/modules/{moduleId}/lessons` | Create lesson |
| GET | `/api/modules/{moduleId}/lessons` | List lessons |
| POST | `/api/students/{studentId}/courses/{courseId}/enroll` | Enroll |
| POST | `/api/admin/modules/{moduleId}/assessment` | Create assessment |
| POST | `/api/admin/assessments/{assessmentId}/questions` | Add question |
| GET | `/api/students/{studentId}/modules/{moduleId}/questions` | Get questions |
| POST | `/api/students/{studentId}/modules/{moduleId}/submit` | Submit answers |
| GET | `/api/students/{studentId}/progress` | View progress |
| POST | `/api/students/{studentId}/courses/{courseId}/certificate` | Issue certificate after all modules passed |
| GET | `/api/certificates/verify/{code}` | Verify certificate |

### Example request bodies

Register:
```json
{"name":"Student One","email":"student@example.com","password":"student123"}
```

Create course:
```json
{"title":"Java Full Stack Development","description":"Core Java to Spring Boot"}
```

Create module:
```json
{"title":"Core Java","description":"Java and OOP fundamentals","moduleOrder":1}
```

Create lesson:
```json
{"title":"Introduction to Java","content":"Java is an object-oriented programming language.","lessonOrder":1}
```

Create assessment:
```json
{"passMark":70}
```

Add question:
```json
{"questionText":"Which keyword creates a class?","optionA":"class","optionB":"new","optionC":"void","optionD":"static","correctOption":"A"}
```

Submit answers (JSON keys are question IDs):
```json
{"1":"A"}
```

## Notes and limitations
- Passwords are stored as BCrypt hashes.
- The login endpoint returns a student profile, but this educational version does not issue JWT/session tokens or enforce authorization on admin routes. Add Spring Security authorization before production use.
- The UI currently provides course listing, registration and login. Module viewing is a simple demo alert; full lesson/assessment screens and PDF certificate rendering are extension tasks.
- Certificate API issues a verification code; it does not generate a PDF file yet.
- For a quick local H2 run instead of MySQL, start with `--spring.profiles.active=h2`. This is for testing only; data is in-memory.
