# Data Format

The employees are saved in `data/employees.txt` (plain text, one employee per line).

| Position | Field | Type | Rule | Example |
|---|---|---|---|---|
| 1 | id | text | unique, saved in capital letters | E001 |
| 2 | name | text | cannot be empty | Alice Johnson |
| 3 | department | text | cannot be empty | Engineering |
| 4 | position | text | cannot be empty | Software Developer |
| 5 | salary | decimal number | monthly salary, greater than 0 | 85000.0 |
| 6 | joinDate | date | format yyyy-MM-dd, not a future date | 2024-01-15 |

Other rules
- Lines that start with `#` and empty lines are ignored (the first line is a comment with the field names).
- Commas typed by the user are replaced with a space before saving, so the fields do not get mixed up.
- When loading, a line with the wrong number of fields, a wrong salary or a wrong date is skipped and the line number is shown on screen.
- If the same ID comes twice in the file, only the first one is loaded.

Example
```
# id,name,department,position,salary,joinDate
E001,Alice Johnson,Engineering,Software Developer,85000.0,2024-01-15
E002,Bob Wilson,Marketing,Manager,95000.0,2024-01-10
```

The report file `reports/employee_report.txt` is a normal text file that is written again every time option 5 in the Reports menu is used.
