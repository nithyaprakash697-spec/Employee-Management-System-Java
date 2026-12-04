package employeemanagement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

/**
 * Creates the reports. Every method returns the report as a String
 * so it can be printed on screen or saved to a file.
 */
public class EmployeeReportGenerator {

    private List<Employee> employees;

    public EmployeeReportGenerator(List<Employee> employees) {
        this.employees = employees;
    }

    public String salaryStatistics() {
        if (employees.isEmpty()) {
            return "No employees found.\n";
        }

        double total = 0;
        Employee highest = employees.get(0);
        Employee lowest = employees.get(0);

        for (Employee emp : employees) {
            total += emp.getSalary();
            if (emp.getSalary() > highest.getSalary()) {
                highest = emp;
            }
            if (emp.getSalary() < lowest.getSalary()) {
                lowest = emp;
            }
        }
        double average = total / employees.size();

        StringBuilder sb = new StringBuilder();
        sb.append("SALARY STATISTICS (monthly salary)\n");
        sb.append("  Total Employees : " + employees.size() + "\n");
        sb.append(String.format("  Total Salary    : Rs.%,.2f%n", total));
        sb.append(String.format("  Average Salary  : Rs.%,.2f%n", average));
        sb.append(String.format("  Highest Salary  : Rs.%,.2f (%s)%n", highest.getSalary(), highest.getName()));
        sb.append(String.format("  Lowest Salary   : Rs.%,.2f (%s)%n", lowest.getSalary(), lowest.getName()));
        sb.append(String.format("  Yearly Payroll  : Rs.%,.2f (monthly total x 12)%n", total * 12));
        return sb.toString();
    }

    public String departmentSummary() {
        if (employees.isEmpty()) {
            return "No employees found.\n";
        }

        // one HashMap for the count and one for the total salary of each department
        HashMap<String, Integer> countMap = new HashMap<>();
        HashMap<String, Double> totalMap = new HashMap<>();

        for (Employee emp : employees) {
            String dept = emp.getDepartment();
            countMap.put(dept, countMap.getOrDefault(dept, 0) + 1);
            totalMap.put(dept, totalMap.getOrDefault(dept, 0.0) + emp.getSalary());
        }

        // TreeMap keeps the departments in alphabetical order
        TreeMap<String, Integer> sortedCount = new TreeMap<>(countMap);

        StringBuilder sb = new StringBuilder();
        sb.append("DEPARTMENT SUMMARY\n");
        for (String dept : sortedCount.keySet()) {
            int count = countMap.get(dept);
            double average = totalMap.get(dept) / count;
            sb.append(String.format("  %-15s %d employee(s), Average: Rs.%,.2f%n", dept, count, average));
        }
        return sb.toString();
    }

    public String positionCount() {
        if (employees.isEmpty()) {
            return "No employees found.\n";
        }

        HashMap<String, Integer> countMap = new HashMap<>();
        for (Employee emp : employees) {
            String position = emp.getPosition();
            countMap.put(position, countMap.getOrDefault(position, 0) + 1);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("EMPLOYEE COUNT BY POSITION\n");
        for (String position : new TreeMap<>(countMap).keySet()) {
            sb.append(String.format("  %-22s %d%n", position, countMap.get(position)));
        }
        return sb.toString();
    }

    public String yearsOfService() {
        if (employees.isEmpty()) {
            return "No employees found.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("YEARS OF SERVICE\n");
        for (Employee emp : employees) {
            Period service = Period.between(emp.getJoinDate(), LocalDate.now());
            sb.append(String.format("  %-6s %-18s joined %s  (%d year(s), %d month(s))%n",
                    emp.getId(), emp.getName(), emp.getJoinDate(),
                    service.getYears(), service.getMonths()));
        }
        return sb.toString();
    }

    // Puts all the reports together with a heading and the date/time
    public String fullReport() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("==============================\n");
        sb.append("     EMPLOYEE REPORT\n");
        sb.append("==============================\n");
        sb.append("Generated on: " + LocalDateTime.now().format(format) + "\n");
        sb.append("Total employees: " + employees.size() + "\n\n");
        sb.append(salaryStatistics()).append("\n");
        sb.append(departmentSummary()).append("\n");
        sb.append(positionCount()).append("\n");
        sb.append(yearsOfService());
        return sb.toString();
    }
}
