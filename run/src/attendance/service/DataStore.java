package attendance.service;

import attendance.model.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static DataStore instance;

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Teacher> teachers = new LinkedHashMap<>();
    private final List<AttendanceRecord> records = new ArrayList<>();
    private final AtomicInteger recordCounter = new AtomicInteger(1000);

    private DataStore() {
        loadSampleData();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private void loadSampleData() {
        // Sample Students
        addStudent(new Student("S001", "Maria Santos", "maria@school.edu", "09171234567",
                "2024-0001", "Grade 10", "10-A", "Science"));
        addStudent(new Student("S002", "Juan dela Cruz", "juan@school.edu", "09182345678",
                "2024-0002", "Grade 10", "10-A", "Science"));
        addStudent(new Student("S003", "Ana Reyes", "ana@school.edu", "09193456789",
                "2024-0003", "Grade 11", "11-B", "STEM"));
        addStudent(new Student("S004", "Carlo Mendoza", "carlo@school.edu", "09204567890",
                "2024-0004", "Grade 11", "11-B", "STEM"));
        addStudent(new Student("S005", "Liza Garcia", "liza@school.edu", "09215678901",
                "2024-0005", "Grade 12", "12-C", "ABM"));

        // Sample Teachers
        addTeacher(new Teacher("T001", "Dr. Roberto Lim", "roberto@school.edu", "09221234567",
                "EMP-001", "Science", "Physics", "Professor"));
        addTeacher(new Teacher("T002", "Mrs. Elena Cruz", "elena@school.edu", "09232345678",
                "EMP-002", "Mathematics", "Calculus", "Associate Professor"));
        addTeacher(new Teacher("T003", "Mr. Jose Bautista", "jose@school.edu", "09243456789",
                "EMP-003", "English", "Literature", "Instructor"));

        // Sample attendance records (last 3 days)
        LocalDate today = LocalDate.now();
        String[] studentIds = {"S001", "S002", "S003", "S004", "S005"};
        String[] teacherIds = {"T001", "T002", "T003"};
        AttendanceRecord.Status[] statuses = {
            AttendanceRecord.Status.PRESENT,
            AttendanceRecord.Status.PRESENT,
            AttendanceRecord.Status.LATE,
            AttendanceRecord.Status.PRESENT,
            AttendanceRecord.Status.ABSENT
        };

        for (int d = 2; d >= 0; d--) {
            LocalDate date = today.minusDays(d);
            for (int i = 0; i < studentIds.length; i++) {
                Student s = students.get(studentIds[i]);
                if (s == null) continue;
                AttendanceRecord.Status st = statuses[i % statuses.length];
                LocalTime timeIn = st == AttendanceRecord.Status.LATE
                        ? LocalTime.of(8, 30) : LocalTime.of(7, 50);
                AttendanceRecord rec = new AttendanceRecord(
                        "REC-" + recordCounter.getAndIncrement(),
                        s.getId(), s.getName(), "STUDENT", date, timeIn, st, "");
                if (st != AttendanceRecord.Status.ABSENT) {
                    rec.setTimeOut(LocalTime.of(17, 0));
                }
                records.add(rec);
            }
            for (String tid : teacherIds) {
                Teacher t = teachers.get(tid);
                if (t == null) continue;
                LocalTime timeIn = LocalTime.of(7, 30);
                AttendanceRecord rec = new AttendanceRecord(
                        "REC-" + recordCounter.getAndIncrement(),
                        t.getId(), t.getName(), "TEACHER", date, timeIn,
                        AttendanceRecord.Status.PRESENT, "");
                rec.setTimeOut(LocalTime.of(17, 30));
                records.add(rec);
            }
        }
    }

    // ---------- Students ----------
    public void addStudent(Student s) { students.put(s.getId(), s); }
    public void removeStudent(String id) { students.remove(id); }
    public Student getStudent(String id) { return students.get(id); }
    public Collection<Student> getAllStudents() { return students.values(); }
    public boolean studentExists(String id) { return students.containsKey(id); }

    // ---------- Teachers ----------
    public void addTeacher(Teacher t) { teachers.put(t.getId(), t); }
    public void removeTeacher(String id) { teachers.remove(id); }
    public Teacher getTeacher(String id) { return teachers.get(id); }
    public Collection<Teacher> getAllTeachers() { return teachers.values(); }
    public boolean teacherExists(String id) { return teachers.containsKey(id); }

    // ---------- Attendance ----------
    public void addRecord(AttendanceRecord r) { records.add(r); }
    public List<AttendanceRecord> getAllRecords() { return Collections.unmodifiableList(records); }

    public List<AttendanceRecord> getRecordsByPerson(String personId) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord r : records)
            if (r.getPersonId().equals(personId)) result.add(r);
        return result;
    }

    public List<AttendanceRecord> getRecordsByDate(LocalDate date) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord r : records)
            if (r.getDate().equals(date)) result.add(r);
        return result;
    }

    public List<AttendanceRecord> getRecordsByRole(String role) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord r : records)
            if (r.getPersonRole().equalsIgnoreCase(role)) result.add(r);
        return result;
    }

    public Optional<AttendanceRecord> getTodayRecord(String personId) {
        LocalDate today = LocalDate.now();
        return records.stream()
                .filter(r -> r.getPersonId().equals(personId) && r.getDate().equals(today))
                .findFirst();
    }

    public String generateRecordId() {
        return "REC-" + recordCounter.getAndIncrement();
    }
}
