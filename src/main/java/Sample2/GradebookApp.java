package Sample2;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.*;

public class GradebookApp {
    private static final List<Grade> grades = new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Course Gradebook Analyzer (type 'exit' to quit)");
        while (true) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            if (line.equalsIgnoreCase("exit")) break;
            else if (line.equalsIgnoreCase("report")) generateReport();
            else if (line.startsWith("add ")) handleAdd(line.substring(4));
            else System.out.println("Unknown command. Use add|report|exit.");
        }
    }

    private static void handleAdd(String input) {
        String[] parts = input.split("\\|");
        if (parts.length != 6) {
            System.out.println("Invalid add format!");
            return;
        }
        String sid = parts[0].trim();
        String sname = parts[1].trim();
        String course = parts[2].trim();
        String assessment = parts[3].trim();
        double score;
        LocalDate date;
        try {
            score = Double.parseDouble(parts[4]);
            if (score < 0 || score > 100) {
                System.out.println("Score must be between 0–100");
                return;
            }
            date = LocalDate.parse(parts[5]);
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("Invalid score or date format.");
            return;
        }

        if (sid.isEmpty() || sname.isEmpty() || course.isEmpty() || assessment.isEmpty()) {
            System.out.println("Fields cannot be empty.");
            return;
        }

        grades.add(new Grade(sid, sname, course, assessment, score, date));
        System.out.println("Grade added.");
    }

    private static void generateReport() {
        if (grades.isEmpty()) {
            System.out.println("No data after filters.");
            return;
        }

        // ---- Per Course ----
        System.out.println("\n=== Per Course ===");
        grades.stream()
                .collect(Collectors.groupingBy(Grade::course))
                .forEach((course, list) -> {
                    DoubleSummaryStatistics stats = list.stream()
                            .mapToDouble(Grade::score).summaryStatistics();
                    System.out.printf("%s -> count=%d, avg=%.2f, min=%.1f, max=%.1f%n",
                            course, stats.getCount(), stats.getAverage(),
                            stats.getMin(), stats.getMax());

                    // top N students
                    Map<String, Double> avgByStudent = list.stream()
                            .collect(Collectors.groupingBy(Grade::studentId,
                                    Collectors.averagingDouble(Grade::score)));
                    avgByStudent.entrySet().stream()
                            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                            .limit(3)
                            .forEach(e -> System.out.printf("   %s avg=%.2f%n", e.getKey(), e.getValue()));
                });

        // ---- Per Student ----
        System.out.println("\n=== Per Student ===");
        grades.stream()
                .collect(Collectors.groupingBy(g -> g.studentId() + " - " + g.studentName()))
                .forEach((student, list) -> {
                    System.out.println(student);
                    list.stream().collect(Collectors.groupingBy(Grade::course,
                                    Collectors.averagingDouble(Grade::score)))
                            .forEach((c, avg) -> System.out.printf("   %s avg=%.2f%n", c, avg));
                    double overall = list.stream().mapToDouble(Grade::score).average().orElse(0);
                    System.out.printf("   Overall avg=%.2f%n", overall);
                });

        // ---- Time Trend ----
        System.out.println("\n=== Time Trend (per course, monthly avg) ===");
        grades.stream()
                .collect(Collectors.groupingBy(Grade::course))
                .forEach((course, list) -> {
                    System.out.println(course);
                    list.stream()
                            .collect(Collectors.groupingBy(g -> YearMonth.from(g.date()),
                                    TreeMap::new,
                                    Collectors.averagingDouble(Grade::score)))
                            .forEach((ym, avg) -> System.out.printf("   %s avg=%.2f%n", ym, avg));
                });
    }
}

// Immutable data class
record Grade(String studentId, String studentName, String course,
             String assessment, double score, LocalDate date) {}
