package attendance.ui;

import attendance.model.AttendanceRecord;
import attendance.service.AttendanceService;
import attendance.service.DataStore;
import attendance.util.UIUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class DashboardPanel {
    private final AttendanceService service = new AttendanceService();
    private final DataStore store = DataStore.getInstance();

    public void show() {
        UIUtil.clearScreen();
        UIUtil.printHeader("DASHBOARD — OVERVIEW");
        printDateTime();
        printOverviewStats();
        printTodayRecords();
    }

    private void printDateTime() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"));
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        System.out.println(UIUtil.CYAN + "  📅  " + date + "   🕐  " + time + UIUtil.RESET);
    }

    private void printOverviewStats() {
        UIUtil.printSectionTitle("OVERVIEW");
        int studentCount = store.getAllStudents().size();
        int teacherCount = store.getAllTeachers().size();
        List<AttendanceRecord> todayRecs = service.getTodayRecords();
        Map<String, Long> summary = service.getDailySummary(LocalDate.now());

        long present = summary.getOrDefault("PRESENT", 0L);
        long absent  = summary.getOrDefault("ABSENT", 0L);
        long late    = summary.getOrDefault("LATE", 0L);
        long excused = summary.getOrDefault("EXCUSED", 0L);
        long totalMarked = todayRecs.size();

        System.out.printf("  %s%-20s%s %d%n", UIUtil.CYAN, "Total Students",   UIUtil.RESET, studentCount);
        System.out.printf("  %s%-20s%s %d%n", UIUtil.CYAN, "Total Teachers",   UIUtil.RESET, teacherCount);
        System.out.printf("  %s%-20s%s %d%n", UIUtil.CYAN, "Marked Today",     UIUtil.RESET, totalMarked);

        System.out.println();
        UIUtil.printSectionTitle("TODAY'S STATUS BREAKDOWN");
        System.out.printf("  %s✔ Present  : %d%s%n", UIUtil.GREEN, present, UIUtil.RESET);
        System.out.printf("  %s✘ Absent   : %d%s%n", UIUtil.RED,   absent,  UIUtil.RESET);
        System.out.printf("  %s⚠ Late     : %d%s%n", UIUtil.YELLOW,late,   UIUtil.RESET);
        System.out.printf("  %s⊘ Excused  : %d%s%n", UIUtil.MAGENTA,excused,UIUtil.RESET);
    }

    private void printTodayRecords() {
        UIUtil.printSectionTitle("RECENT RECORDS TODAY");
        List<AttendanceRecord> recs = service.getTodayRecords();
        if (recs.isEmpty()) {
            UIUtil.printInfo("No attendance recorded yet today.");
            return;
        }
        int limit = Math.min(10, recs.size());
        System.out.printf(UIUtil.BOLD + "  %-22s %-10s %-10s %-16s%n" + UIUtil.RESET,
                "Name", "Role", "Time-In", "Status");
        UIUtil.printDivider();
        for (int i = 0; i < limit; i++) {
            AttendanceRecord r = recs.get(i);
            System.out.printf("  %-22s %-10s %-10s %s%n",
                    r.getPersonName(), r.getPersonRole(),
                    r.getFormattedTimeIn(), UIUtil.colorStatus(r.getStatusDisplay()));
        }
        if (recs.size() > 10)
            UIUtil.printInfo("... and " + (recs.size() - 10) + " more. Go to Reports for full list.");
    }
}
