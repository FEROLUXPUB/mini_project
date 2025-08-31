import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

class Course {
    private String code;
    private String name;

    public Course(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course c = (Course) o;
        return code.equals(c.code);
    }

    @Override
    public int hashCode() { return Objects.hash(code); }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}

class GradeEntry {
    private double score;
    private LocalDate date;

    public GradeEntry(double score) {
        this.score = score;
        this.date = LocalDate.now();
    }

    public double getScore() { return score; }
    public LocalDate getDate() { return date; }
}

class Student {
    private String id;
    private String name;
    public Map<Course, List<GradeEntry>> grades = new HashMap<>();

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public void addGrade(Course course, double score) {
        grades.computeIfAbsent(course, c -> new ArrayList<>()).add(new GradeEntry(score));
    }

    public double getAverage() {
        return grades.values().stream()
                .flatMap(List::stream)
                .mapToDouble(GradeEntry::getScore)
                .average()
                .orElse(0.0);
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}

class GradeBook {
    private List<Student> students = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();

    public void addStudent(Student s) { students.add(s); }
    public void addCourse(Course c) { courses.add(c); }

    public Optional<Student> findStudent(String id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Optional<Course> findCourse(String code) {
        return courses.stream().filter(c -> c.getCode().equals(code)).findFirst();
    }

    public void addGrade(String studentId, String courseCode, double score) {
        Optional<Student> student = findStudent(studentId);
        Optional<Course> course = findCourse(courseCode);
        if (student.isPresent() && course.isPresent()) {
            student.get().addGrade(course.get(), score);
        } else {
            System.out.println("Invalid student or course!");
        }
    }

    public void generateStudentReport() {
        System.out.println("\n--- Student Report ---");
        students.forEach(s ->
                System.out.printf("%s: Average = %.2f%n", s, s.getAverage())
        );
    }

    public void generateCourseReport() {
        System.out.println("\n--- Course Report ---");
        for (Course c : courses) {
            double avg = students.stream()
                    .mapToDouble(s -> s.grades.getOrDefault(c, Collections.emptyList())
                            .stream()
                            .mapToDouble(GradeEntry::getScore)
                            .average()
                            .orElse(0.0))
                    .average()
                    .orElse(0.0);
            System.out.printf("%s: Average = %.2f%n", c, avg);
        }
    }
}

    class GradeBookApp {
        public static void main (String[]args){
        Scanner sc = new Scanner(System.in);
        GradeBook gb = new GradeBook();

        while (true) {
            System.out.println("\n1. Add Student\n2. Add Course\n3. Add Grade\n4. Student Report\n5. Course Report\n6. Exit");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter student id: ");
                    String id = sc.nextLine();
                    System.out.print("Enter student name: ");
                    String name = sc.nextLine();
                    gb.addStudent(new Student(id, name));
                }
                case 2 -> {
                    System.out.print("Enter course code: ");
                    String code = sc.nextLine();
                    System.out.print("Enter course name: ");
                    String cname = sc.nextLine();
                    gb.addCourse(new Course(code, cname));
                }
                case 3 -> {
                    System.out.print("Enter student id: ");
                    String sid = sc.nextLine();
                    System.out.print("Enter course code: ");
                    String cid = sc.nextLine();
                    System.out.print("Enter score: ");
                    double score = sc.nextDouble();
                    sc.nextLine();
                    gb.addGrade(sid, cid, score);
                }
                case 4 -> gb.generateStudentReport();
                case 5 -> gb.generateCourseReport();
                case 6 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
