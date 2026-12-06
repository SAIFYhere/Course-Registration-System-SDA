import java.util.ArrayList;

// OCP: New validation rules can be added by creating a new class implementing this interface
public interface EnrollmentRule {
    String checkRule(Student student, Section targetSection, ArrayList<Registration> allRegistrations);
}