package org.example.util;

import org.example.exceptions.ReportGenerationException;
import org.example.model.DepartmentReport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Exports department reports to files.
 */
@Component
public class ReportFileWriter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ReportFileWriter.class);

    private static final String REPORT_SUFFIX = "-report.txt";

    private static final String SUMMARY_FILE =
            "employee-summary.csv";

    private static final String CSV_HEADER =
            "Department,EmployeeCount,TotalSalary,AverageSalary";

    public void writeDepartmentReport(
            DepartmentReport report, Path directory) {

        String department = report.getDepartment()
                .replaceAll("[^a-zA-Z0-9_-]", "_");

        Path file = directory.resolve(department + REPORT_SUFFIX);

        writeFile(file, report.toString());
    }

    /**
     * Writes a summary CSV report for all departments.
     * @param reports
     * @param directory
     */
    public void writeSummaryReport(
            List<DepartmentReport> reports, Path directory) {

        String content = reports.stream()
                .map(this::formatCsvRecord)
                .collect(Collectors.joining(System.lineSeparator()));

        writeFile(
                directory.resolve(SUMMARY_FILE),
                CSV_HEADER + System.lineSeparator() + content
        );
    }

    private String formatCsvRecord(DepartmentReport report) {

        return String.join(",",
                escapeCsv(report.getDepartment()),
                String.valueOf(report.getEmployeeCount()),
                report.getTotalSalary().toPlainString(),
                report.getAverageSalary().toPlainString()
        );
    }

    private String escapeCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void writeFile(Path file, String content) {

        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, content);

            LOGGER.info("Report exported to {}", file);

        } catch (IOException e) {

            throw new ReportGenerationException(
                    "Unable to write report: " + file, e
            );
        }
    }
}