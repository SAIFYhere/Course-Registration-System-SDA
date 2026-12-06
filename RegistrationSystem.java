import java.util.ArrayList;

// Business Logic + CRUD Storage + Role Login Verification
public class RegistrationSystem {
    private ArrayList<Section> sections = new ArrayList<Section>();
    private ArrayList<Student> students = new ArrayList<Student>();
    private ArrayList<String> advisorIds = new ArrayList<String>();
    private ArrayList<String> registrarIds = new ArrayList<String>();
    private ArrayList<Registration> registrations = new ArrayList<Registration>();
    private ArrayList<EnrollmentRule> rules = new ArrayList<EnrollmentRule>();
    private int regCounter = 100;
    private String currentDate = "2026-12-06"; // Today's date (YYYY-MM-DD)

    public RegistrationSystem() {
        // Plug in OCP validation rules
        rules.add(new PrerequisiteRule());
        rules.add(new ClashRule());

        // Authorized university Advisor and Registrar IDs
        advisorIds.add("ADV-01");
        advisorIds.add("ADV-02");
        registrarIds.add("REG-01");
    }

    // --- ROLE AUTHENTICATION ---
    public Student authenticateStudent(String studentId) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getUserId().equalsIgnoreCase(studentId.trim())) {
                return students.get(i);
            }
        }
        return null; // Not found in university records
    }

    public boolean authenticateAdvisor(String advisorId) {
        for (int i = 0; i < advisorIds.size(); i++) {
            if (advisorIds.get(i).equalsIgnoreCase(advisorId.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean authenticateRegistrar(String registrarId) {
        for (int i = 0; i < registrarIds.size(); i++) {
            if (registrarIds.get(i).equalsIgnoreCase(registrarId.trim())) {
                return true;
            }
        }
        return false;
    }

    // --- STUDENT CRUD ---
    public boolean addStudent(Student newStudent) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getUserId().equalsIgnoreCase(newStudent.getUserId())) {
                return false; // Duplicate Student ID
            }
        }
        students.add(newStudent);
        return true;
    }

    public ArrayList<Student> getAllStudents() {
        return students;
    }

    public boolean deleteStudent(String studentId) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getUserId().equalsIgnoreCase(studentId)) {
                students.remove(i);
                return true;
            }
        }
        return false;
    }

    // --- SECTION CRUD 1: CREATE ---
    public boolean createSection(Section newSection) {
        if (findSectionById(newSection.getSectionId()) != null) {
            return false;
        }
        sections.add(newSection);
        return true;
    }

    // --- SECTION CRUD 2: READ ---
    public ArrayList<Section> getAllSections() {
        return sections;
    }

    public Section findSectionById(String sectionId) {
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getSectionId().equalsIgnoreCase(sectionId)) {
                return sections.get(i);
            }
        }
        return null;
    }

    // --- SECTION CRUD 3: UPDATE ---
    public boolean updateSection(String sectionId, String code, String title,
                                 String prereq, String slot, int newSeats, String deadline) {
        Section s = findSectionById(sectionId);
        if (s == null || newSeats < s.getEnrolledCount()) {
            return false;
        }
        s.setCourseCode(code);
        s.setCourseTitle(title);
        s.setPrerequisite(prereq);
        s.setTimeSlot(slot);
        s.setSeatLimit(newSeats);
        s.setDeadline(deadline);
        return true;
    }

    // --- SECTION CRUD 4: DELETE ---
    public boolean deleteSection(String sectionId) {
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getSectionId().equalsIgnoreCase(sectionId)) {
                sections.remove(i);
                return true;
            }
        }
        return false;
    }

    // --- STUDENT REGISTER ---
    public String registerStudent(Student student, String sectionId) {
        if (student == null) {
            return "Error: You must be logged in as a valid student.";
        }
        Section section = findSectionById(sectionId);
        if (section == null) {
            return "Error: Section not found.";
        }

        // Check registration window deadline
        if (currentDate.compareTo(section.getDeadline()) > 0) {
            return "Rejected: Registration window closed on " + section.getDeadline() + ".";
        }

        // Check if already registered or waitlisted
        for (int i = 0; i < registrations.size(); i++) {
            Registration r = registrations.get(i);
            if (r.getStudent() == student && r.getSection() == section
                    && !r.getStatus().equals("DROPPED")) {
                return "Rejected: Already registered or waitlisted in " + sectionId + ".";
            }
        }

        // Check all OCP rules (Prerequisites & Timetable Clash)
        for (int i = 0; i < rules.size(); i++) {
            String error = rules.get(i).checkRule(student, section, registrations);
            if (error != null) {
                return "Rejected: " + error;
            }
        }

        regCounter++;
        String regId = "REG-" + regCounter;

        if (section.reserveSeat()) {
            registrations.add(new Registration(regId, student, section, "REGISTERED"));
            return "Success: Registered in " + section.getCourseCode() + " (" + sectionId + ").";
        } else {
            section.addToWaitlist(student);
            registrations.add(new Registration(regId, student, section, "WAITLISTED"));
            return "Section Full: Added to Waiting List (Position #" + section.getWaitlistCount() + ").";
        }
    }

    // --- STUDENT DROP + AUTOMATIC WAITLIST PROMOTION ---
    public String dropCourse(Student student, String sectionId) {
        if (student == null) {
            return "Error: You must be logged in as a valid student.";
        }
        Section targetSection = findSectionById(sectionId);
        if (targetSection != null && currentDate.compareTo(targetSection.getDeadline()) > 0) {
            return "Rejected: Drop deadline (" + targetSection.getDeadline() + ") has passed.";
        }

        for (int i = 0; i < registrations.size(); i++) {
            Registration reg = registrations.get(i);
            if (reg.getStudent() == student
                    && reg.getSection().getSectionId().equalsIgnoreCase(sectionId)
                    && reg.getStatus().equals("REGISTERED")) {

                reg.setStatus("DROPPED");
                Section section = reg.getSection();
                section.releaseSeat();

                Student nextStudent = section.getNextWaitlistedStudent();
                if (nextStudent != null && section.reserveSeat()) {
                    for (int j = 0; j < registrations.size(); j++) {
                        Registration waitReg = registrations.get(j);
                        if (waitReg.getStudent() == nextStudent
                                && waitReg.getSection() == section
                                && waitReg.getStatus().equals("WAITLISTED")) {
                            waitReg.setStatus("REGISTERED");
                            break;
                        }
                    }
                    return "Dropped " + section.getCourseCode() + ". NOTIFICATION sent to "
                            + nextStudent.getName() + " (" + nextStudent.getEmail()
                            + "): Seat opened, you are now REGISTERED!";
                }
                return "Success: Dropped " + section.getCourseCode() + ".";
            }
        }
        return "Error: You are not registered in " + sectionId + ".";
    }

    // --- REGISTRATION SLIP TEXT ---
    public String getRegistrationSlip(Student student) {
        String slip = "=============================================\n";
        slip += "        COURSE REGISTRATION SLIP\n";
        slip += "=============================================\n";
        slip += "Student ID   : " + student.getUserId() + "\n";
        slip += "Name         : " + student.getName() + "\n";
        slip += "Email        : " + student.getEmail() + "\n";
        slip += "Study Plan   : " + student.getStudyPlanStatus() + "\n";
        slip += "Date Issued  : " + currentDate + "\n";
        slip += "---------------------------------------------\n";

        boolean found = false;
        for (int i = 0; i < registrations.size(); i++) {
            Registration r = registrations.get(i);
            if (r.getStudent() == student && !r.getStatus().equals("DROPPED")) {
                found = true;
                slip += r.getRegistrationId() + " | " + r.getSection().getCourseCode()
                        + " | " + r.getSection().getTimeSlot() + " | " + r.getStatus() + "\n";
            }
        }
        if (!found) {
            slip += "No active or waitlisted courses.\n";
        }
        slip += "=============================================";
        return slip;
    }
}