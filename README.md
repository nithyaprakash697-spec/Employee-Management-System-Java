# Employee Management System

Week 4 project (Collections & File Handling) - Java Internship, Developer Arena

## About the project
This is a console based Java program to manage employee records. The user can add, view, search, update and delete employees from a menu. The data is kept in an `ArrayList` and a `HashMap` while the program is running and it is saved in a text file, so nothing is lost when the program is closed.

I built the **Option 3 (Advanced)** version: CRUD + HashMap lookup + file saving + sorting, searching and reports.

## Features
- Add, view, update and delete employees
- Employee ID is checked with a HashMap so duplicate IDs are not allowed
- Search by ID, name or department (name and department search work with part of the word)
- Sort the employee list by name, salary or join date
- Reports: department summary, salary statistics, count by position, years of service
- Full report can be saved to `reports/employee_report.txt`
- Data is saved automatically after every change in `data/employees.txt`
- Exception handling for wrong input and file problems

## Project structure
```
EmployeeManagementSystem/
├── README.md
├── src/
│   └── employeemanagement/
│       ├── Employee.java
│       ├── EmployeeFileHandler.java
│       ├── EmployeeReportGenerator.java
│       └── EmployeeManagementSystem.java
├── data/
│   └── employees.txt
├── docs/
│   ├── Employee_Management_System_Documentation.docx
│   └── data_format.md
└── reports/
    └── employee_report.txt
```

## How to run
You need JDK 11 or above (I used JDK 21).

Open a terminal in the project folder (the one that has `src` and `data`) and run:

```
javac -d out src/employeemanagement/*.java
java -cp out employeemanagement.EmployeeManagementSystem
```

Run it from the project folder only, because the program uses the relative paths `data/` and `reports/`. If you use an IDE, set the working directory to the project folder.

## Menu
```
1. Add New Employee
2. View All Employees
3. Search Employee
4. Update Employee
5. Delete Employee
6. Generate Reports
7. Save to File
8. Load from File
9. Exit
```

## Data file format
One employee per line, 6 fields separated by commas:

```
id,name,department,position,salary,joinDate
E001,Alice Johnson,Engineering,Software Developer,85000.0,2024-01-15
```
More details are in `docs/data_format.md`.

## Sample output
```
ID       Name                 Department     Position             Salary       Join Date
-----------------------------------------------------------------------------------------
E004     David Brown          Engineering    Senior Developer     105000.00    2024-01-12
E002     Bob Wilson           Marketing      Manager              95000.00     2024-01-10
E001     Alice Johnson        Engineering    Software Developer   85000.00     2024-01-15
```

## Author
[Your Name] - Java Internship, Developer Arena
