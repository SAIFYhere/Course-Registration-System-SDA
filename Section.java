import java.util.ArrayList;

// SRP: Responsible ONLY for section information, seat count, and waiting list
public class Section {
    private String sectionId;
    private String courseCode;
    private String courseTitle;
    private String prerequisite;
    private String timeSlot;
    private int seatLimit;
    private int enrolledCount;
    private String deadline; // Format: YYYY-MM-DD
    private ArrayList<Student> waitingList = new ArrayList<Student>();

    public Section(String sectionId, String courseCode, String courseTitle,
                   String prerequisite, String timeSlot, int seatLimit, String deadline) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.prerequisite = prerequisite;
        this.timeSlot = timeSlot;
        this.seatLimit = seatLimit;
        this.enrolledCount = 0;
        this.deadline = deadline;
    }

    public boolean reserveSeat() {
        if (enrolledCount < seatLimit) {
            enrolledCount++;
            return true;
        }
        return false;
    }

    public void releaseSeat() {
        if (enrolledCount > 0) {
            enrolledCount--;
        }
    }

    public void addToWaitlist(Student student) {
        for (int i = 0; i < waitingList.size(); i++) {
            if (waitingList.get(i) == student) {
                return;
            }
        }
        waitingList.add(student);
    }

    // First-In, First-Out (FIFO) removal from index 0
    public Student getNextWaitlistedStudent() {
        if (waitingList.size() > 0) {
            return waitingList.remove(0);
        }
        return null;
    }

    public int getWaitlistCount() {
        return waitingList.size();
    }

    // Getters and Setters
    public String getSectionId() { return sectionId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getPrerequisite() { return prerequisite; }
    public void setPrerequisite(String prerequisite) { this.prerequisite = prerequisite; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public int getSeatLimit() { return seatLimit; }
    public void setSeatLimit(int seatLimit) { this.seatLimit = seatLimit; }
    public int getEnrolledCount() { return enrolledCount; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
}