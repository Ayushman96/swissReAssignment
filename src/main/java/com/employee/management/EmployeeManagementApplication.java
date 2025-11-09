package com.employee.management;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.employee.management.dto.Employee;
import com.employee.management.service.CSVParsingService;
import com.employee.management.service.EmployeeEvaluationService;

@SpringBootApplication
public class EmployeeManagementApplication implements CommandLineRunner {

    @Autowired
    private CSVParsingService csvParsingService;

    @Autowired
    private EmployeeEvaluationService evaluationService;

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // 1) Read employees from CSV
        List<Employee> employees = csvParsingService.parse();

        // 2) Build in-memory org graph
        evaluationService.createEmployeeGraphMap(employees);

        // 3) Managers earning LESS than allowed (not ≥20% above avg of direct reports)
        System.out.println("\nManagers earning LESS than required (by how much) ::");
        Map<Employee, BigDecimal> managerEarningLessMap = evaluationService.findManagerEarningLess();
        if (managerEarningLessMap == null || managerEarningLessMap.isEmpty()) {
            System.out.println("None");
        } else {
            evaluationService.printResult(managerEarningLessMap, EmployeeEvaluationService.LESS);
        }

        // 4) Managers earning MORE than allowed (>50% above avg of direct reports)
        System.out.println("\nManagers earning MORE than allowed (by how much) ::");
        Map<Employee, BigDecimal> managerEarningMoreMap = evaluationService.findManagerEarningMore();
        if (managerEarningMoreMap == null || managerEarningMoreMap.isEmpty()) {
            System.out.println("None");
        } else {
            evaluationService.printResult(managerEarningMoreMap, EmployeeEvaluationService.MORE);
        }

        // 5) Employees with reporting line too long (> 4 managers to CEO)
        System.out.println("\nEmployees with TOO LONG reporting line (> 4) ::");
        Map<Employee, BigDecimal> employeeWithLongReportingMap = evaluationService.getEmployeeWithLongHierarchy();
        if (employeeWithLongReportingMap == null || employeeWithLongReportingMap.isEmpty()) {
            System.out.println("None");
        } else {
            evaluationService.printResult(employeeWithLongReportingMap, EmployeeEvaluationService.LONG_HIERARCHY);
        }

    }
}
