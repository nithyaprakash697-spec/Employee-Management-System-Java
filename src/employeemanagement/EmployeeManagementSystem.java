package employeemanagement;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Main class of the Employee Management System.
 * Employees are stored in an ArrayList (keeps the order) and a HashMap
 * (fast lookup by ID). Data is saved in data/employees.txt.
 */
public class EmployeeManagementSystem {

    private static final String DATA_FILE = "data/employees.txt";
    private static final String REPORT_FILE = "reports/employee_report.txt";

    private ArrayList<Employee> employees;
    private HashMap<String, Employee> employeeMap;   // key = employee ID
    private Scanner scanner;
    private EmployeeFileHandler fileHandler;
    private EmployeeReportGenerator reportGenerator;

    public EmployeeManagementSystem() {
        employees = new ArrayList<>();
        employeeMap = new HashMap<>();
        scanner = new Scanner(System.in);
        fileHandler = new EmployeeFileHandler(DATA_FILE);
        reportGenerator = new EmployeeReportGenerator(employees);
        loadFromFile();
    }

    public static void main(String[] args) {
        EmployeeManagementSystem system = new EmployeeManagementSystem();
        try {
            system.run();
        } catch (NoSuchElementException e) {
            // happens if the input stream is closed (for example Ctrl+D)
            System.out.println("\nInput closed. Exiting the program.");
        }
    }

    // ---------------- Menu ----------------

    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ", 1, 9);

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    viewAllEmployees();
                    break;
                case 3:
                    searchEmployee();
                    break;
                case 4:
                    updateEmployee();
                    break;
                case 5:
                    deleteEmployee();
                    break;
                case 6:
                    reportsMenu();
                    break;
                case 7:
                    saveToFile();
                    break;
                case 8:
                    loadFromFile();
                    break;
                case 9:
                    System.out.println("Thank you for using the system. Goodbye!");
                    running = false;
                    break;
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== EMPLOYEE MANAGEMENT SYSTEM ===");
        System.out.println("1. Add New Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Search Employee");
        System.out.println("4. Update Employee");
        System.out.println("5. Delete Employee");
        System.out.println("6. Generate Reports");
        System.out.println("7. Save to File");
        System.out.println("8. Load from File");
        System.out.println("9. Exit");
    }

    // ---------------- CRUD operations ----------------

    private void addEmployee() {
        System.out.println("\n=== ADD NEW EMPLOYEE ===");

        String id = readText("Enter Employee ID: ").toUpperCase();

        // HashMap makes this duplicate check quick
        if (employeeMap.containsKey(id)) {
            System.out.println("Employee with ID " + id + " already exists!");
            return;
        }

        String name = capitalizeWords(readText("Enter Name: "));
        String department = capitalizeWords(readText("Enter Department: "));
        String position = capitalizeWords(readText("Enter Position: "));
        double salary = readSalary("Enter Monthly Salary: ");
        LocalDate joinDate = readDate("Enter Join Date (yyyy-MM-dd, press Enter for today): ");

        Employee emp = new Employee(id, name, department, position, salary, joinDate);
        employees.add(emp);
        employeeMap.put(id, emp);

        System.out.println("Employee added successfully!");
        saveToFile();
    }

    private void viewAllEmployees() {
        System.out.println("\n=== ALL EMPLOYEES ===");
        if (employees.isEmpty()) {
            System.out.println("No employees found!");
            return;
        }

        System.out.println("Sort by:");
        System.out.println("1. Order added");
        System.out.println("2. Name (A-Z)");
        System.out.println("3. Salary (high to low)");
        System.out.println("4. Join date (oldest first)");
        int choice = readInt("Enter choice: ", 1, 4);

        // sort a copy, so the original list order does not change
        List<Employee> sorted = new ArrayList<>(employees);
        if (choice == 2) {
            Collections.sort(sorted, Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER));
        } else if (choice == 3) {
            Collections.sort(sorted, Comparator.comparingDouble(Employee::getSalary).reversed());
        } else if (choice == 4) {
            Collections.sort(sorted, Comparator.comparing(Employee::getJoinDate));
        }

        System.out.println();
        displayEmployees(sorted);
        System.out.println("Total: " + sorted.size() + " employee(s)");
    }

    private void updateEmployee() {
        System.out.println("\n=== UPDATE EMPLOYEE ===");
        String id = readText("Enter ID of the employee to update: ").toUpperCase();

        Employee emp = employeeMap.get(id);
        if (emp == null) {
            System.out.println("Employee with ID " + id + " not found!");
            return;
        }

        System.out.println("Current details:");
        System.out.println(emp);
        System.out.println("Press Enter to keep the old value.");

        emp.setName(readOptionalText("Name", emp.getName()));
        emp.setDepartment(readOptionalText("Department", emp.getDepartment()));
        emp.setPosition(readOptionalText("Position", emp.getPosition()));

        // salary needs a number so it is handled separately
        while (true) {
            System.out.print("Salary [" + emp.getSalary() + "]: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                break;
            }
            try {
                double newSalary = Double.parseDouble(input);
                if (newSalary > 0) {
                    emp.setSalary(newSalary);
                    break;
                }
                System.out.println("Salary must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid salary! Please enter a number.");
            }
        }

        System.out.println("Employee updated successfully!");
        saveToFile();
    }

    private void deleteEmployee() {
        System.out.println("\n=== DELETE EMPLOYEE ===");
        String id = readText("Enter ID of the employee to delete: ").toUpperCase();

        Employee emp = employeeMap.get(id);
        if (emp == null) {
            System.out.println("Employee with ID " + id + " not found!");
            return;
        }

        System.out.println(emp);
        System.out.print("Are you sure you want to delete this employee? (y/n): ");
        String answer = scanner.nextLine().trim();

        if (answer.equalsIgnoreCase("y")) {
            employees.remove(emp);
            employeeMap.remove(id);
            System.out.println("Employee deleted.");
            saveToFile();
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ---------------- Search ----------------

    private void searchEmployee() {
        System.out.println("\n=== SEARCH EMPLOYEE ===");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        System.out.println("3. Search by Department");
        int choice = readInt("Enter choice: ", 1, 3);

        if (choice == 1) {
            searchById();
        } else if (choice == 2) {
            searchByName();
        } else {
            searchByDepartment();
        }
    }

    private void searchById() {
        String id = readText("Enter Employee ID: ").toUpperCase();

        Employee emp = employeeMap.get(id);
        if (emp != null) {
            System.out.println("\nFound Employee:");
            System.out.println(emp);
        } else {
            System.out.println("Employee with ID " + id + " not found!");
        }
    }

    // name and department search work with part of the word and ignore upper/lower case
    private void searchByName() {
        String text = readText("Enter Name (or part of the name): ").toLowerCase();

        List<Employee> results = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp.getName().toLowerCase().contains(text)) {
                results.add(emp);
            }
        }
        showSearchResults(results);
    }

    private void searchByDepartment() {
        String text = readText("Enter Department: ").toLowerCase();

        List<Employee> results = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp.getDepartment().toLowerCase().contains(text)) {
                results.add(emp);
            }
        }
        showSearchResults(results);
    }

    private void showSearchResults(List<Employee> results) {
        if (results.isEmpty()) {
            System.out.println("No matching employees found.");
            return;
        }
        System.out.println("\nSearch Results (" + results.size() + " employee(s) found):\n");
        displayEmployees(results);
    }

    // ---------------- Reports ----------------

    private void reportsMenu() {
        System.out.println("\n=== EMPLOYEE REPORTS ===");
        System.out.println("1. Department-wise Summary");
        System.out.println("2. Salary Statistics");
        System.out.println("3. Employee Count by Position");
        System.out.println("4. Years of Service");
        System.out.println("5. Save Full Report to File");
        System.out.println("6. Back to Main Menu");
        int choice = readInt("Enter choice: ", 1, 6);
        System.out.println();

        switch (choice) {
            case 1:
                System.out.print(reportGenerator.departmentSummary());
                break;
            case 2:
                System.out.print(reportGenerator.salaryStatistics());
                break;
            case 3:
                System.out.print(reportGenerator.positionCount());
                break;
            case 4:
                System.out.print(reportGenerator.yearsOfService());
                break;
            case 5:
                if (fileHandler.saveReport(REPORT_FILE, reportGenerator.fullReport())) {
                    System.out.println("Full report saved to " + REPORT_FILE);
                }
                break;
            default:
                break;
        }
    }

    // ---------------- File handling ----------------

    private void saveToFile() {
        if (fileHandler.saveEmployees(employees)) {
            System.out.println("Employee data saved to file.");
        }
    }

    private void loadFromFile() {
        List<Employee> loaded = fileHandler.loadEmployees();

        // clear and refill the same list (the report generator uses the same list object)
        employees.clear();
        employeeMap.clear();

        for (Employee emp : loaded) {
            if (employeeMap.containsKey(emp.getId())) {
                System.out.println("Duplicate ID " + emp.getId() + " in file, skipped.");
                continue;
            }
            employees.add(emp);
            employeeMap.put(emp.getId(), emp);
        }
        System.out.println("Loaded " + employees.size() + " employee(s) from file.");
    }

    // ---------------- Helper methods ----------------

    private void displayEmployees(List<Employee> list) {
        System.out.printf("%-8s %-20s %-14s %-20s %-12s %-10s%n",
                "ID", "Name", "Department", "Position", "Salary", "Join Date");
        System.out.println("-".repeat(89));

        for (Employee emp : list) {
            System.out.printf("%-8s %-20s %-14s %-20s %-12.2f %-10s%n",
                    emp.getId(), emp.getName(), emp.getDepartment(),
                    emp.getPosition(), emp.getSalary(), emp.getJoinDate());
        }
    }

    // I use nextLine() everywhere because mixing nextInt() and nextLine() skips input
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }

    // keeps asking until the user types something
    // (commas are replaced because the data file uses commas to separate fields)
    private String readText(String prompt) {
        String text = "";
        while (text.isEmpty()) {
            System.out.print(prompt);
            text = scanner.nextLine().trim().replace(",", " ");
            if (text.isEmpty()) {
                System.out.println("This field cannot be empty.");
            }
        }
        return text;
    }

    // used in update: if the user presses Enter the old value stays
    private String readOptionalText(String label, String oldValue) {
        System.out.print(label + " [" + oldValue + "]: ");
        String text = scanner.nextLine().trim().replace(",", " ");
        if (text.isEmpty()) {
            return oldValue;
        }
        return capitalizeWords(text);
    }

    private double readSalary(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double salary = Double.parseDouble(scanner.nextLine().trim());
                if (salary > 0) {
                    return salary;
                }
                System.out.println("Salary must be greater than 0!");
            } catch (NumberFormatException e) {
                System.out.println("Invalid salary! Please enter a number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                LocalDate date = LocalDate.parse(input);
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Join date cannot be in the future.");
                } else {
                    return date;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Wrong date format! Use yyyy-MM-dd (example: 2024-01-15).");
            }
        }
    }

    // "software developer" -> "Software Developer"
    // only the first letter of each word is changed, so "HR" stays "HR"
    private String capitalizeWords(String text) {
        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (result.length() > 0) {
                result.append(" ");
            }
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }
}
