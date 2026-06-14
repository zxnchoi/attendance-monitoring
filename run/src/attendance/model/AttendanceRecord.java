package attendance.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AttendanceRecord {
    public enum Status { PRESENT, ABSENT, LATE, EXCUSED }

    private String recordId;
    private String personId;
    private String personName;
    private String personRole;
    private LocalDate date;
    private LocalTime timeIn;
    private LocalTime timeOut;
    private Status status;
    private String remarks;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public AttendanceRecord(String recordId, String personId, String personName,
                            String personRole, LocalDate date, LocalTime timeIn,
                            Status status, String remarks) {
        this.recordId = recordId;
        this.personId = personId;
        this.personName = personName;
        this.personRole = personRole;
        this.date = date;
        this.timeIn = timeIn;
        this.status = status;
        this.remarks = remarks;
        this.timeOut = null;
    }

    public String getRecordId() { return recordId; }
    public String getPersonId() { return personId; }
    public String getPersonName() { return personName; }
    public String getPersonRole() { return personRole; }
    public LocalDate getDate() { return date; }
    public LocalTime getTimeIn() { return timeIn; }
    public LocalTime getTimeOut() { return timeOut; }
    public Status getStatus() { return status; }
    public String getRemarks() { return remarks; }

    public void setTimeOut(LocalTime timeOut) { this.timeOut = timeOut; }
    public void setStatus(Status status) { this.status = status; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getFormattedDate() { return date.format(DATE_FMT); }
    public String getFormattedTimeIn() { return timeIn != null ? timeIn.format(TIME_FMT) : "N/A"; }
    public String getFormattedTimeOut() { return timeOut != null ? timeOut.format(TIME_FMT) : "N/A"; }

    public String getStatusDisplay() {
        switch (status) {
            case PRESENT: return "✔ Present";
            case ABSENT:  return "✘ Absent";
            case LATE:    return "⚠ Late";
            case EXCUSED: return "⊘ Excused";
            default:      return status.name();
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | In: %s | Out: %s | %s",
                recordId, personName, personRole,
                getFormattedDate(), getFormattedTimeIn(), getFormattedTimeOut(),
                getStatusDisplay());
    }
}
