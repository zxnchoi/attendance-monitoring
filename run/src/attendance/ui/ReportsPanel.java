package attendance.ui;

import attendance.model.AttendanceRecord;
import attendance.service.AttendanceService;
import attendance.service.DataStore;
import attendance.util.UIUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportsPanel {
    private final AttendanceService service = new AttendanceService();
    private final DataStore store = DataStore.getInstance();

    public void show() {
        while (true) {
            UIUtil.clearScreen();
            UIUtil.printHeader("REPORTS & ANALYTICS");
            String[] opts = {
                "Today's Attendance Report",
                "Attendance by Date",
                "Attendance by Person (Student/Teacher)",
                "All Students Summary",
                "All Teachers Summary",
                "Full Attendance Log"
            };
            UIUtil.printMenu(opts);
            System.out.println();
            int choice = UIUtil.promptInt("Select", 0, opts.length);
            switch (choice) {
                case 0: return;
                case 1: todayReport(); break;
                case 2: byDateReport(); break;
                case 3: byPersonReport(); break;
                case 4: allStudentsSummary(); break;
                case 5: allTeachersSummary(); break;
                case 6: fullLog(); break;
            }
            UIUtil.pressEnter();
        }
    }

    private void todayReport() {
        UIUtil.printSectionTitle("TODAY'S ATTENDANCE — " + LocalDate.now());
        List<AttendanceRecord> recs = service.getTodayRecords();
        printRecordsTable(recs);
        printDailySummary(LocalDate.now());
    }

    private void byDateReport() {
        UIUtil.printSectionTitle("ATTENDANCE BY DATE");
        LocalDate date = UIUtil.promptDate("Enter date");
        UIUtil.printInfo("Records for: " + date);
        List<AttendanceRecord> recs = service.getRecordsByDate(date);
        printRecordsTable(recs);
        printDailySummary(date);
    }

    private void byPersonReport() {
        UIUtil.printSectionTitle("ATTENDANCE BY PERSON");
        String id = UIUtil.prompt("Enter Person ID (Student or Teacher)");
        List<AttendanceRecord> recs = service.getRecordsByPerson(id);
        if (recs.isEmpty()) {
            UIUtil.printWarning("No records found for ID: " + id);
            return;
        }
        UIUtil.printInfo("Records for ID: " + id + " (" + recs.get(0).getPersonName() + ")");
        printRecordsTable(recs);

        var stats = service.getPersonStats(id);
        System.out.println();
        UIUtil.printSectionTitle("Personal Statistics");
        stats.forEach((k, v) -> System.out.printf("  %-22s: %s%n", k, v));
    }

    private void allStudentsSummary() {
        UIUtil.printSectionTitle("ALL STUDENTS — ATTENDANCE SUMMARY");
        System.out.printf(UIUtil.BOLD + "  %-8s %-22s %-8s %-8s %-8s %-8s %-10s%n" + UIUtil.RESET,
                "ID", "Name", "Present", "Absent", "Late", "Excused", "Rate");
        UIUtil.printDivider();
        for (var s : store.getAllStudents()) {
            var stats = service.getPersonStats(s.getId());
            System.out.printf("  %-8s %-22s %-8s %-8s %-8s %-8s %-10s%n",
                    s.getId(), s.getName(),
                    stats.get("Present"), stats.get("Absent"),
                    stats.get("Late"), stats.get("Excused"),
                    stats.get("Attendance Rate"));
        }
    }

    private void allTeachersSummary() {
        UIUtil.printSectionTitle("ALL TEACHERS — ATTENDANCE SUMMARY");
        System.out.printf(UIUtil.BOLD + "  %-8s %-22s %-8s %-8s %-8s %-8s %-10s%n" + UIUtil.RESET,
                "ID", "Name", "Present", "Absent", "Late", "Excused", "Rate");
        UIUtil.printDivider();
        for (var t : store.getAllTeachers()) {
            var stats = service.getPersonStats(t.getId());
            System.out.printf("  %-8s %-22s %-8s %-8s %-8s %-8s %-10s%n",
                    t.getId(), t.getName(),
                    stats.get("Present"), stats.get("Absent"),
                    stats.get("Late"), stats.get("Excused"),
                    stats.get("Attendance Rate"));
        }
    }

    private void fullLog() {
        UIUtil.printSectionTitle("FULL ATTENDANCE LOG");
        List<AttendanceRecord> recs = service.getAllRecords();
        printRecordsTable(recs);
        UIUtil.printInfo("Total records: " + recs.size());
    }

    private void printRecordsTable(List<AttendanceRecord> recs) {
        if (recs.isEmpty()) {
            UIUtil.printInfo("No records found.");
            return;
        }
        System.out.printf(UIUtil.BOLD + "  %-12s %-22s %-10s %-14s %-10s %-10s %-16s%n" + UIUtil.RESET,
                "Record ID", "Name", "Role", "Date", "Time-In", "Time-Out", "Status");
        UIUtil.printDivider();
        for (AttendanceRecord r : recs) {
            System.out.printf("  %-12s %-22s %-10s %-14s %-10s %-10s %s%n",
                    r.getRecordId(), r.getPersonName(), r.getPersonRole(),
                    r.getFormattedDate(), r.getFormattedTimeIn(), r.getFormattedTimeOut(),
                    UIUtil.colorStatus(r.getStatusDisplay()));
        }
    }

    private void printDailySummary(LocalDate date) {
        Map<String, Long> summary = service.getDailySummary(date);
        System.out.println();
        UIUtil.printSectionTitle("Day Summary");
        long total = summary.values().stream().mapToLong(Long::longValue).sum();
        summary.forEach((k, v) -> System.out.printf("  %-12s: %d%n", k, v));
        System.out.printf("  %-12s: %d%n", "TOTAL", total);
    }
}
