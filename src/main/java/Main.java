import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection conn = DBConnector.getConnection()) {
            System.out.println("З'єднання з базою даних встановлено!");

            while (true) {
                printMenu();
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1" -> getAllEmployees(conn);
                    case "2" -> getAllTasks(conn);
                    case "3" -> getEmployeesByDepartment(conn);
                    case "4" -> addTaskForEmployee(conn);
                    case "5" -> getTasksForEmployee(conn);
                    case "6" -> deleteEmployee(conn);
                    case "0" -> {
                        System.out.println("Завершення роботи.");
                        return;
                    }
                    default -> System.out.println("Неправильний вибір.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Помилка роботи з БД: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1. Отримати список всіх співробітників");
        System.out.println("2. Отримати список всіх завдань");
        System.out.println("3. Співробітники зазначеного відділу");
        System.out.println("4. Додати завдання співробітнику");
        System.out.println("5. Завдання конкретного співробітника");
        System.out.println("6. Видалити співробітника");
        System.out.println("0. Вихід");
        System.out.print("Ваш вибір: ");
    }

    private static void getAllEmployees(Connection conn) throws SQLException {
        String sql = "SELECT s.`Номер співробітника`, s.`Прізвище`, s.`Ім'я`, s.`Посада`, v.`Назва` " +
                "FROM `Співробітники` s " +
                "LEFT JOIN `Відділи` v ON s.`Номер відділу` = v.`Номер відділу`";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Співробітники ---");
            while (rs.next()) {
                System.out.printf("ID: %d | %s %s | Посада: %s | Відділ: %s%n",
                        rs.getInt("Номер співробітника"),
                        rs.getString("Прізвище"),
                        rs.getString("Ім'я"),
                        rs.getString("Посада"),
                        rs.getString("Назва"));
            }
        }
    }

    private static void getAllTasks(Connection conn) throws SQLException {
        String sql = "SELECT z.`Номер завдання`, z.`Опис завдання`, s.`Прізвище` " +
                "FROM `Завдання` z " +
                "JOIN `Співробітники` s ON z.`Номер співробітника` = s.`Номер співробітника`";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Всі завдання ---");
            while (rs.next()) {
                System.out.printf("ID: %d | Опис: %s | Виконавець: %s%n",
                        rs.getInt("Номер завдання"),
                        rs.getString("Опис завдання"),
                        rs.getString("Прізвище"));
            }
        }
    }

    private static void getEmployeesByDepartment(Connection conn) throws SQLException {
        System.out.print("Введіть назву відділу (наприклад, Відділ Розробки): ");
        String deptName = scanner.nextLine();

        String sql = "SELECT s.`Прізвище`, s.`Ім'я` FROM `Співробітники` s " +
                "JOIN `Відділи` v ON s.`Номер відділу` = v.`Номер відділу` " +
                "WHERE v.`Назва` = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, deptName);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\n--- Співробітники відділу '" + deptName + "' ---");
                boolean found = false;
                while (rs.next()) {
                    System.out.println(rs.getString("Прізвище") + " " + rs.getString("Ім'я"));
                    found = true;
                }
                if (!found) System.out.println("Співробітників не знайдено.");
            }
        }
    }

    private static void addTaskForEmployee(Connection conn) throws SQLException {
        System.out.print("Введіть ID співробітника: ");
        int empId = Integer.parseInt(scanner.nextLine());
        System.out.print("Введіть опис завдання: ");
        String description = scanner.nextLine();

        String sql = "INSERT INTO `Завдання` (`Опис завдання`, `Номер співробітника`) VALUES (?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, description);
            pstmt.setInt(2, empId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) System.out.println("Завдання успішно додано!");
        } catch (SQLException e) {
            System.out.println("Помилка додавання (перевірте ID співробітника).");
        }
    }

    private static void getTasksForEmployee(Connection conn) throws SQLException {
        System.out.print("Введіть прізвище співробітника: ");
        String lastName = scanner.nextLine();

        String sql = "SELECT z.`Опис завдання` FROM `Завдання` z " +
                "JOIN `Співробітники` s ON z.`Номер співробітника` = s.`Номер співробітника` " +
                "WHERE s.`Прізвище` = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, lastName);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\n--- Завдання співробітника " + lastName + " ---");
                boolean found = false;
                while (rs.next()) {
                    System.out.println("- " + rs.getString("Опис завдання"));
                    found = true;
                }
                if (!found) System.out.println("Завдань не знайдено.");
            }
        }
    }

    private static void deleteEmployee(Connection conn) throws SQLException {
        System.out.print("Введіть ID співробітника для видалення: ");
        int empId = Integer.parseInt(scanner.nextLine());

        String sql = "DELETE FROM `Співробітники` WHERE `Номер співробітника` = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Співробітника (та його завдання) видалено.");
            } else {
                System.out.println("Співробітника з таким ID не знайдено.");
            }
        }
    }
}