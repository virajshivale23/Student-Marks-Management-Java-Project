import java.sql.*;
import java.util.Scanner;

public class StudentMarks {
    static final String DB_URL = "jdbc:mysql://localhost:3306/student_db";
    static final String USER = "root";
    static final String PASS = "Sharad*963.";

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            int choice;
            do {
                System.out.println("\nStudent Marks Management System");
                System.out.println("1. Add Student");
                System.out.println("2. Display All Students");
                System.out.println("3. Calculate Average Marks");
                System.out.println("4. Find Student by Roll Number");
                System.out.println("5. Find Student by Name");
                System.out.println("6. Display Toppers List");
                System.out.println("7. Exit");
                System.out.print("Enter your choice: ");
                choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> displayStudents();
                    case 3 -> calculateAverage();
                    case 4 -> findStudentByRollNumber();
                    case 5 -> findStudentByName();
                    case 6 -> displayToppersList();
                    case 7 -> System.out.println("Exiting...");
                    default -> System.out.println("Invalid choice!");
                }
            } while (choice != 7);

        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found. Please add the MySQL JDBC jar to classpath.");
        }
    }

    public static void addStudent() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            System.out.print("Enter student name: ");
            String name = scanner.nextLine();

            System.out.print("Enter student roll number: ");
            int rollNumber = scanner.nextInt();

            int[] marks = new int[5];
            String[] subjects = {"COA", "IOT", "JAVA", "DBMS", "AST"};

            for (int i = 0; i < 5; i++) {
                do {
                    System.out.print(subjects[i] + " marks (0–100): ");
                    marks[i] = scanner.nextInt();
                    if (marks[i] < 0 || marks[i] > 100) {
                        System.out.println("Invalid! Marks must be between 0 and 100.");
                    }
                } while (marks[i] < 0 || marks[i] > 100);
            }
            scanner.nextLine(); // consume newline

            int total = 0;
            for (int mark : marks) total += mark;
            double percentage = total / 500.0 * 100;

            String sql = "INSERT INTO students (name, roll_number, COA, IOT , JAVA , DBMS , AST, total_marks, percentage) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, rollNumber);
            for (int i = 0; i < 5; i++) {
                stmt.setInt(i + 3, marks[i]);
            }
            stmt.setInt(8, total);
            stmt.setDouble(9, percentage);

            stmt.executeUpdate();
            System.out.println("Student added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Roll number already exists.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void displayStudents() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM students");

            System.out.println("\nAll Students:");
            while (rs.next()) {
                printStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void calculateAverage() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT AVG(total_marks) AS avg_total FROM students");
            if (rs.next()) {
                double avgMarks = rs.getDouble("avg_total") / 5;
                System.out.printf("Average Marks: %.2f%n", avgMarks);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void findStudentByRollNumber() {
        System.out.print("Enter roll number: ");
        int roll = scanner.nextInt();
        scanner.nextLine();

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String sql = "SELECT * FROM students WHERE roll_number = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, roll);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                printStudent(rs);
            } else {
                System.out.println("Student not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void findStudentByName() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String sql = "SELECT * FROM students WHERE LOWER(name) = LOWER(?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                printStudent(rs);
            } else {
                System.out.println("Student not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void displayToppersList() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String sql = "SELECT * FROM students ORDER BY total_marks DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\nToppers List:");
            while (rs.next()) {
                printStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void printStudent(ResultSet rs) throws SQLException {
        System.out.printf("Name: %s | Roll No: %d | Total Marks: %d | Percentage: %.2f%%\n",
                rs.getString("name"),
                rs.getInt("roll_number"),
                rs.getInt("total_marks"),
                rs.getDouble("percentage"));
    }
}
