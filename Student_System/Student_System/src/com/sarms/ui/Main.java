package com.sarms.ui;

import com.sarms.model.*;
import com.sarms.service.*;
import com.sarms.pattern.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {

    private static StudentInfoServiceImpl studentService = new StudentInfoServiceImpl();
    private static ScoreManagementService scoreMgmt = new ScoreManagementService();
    private static ScoreQueryStatManager queryManager = ScoreQueryStatManager.getInstance();
    private static Scanner scanner = new Scanner(System.in);
    private static String currentRole = null;

    public static void main(String[] args) {
        System.out.println("========== Student Academic Record Management System ==========");
        
        while (true) {
            showMainMenu();
            int choice = getIntInput("Please select a subsystem (0 exit): ");
            switch (choice) {
                case 1 -> studentInfoSubsystem();
                case 2 -> scoreManagementSubsystem();
                case 3 -> scoreQueryStatSubsystem();
                case 0 -> {
                    System.out.println("Thank you for using. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please enter 1-3 or 0.");
            }
        }
    }

    // ======================= Main Menu =======================
    private static void showMainMenu() {
        System.out.println("\n========== Main Menu ==========");
        System.out.println("1. Student Information Management Subsystem");
        System.out.println("2. Score Management Subsystem");
        System.out.println("3. Score Query & Statistics Subsystem");
        System.out.println("0. Exit System");
    }

    // ======================= Subsystem 1: Student Information Management =======================
    private static void studentInfoSubsystem() {
        while (true) {
            showStudentInfoMenu();
            int choice = getIntInput("Please select an operation (0 back to main menu): ");
            switch (choice) {
                case 1 -> addStudent();               
                case 2 -> queryStudentInfo();       
                case 3 -> updateStudent();
                case 4 -> deleteStudent();
                case 5 -> setStudentStatus();
                case 6 -> batchAddStudents();          
                case 7 -> batchQueryStudents();      
                case 0 -> {
                    System.out.println("Returning to main menu...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showStudentInfoMenu() {
        System.out.println("\n--- Student Information Management Subsystem ---");
        System.out.println("1. Add Student Information");
        System.out.println("2. Query Student Basic Information");
        System.out.println("3. Modify Student Information");
        System.out.println("4. Delete Student Information");
        System.out.println("5. Set Enrollment Status");
        System.out.println("6. Batch Import Student Information");
        System.out.println("7. Batch Query Student Information");
        System.out.println("0. Back to Main Menu");
    }

    // ---------- Single Add (Basic Use Case) ----------
    private static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        System.out.print("Student ID: ");
        String id = scanner.nextLine();
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Major: ");
        String major = scanner.nextLine();
        Student s = new Student(id, name, classId, major, Status.NORMAL);
        if (studentService.addStudent(s)) {
            System.out.println("Student added successfully!");
        } else {
            System.out.println("Add failed, student ID may already exist.");
        }
    }

    // ---------- Single Query (Basic Use Case) ----------
    private static void queryStudentInfo() {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine();
        Student s = studentService.queryStudent(id);
        if (s == null) System.out.println("Student not found.");
        else System.out.println("Student info: " + s);
    }

    private static void updateStudent() {
        System.out.print("Enter student ID to modify: ");
        String id = scanner.nextLine();
        Student s = studentService.queryStudent(id);
        if (s == null) {
            System.out.println("Student does not exist.");
            return;
        }
        System.out.print("New name (leave blank to keep unchanged): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) s.setName(name);
        System.out.print("New class ID (leave blank to keep unchanged): ");
        String classId = scanner.nextLine();
        if (!classId.isEmpty()) s.setClassId(classId);
        System.out.print("New major (leave blank to keep unchanged): ");
        String major = scanner.nextLine();
        if (!major.isEmpty()) s.setMajor(major);
        if (studentService.updateStudent(s)) {
            System.out.println("Modification successful!");
        } else {
            System.out.println("Modification failed.");
        }
    }

    private static void deleteStudent() {
        System.out.print("Enter student ID to delete: ");
        String id = scanner.nextLine();
        if (studentService.deleteStudent(id)) {
            System.out.println("Deletion successful!");
        } else {
            System.out.println("Deletion failed, student does not exist.");
        }
    }

    private static void setStudentStatus() {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine();
        System.out.print("Status (NORMAL, SUSPENDED, GRADUATED): ");
        String statusStr = scanner.nextLine().toUpperCase();
        try {
            Status status = Status.valueOf(statusStr);
            if (studentService.setStatus(id, status)) {
                System.out.println("Status set successfully.");
            } else {
                System.out.println("Setting failed, student does not exist.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status. Options: NORMAL, SUSPENDED, GRADUATED");
        }
    }

    // ---------- Batch Import ----------
    private static void batchAddStudents() {
        System.out.println("\n--- Batch Import Student Information ---");
        System.out.println("Please enter student information in format: StudentID,Name,ClassID,Major");
        System.out.println("One student per line, empty line to finish:");
        List<Student> students = new ArrayList<>();
        int lineNo = 1;
        while (true) {
            System.out.print("Line " + lineNo + ": ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) break;
            String[] parts = line.split(",");
            if (parts.length != 4) {
                System.out.println("Format error, please enter as: StudentID,Name,ClassID,Major");
                continue;
            }
            String id = parts[0].trim();
            String name = parts[1].trim();
            String classId = parts[2].trim();
            String major = parts[3].trim();
            students.add(new Student(id, name, classId, major, Status.NORMAL));
            lineNo++;
        }
        if (students.isEmpty()) {
            System.out.println("No student data entered.");
            return;
        }
        int successCount = studentService.addStudentBatch(students);
        System.out.println("Batch import completed: " + successCount + " success, " + (students.size() - successCount) + " failed (duplicate ID).");
    }

    private static void batchQueryStudents() {
        System.out.println("\n--- Batch Query Student Information ---");
        System.out.print("Enter student IDs (separated by commas): ");
        String input = scanner.nextLine();
        String[] idArray = input.split("[,，]+");
        List<String> ids = Arrays.asList(idArray);
        List<Student> students = studentService.queryStudentBatch(ids);
        if (students.isEmpty()) {
            System.out.println("No matching students found.");
        } else {
            System.out.println("Query results (total " + students.size() + "):");
            for (Student s : students) {
                System.out.println(s);
            }
            Set<String> foundIds = students.stream().map(Student::getStudentId).collect(Collectors.toSet());
            List<String> notFound = ids.stream().filter(id -> !foundIds.contains(id)).collect(Collectors.toList());
            if (!notFound.isEmpty()) {
                System.out.println("Student IDs not found: " + notFound);
            }
        }
    }

    // ======================= Subsystem 2: Score Management =======================
    private static void scoreManagementSubsystem() {
        while (true) {
            showScoreManagementMenu();
            int choice = getIntInput("Please select an operation (0 back to main menu): ");
            switch (choice) {
                case 1 -> enterOriginalScore();
                case 2 -> submitScoreForReview();
                case 3 -> approveOrRejectScore();
                case 4 -> submitModifyRequestWithNewScore(); 
                case 5 -> reviewModifyRequest();             
                case 0 -> {
                    System.out.println("Returning to main menu...");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void showScoreManagementMenu() {
        System.out.println("\n--- Score Management Subsystem ---");
        System.out.println("1. Enter Original Score");
        System.out.println("2. Submit Score for Review");
        System.out.println("3. Review Score (Approve/Reject)");
        System.out.println("4. Submit Modification Request");
        System.out.println("5. Review Modification Request");
        System.out.println("0. Back to Main Menu");
    }

    // Enter original score
    private static void enterOriginalScore() {
        System.out.println("\n--- Enter Original Score ---");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        Student s = studentService.queryStudent(studentId);
        if (s == null) {
            System.out.println("Student does not exist. Please add the student first.");
            return;
        }
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        System.out.print("Original score: ");
        double original = getDoubleInput();
        System.out.print("Semester: ");
        String semester = scanner.nextLine();

        String scoreId = generateScoreId();
        Score score = new Score(scoreId, studentId, courseId, 0, semester);
        score.setOriginalScore(original);
        scoreMgmt.enterOriginalScore(score);
        System.out.println("Score entered, status: pending review. Score ID: " + scoreId);
    }

    // Submit score for review (change status to pending)
    private static void submitScoreForReview() {
        System.out.println("\n--- Submit for Review ---");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Score score = findScoreByStudentAndCourse(studentId, courseId);
        if (score == null) {
            System.out.println("Score not found for this student and course. Please enter it first.");
            return;
        }
        if (scoreMgmt.submitForReview(score.getScoreId())) {
            System.out.println("Score submitted for review.");
        } else {
            System.out.println("Submission failed.");
        }
    }

    // Review score (approve/reject) - for initial submission
    private static void approveOrRejectScore() {
        System.out.println("\n--- Review Score ---");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Score score = findScoreByStudentAndCourse(studentId, courseId);
        if (score == null) {
            System.out.println("Score not found.");
            return;
        }
        System.out.print("Action (approve/reject): ");
        String action = scanner.nextLine().toLowerCase();
        if ("approve".equals(action)) {
            if (scoreMgmt.approveScore(score.getScoreId())) {
                System.out.println("Score approved. Final score updated.");
            } else {
                System.out.println("Operation failed.");
            }
        } else if ("reject".equals(action)) {
            if (scoreMgmt.rejectScore(score.getScoreId())) {
                System.out.println("Score rejected.");
            } else {
                System.out.println("Operation failed.");
            }
        } else {
            System.out.println("Invalid action. Please enter approve or reject.");
        }
    }

    // Submit modification request (with new score)
    private static void submitModifyRequestWithNewScore() {
        System.out.println("\n--- Submit Modification Request ---");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Score score = findScoreByStudentAndCourse(studentId, courseId);
        if (score == null) {
            System.out.println("Score not found.");
            return;
        }
        System.out.print("New score: ");
        double newScore = getDoubleInput();
        System.out.print("Reason for modification: ");
        String reason = scanner.nextLine();
        scoreMgmt.submitModifyRequestWithNewScore(score.getScoreId(), newScore, reason);
        System.out.println("Modification request submitted, pending admin review.");
    }

    // Review modification request (approve to update score)
    private static void reviewModifyRequest() {
        System.out.println("\n--- Review Modification Request ---");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Score score = findScoreByStudentAndCourse(studentId, courseId);
        if (score == null) {
            System.out.println("Score not found.");
            return;
        }
        System.out.print("Approve this modification request? (y/n): ");
        String approve = scanner.nextLine();
        if ("y".equalsIgnoreCase(approve)) {
            if (scoreMgmt.approveModifyRequest(score.getScoreId())) {
                System.out.println("Modification request approved. Score updated.");
            } else {
                System.out.println("Operation failed. There may be no pending modification request.");
            }
        } else {
            scoreMgmt.rejectModifyRequest(score.getScoreId());
            System.out.println("Modification request rejected.");
        }
    }

    // Helper: find score by student ID and course ID
    private static Score findScoreByStudentAndCourse(String studentId, String courseId) {
        for (Score s : ScoreManagementService.getAllScores().values()) {
            if (s.getStudentId().equals(studentId) && s.getCourseId().equals(courseId)) {
                return s;
            }
        }
        return null;
    }

    // ======================= Subsystem 3: Score Query & Statistics (Role-based) =======================
    private static void scoreQueryStatSubsystem() {
        // Role selection
        System.out.println("\n--- Login Role Selection ---");
        System.out.println("1. Student");
        System.out.println("2. Teacher");
        System.out.print("Please select a role: ");
        int roleChoice = getIntInput("");
        if (roleChoice == 1) {
            currentRole = "Student";
        } else if (roleChoice == 2) {
            currentRole = "Teacher";
        } else {
            System.out.println("Invalid choice, defaulting to Student role.");
            currentRole = "Student";
        }
        System.out.println("Current login role: " + (currentRole.equals("Student") ? "Student" : "Teacher"));

        while (true) {
            if (currentRole.equals("Student")) {
                showStudentMenu();
                int choice = getIntInput("Please select an operation (0 back to main menu): ");
                switch (choice) {
                    case 1 -> queryAllScoresForStudent();
                    case 2 -> querySingleCourseScoreForStudent();
                    case 3 -> queryScoresBySemester();
                    case 4 -> generateTranscript();      // UC9
                    case 0 -> {
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } else { // Teacher
                showTeacherMenu();
                int choice = getIntInput("Please select an operation (0 back to main menu): ");
                switch (choice) {
                    case 1 -> calculateClassStats();     
                    case 2 -> showScoreDistribution();   
                    case 3 -> calculateClassRanking();   
                    case 4 -> filterPassOrFail();        
                    case 5 -> generateTranscriptForClass(); 
                    case 0 -> {
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }

    // Student menu
    private static void showStudentMenu() {
        System.out.println("\n--- Student Score Query Subsystem ---");
        System.out.println("1. Query All Course Scores");
        System.out.println("2. Query Single Course Detailed Score");
        System.out.println("3. Filter Historical Scores by Semester");
        System.out.println("4. Generate Transcript (Text Format)");
        System.out.println("0. Back to Main Menu");
    }

    // Teacher menu (without grade ranking)
    private static void showTeacherMenu() {
        System.out.println("\n--- Teacher Score Statistics & Management System ---");
        System.out.println("1. Class Course Statistics (Average/Max/Min)");
        System.out.println("2. Score Distribution Statistics");
        System.out.println("3. Class Ranking");
        System.out.println("4. Filter Pass/Fail Scores");
        System.out.println("5. Generate Transcript for Class/Course (Text Format)");
        System.out.println("0. Back to Main Menu");
    }

    // ---------- Student Functions ----------
    private static void queryAllScoresForStudent() {
        System.out.print("Enter your student ID: ");
        String studentId = scanner.nextLine();
        List<Score> scores = queryManager.queryAllScores(studentId);
        if (scores.isEmpty()) {
            System.out.println("No score records yet.");
        } else {
            System.out.println("Score list:");
            for (Score s : scores) {
                System.out.printf("  Course: %s | Final Score: %.1f | Semester: %s\n", s.getCourseId(), s.getFinalScore(), s.getSemester());
            }
        }
    }

    private static void querySingleCourseScoreForStudent() {
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Score s = queryManager.querySingleCourseScore(studentId, courseId);
        if (s == null) {
            System.out.println("Score not found.");
        } else {
            System.out.printf("Course: %s | Final Score: %.1f | Original Score: %.1f | Semester: %s | Status: %s\n",
                    s.getCourseId(), s.getFinalScore(), s.getOriginalScore(), s.getSemester(), s.getStatus());
        }
    }

    private static void queryScoresBySemester() {
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Semester (e.g., 2025-1): ");
        String semester = scanner.nextLine();
        List<Score> all = queryManager.queryAllScores(studentId);
        List<Score> filtered = all.stream().filter(s -> semester.equals(s.getSemester())).collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("No scores for this semester.");
        } else {
            System.out.println("Scores for semester " + semester + ":");
            for (Score s : filtered) {
                System.out.printf("  Course: %s | Final Score: %.1f\n", s.getCourseId(), s.getFinalScore());
            }
        }
    }

    private static void generateTranscript() {
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();
        Student student = studentService.queryStudent(studentId);
        if (student == null) {
            System.out.println("Student does not exist.");
            return;
        }
        List<Score> scores = queryManager.queryAllScores(studentId);
        ScoreReport report = new ScoreReport();
        String content = report.generateReport(student, scores);
        System.out.println("\n=== Transcript ===\n" + content);
    }

    // ---------- Teacher Functions ----------
    private static void calculateClassStats() {
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        double avg = queryManager.calculateClassAverage(classId, courseId);
        double max = queryManager.getClassMaxScore(classId, courseId);
        double min = queryManager.getClassMinScore(classId, courseId);
        System.out.printf("Class %s, Course %s Statistics:\nAverage: %.2f\nHighest: %.1f\nLowest: %.1f\n", classId, courseId, avg, max, min);
    }

    private static void showScoreDistribution() {
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        Map<String, Integer> dist = queryManager.getScoreDistribution(classId, courseId);
        System.out.println("Score distribution: " + dist);
    }

    private static void calculateClassRanking() {
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        List<ScoreQueryStatManager.StudentRank> ranking = queryManager.getClassRanking(classId, courseId);
        if (ranking.isEmpty()) {
            System.out.println("No score records for this class.");
            return;
        }
        System.out.println("Class ranking (descending by score):");
        int rank = 1;
        for (ScoreQueryStatManager.StudentRank sr : ranking) {
            System.out.printf("%d. Student ID: %s Name: %s Score: %.1f\n", rank++, sr.studentId, sr.studentName, sr.score);
        }
    }

    private static void filterPassOrFail() {
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();
        System.out.print("Filter type (pass/fail): ");
        String type = scanner.nextLine().toLowerCase();
        List<Score> filtered = queryManager.filterPassFail(classId, courseId, type);
        if (filtered.isEmpty()) {
            System.out.println("No students match the criteria.");
            return;
        }
        System.out.println("Filter results:");
        for (Score s : filtered) {
            Student stu = studentService.queryStudent(s.getStudentId());
            System.out.printf("Student ID: %s Name: %s Score: %.1f\n", s.getStudentId(), stu != null ? stu.getName() : "Unknown", s.getFinalScore());
        }
    }

    private static void generateTranscriptForClass() {
        System.out.print("Class ID: ");
        String classId = scanner.nextLine();
        System.out.print("Course ID (optional, leave blank for all courses): ");
        String courseId = scanner.nextLine();
        List<Student> students = studentService.getStudentsByClass(classId);
        if (students.isEmpty()) {
            System.out.println("No students in this class.");
            return;
        }
        System.out.println("\n=== Class Transcript ===");
        for (Student stu : students) {
            List<Score> scores;
            if (courseId.isEmpty()) {
                scores = queryManager.queryAllScores(stu.getStudentId());
            } else {
                Score s = queryManager.querySingleCourseScore(stu.getStudentId(), courseId);
                scores = (s != null) ? List.of(s) : List.of();
            }
            ScoreReport report = new ScoreReport();
            String content = report.generateReport(stu, scores);
            System.out.println(content);
            System.out.println("-------------------");
        }
    }

    // ======================= Helper Methods =======================
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a number: ");
            }
        }
    }

    private static double getDoubleInput() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static String generateScoreId() {
        return "SC" + System.currentTimeMillis();
    }
}