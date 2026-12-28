package org.example.service;

import org.example.exceptions.ReportGenerationException;
import org.example.model.DepartmentReport;
import org.example.model.Employee;
import org.example.repository.EmployeeRepository;
import org.example.util.ReportFileWriter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Generates and exports department reports concurrently.
 */
@Service
public class DepartmentReportService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DepartmentReportService.class);

    private static final int MAX_THREADS = 4;

    private final EmployeeRepository repository;
    private final EmployeeAnalyticsService analyticsService;

    public DepartmentReportService(
            EmployeeRepository repository,
            EmployeeAnalyticsService analyticsService) {

        this.repository = repository;
        this.analyticsService = analyticsService;
    }

    public DepartmentReport generateDepartmentReport(
            String department) {

        LOGGER.info("Generating report for {}", department);

        List<Employee> employees =
                repository.findByDepartment(department);

        DepartmentReport report = new DepartmentReport(
                department,
                employees.size(),
                analyticsService.calculateTotalSalary(employees),
                analyticsService.calculateAverageSalary(employees)
        );

        System.out.println(report);

        return report;
    }

    public List<DepartmentReport> generateAllReports() {

        return executeReports(
                this::generateDepartmentReport
        );
    }

    /**
     * Generates and exports all department reports.
     */
    public List<DepartmentReport> generateAndExportReports(
            Path directory, ReportFileWriter fileWriter) {

        List<DepartmentReport> reports = executeReports(
                department -> generateAndExport(
                        department, directory, fileWriter
                )
        );

        fileWriter.writeSummaryReport(reports, directory);

        LOGGER.info("Exported {} department reports", reports.size());

        return reports;
    }

    private DepartmentReport generateAndExport(
            String department, Path directory,
            ReportFileWriter fileWriter) {

        DepartmentReport report =
                generateDepartmentReport(department);

        fileWriter.writeDepartmentReport(report, directory);

        return report;
    }

    private List<DepartmentReport> executeReports(
            java.util.function.Function<String, DepartmentReport> action) {

        List<String> departments =
                repository.findAllDepartments();

        if (departments.isEmpty()) {
            return List.of();
        }

        int threadCount =
                Math.min(departments.size(), MAX_THREADS);

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        try {
            return executeReportTasks(executor, departments, action);
        } finally {
            executor.shutdownNow();
        }
    }

    private List<DepartmentReport> executeReportTasks(
            ExecutorService executor,
            List<String> departments,
            java.util.function.Function<String, DepartmentReport> action) {

        List<Callable<DepartmentReport>> tasks = departments.stream()
                .<Callable<DepartmentReport>>map(
                        department -> () -> action.apply(department)
                )
                .toList();

        try {
            return collectReports(executor.invokeAll(tasks));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new ReportGenerationException(
                    "Report generation interrupted", e
            );

        } catch (ExecutionException e) {
            throw new ReportGenerationException(
                    "Department report generation failed", e.getCause()
            );
        }
    }

    private List<DepartmentReport> collectReports(
            List<Future<DepartmentReport>> futures)
            throws InterruptedException, ExecutionException {

        List<DepartmentReport> reports = new ArrayList<>();

        for (Future<DepartmentReport> future : futures) {
            reports.add(future.get());
        }

        return reports;
    }
}