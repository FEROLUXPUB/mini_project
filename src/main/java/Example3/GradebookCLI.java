package Example3;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.*;

public class GradebookCLI {
    private static final List<Grade> grades = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("🎓 Course Gradebook Analyzer (type 'help' for commands)");

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                if (line.equalsIgnoreCase("exit")) break;
                if (line.equalsIgnoreCase("help")) {
                    printHelp();
                    continue;
                }

                if (line.startsWith("add ")) handleAdd(line.substring(4));
                else if (line.startsWith("report")) handleReport(line);
                else System.out.println("❌ Unknown command. Type 'help'.");
            }
        }
    }

    private static void printHelp() {
        System.out.println("""
                Commands:
                  add <sid>|<sname>|<course>|<assessment>|<score>|<YYYY-MM-DD>
                  report [course=CourseName] [student=StudentId]
                  exit
                """);
    }

    private static void handleAdd(String input) {
        String[] p = input.split("\\|");
        if (p.length != 6) {
            System.out.println("❌ Invalid add format.");
            return;
        }
        try {
            double score = Double.parseDouble(p[4]);
            if (score < 0 || score > 100) throw new IllegalArgumentException();
            LocalDate date = LocalDate.parse(p[5]);
            grades.add(new Grade(p[0].trim(), p[1].trim(), p[2].trim(),
                    p[3].trim(), score, date));
            System.out.println("✅ Grade added.");
        } catch (Exception e) {
            System.out.println("❌ Invalid score or date.");
        }
    }



    private static void handleReport(String cmd) {
        if (grades.isEmpty()) {
            System.out.println("⚠️ No data after filters.");
            return;
        }

        // optional filters
        String[] tokens = cmd.split("\\s+");
        String courseFilter = null, studentFilter = null;
        for (String t : tokens) {
            if (t.startsWith("course=")) courseFilter = t.substring(7);
            if (t.startsWith("student=")) studentFilter = t.substring(8);
        }

        Stream<Grade> stream = grades.stream();
        if (courseFilter != null) {
            String finalCourseFilter = courseFilter;
            stream = stream.filter(g -> g.course().equalsIgnoreCase(finalCourseFilter));
        }
        if (studentFilter != null) {
            String finalStudentFilter = studentFilter;
            stream = stream.filter(g -> g.studentId().equalsIgnoreCase(finalStudentFilter));
        }
        List<Grade> filtered = stream.toList();

        if (filtered.isEmpty()) {
            System.out.println("⚠️ No data after filters.");
            return;
        }

        // ---- Per Course ----
        System.out.println("\n===== 📊 Per Course =====");
        filtered.stream()
                .collect(Collectors.groupingBy(Grade::course))
                .forEach((course, list) -> {
                    DoubleSummaryStatistics stats = list.stream()
                            .mapToDouble(Grade::score).summaryStatistics();
                    System.out.printf("%-10s | count=%d | avg=%.2f | min=%.1f | max=%.1f%n",
                            course, stats.getCount(), stats.getAverage(), stats.getMin(), stats.getMax());
                });

        // ---- Per Student ----
        System.out.println("\n===== 👩‍🎓 Per Student =====");
        filtered.stream()
                .collect(Collectors.groupingBy(g -> g.studentId()+" - "+g.studentName()))
                .forEach((student, list) -> {
                    double overall = list.stream().mapToDouble(Grade::score).average().orElse(0);
                    System.out.printf("%s | overall avg=%.2f%n", student, overall);
                });

        // ---- Time Trend ----
        System.out.println("\n===== ⏳ Time Trend =====");
        filtered.stream()
                .collect(Collectors.groupingBy(Grade::course))
                .forEach((course, list) -> {
                    System.out.println(course);
                    list.stream()
                            .collect(Collectors.groupingBy(g -> YearMonth.from(g.date()),
                                    TreeMap::new, Collectors.averagingDouble(Grade::score)))
                            .forEach((ym, avg) -> System.out.printf("   %s -> %.2f%n", ym, avg));
                });
    }
}

// Immutable data model
record Grade(String studentId, String studentName, String course,
             String assessment, double score, LocalDate date) {}
