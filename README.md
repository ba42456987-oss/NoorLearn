# NoorLearn — Educational Platform

A web-based educational platform built for the SE/WE course project
(Islamic University of Gaza, Faculty of IT). The application is written
in **pure Java (JDK 17) from scratch — no web framework is used**; it
runs on the JDK built-in HTTP server (`com.sun.net.httpserver`).

## Implemented use cases

| ID | Use case | Where |
|----|----------|-------|
| UC-01 | Register Account | `/register` |
| UC-02 | Login / Logout | `/login`, `/logout` |
| UC-03 | Browse and Search Courses | `/courses` |
| UC-04 | Enroll in Course + My Courses | `/enroll`, `/mycourses` |

## How to run

Requirements: JDK 17 or newer.

```bash
# compile
mkdir -p out
javac -d out $(find src -name "*.java")

# run (data files are created in ./data)
java -cp out noorlearn.web.MainServer 8080
```

Then open <http://localhost:8080> in a browser.

## How to run the tests

```bash
mkdir -p tests-out
javac -cp out -d tests-out tests/TestRunner.java
java -cp out:tests-out TestRunner
```

## Project structure

```
src/noorlearn/
  model/      Entity classes: User, Course, Enrollment
  data/       DataStore: text-file persistence and searching
  security/   PasswordHasher: salted SHA-256 hashing
  control/    AuthController, EnrollmentController (use-case logic)
  web/        MainServer (HTTP routing + sessions), HtmlViews (pages)
tests/        TestRunner: unit and integration tests
data/         created at run time: users.txt, courses.txt, enrollments.txt
```

## Design notes

- Passwords are stored only as salted SHA-256 hashes.
- Sessions use a random HttpOnly cookie token.
- All user input printed back into pages is HTML-escaped.
- Data is stored in simple `|`-separated text files, reloaded at
  start-up and saved after every change.
