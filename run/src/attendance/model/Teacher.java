package attendance.model;

public class Teacher extends Person {
    private String employeeId;
    private String department;
    private String subject;
    private String designation;

    public Teacher(String id, String name, String email, String contact,
                   String employeeId, String department, String subject, String designation) {
        super(id, name, email, contact);
        this.employeeId = employeeId;
        this.department = department;
        this.subject = subject;
        this.designation = designation;
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    @Override
    public String getRole() { return "TEACHER"; }
}
