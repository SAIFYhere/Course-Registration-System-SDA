import java.util.ArrayList;

public class ClashRule implements EnrollmentRule {
    @Override
    public String checkRule(Student student, Section targetSection, ArrayList<Registration> allRegistrations) {
        for (int i = 0; i < allRegistrations.size(); i++) {
            Registration reg = allRegistrations.get(i);
            if (reg.getStudent() == student && reg.getStatus().equals("REGISTERED")) {
                if (reg.getSection().getTimeSlot().equalsIgnoreCase(targetSection.getTimeSlot())) {
                    return "Timetable Clash with " + reg.getSection().getCourseCode()
                            + " (" + targetSection.getTimeSlot() + ")";
                }
            }
        }
        return null; // null means no clash
    }
}