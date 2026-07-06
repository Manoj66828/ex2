import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

/**
 * Student Attendance Management System
 * A console-based Java application to manage students and their attendance.
 * Data is persisted to simple text files (students.txt, attendance.txt)
 * so records survive between runs.
 */
public class StudentAttendanceManagementSystem {

    static Map<Integer, Student> students = new LinkedHashMap<>();
    // date (yyyy-MM-dd) -> (studentId -> status)
    static Map<String, Map<Integer, String>> attendanceByDate = new LinkedHashMap<>();
    static Scanner scanner = new Scanner(System.in);
    static final String STUDENTS_FILE = "students.txt";
    static final String ATTENDANCE_FILE = "attendance.txt";

    public static void main(String[] args) {
        loadStudents();
        loadAttendance();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: addStudent(); break;
                case 2: markAttendance(); break;
                case 3: viewAttendanceByDate(); break;
                case 4: viewStudentAttendanceReport(); break;
                case 5: viewAllStudents(); break;
                case 6: deleteStudent(); break;
                case 7:
                    saveStudents();
                    saveAttendance();
                    System.out.println("Data saved. Exiting... Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    static void printMenu() {
        System.out.println("\n===== Student Attendance Management System =====");
        System.out.println("1. Add Student");
        System.out.println("2. Mark Attendance");
        System.out.println("3. View Attendance by Date");
        System.out.println("4. View Student Attendance Report");
        System.out.println("5. View All Students");
        System.out.println("6. Delete Student");
        System.out.println("7. Save & Exit");
        System.out.println("==================================================");
    }

    static int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }

    static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ---------- Student Management ----------

    static void addStudent() {
        int id = readInt("Enter Student ID: ");
        if (students.containsKey(id)) {
            System.out.println("A student with this ID already exists.");
            return;
        }
        String name = readLine("Enter Student Name: ");
        String rollNo = readLine("Enter Roll Number: ");
        students.put(id, new Student(id, name, rollNo));
        System.out.println("Student added successfully.");
        saveStudents();
    }

    static void deleteStudent() {
        int id = readInt("Enter Student ID to delete: ");
        if (students.remove(id) != null) {
            for (Map<Integer, String> dayRecord : attendanceByDate.values()) {
                dayRecord.remove(id);
            }
            System.out.println("Student removed.");
            saveStudents();
            saveAttendance();
        } else {
            System.out.println("Student not found.");
        }
    }

    static void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.printf("%-8s %-20s %-15s%n", "ID", "Name", "Roll No");
        System.out.println("--------------------------------------------");
        for (Student s : students.values()) {
            System.out.printf("%-8d %-20s %-15s%n", s.id, s.name, s.rollNo);
        }
    }

    // ---------- Attendance Management ----------

    static void markAttendance() {
        if (students.isEmpty()) {
            System.out.println("No students available. Please add students first.");
            return;
        }
        String date = readLine("Enter date (yyyy-MM-dd) or press Enter for today: ");
        if (date.isEmpty()) {
            date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }
        if (!isValidDate(date)) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
            return;
        }

        Map<Integer, String> dayRecord = attendanceByDate.getOrDefault(date, new LinkedHashMap<>());

        System.out.println("Marking attendance for " + date);
        for (Student s : students.values()) {
            String status;
            while (true) {
                String input = readLine("  " + s.name + " (ID:" + s.id + ") - Present(P)/Absent(A): ").toUpperCase();
                if (input.equals("P") || input.equals("PRESENT")) { status = "Present"; break; }
                else if (input.equals("A") || input.equals("ABSENT")) { status = "Absent"; break; }
                else System.out.println("  Enter P or A.");
            }
            dayRecord.put(s.id, status);
        }
        attendanceByDate.put(date, dayRecord);
        System.out.println("Attendance recorded for " + date);
        saveAttendance();
    }

    static void viewAttendanceByDate() {
        String date = readLine("Enter date (yyyy-MM-dd): ");
        Map<Integer, String> dayRecord = attendanceByDate.get(date);
        if (dayRecord == null || dayRecord.isEmpty()) {
            System.out.println("No attendance records for " + date);
            return;
        }
        System.out.println("Attendance for " + date + ":");
        System.out.printf("%-8s %-20s %-10s%n", "ID", "Name", "Status");
        System.out.println("--------------------------------------------");
        for (Map.Entry<Integer, String> entry : dayRecord.entrySet()) {
            Student s = students.get(entry.getKey());
            String name = (s != null) ? s.name : "Unknown";
            System.out.printf("%-8d %-20s %-10s%n", entry.getKey(), name, entry.getValue());
        }
        long presentCount = dayRecord.values().stream().filter(v -> v.equals("Present")).count();
        System.out.println("Present: " + presentCount + " / " + dayRecord.size());
    }

    static void viewStudentAttendanceReport() {
        int id = readInt("Enter Student ID: ");
        Student s = students.get(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        int totalDays = 0, presentDays = 0;
        System.out.println("\nAttendance report for " + s.name + " (ID: " + id + ")");
        System.out.printf("%-15s %-10s%n", "Date", "Status");
        System.out.println("---------------------------");
        List<String> dates = new ArrayList<>(attendanceByDate.keySet());
        Collections.sort(dates);
        for (String date : dates) {
            Map<Integer, String> record = attendanceByDate.get(date);
            if (record.containsKey(id)) {
                String status = record.get(id);
                System.out.printf("%-15s %-10s%n", date, status);
                totalDays++;
                if (status.equals("Present")) presentDays++;
            }
        }
        if (totalDays == 0) {
            System.out.println("No attendance records found for this student.");
            return;
        }
        double percentage = (presentDays * 100.0) / totalDays;
        System.out.printf("%nTotal days recorded: %d | Present: %d | Absent: %d%n", totalDays, presentDays, totalDays - presentDays);
        System.out.printf("Attendance Percentage: %.2f%%%n", percentage);
        if (percentage < 75.0) {
            System.out.println("Warning: Attendance below 75%.");
        }
    }

    static boolean isValidDate(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            sdf.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- File Persistence ----------

    static void saveStudents() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student s : students.values()) {
                pw.println(s.id + "," + s.name + "," + s.rollNo);
            }
        } catch (IOException e) {
            System.out.println("Error saving students: " + e.getMessage());
        }
    }

    static void loadStudents() {
        File file = new File(STUDENTS_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    int id = Integer.parseInt(parts[0]);
                    students.put(id, new Student(id, parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading students: " + e.getMessage());
        }
    }

    static void saveAttendance() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ATTENDANCE_FILE))) {
            for (Map.Entry<String, Map<Integer, String>> entry : attendanceByDate.entrySet()) {
                String date = entry.getKey();
                for (Map.Entry<Integer, String> rec : entry.getValue().entrySet()) {
                    pw.println(date + "," + rec.getKey() + "," + rec.getValue());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving attendance: " + e.getMessage());
        }
    }

    static void loadAttendance() {
        File file = new File(ATTENDANCE_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    String date = parts[0];
                    int id = Integer.parseInt(parts[1]);
                    String status = parts[2];
                    attendanceByDate.computeIfAbsent(date, k -> new LinkedHashMap<>()).put(id, status);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading attendance: " + e.getMessage());
        }
    }
}

class Student {
    int id;
    String name;
    String rollNo;

    Student(int id, String name, String rollNo) {
        this.id = id;
        this.name = name;
        this.rollNo = rollNo;
    }
}
