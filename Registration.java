public class Registration {
    private String registrationId;
    private Student student;
    private Section section;
    private String status; // "REGISTERED", "WAITLISTED", or "DROPPED"

    public Registration(String registrationId, Student student, Section section, String status) {
        this.registrationId = registrationId;
        this.student = student;
        this.section = section;
        this.status = status;
    }

    public String getRegistrationId() { return registrationId; }
    public Student getStudent() { return student; }
    public Section getSection() { return section; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}