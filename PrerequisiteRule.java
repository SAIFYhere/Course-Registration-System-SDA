import java.util.ArrayList;

public class PrerequisiteRule implements EnrollmentRule {
    @Override
    public String checkRule(Student student, Section targetSection, ArrayList<Registration> allRegistrations) {
        String req = targetSection.getPrerequisite();
        if (!student.hasCompleted(req)) {
            return "Unmet Prerequisite! You must complete " + req + " first.";
        }
        return null; // null means passed
    }
}