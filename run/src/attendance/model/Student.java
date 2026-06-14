package attendance.model;

public class Student extends Person {
    private String studentId;
    private String grade;
    private String section;
    private String course;

    public Student(String id, String name, String email, String contact,
                   String studentId, String grade, String section, String course) {
        super(id, name, email, contact);
        this.studentId = studentId;
        this.grade = grade;
        this.section = section;
        this.course = course;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    @Override
    public String getRole() { return "STUDENT"; }
}
