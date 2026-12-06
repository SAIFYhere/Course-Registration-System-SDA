import java.util.ArrayList;

public class Student extends User {
    private ArrayList<String> completedCourses = new ArrayList<String>();
    private String studyPlanStatus = "PENDING"; // PENDING, APPROVED, REJECTED

    public Student(String userId, String name, String email) {
        super(userId, name, email);
    }

    public void addCompletedCourse(String courseCode) {
        completedCourses.add(courseCode.toUpperCase());
    }

    public boolean hasCompleted(String courseCode) {
        if (courseCode == null || courseCode.equals("") || courseCode.equalsIgnoreCase("NONE")) {
            return true;
        }
        for (int i = 0; i < completedCourses.size(); i++) {
            if (completedCourses.get(i).equalsIgnoreCase(courseCode)) {
                return true;
            }
        }
        return false;
    }

    public String getStudyPlanStatus() { return studyPlanStatus; }
    public void setStudyPlanStatus(String status) { this.studyPlanStatus = status; }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    @Override
    public String toString() {
        return getUserId() + " - " + getName();
    }
}