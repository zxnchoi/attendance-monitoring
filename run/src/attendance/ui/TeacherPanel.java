package attendance.ui;

import attendance.model.*;
import attendance.service.DataStore;
import attendance.service.AttendanceService;
import attendance.util.UIUtil;

import java.util.Collection;

public class TeacherPanel {
    private final DataStore store = DataStore.getInstance();
    private final AttendanceService service = new AttendanceService();

    public void show() {
        while (true) {
            UIUtil.clearScreen();
            UIUtil.printHeader("TEACHER MANAGEMENT");
            String[] opts = {
                "Add New Teacher",
                "View All Teachers",
                "Edit Teacher",
                "Remove Teacher",
                "View Teacher Attendance",
                "Mark Teacher Attendance",
                "Mark Teacher Time-Out"
            };
            UIUtil.printMenu(opts);
            System.out.println();
            int choice = UIUtil.promptInt("Select", 0, opts.length);
            switch (choice) {
                case 0: return;
                case 1: addTeacher(); break;
                case 2: viewTeachers(); break;
                case 3: editTeacher(); break;
                case 4: removeTeacher(); break;
                case 5: viewTeacherAttendance(); break;
                case 6: markAttendance(); break;
                case 7: markTimeOut(); break;
            }
            UIUtil.pressEnter();
        }
    }

    private void addTeacher() {
        UIUtil.printSectionTitle("ADD NEW TEACHER");
        String id = UIUtil.prompt("Teacher System ID (e.g. T004)");
        if (id.isEmpty()) { UIUtil.printError("ID cannot be empty."); return; }
        if (store.teacherExists(id)) { UIUtil.printError("Teacher ID already exists."); return; }

        String name        = UIUtil.prompt("Full Name");
        String email       = UIUtil.prompt("Email");
        String contact     = UIUtil.prompt("Contact Number");
        String employeeId  = UIUtil.prompt("Employee ID (e.g. EMP-004)");
        String department  = UIUtil.prompt("Department");
        String subject     = UIUtil.prompt("Subject");
        String designation = UIUtil.prompt("Designation (e.g. Professor, Instructor)");

        if (name.isEmpty() || employeeId.isEmpty()) {
            UIUtil.printError("Name and Employee ID are required.");
            return;
        }

        Teacher t = new Teacher(id, name, email, contact, employeeId, department, subject, designation);
        store.addTeacher(t);
        UIUtil.printSuccess("Teacher '" + name + "' added successfully!");
    }

    private void viewTeachers() {
        UIUtil.printSectionTitle("ALL TEACHERS");
        Collection<Teacher> list = store.getAllTeachers();
        if (list.isEmpty()) { UIUtil.printInfo("No teachers found."); return; }

        System.out.printf(UIUtil.BOLD + "  %-8s %-22s %-12s %-14s %-14s%n" + UIUtil.RESET,
                "ID", "Name", "Emp ID", "Department", "Subject");
        UIUtil.printDivider();
        for (Teacher t : list) {
            System.out.printf("  %-8s %-22s %-12s %-14s %-14s%n",
                    t.getId(), t.getName(), t.getEmployeeId(), t.getDepartment(), t.getSubject());
        }
        UIUtil.printInfo("Total: " + list.size() + " teacher(s)");
    }

    private void editTeacher() {
        UIUtil.printSectionTitle("EDIT TEACHER");
        String id = UIUtil.prompt("Enter Teacher System ID to edit");
        Teacher t = store.getTeacher(id);
        if (t == null) { UIUtil.printError("Teacher not found."); return; }

        System.out.println(UIUtil.CYAN + "  Current: " + t.getName() + UIUtil.RESET);
        System.out.println(UIUtil.YELLOW + "  (Press ENTER to keep current value)" + UIUtil.RESET);

        String name        = UIUtil.prompt("Full Name [" + t.getName() + "]");
        String email       = UIUtil.prompt("Email [" + t.getEmail() + "]");
        String contact     = UIUtil.prompt("Contact [" + t.getContact() + "]");
        String department  = UIUtil.prompt("Department [" + t.getDepartment() + "]");
        String subject     = UIUtil.prompt("Subject [" + t.getSubject() + "]");
        String designation = UIUtil.prompt("Designation [" + t.getDesignation() + "]");

        if (!name.isEmpty())        t.setName(name);
        if (!email.isEmpty())       t.setEmail(email);
        if (!contact.isEmpty())     t.setContact(contact);
        if (!department.isEmpty())  t.setDepartment(department);
        if (!subject.isEmpty())     t.setSubject(subject);
        if (!designation.isEmpty()) t.setDesignation(designation);

        UIUtil.printSuccess("Teacher updated successfully!");
    }

    private void removeTeacher() {
        UIUtil.printSectionTitle("REMOVE TEACHER");
        String id = UIUtil.prompt("Enter Teacher System ID to remove");
        Teacher t = store.getTeacher(id);
        if (t == null) { UIUtil.printError("Teacher not found."); return; }
        String confirm = UIUtil.prompt("Confirm removal of '" + t.getName() + "'? (yes/no)");
        if ("yes".equalsIgnoreCase(confirm)) {
            store.removeTeacher(id);
            UIUtil.printSuccess("Teacher removed.");
        } else {
            UIUtil.printInfo("Operation cancelled.");
        }
    }

    private void viewTeacherAttendance() {
        UIUtil.printSectionTitle("TEACHER ATTENDANCE HISTORY");
        String id = UIUtil.prompt("Enter Teacher System ID");
        Teacher t = store.getTeacher(id);
        if (t == null) { UIUtil.printError("Teacher not found."); return; }

        UIUtil.printInfo("Attendance for: " + t.getName() + " | " + t.getDesignation());
        var recs = service.getRecordsByPerson(id);
        if (recs.isEmpty()) { UIUtil.printInfo("No records found."); return; }

        System.out.printf(UIUtil.BOLD + "  %-12s %-14s %-10s %-10s %-16s%n" + UIUtil.RESET,
                "Record ID", "Date", "Time-In", "Time-Out", "Status");
        UIUtil.printDivider();
        for (var r : recs) {
            System.out.printf("  %-12s %-14s %-10s %-10s %s%n",
                    r.getRecordId(), r.getFormattedDate(),
                    r.getFormattedTimeIn(), r.getFormattedTimeOut(),
                    UIUtil.colorStatus(r.getStatusDisplay()));
        }

        var stats = service.getPersonStats(id);
        System.out.println();
        UIUtil.printSectionTitle("Summary");
        stats.forEach((k, v) -> System.out.printf("  %-20s: %s%n", k, v));
    }

    private void markAttendance() {
        UIUtil.printSectionTitle("MARK TEACHER ATTENDANCE");
        String id = UIUtil.prompt("Teacher System ID");
        Teacher t = store.getTeacher(id);
        if (t == null) { UIUtil.printError("Teacher not found."); return; }

        System.out.println(UIUtil.CYAN + "  Teacher: " + t.getName() + UIUtil.RESET);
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
            var rec = service.markAttendance(id, "TEACHER", status, remarks);
            UIUtil.printSuccess("Attendance marked: " + rec.getStatusDisplay() + " at " + rec.getFormattedTimeIn());
        } catch (Exception e) {
            UIUtil.printError(e.getMessage());
        }
    }

    private void markTimeOut() {
        UIUtil.printSectionTitle("MARK TEACHER TIME-OUT");
        String id = UIUtil.prompt("Teacher System ID");
        Teacher t = store.getTeacher(id);
        if (t == null) { UIUtil.printError("Teacher not found."); return; }
        boolean done = service.markTimeOut(id);
        if (done) UIUtil.printSuccess("Time-out recorded for " + t.getName());
        else UIUtil.printWarning("No active attendance record or time-out already set.");
    }
}
