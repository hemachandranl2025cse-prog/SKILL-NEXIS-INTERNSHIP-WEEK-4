
import java.sql.*;
import java.util.Scanner;

public class StudentManagement {

    static final String URL = "jdbc:mysql://localhost:3306/student_management";
    static final String USER = "root";
    static final String PASSWORD = "YOUR-SQL-PASSWORD";

    static Scanner sc = new Scanner(System.in);

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        return phone.matches("[6-9][0-9]{9}");
    }

    public static String getValidEmail() {
        String email;

        while (true) {
            System.out.print("Enter Email: ");
            email = sc.nextLine();

            if (isValidEmail(email)) {
                return email;
            }

            System.out.println("Invalid email! Enter a valid email address.");
        }
    }

    public static String getValidPhone() {
        String phone;

        while (true) {
            System.out.print("Enter Phone: ");
            phone = sc.nextLine();

            if (isValidPhone(phone)) {
                return phone;
            }

            System.out.println("Invalid phone number! Enter a valid 10-digit Indian mobile number.");
        }
    }

    public static void addStudent() {
        try (Connection con = connect()) {

            System.out.print("Enter Student Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(sc.nextLine());

            System.out.print("Enter Department: ");
            String department = sc.nextLine();

            String email = getValidEmail();
            String phone = getValidPhone();

            String query = "INSERT INTO students (name, age, department, email, phone) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, department);
                ps.setString(4, email);
                ps.setString(5, phone);

                ps.executeUpdate();

                System.out.println("\nStudent added successfully!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid age! Enter a number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void viewStudents() {
        String query = "SELECT * FROM students";

        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            System.out.println("\n========== STUDENT RECORDS ==========");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("------------------------------------");
                System.out.println("Student ID : " + rs.getInt("student_id"));
                System.out.println("Name       : " + rs.getString("name"));
                System.out.println("Age        : " + rs.getInt("age"));
                System.out.println("Department : " + rs.getString("department"));
                System.out.println("Email      : " + rs.getString("email"));
                System.out.println("Phone      : " + rs.getString("phone"));
            }

            if (!found) {
                System.out.println("No student records found.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void updateStudent() {
        try (Connection con = connect()) {

            System.out.print("Enter Student ID to Update: ");
            int id = Integer.parseInt(sc.nextLine());

            String check = "SELECT student_id FROM students WHERE student_id = ?";

            try (PreparedStatement checkPs = con.prepareStatement(check)) {
                checkPs.setInt(1, id);

                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Student not found!");
                        return;
                    }
                }
            }

            System.out.print("Enter New Name: ");
            String name = sc.nextLine();

            System.out.print("Enter New Age: ");
            int age = Integer.parseInt(sc.nextLine());

            System.out.print("Enter New Department: ");
            String department = sc.nextLine();

            String email = getValidEmail();
            String phone = getValidPhone();

            String query = "UPDATE students SET name=?, age=?, department=?, email=?, phone=? WHERE student_id=?";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, department);
                ps.setString(4, email);
                ps.setString(5, phone);
                ps.setInt(6, id);

                ps.executeUpdate();

                System.out.println("Student updated successfully!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Enter a valid number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void deleteStudent() {
        try (Connection con = connect()) {

            System.out.print("Enter Student ID to Delete: ");
            int id = Integer.parseInt(sc.nextLine());

            String query = "DELETE FROM students WHERE student_id=?";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Student deleted successfully!");
                } else {
                    System.out.println("Student not found!");
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid Student ID!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void searchStudent() {
        try (Connection con = connect()) {

            System.out.print("Enter Student ID to Search: ");
            int id = Integer.parseInt(sc.nextLine());

            String query = "SELECT * FROM students WHERE student_id=?";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        System.out.println("\n========== STUDENT DETAILS ==========");
                        System.out.println("Student ID : " + rs.getInt("student_id"));
                        System.out.println("Name       : " + rs.getString("name"));
                        System.out.println("Age        : " + rs.getInt("age"));
                        System.out.println("Department : " + rs.getString("department"));
                        System.out.println("Email      : " + rs.getString("email"));
                        System.out.println("Phone      : " + rs.getString("phone"));
                    } else {
                        System.out.println("Student not found!");
                    }
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid Student ID!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n======================================");
            System.out.println("       STUDENT MANAGEMENT SYSTEM");
            System.out.println("======================================");
            System.out.println("1. Add Student");
            System.out.println("2. Update Student");
            System.out.println("3. Delete Student");
            System.out.println("4. View All Students");
            System.out.println("5. Search Student");
            System.out.println("6. Exit");
            System.out.println("======================================");

            System.out.print("Enter Your Choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        addStudent();
                        break;

                    case 2:
                        updateStudent();
                        break;

                    case 3:
                        deleteStudent();
                        break;

                    case 4:
                        viewStudents();
                        break;

                    case 5:
                        searchStudent();
                        break;

                    case 6:
                        System.out.println("Thank you for using Student Management System!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice! Try again.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }
}
