package com.employee.management.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import org.springframework.stereotype.Service;
import com.employee.management.dto.Employee;

@Service
public class EmployeeEvaluationService {

    private final Map<Long, Long> employeeHierarchyMap = new HashMap<>();
    private final Map<Long, List<Long>> managerHierarchyMap = new HashMap<>();
    private final Map<Long, Employee> employeeMap = new HashMap<>();

    private static final BigDecimal TWENTY_PERCENT = new BigDecimal("1.2");
    private static final BigDecimal FIFTY_PERCENT = new BigDecimal("1.5");

    public static final String LESS = "LESS";
    public static final String MORE = "MORE";
    public static final String LONG_HIERARCHY = "LONG HIERARCHY";

    public void createEmployeeGraphMap(List<Employee> employeeList) {
        employeeHierarchyMap.clear();
        managerHierarchyMap.clear();
        employeeMap.clear();

        for (Employee e : employeeList) {
            if (e == null)
                continue;
            Long eid = e.getId();
            Long mid = e.getManagerId();
            if (eid != null) {
                employeeHierarchyMap.put(eid, mid);
                employeeMap.put(eid, e);
            }
            if (mid != null && eid != null) {
                managerHierarchyMap.computeIfAbsent(mid, k -> new ArrayList<>()).add(eid);
            }
        }
    }

    /**
     * Managers earning less than 20% above their direct reports' average. Returns
     * delta = (min - salary).
     */
    public Map<Employee, BigDecimal> findManagerEarningLess() {
        Map<Employee, BigDecimal> result = new HashMap<>();
        for (Map.Entry<Long, List<Long>> entry : managerHierarchyMap.entrySet()) {
            Long managerId = entry.getKey();
            BigDecimal avg = findEmpAvgSalary(entry.getValue());
            if (avg == null)
                continue;

            Employee emp = employeeMap.get(managerId);
            if (emp == null || emp.getSalary() == null)
                continue;

            BigDecimal min = avg.multiply(TWENTY_PERCENT);
            if (emp.getSalary().compareTo(min) < 0) {
                BigDecimal by = min.subtract(emp.getSalary()).setScale(2, RoundingMode.HALF_UP);
                result.put(emp, by);
            }
        }
        return result;
    }

    /**
     * Managers earning more than 50% above their direct reports' average. Returns
     * delta = (salary - max).
     */
    public Map<Employee, BigDecimal> findManagerEarningMore() {
        Map<Employee, BigDecimal> result = new HashMap<>();
        for (Map.Entry<Long, List<Long>> entry : managerHierarchyMap.entrySet()) {
            Long managerId = entry.getKey();
            BigDecimal avg = findEmpAvgSalary(entry.getValue());
            if (avg == null)
                continue;

            Employee emp = employeeMap.get(managerId);
            if (emp == null || emp.getSalary() == null)
                continue;

            BigDecimal max = avg.multiply(FIFTY_PERCENT);
            if (emp.getSalary().compareTo(max) > 0) {
                BigDecimal by = emp.getSalary().subtract(max).setScale(2, RoundingMode.HALF_UP);
                result.put(emp, by);
            }
        }
        return result;
    }

    /**
     * Average salary of the given subordinate IDs; null if none. Counts only
     * non-null salaries.
     */
    private BigDecimal findEmpAvgSalary(List<Long> subordinates) {
        if (subordinates == null || subordinates.isEmpty())
            return null;
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;

        for (Long id : subordinates) {
            Employee e = employeeMap.get(id);
            if (e != null && e.getSalary() != null) {
                total = total.add(e.getSalary());
                count++;
            }
        }
        if (count == 0)
            return null;
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    /**
     * Employees whose reporting line is longer than 4. Returns delta = (depth - 4).
     */
    public Map<Employee, BigDecimal> getEmployeeWithLongHierarchy() {
        Map<Employee, BigDecimal> result = new HashMap<>();
        for (Employee emp : employeeMap.values()) {
            if (emp == null)
                continue;
            int depth = depthToCeo(emp.getId()); // number of managers up to CEO
            if (depth > 4) {
                // positive "by how much"
                result.put(emp, BigDecimal.valueOf(depth - 4));
            }
        }
        return result;
    }

    /**
     * Number of managers above this employee (CEO has 0). Handles cycles and
     * dangling refs.
     */
    private int depthToCeo(Long employeeId) {
        if (employeeId == null)
            return 0;
        int depth = 0;
        Set<Long> seen = new HashSet<>();
        Long managerId = employeeHierarchyMap.get(employeeId);

        while (managerId != null) {
            if (!seen.add(managerId))
                break;
            depth++;
            Employee m = employeeMap.get(managerId);
            if (m == null)
                break;
            managerId = m.getManagerId();
        }
        return depth;
    }

    /**
     * Prints the required “by how much” deltas from a precomputed map so logic
     * isn't re-run.
     */
    public void printResult(Map<Employee, BigDecimal> managerMap, String toPrintFunction) {
        if (managerMap == null || managerMap.isEmpty())
            return;

        for (Map.Entry<Employee, BigDecimal> entry : managerMap.entrySet()) {
            Employee emp = entry.getKey();
            BigDecimal delta = entry.getValue();
            String name = emp.getFirstName() + " " + emp.getLastName();

            if (LESS.equalsIgnoreCase(toPrintFunction)) {
                System.out.printf(
                        "LESS: %s (ID=%d) earns %s below minimum salary=%s%n",
                        name, emp.getId(), delta, emp.getSalary());
            } else if (MORE.equalsIgnoreCase(toPrintFunction)) {
                System.out.printf(
                        "MORE: %s (ID=%d) earns %s above minimum salary=%s%n",
                        name, emp.getId(), delta, emp.getSalary());
            } else if (LONG_HIERARCHY.equalsIgnoreCase(toPrintFunction)) {
                System.out.printf(
                        "LONG: %s (ID=%d) line too long by %s%n",
                        name, emp.getId(), delta);
            }
        }
    }
}
