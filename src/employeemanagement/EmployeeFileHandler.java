package employeemanagement;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Takes care of reading and writing the text files.
 */
public class EmployeeFileHandler {

    private String dataFilePath;

    public EmployeeFileHandler(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    // Saves all employees to the data file. Returns true if it worked.
    public boolean saveEmployees(List<Employee> employees) {
        makeFolderIfNeeded(dataFilePath);

        // try-with-resources closes the writer automatically
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            writer.write("# id,name,department,position,salary,joinDate");
            writer.newLine();
            for (Employee emp : employees) {
                writer.write(emp.toFileLine());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving employee data: " + e.getMessage());
            return false;
        }
    }

    // Reads the data file and returns the list of employees.
    // Bad lines are skipped so one mistake does not stop the whole program.
    public List<Employee> loadEmployees() {
        List<Employee> list = new ArrayList<>();
        BufferedReader reader = null;
        int lineNumber = 0;

        try {
            reader = new BufferedReader(new FileReader(dataFilePath));
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // skip empty lines and the header comment
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    list.add(Employee.fromFileLine(line));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    System.out.println("Skipping line " + lineNumber + " (bad data): " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No existing employee data found. Starting fresh.");
        } catch (IOException e) {
            System.out.println("Error reading employee data: " + e.getMessage());
        } finally {
            // finally runs whether or not an exception happened
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.out.println("Could not close the data file.");
                }
            }
        }
        return list;
    }

    // Writes a report (plain text) to the given file
    public boolean saveReport(String reportPath, String reportText) {
        makeFolderIfNeeded(reportPath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportPath))) {
            writer.write(reportText);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving report: " + e.getMessage());
            return false;
        }
    }

    // creates the folder (for example data/ or reports/) if it is not there
    private void makeFolderIfNeeded(String filePath) {
        File parent = new File(filePath).getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
