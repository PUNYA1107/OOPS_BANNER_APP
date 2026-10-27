import java.sql.*;

public class CollegeReportGenerator {
    // Update your database URL, username, and password accordingly
    private static final String DB_URL = "jdbc:mysql://localhost:3306/college_db";
    private static final String USER = "root";
    private static final String PASS = "Khusi@2306"; // Change to your actual MySQL password or leave as "" if none

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            System.out.println("Connected to the database successfully!\n");

            // 1. Store student and department information
            insertSampleData(conn);

            // 2. Count students per department
            printStudentCountPerDepartment(conn);

            // 3. Find the department with the most students
            printDepartmentWithMostStudents(conn);

            // 4. Display students department-wise using an SQL JOIN
            printStudentsDepartmentWise(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Feature 1: Store Student and Department Information ---
    public static void insertSampleData(Connection conn) throws SQLException {
        // Insert Departments
        String insertDept = "INSERT INTO departments (dept_name) VALUES (?)";
        String insertStudent = "INSERT INTO students (student_name, dept_id) VALUES (?, ?)";

        try (PreparedStatement pstmtDept = conn.prepareStatement(insertDept, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement pstmtStudent = conn.prepareStatement(insertStudent)) {
            
            // Check if departments already exist to avoid duplicate inserts on re-runs
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM departments");
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Data already exists. Skipping insertion.\n");
                return;
            }

            // Adding Departments
            String[] departments = {"Computer Science", "Mechanical Engineering", "Electrical Engineering"};
            int[] deptIds = new int[departments.length];

            for (int i = 0; i < departments.length; i++) {
                pstmtDept.setString(1, departments[i]);
                pstmtDept.executeUpdate();
                ResultSet generatedKeys = pstmtDept.getGeneratedKeys();
                if (generatedKeys.next()) {
                    deptIds[i] = generatedKeys.getInt(1);
                }
            }

            // Adding Students linked to Departments
            Object[][] students = {
                {"Alice Smith", deptIds[0]},
                {"Bob Jones", deptIds[0]},
                {"Charlie Brown", deptIds[0]},
                {"Diana Prince", deptIds[1]},
                {"Ethan Hunt", deptIds[1]},
                {"Fiona Gallagher", deptIds[2]}
            };

            for (Object[] student : students) {
                pstmtStudent.setString(1, (String) student[0]);
                pstmtStudent.setInt(2, (Integer) student[1]);
                pstmtStudent.executeUpdate();
            }
            System.out.println("Sample departments and students stored successfully!\n");
        }
    }

    // --- Feature 2: Count Students Per Department ---
    public static void printStudentCountPerDepartment(Connection conn) throws SQLException {
        String query = "SELECT D.dept_name, COUNT(S.student_id) AS student_count " +
                       "FROM departments D LEFT JOIN students S ON D.dept_id = S.dept_id " +
                       "GROUP BY D.dept_id, D.dept_name";

        System.out.println("=== 2. Students Count Per Department ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.printf("Department: %-25s | Student Count: %d%n", 
                        rs.getString("dept_name"), rs.getInt("student_count"));
            }
        }
        System.out.println();
    }

    // --- Feature 3: Find Department with the Most Students ---
    public static void printDepartmentWithMostStudents(Connection conn) throws SQLException {
        String query = "SELECT D.dept_name, COUNT(S.student_id) AS student_count " +
                       "FROM departments D JOIN students S ON D.dept_id = S.dept_id " +
                       "GROUP BY D.dept_id, D.dept_name " +
                       "ORDER BY student_count DESC LIMIT 1";

        System.out.println("=== 3. Department with the Most Students ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                System.out.printf("Top Department: %s (with %d students)%n", 
                        rs.getString("dept_name"), rs.getInt("student_count"));
            }
        }
        System.out.println();
    }

    // --- Feature 4: Display Students Department-wise using SQL JOIN ---
    public static void printStudentsDepartmentWise(Connection conn) throws SQLException {
        String query = "SELECT S.student_id, S.student_name, D.dept_name " +
                       "FROM students S " +
                       "JOIN departments D ON S.dept_id = D.dept_id " +
                       "ORDER BY D.dept_name, S.student_name";

        System.out.println("=== 4. Students Department-Wise (SQL JOIN) ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            String currentDept = "";
            while (rs.next()) {
                String dept = rs.getString("dept_name");
                if (!dept.equals(currentDept)) {
                    currentDept = dept;
                    System.out.println("\n[" + currentDept + "]");
                }
                System.out.printf(" - ID: %d, Name: %s%n", 
                        rs.getInt("student_id"), rs.getString("student_name"));
            }
        }
        System.out.println();
    }
}