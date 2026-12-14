import java.util.ArrayList;
import java.util.Scanner;

/**
 * Student Grade Tracker (console-based)
 * - Add, view, update and delete students
 * - Calculates average, highest and lowest scores
 * - Stores data in an ArrayList
 * - Prints a summary report of all students
 */
public class GradeTracker {

    // ---------- Student model ----------
    static class Student {
        private final int id;
        private String name;
        private double grade;

        Student(int id, String name, double grade) {
            this.id = id;
            this.name = name;
            this.grade = grade;
        }

        int getId()          { return id; }
        String getName()     { return name; }
        double getGrade()    { return grade; }
        void setName(String name)    { this.name = name; }
        void setGrade(double grade)  { this.grade = grade; }

        /** Letter grade based on a standard 100-point scale. */
        String getLetter() {
            if (grade >= 90) return "A";
            if (grade >= 80) return "B";
            if (grade >= 70) return "C";
            if (grade >= 60) return "D";
            return "F";
        }
    }

    // ---------- Data ----------
    private static final ArrayList<Student> students = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);
    private static int nextId = 1;

    // ---------- Main menu ----------
    public static void main(String[] args) {
        boolean running = true;
        System.out.println("=== Student Grade Tracker ===");

        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ", 1, 7);
            System.out.println();

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> updateStudent();
                case 4 -> deleteStudent();
                case 5 -> showStatistics();
                case 6 -> printSummaryReport();
                case 7 -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--------------- MENU ---------------");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Update student");
        System.out.println("4. Delete student");
        System.out.println("5. Show statistics (average / highest / lowest)");
        System.out.println("6. Summary report");
        System.out.println("7. Exit");
        System.out.println("------------------------------------");
    }

    // ---------- Operations ----------
    private static void addStudent() {
        String name = readNonEmptyString("Enter student name: ");
        double grade = readDouble("Enter grade (0-100): ", 0, 100);
        students.add(new Student(nextId++, name, grade));
        System.out.println("Student added successfully.");
    }

    private static void viewStudents() {
        if (isEmpty()) return;
        printTable();
    }

    private static void updateStudent() {
        if (isEmpty()) return;
        printTable();
        Student s = findById(readInt("Enter ID of student to update: ", 1, Integer.MAX_VALUE));
        if (s == null) {
            System.out.println("No student found with that ID.");
            return;
        }
        System.out.print("New name (press Enter to keep \"" + s.getName() + "\"): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) s.setName(name);

        s.setGrade(readDouble("New grade (0-100): ", 0, 100));
        System.out.println("Student updated.");
    }

    private static void deleteStudent() {
        if (isEmpty()) return;
        printTable();
        Student s = findById(readInt("Enter ID of student to delete: ", 1, Integer.MAX_VALUE));
        if (s == null) {
            System.out.println("No student found with that ID.");
            return;
        }
        students.remove(s);
        System.out.println("Student removed.");
    }

    // ---------- Statistics ----------
    private static double calculateAverage() {
        double sum = 0;
        for (Student s : students) sum += s.getGrade();
        return sum / students.size();
    }

    private static Student findHighest() {
        Student best = students.get(0);
        for (Student s : students) if (s.getGrade() > best.getGrade()) best = s;
        return best;
    }

    private static Student findLowest() {
        Student worst = students.get(0);
        for (Student s : students) if (s.getGrade() < worst.getGrade()) worst = s;
        return worst;
    }

    private static void showStatistics() {
        if (isEmpty()) return;
        Student high = findHighest();
        Student low = findLowest();
        System.out.println("---------- Statistics ----------");
        System.out.printf("Total students : %d%n", students.size());
        System.out.printf("Average score  : %.2f%n", calculateAverage());
        System.out.printf("Highest score  : %.2f (%s)%n", high.getGrade(), high.getName());
        System.out.printf("Lowest score   : %.2f (%s)%n", low.getGrade(), low.getName());
    }

    // ---------- Reports ----------
    private static void printSummaryReport() {
        if (isEmpty()) return;

        System.out.println("=========== STUDENT SUMMARY REPORT ===========");
        printTable();
        System.out.println();
        showStatistics();

        int[] gradeCounts = new int[5]; // A, B, C, D, F
        for (Student s : students) {
            switch (s.getLetter()) {
                case "A" -> gradeCounts[0]++;
                case "B" -> gradeCounts[1]++;
                case "C" -> gradeCounts[2]++;
                case "D" -> gradeCounts[3]++;
                default  -> gradeCounts[4]++;
            }
        }
        System.out.println("\n------- Grade Distribution -------");
        String[] labels = {"A", "B", "C", "D", "F"};
        for (int i = 0; i < labels.length; i++) {
            System.out.printf("%s : %d%n", labels[i], gradeCounts[i]);
        }
        System.out.println("==============================================");
    }

    private static void printTable() {
        System.out.println("--------------------------------------------");
        System.out.printf("%-5s %-20s %-8s %-6s%n", "ID", "Name", "Grade", "Letter");
        System.out.println("--------------------------------------------");
        for (Student s : students) {
            System.out.printf("%-5d %-20s %-8.2f %-6s%n",
                    s.getId(), s.getName(), s.getGrade(), s.getLetter());
        }
        System.out.println("--------------------------------------------");
    }

    // ---------- Helpers ----------
    private static boolean isEmpty() {
        if (students.isEmpty()) {
            System.out.println("No students recorded yet. Add one first.");
            return true;
        }
        return false;
    }

    private static Student findById(int id) {
        for (Student s : students) if (s.getId() == id) return s;
        return null;
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Input cannot be empty.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a whole number between " + min
                    + " and " + (max == Integer.MAX_VALUE ? "a larger value" : max) + ".");
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
}
