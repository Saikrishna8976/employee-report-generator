package org.example.ui;

import org.example.exceptions.EmployeeFileException;
import org.example.exceptions.InvalidEmployeeException;
import org.example.exceptions.ReportGenerationException;
import org.example.model.Employee;
import org.example.repository.EmployeeRepository;
import org.example.service.DepartmentReportService;
import org.example.service.EmployeeAnalyticsService;
import org.example.service.EmployeeImportService;
import org.example.service.EmployeeProcessingService;
import org.example.util.ReportFileWriter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Handles employee console operations.
 */
@Component
@PropertySource("classpath:application.properties")
public class EmployeeConsole {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(EmployeeConsole.class);

    private static final int IMPORT_EMPLOYEES = 1;
    private static final int VIEW_EMPLOYEES = 2;
    private static final int VIEW_BY_DEPARTMENT = 3;
    private static final int FILTER_BY_SALARY = 4;
    private static final int GROUP_BY_DEPARTMENT = 5;
    private static final int AVERAGE_SALARY = 6;
    private static final int HIGHEST_PAID = 7;
    private static final int SORT_BY_SALARY = 8;
    private static final int TRANSFORM_SALARY = 9;
    private static final int GENERATE_REPORTS = 10;
    private static final int EXIT = 11;

    private final EmployeeRepository repository;
    private final EmployeeImportService importService;
    private final EmployeeAnalyticsService analyticsService;
    private final EmployeeProcessingService processingService;
    private final DepartmentReportService reportService;
    private final ReportFileWriter fileWriter;

    @Value("${employee.file.path}")
    private String employeeFilePath;

    @Value("${employee.salary.threshold}")
    private BigDecimal salaryThreshold;

    @Value("${employee.salary.increment}")
    private BigDecimal salaryIncrement;

    @Value("${report.output.directory}")
    private String reportDirectory;

    public EmployeeConsole(
            EmployeeRepository repository,
            EmployeeImportService importService,
            EmployeeAnalyticsService analyticsService,
            EmployeeProcessingService processingService,
            DepartmentReportService reportService,
            ReportFileWriter fileWriter) {

        this.repository = repository;
        this.importService = importService;
        this.analyticsService = analyticsService;
        this.processingService = processingService;
        this.reportService = reportService;
        this.fileWriter = fileWriter;
    }

    /**
     * Runs the console application.
     */
    public void run(Scanner scanner) {

        boolean running = true;

        while (running) {

            displayMenu();

            if (!scanner.hasNextLine()) {
                break;
            }

            running = processInput(scanner);
        }
    }

    private boolean processInput(Scanner scanner) {

        try {
            int choice = Integer.parseInt(
                    scanner.nextLine().trim()
            );
            return processChoice(choice, scanner);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (EmployeeFileException | InvalidEmployeeException
                 | ReportGenerationException | DataAccessException e) {
            LOGGER.error("Operation failed", e);
            System.out.println("Operation failed: " + e.getMessage());
        }

        return true;
    }

    private boolean processChoice(int choice, Scanner scanner) {

        switch (choice) {
            case IMPORT_EMPLOYEES -> importEmployees();
            case VIEW_EMPLOYEES -> viewAllEmployees();
            case VIEW_BY_DEPARTMENT -> viewByDepartment(scanner);
            case FILTER_BY_SALARY -> filterBySalary();
            case GROUP_BY_DEPARTMENT -> groupByDepartment();
            case AVERAGE_SALARY -> displayAverageSalary();
            case HIGHEST_PAID -> displayHighestPaidEmployee();
            case SORT_BY_SALARY -> sortBySalary();
            case TRANSFORM_SALARY -> transformSalaries();
            case GENERATE_REPORTS -> generateReports();
            case EXIT -> {
                System.out.println("Exiting application.");
                return false;
            }
            default -> System.out.println("Invalid menu option.");
        }

        return true;
    }

    private void displayMenu() {

        System.out.println("""

                ===== EMPLOYEE REPORT GENERATOR =====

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
                """);

        System.out.print("Enter your choice: ");
    }

    private void importEmployees() {

        int count = importService.importEmployees(
                Path.of(employeeFilePath)
        );

        System.out.println(
                "Employees imported successfully: " + count
        );
    }

    private void viewAllEmployees() {
        displayEmployees(repository.findAll());
    }

    private void viewByDepartment(Scanner scanner) {

        System.out.print("Enter department: ");

        if (!scanner.hasNextLine()) {
            return;
        }

        String department = scanner.nextLine().trim();

        displayEmployees(
                repository.findByDepartment(department)
        );
    }

    private void filterBySalary() {

        System.out.println(
                "Employees earning above " + salaryThreshold
        );

        List<Employee> employees =
                analyticsService.filterBySalary(
                        repository.findAll(),
                        salaryThreshold
                );

        displayEmployees(employees);
    }

    private void groupByDepartment() {

        analyticsService.groupByDepartment(repository.findAll())
                .forEach((department, employees) -> {

                    System.out.println("\nDepartment: " + department);

                    displayEmployees(employees);
                });
    }

    private void displayAverageSalary() {

        analyticsService
                .averageSalaryByDepartment(repository.findAll())
                .forEach((department, average) ->
                        System.out.printf(
                                "%s: %s%n", department, average
                        )
                );
    }

    private void displayHighestPaidEmployee() {

        analyticsService
                .findHighestPaidEmployee(repository.findAll())
                .ifPresentOrElse(
                        this::displayEmployee,
                        () -> System.out.println("No employees found.")
                );
    }

    private void sortBySalary() {

        displayEmployees(
                analyticsService.sortBySalaryDescending(
                        repository.findAll()
                )
        );
    }

    private void transformSalaries() {

        BigDecimal multiplier =
                BigDecimal.ONE.add(salaryIncrement);

        List<String> results =
                processingService.transformEmployees(
                        repository.findAll(),
                        employee -> formatSalaryPreview(
                                employee, multiplier
                        )
                );

        results.forEach(System.out::println);
    }

    private String formatSalaryPreview(
            Employee employee, BigDecimal multiplier) {

        BigDecimal revisedSalary = employee.getSalary()
                .multiply(multiplier)
                .setScale(2, java.math.RoundingMode.HALF_UP);

        return "%s | Original: %s | Revised: %s".formatted(
                employee.getName(),
                employee.getSalary(),
                revisedSalary
        );
    }

    private void generateReports() {

        Path directory = Path.of(reportDirectory);

        int count = reportService.generateAndExportReports(
                directory, fileWriter
        ).size();

        System.out.println("Reports generated: " + count);

        System.out.println(
                "Report location: " + directory.toAbsolutePath()
        );
    }

    private void displayEmployees(List<Employee> employees) {

        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        processingService.processEmployees(
                employees, this::displayEmployee
        );
    }

    private void displayEmployee(Employee employee) {

        System.out.printf(
                "%d | %s | %s | %s%n",
                employee.getEmployeeId(),
                employee.getName(),
                employee.getDepartment(),
                employee.getSalary().toPlainString()
        );
    }
}