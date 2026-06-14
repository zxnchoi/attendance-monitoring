package attendance.service;

import attendance.model.*;
import java.time.*;
import java.util.*;

public class AttendanceService {
    private final DataStore store = DataStore.getInstance();

    // ---- Mark Attendance ----
    public AttendanceRecord markAttendance(String personId, String role,
                                           AttendanceRecord.Status status, String remarks) {
        Optional<AttendanceRecord> existing = store.getTodayRecord(personId);
        if (existing.isPresent()) {
            throw new IllegalStateException("Attendance already marked for today for ID: " + personId);
        }

        String name = "";
        if (role.equalsIgnoreCase("STUDENT")) {
            Student s = store.getStudent(personId);
            if (s == null) throw new IllegalArgumentException("Student not found: " + personId);
            name = s.getName();
        } else {
            Teacher t = store.getTeacher(personId);
            if (t == null) throw new IllegalArgumentException("Teacher not found: " + personId);
            name = t.getName();
        }

        LocalTime timeIn = (status == AttendanceRecord.Status.ABSENT) ? null : LocalTime.now();
        AttendanceRecord rec = new AttendanceRecord(
                store.generateRecordId(), personId, name,
                role.toUpperCase(), LocalDate.now(), timeIn, status, remarks);
        store.addRecord(rec);
        return rec;
    }

    // ---- Mark Time Out ----
    public boolean markTimeOut(String personId) {
        Optional<AttendanceRecord> opt = store.getTodayRecord(personId);
        if (opt.isEmpty()) return false;
        AttendanceRecord rec = opt.get();
        if (rec.getTimeOut() != null) return false; // already timed out
        rec.setTimeOut(LocalTime.now());
        return true;
    }

    // ---- Statistics ----
    public Map<String, Object> getPersonStats(String personId) {
        List<AttendanceRecord> recs = store.getRecordsByPerson(personId);
        int total = recs.size();
        long present = recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.PRESENT).count();
        long absent  = recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.ABSENT).count();
        long late    = recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.LATE).count();
        long excused = recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.EXCUSED).count();
        double rate  = total == 0 ? 0.0 : (present + late) * 100.0 / total;

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("Total Records", total);
        stats.put("Present", present);
        stats.put("Absent", absent);
        stats.put("Late", late);
        stats.put("Excused", excused);
        stats.put("Attendance Rate", String.format("%.1f%%", rate));
        return stats;
    }

    public Map<String, Long> getDailySummary(LocalDate date) {
        List<AttendanceRecord> recs = store.getRecordsByDate(date);
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("PRESENT", recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.PRESENT).count());
        summary.put("ABSENT",  recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.ABSENT).count());
        summary.put("LATE",    recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.LATE).count());
        summary.put("EXCUSED", recs.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.EXCUSED).count());
        return summary;
    }

    public List<AttendanceRecord> getTodayRecords() {
        return store.getRecordsByDate(LocalDate.now());
    }

    public List<AttendanceRecord> getRecordsByDate(LocalDate date) {
        return store.getRecordsByDate(date);
    }

    public List<AttendanceRecord> getRecordsByPerson(String personId) {
        return store.getRecordsByPerson(personId);
    }

    public List<AttendanceRecord> getAllRecords() {
        return new ArrayList<>(store.getAllRecords());
    }
}
