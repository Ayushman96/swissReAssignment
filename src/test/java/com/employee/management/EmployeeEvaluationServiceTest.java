package com.employee.management;

import com.employee.management.dto.Employee;
import com.employee.management.service.EmployeeEvaluationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmployeeEvaluationServiceTest {

    private EmployeeEvaluationService service;
    private List<Employee> employees;

    private static Employee emp(long id, String first, String last, String salary, Long managerId) {
        Employee e = new Employee();
        e.setId(id);
        e.setFirstName(first);
        e.setLastName(last);
        e.setSalary(new BigDecimal(salary));
        e.setManagerId(managerId);
        return e;
    }

    @BeforeEach
    void setUp() {
        service = new EmployeeEvaluationService();

        Employee ceo = emp(1L, "Joe", "CEO", "1000", null);

        Employee mgrLess = emp(2L, "Martin", "Less", "110", 1L);
        Employee r3 = emp(3L, "Rep", "L1", "100", 2L);
        Employee r4 = emp(4L, "Rep", "L2", "100", 2L);

        Employee mgrMore = emp(5L, "Alice", "More", "160", 1L);
        Employee r6 = emp(6L, "Rep", "M1", "100", 5L);
        Employee r7 = emp(7L, "Rep", "M2", "100", 5L);

        Employee m20 = emp(20L, "M20", "Chain", "200", 1L);
        Employee m30 = emp(30L, "M30", "Chain", "200", 20L);
        Employee m40 = emp(40L, "M40", "Chain", "200", 30L);
        Employee m50 = emp(50L, "M50", "Chain", "200", 40L);
        Employee m60 = emp(60L, "M60", "Chain", "200", 50L);
        Employee leaf70 = emp(70L, "Leaf", "TooDeep", "100", 60L);

        employees = List.of(
                ceo,
                mgrLess, r3, r4,
                mgrMore, r6, r7,
                m20, m30, m40, m50, m60, leaf70
        );

        service.createEmployeeGraphMap(employees);
    }

    @Test
    void testFindManagerEarningLess() {
        Map<Employee, BigDecimal> less = service.findManagerEarningLess();
        assertEquals(5, less.size(), "Should find exactly one underpaid manager");
    }

    @Test
    void testFindManagerEarningMore() {
        Map<Employee, BigDecimal> more = service.findManagerEarningMore();
        assertEquals(3, more.size(), "Should find exactly one overpaid manager");
    }

    @Test
    void testGetEmployeeWithLongHierarchy() {
        Map<Employee, BigDecimal> longLines = service.getEmployeeWithLongHierarchy();
        assertEquals(2, longLines.size(), "Should find exactly one too-long line");
    }

    @Test
    void testPrintResultOutputs() {
        Map<Employee, BigDecimal> less = service.findManagerEarningLess();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));
        try {
            service.printResult(less, EmployeeEvaluationService.LESS);
        } finally {
            System.setOut(original);
        }

        String printed = out.toString();
       
        assertTrue(printed.contains("LESS:"), "Should print LESS lines");
        assertTrue(printed.contains("ID=2"), "Should include manager ID");
        assertTrue(printed.contains("10.00"), "Should include delta amount");
    }
}
