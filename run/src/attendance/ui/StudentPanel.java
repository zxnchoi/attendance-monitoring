package attendance.ui;

import attendance.model.*;
import attendance.service.DataStore;
import attendance.service.AttendanceService;
import attendance.util.UIUtil;

import java.util.Collection;

public class StudentPanel {
    private final DataStore store = DataStore.getInstance();
    private final AttendanceService service = new AttendanceService();

    public void show() {
        while (true) {
            UIUtil.clearScreen();
            UIUtil.printHeader("STUDENT MANAGEMENT");
            String[] opts = {
                "Add New Student",
                "View All Students",
                "Edit Student",
                "Remove Student",
                "View Student Attendance",
                "Mark Student Attendance",
                "Mark Student Time-Out"
            };
            UIUtil.printMenu(opts);
            System.out.println();
            int choice = UIUtil.promptInt("Select", 0, opts.length);
            switch (choice) {
                case 0: return;
                case 1: addStudent(); break;
                case 2: viewStudents(); break;
                case 3: editStudent(); break;
                case 4: removeStudent(); break;
                case 5: viewStudentAttendance(); break;
                case 6: markAttendance(); break;
                case 7: markTimeOut(); break;
            }
            UIUtil.pressEnter();
        }
    }

    private void addStudent() {
        UIUtil.printSectionTitle("ADD NEW STUDENT");
        String id = UIUtil.prompt("Student System ID (e.g. S006)");
        if (id.isEmpty()) { UIUtil.printError("ID cannot be empty."); return; }
        if (store.studentExists(id)) { UIUtil.printError("Student ID already exists."); return; }

        String name      = UIUtil.prompt("Full Name");
        String email     = UIUtil.prompt("Email");
        String contact   = UIUtil.prompt("Contact Number");
        String studentId = UIUtil.prompt("School ID Number (e.g. 2024-0006)");
        String grade     = UIUtil.prompt("Grade Level (e.g. Grade 11)");
        String section   = UIUtil.prompt("Section (e.g. 11-A)");
        String course    = UIUtil.prompt("Strand / Course");

        if (name.isEmpty() || studentId.isEmpty()) {
            UIUtil.printError("Name and School ID are required.");
            return;
        }

        Student s = new Student(id, name, email, contact, studentId, grade, section, course);
        store.addStudent(s);
        UIUtil.printSuccess("Student '" + name + "' added successfully!");
    }

    private void viewStudents() {
        UIUtil.printSectionTitle("ALL STUDENTS");
        Collection<Student> list = store.getAllStudents();
        if (list.isEmpty()) { UIUtil.printInfo("No students found."); return; }

        System.out.printf(UIUtil.BOLD + "  %-8s %-22s %-12s %-10s %-8s%n" + UIUtil.RESET,
                "ID", "Name", "School ID", "Grade", "Section");
        UIUtil.printDivider();
        for (Student s : list) {
            System.out.printf("  %-8s %-22s %-12s %-10s %-8s%n",
                    s.getId(), s.getName(), s.getStudentId(), s.getGrade(), s.getSection());
        }
        UIUtil.printInfo("Total: " + list.size() + " student(s)");
    }

    private void editStudent() {
        UIUtil.printSectionTitle("EDIT STUDENT");
        String id = UIUtil.prompt("Enter Student System ID to edit");
        Student s = store.getStudent(id);
        if (s == null) { UIUtil.printError("Student not found."); return; }

        System.out.println(UIUtil.CYAN + "  Current: " + s.getName() + UIUtil.RESET);
        System.out.println(UIUtil.YELLOW + "  (Press ENTER to keep current value)" + UIUtil.RESET);

        String name    = UIUtil.prompt("Full Name [" + s.getName() + "]");
        String email   = UIUtil.prompt("Email [" + s.getEmail() + "]");
        String contact = UIUtil.prompt("Contact [" + s.getContact() + "]");
        String grade   = UIUtil.prompt("Grade [" + s.getGrade() + "]");
        String section = UIUtil.prompt("Section [" + s.getSection() + "]");
        String course  = UIUtil.prompt("Course [" + s.getCourse() + "]");

        if (!name.isEmpty())    s.setName(name);
        if (!email.isEmpty())   s.setEmail(email);
        if (!contact.isEmpty()) s.setContact(contact);
        if (!grade.isEmpty())   s.setGrade(grade);
        if (!section.isEmpty()) s.setSection(section);
        if (!course.isEmpty())  s.setCourse(course);

        UIUtil.printSuccess("Student updated successfully!");
    }

    private void removeStudent() {
        UIUtil.printSectionTitle("REMOVE STUDENT");
        String id = UIUtil.prompt("Enter Student System ID to remove");
        Student s = store.getStudent(id);
        if (s == null) { UIUtil.printError("Student not found."); return; }
        String confirm = UIUtil.prompt("Confirm removal of '" + s.getName() + "'? (yes/no)");
        if ("yes".equalsIgnoreCase(confirm)) {
            store.removeStudent(id);
            UIUtil.printSuccess("Student removed.");
        } else {
            UIUtil.printInfo("Operation cancelled.");
        }
    }

    private void viewStudentAttendance() {
        UIUtil.printSectionTitle("STUDENT ATTENDANCE HISTORY");
        String id = UIUtil.prompt("Enter Student System ID");
        Student s = store.getStudent(id);
        if (s == null) { UIUtil.printError("Student not found."); return; }

        UIUtil.printInfo("Attendance for: " + s.getName());
        var recs = service.getRecordsByPerson(id);
        if (recs.isEmpty()) { UIUtil.printInfo("No records found."); return; }

        System.out.printf(UIUtil.BOLD + "  %-12s %-10s %-10s %-16s%n" + UIUtil.RESET,
                "Record ID", "Date", "Time-In", "Status");
        UIUtil.printDivider();
        for (var r : recs) {
            System.out.printf("  %-12s %-10s %-10s %s%n",
                    r.getRecordId(), r.getFormattedDate(),
                    r.getFormattedTimeIn(), UIUtil.colorStatus(r.getStatusDisplay()));
        }

        var stats = service.getPersonStats(id);
        System.out.println();
        UIUtil.printSectionTitle("Summary");
        stats.forEach((k, v) -> System.out.printf("  %-20s: %s%n", k, v));
    }

    private void markAttendance() {
        UIUtil.printSectionTitle("MARK STUDENT ATTENDANCE");
        String id = UIUtil.prompt("Student System ID");
        Student s = store.getStudent(id);
        if (s == null) { UIUtil.printError("Student not found."); return; }

        System.out.println(UIUtil.CYAN + "  Student: " + s.getName() + UIUtil.RESET);
        System.out.println("  Status Options:");
        System.out.println("  [1] Present  [2] Absent  [3] Late  [4] Excused");
        int sc2 = UIUtil.promptInt("Status", 1, 4);
        AttendanceRecord.Status status = switch (sc2) {
            case 1 -> AttendanceRecord.Status.PRESENT;
            case 2 -> AttendanceRecord.Status.ABSENT;
            case 3 -> AttendanceRecord.Status.LATE;
            case 4 -> AttendanceRecord.Status.EXCUSED;
            default -> AttendanceRecord.Status.PRESENT;
        };
        String remarks = UIUtil.prompt("Remarks (optional)");
        try {
            var rec = service.markAttendance(id, "STUDENT", status, remarks);
            UIUtil.printSuccess("Attendance marked: " + rec.getStatusDisplay() + " at " + rec.getFormattedTimeIn());
        } catch (Exception e) {
            UIUtil.printError(e.getMessage());
        }
    }

    private void markTimeOut() {
        UIUtil.printSectionTitle("MARK STUDENT TIME-OUT");
        String id = UIUtil.prompt("Student System ID");
        Student s = store.getStudent(id);
        if (s == null) { UIUtil.printError("Student not found."); return; }
        boolean done = service.markTimeOut(id);
        if (done) UIUtil.printSuccess("Time-out recorded for " + s.getName());
        else UIUtil.printWarning("No active attendance record or time-out already set.");
    }
}
