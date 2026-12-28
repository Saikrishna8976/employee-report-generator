# Employee Report Generator

## Project Overview

A Java-based console application that reads employee records from a CSV file, stores them in an H2 database using Spring JDBC Template, performs employee salary analysis using Streams and Lambda expressions, and generates department-wise reports concurrently.

Developed as part of Deliverable 5.

## Technologies Used

- Java 21
- Gradle
- Spring Framework
- Spring JDBC Template
- Spring Transaction Management
- H2 In-Memory Database
- Apache Commons CSV
- Java Streams API
- Functional Interfaces and Lambda Expressions
- ExecutorService
- SLF4J and Logback
- JUnit 5 and Mockito
- Checkstyle
- Git and GitHub

## Features

### File Handling
- Read employee records from CSV files.
- Convert CSV records into immutable Employee objects.
- Validate employee IDs, names, departments and salaries.
- Handle missing files, malformed records and duplicate employee IDs.

### Database Integration
- Insert employees using Spring JdbcTemplate.
- Retrieve all employees.
- Retrieve employees by department or ID.
- Retrieve distinct department names.
- Perform batch insertion using batchUpdate().
- Support transaction rollback using @Transactional.

### Employee Analytics
- Filter employees earning above 70,000.
- Group employees by department.
- Calculate average salary per department.
- Identify the highest-paid employee.
- Sort employees by salary in descending order.
- Calculate total and average salaries.

### Functional Programming
- Custom EmployeeProcessor functional interface.
- Lambda-based employee filtering and transformations.
- Predicate and Consumer interfaces.
- Salary increment preview without modifying database records.

### Multithreading
- Generate department reports concurrently using ExecutorService.
- Retrieve department records independently through JdbcTemplate.
- Use Callable and Future to collect report results.
- Handle worker failures and thread interruptions.
- Shut down the executor after report generation.

### Reporting and Logging
- Export individual department reports to text files.
- Generate a consolidated CSV summary.
- Maintain application logs using SLF4J and Logback.
- Support daily log rotation.

## Project Architecture

The application follows a layered architecture:

| Layer | Responsibility |
|---|---|
| UI | Console menu and user interaction |
| Service | Business logic, analytics and report generation |
| Repository | Database operations using JdbcTemplate |
| Model | Immutable employee and report objects |
| Configuration | Spring beans and database configuration |
| Utility | CSV parsing, validation and file export |
| Exceptions | Custom application exceptions |
| Functional | Custom functional interface |

## Prerequisites

- JDK 21
- Git
- IntelliJ IDEA or Visual Studio Code

A global Gradle installation is not required because the project includes the Gradle Wrapper.

## Running the Application

From the project root, execute:

`.\gradlew.bat :app:run --console=plain --no-configuration-cache`

Select option 1 to import employee records before performing analytics or generating reports.

## Console Menu

1. Import employees from CSV
2. View all employees
3. View employees by department
4. Filter employees by salary
5. Group employees by department
6. Average salary by department
7. View highest-paid employee
8. Sort employees by salary
9. Preview salary increment
10. Generate parallel department reports
11. Exit

## Input File

The employee input file is located at:

`app/src/main/resources/employees.csv`

CSV format:

| EmployeeID | Name | Department | Salary |
|---|---|---|---:|
| 101 | Arun Kumar | IT | 82000 |
| 102 | Meena Raj | Finance | 90000 |
| 103 | Ravi Shankar | HR | 60000 |

## Configuration

Application configuration is maintained in application.properties.

Database configuration is maintained in database.properties.

The application uses an H2 in-memory database. Data is available during application execution and is lost when the JVM terminates.

## Generated Reports

Reports are generated inside the app/reports directory when running through Gradle.

- IT-report.txt
- Finance-report.txt
- HR-report.txt
- employee-summary.csv

Application logs are generated inside app/logs.

## Performance Considerations

| Operation | Time Complexity |
|---|---|
| CSV parsing | O(n) |
| Duplicate ID detection per employee | O(1) average |
| Salary filtering | O(n) |
| Department grouping | O(n) average |
| Average salary calculation | O(n) |
| Highest-paid employee | O(n) |
| Salary sorting | O(n log n) |

Batch insertion reduces database communication overhead.

Department reports are generated concurrently using a fixed thread pool with a maximum of four worker threads.

Actual performance depends on database operations, CPU availability, thread scheduling and file I/O.

## Clean Code Practices

- Encapsulation and immutable models
- Single Responsibility Principle
- Separation of Concerns
- Constructor dependency injection
- Repository abstraction
- Reusable methods
- Custom exception handling
- Try-with-resources
- Externalized configuration
- Automated Checkstyle rules

## Testing

The project includes JUnit and Mockito test implementations for CSV parsing, employee analytics, repository operations, transactions, functional programming and multithreading.

To execute the automated tests:

`.\gradlew.bat test`

To execute tests and Checkstyle:

`.\gradlew.bat clean check`

Final automated test verification is pending.

## Limitations

- H2 in-memory data is not persisted after application termination.
- Duplicate employee IDs are rejected during imports.
- Salary increment functionality is a preview only.
- Existing report files may be overwritten during subsequent exports.
- File exports are not part of database transactions.
- Department reports may be printed in different orders due to concurrent execution.

## Conclusion

The Employee Report Generator demonstrates Java file handling, Spring JDBC, transaction management, functional programming, multithreading, database integration and report generation within a modular console application.