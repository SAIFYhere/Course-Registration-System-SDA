import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.util.ArrayList;

public class CourseRegistrationApp extends JFrame {
    private RegistrationSystem system = new RegistrationSystem();
    private DefaultTableModel tableModel;
    private JTable sectionTable;
    private JTabbedPane tabs;

    // Top Role Login Controls
    private JComboBox<String> cmbRole = new JComboBox<String>(new String[]{"Student", "Advisor", "Registrar"});
    private JTextField txtLoginId = new JTextField("25P-0690", 10);
    private JLabel lblActiveUser = new JLabel("Status: Not Logged In");
    private Student loggedInStudent = null;
    private String loggedInRole = "NONE";

    // Registrar CRUD text fields (Sections & Subjects)
    private JTextField txtId = new JTextField(7);
    private JTextField txtCode = new JTextField(7);
    private JTextField txtTitle = new JTextField(13);
    private JTextField txtPrereq = new JTextField("NONE", 7);
    private JTextField txtSlot = new JTextField("Mon-Wed 09:00", 12);
    private JTextField txtSeats = new JTextField("2", 4);
    private JTextField txtDeadline = new JTextField("2026-12-30", 9);

    // Add New Student text fields (Tab 4)
    private JTextField txtStuId = new JTextField(8);
    private JTextField txtStuName = new JTextField(12);
    private JTextField txtStuEmail = new JTextField(14);
    private JTextField txtStuCompleted = new JTextField("CS1002", 12);

    // Student & Advisor controls
    private JLabel lblLoggedStudent = new JLabel("Logged-in Student: None");
    private JComboBox<Student> cmbAdvisorStudent = new JComboBox<Student>();
    private JLabel lblPlanStatus = new JLabel("Study Plan Status: PENDING");
    private JTextArea txtOutput = new JTextArea(6, 50);

    public CourseRegistrationApp() {
        setTitle("Online Course Registration System - Scenario 1");
        setSize(960, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        loadSampleData();

        // --- TOP BAR: ROLE SELECTOR & ID LOGIN ---
        add(createLoginBar(), BorderLayout.NORTH);

        // --- CENTER: COURSE CATALOGUE TABLE (READ) ---
        String[] columns = {"Section ID", "Code", "Title", "Prereq", "Time Slot", "Enrolled/Limit", "Waitlist", "Deadline"};
        tableModel = new DefaultTableModel(columns, 0);
        sectionTable = new JTable(tableModel);
        sectionTable.setRowHeight(24);
        add(new JScrollPane(sectionTable), BorderLayout.CENTER);

        sectionTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = sectionTable.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtCode.setText(tableModel.getValueAt(row, 1).toString());
                    txtTitle.setText(tableModel.getValueAt(row, 2).toString());
                    txtPrereq.setText(tableModel.getValueAt(row, 3).toString());
                    txtSlot.setText(tableModel.getValueAt(row, 4).toString());
                    String seatText = tableModel.getValueAt(row, 5).toString();
                    txtSeats.setText(seatText.split("/")[1]);
                    txtDeadline.setText(tableModel.getValueAt(row, 7).toString());
                }
            }
        });

        // --- BOTTOM: ROLE-RESTRICTED TABS ---
        tabs = new JTabbedPane();
        tabs.addTab("1. Registrar (Sections CRUD)", createRegistrarPanel());
        tabs.addTab("2. Student (Register / Drop)", createStudentPanel());
        tabs.addTab("3. Advisor (Approve Plan)", createAdvisorPanel());
        tabs.addTab("4. Registrar (Manage Students)", createManageStudentsPanel());
        add(tabs, BorderLayout.SOUTH);

        // Lock all tabs initially until valid login
        applyRolePermissions();
        refreshTable();
        refreshStudentDropdowns();
    }

    private JPanel createLoginBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(BorderFactory.createTitledBorder("Role-Based Login (Student IDs: 25P-0690, 25P-0712 | Advisor: ADV-01 | Registrar: REG-01)"));

        JButton btnLogin = new JButton("Login");
        JButton btnLogout = new JButton("Logout");

        // Auto-fill hint ID when role dropdown changes
        cmbRole.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selected = cmbRole.getSelectedItem().toString();
                if (selected.equals("Student")) txtLoginId.setText("25P-0690");
                else if (selected.equals("Advisor")) txtLoginId.setText("ADV-01");
                else if (selected.equals("Registrar")) txtLoginId.setText("REG-01");
            }
        });

        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        btnLogout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loggedInStudent = null;
                loggedInRole = "NONE";
                lblActiveUser.setText("Status: Logged Out");
                lblLoggedStudent.setText("Logged-in Student: None");
                applyRolePermissions();
            }
        });

        bar.add(new JLabel("Select Role:"));
        bar.add(cmbRole);
        bar.add(new JLabel("User ID:"));
        bar.add(txtLoginId);
        bar.add(btnLogin);
        bar.add(btnLogout);
        bar.add(lblActiveUser);
        return bar;
    }

    private void handleLogin() {
        String selectedRole = cmbRole.getSelectedItem().toString();
        String enteredId = txtLoginId.getText().trim();

        if (enteredId.equals("")) {
            JOptionPane.showMessageDialog(this, "Please enter a User ID to login.");
            return;
        }

        if (selectedRole.equals("Student")) {
            Student st = system.authenticateStudent(enteredId);
            if (st == null) {
                JOptionPane.showMessageDialog(this,
                        "Access Denied! Student ID '" + enteredId + "' is not registered in the university.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loggedInStudent = st;
            loggedInRole = "Student";
            lblActiveUser.setText("Logged in as STUDENT: " + st.getName() + " (" + st.getUserId() + ")");
            lblLoggedStudent.setText("Active Student: " + st.getUserId() + " - " + st.getName());
            applyRolePermissions();
            tabs.setSelectedIndex(1); // Open Student Tab

        } else if (selectedRole.equals("Advisor")) {
            if (!system.authenticateAdvisor(enteredId)) {
                JOptionPane.showMessageDialog(this,
                        "Access Denied! '" + enteredId + "' is not a valid Advisor ID. Students cannot access Advisor tools.",
                        "Unauthorized Role", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loggedInStudent = null;
            loggedInRole = "Advisor";
            lblActiveUser.setText("Logged in as ADVISOR (" + enteredId.toUpperCase() + ")");
            applyRolePermissions();
            tabs.setSelectedIndex(2); // Open Advisor Tab

        } else if (selectedRole.equals("Registrar")) {
            if (!system.authenticateRegistrar(enteredId)) {
                JOptionPane.showMessageDialog(this,
                        "Access Denied! '" + enteredId + "' is not a valid Registrar ID. Students cannot access Registrar tools.",
                        "Unauthorized Role", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loggedInStudent = null;
            loggedInRole = "Registrar";
            lblActiveUser.setText("Logged in as REGISTRAR (" + enteredId.toUpperCase() + ")");
            applyRolePermissions();
            tabs.setSelectedIndex(0); // Open Registrar Tab
        }
    }

    // Locks all unauthorized tabs so a Student can NEVER open Advisor or Registrar tabs
    private void applyRolePermissions() {
        boolean isRegistrar = loggedInRole.equals("Registrar");
        boolean isStudent = loggedInRole.equals("Student");
        boolean isAdvisor = loggedInRole.equals("Advisor");

        tabs.setEnabledAt(0, isRegistrar); // Tab 1: Registrar Sections CRUD
        tabs.setEnabledAt(1, isStudent);   // Tab 2: Student Register / Drop
        tabs.setEnabledAt(2, isAdvisor);   // Tab 3: Advisor Approve Plan
        tabs.setEnabledAt(3, isRegistrar); // Tab 4: Registrar Manage Students
    }

    // --- TAB 1: REGISTRAR (CREATE, READ, UPDATE, DELETE SECTIONS & SUBJECTS) ---
    private JPanel createRegistrarPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 4, 4));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Section ID:")); row1.add(txtId);
        row1.add(new JLabel("Subject Code:")); row1.add(txtCode);
        row1.add(new JLabel("Subject Title:")); row1.add(txtTitle);
        row1.add(new JLabel("Prereq:")); row1.add(txtPrereq);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Time Slot:")); row2.add(txtSlot);
        row2.add(new JLabel("Seat Limit:")); row2.add(txtSeats);
        row2.add(new JLabel("Deadline (YYYY-MM-DD):")); row2.add(txtDeadline);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCreate = new JButton("Create Section");
        JButton btnUpdate = new JButton("Update Section");
        JButton btnDelete = new JButton("Delete Section");

        btnCreate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                createSectionAction();
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateSectionAction();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteSectionAction();
            }
        });

        row3.add(btnCreate);
        row3.add(btnUpdate);
        row3.add(btnDelete);

        panel.add(row1);
        panel.add(row2);
        panel.add(row3);
        return panel;
    }

    // --- TAB 2: STUDENT REGISTER / DROP / DOWNLOAD SLIP ---
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(lblLoggedStudent);

        JButton btnRegister = new JButton("Register in Selected");
        JButton btnDrop = new JButton("Drop Selected");
        JButton btnSlip = new JButton("Download Registration Slip");

        btnRegister.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (loggedInStudent == null) {
                    JOptionPane.showMessageDialog(null, "Please login as a valid Student first.");
                    return;
                }
                int row = sectionTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(null, "Please select a section row in the table first.");
                    return;
                }
                String secId = tableModel.getValueAt(row, 0).toString();
                String msg = system.registerStudent(loggedInStudent, secId);
                txtOutput.append("[" + loggedInStudent.getName() + "] " + msg + "\n");
                refreshTable();
            }
        });

        btnDrop.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (loggedInStudent == null) {
                    JOptionPane.showMessageDialog(null, "Please login as a valid Student first.");
                    return;
                }
                int row = sectionTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(null, "Please select a section row in the table first.");
                    return;
                }
                String secId = tableModel.getValueAt(row, 0).toString();
                String msg = system.dropCourse(loggedInStudent, secId);
                txtOutput.append("[" + loggedInStudent.getName() + "] " + msg + "\n");
                refreshTable();
            }
        });

        btnSlip.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (loggedInStudent == null) {
                    JOptionPane.showMessageDialog(null, "Please login as a valid Student first.");
                    return;
                }
                String slip = system.getRegistrationSlip(loggedInStudent);
                String fileName = "RegistrationSlip_" + loggedInStudent.getUserId() + ".txt";
                try {
                    FileWriter fw = new FileWriter(fileName);
                    fw.write(slip);
                    fw.close();
                    JOptionPane.showMessageDialog(null, slip + "\n\nSaved to file: " + fileName,
                            "Registration Slip Downloaded", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, slip, "Registration Slip", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        top.add(btnRegister);
        top.add(btnDrop);
        top.add(btnSlip);

        txtOutput.setEditable(false);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtOutput), BorderLayout.CENTER);
        return panel;
    }

    // --- TAB 3: ADVISOR APPROVE STUDY PLAN ---
    private JPanel createAdvisorPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 20));
        panel.add(new JLabel("Select Student:"));
        panel.add(cmbAdvisorStudent);

        JButton btnApprove = new JButton("Approve Study Plan");
        JButton btnReject = new JButton("Reject Study Plan");

        btnApprove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Student st = (Student) cmbAdvisorStudent.getSelectedItem();
                if (st == null) return;
                st.setStudyPlanStatus("APPROVED");
                lblPlanStatus.setText("Study Plan Status: APPROVED");
                JOptionPane.showMessageDialog(null, "Study Plan Approved for " + st.getName());
            }
        });

        btnReject.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Student st = (Student) cmbAdvisorStudent.getSelectedItem();
                if (st == null) return;
                st.setStudyPlanStatus("REJECTED");
                lblPlanStatus.setText("Study Plan Status: REJECTED");
                JOptionPane.showMessageDialog(null, "Study Plan Rejected for " + st.getName());
            }
        });

        panel.add(btnApprove);
        panel.add(btnReject);
        panel.add(lblPlanStatus);
        return panel;
    }

    // --- TAB 4: REGISTRAR MANAGES STUDENTS ---
    private JPanel createManageStudentsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 4, 4));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Student ID:")); row1.add(txtStuId);
        row1.add(new JLabel("Full Name:")); row1.add(txtStuName);
        row1.add(new JLabel("Email:")); row1.add(txtStuEmail);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Completed Courses (comma-separated, e.g. CS1002,CS2001):"));
        row2.add(txtStuCompleted);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAddStudent = new JButton("Add New Student");
        JButton btnRemoveStudent = new JButton("Remove Student (by ID)");

        btnAddStudent.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStudentAction();
            }
        });

        btnRemoveStudent.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = txtStuId.getText().trim();
                if (system.deleteStudent(id)) {
                    refreshStudentDropdowns();
                    JOptionPane.showMessageDialog(null, "Student " + id + " removed!");
                } else {
                    JOptionPane.showMessageDialog(null, "Student ID not found.");
                }
            }
        });

        row3.add(btnAddStudent);
        row3.add(btnRemoveStudent);

        panel.add(row1);
        panel.add(row2);
        panel.add(row3);
        return panel;
    }

    private void addStudentAction() {
        String id = txtStuId.getText().trim();
        String name = txtStuName.getText().trim();
        String email = txtStuEmail.getText().trim();
        String completed = txtStuCompleted.getText().trim();

        if (id.equals("") || name.equals("") || email.equals("")) {
            JOptionPane.showMessageDialog(this, "Student ID, Name, and Email are required!");
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!");
            return;
        }

        Student st = new Student(id, name, email);
        if (!completed.equals("")) {
            String[] courses = completed.split(",");
            for (int i = 0; i < courses.length; i++) {
                if (!courses[i].trim().equals("")) {
                    st.addCompletedCourse(courses[i].trim());
                }
            }
        }

        if (!system.addStudent(st)) {
            JOptionPane.showMessageDialog(this, "Student ID already exists!");
            return;
        }

        refreshStudentDropdowns();
        txtStuId.setText("");
        txtStuName.setText("");
        txtStuEmail.setText("");
        JOptionPane.showMessageDialog(this, "Student " + name + " (" + id + ") added! They can now log in using ID " + id + ".");
    }

    private void refreshStudentDropdowns() {
        cmbAdvisorStudent.removeAllItems();
        ArrayList<Student> list = system.getAllStudents();
        for (int i = 0; i < list.size(); i++) {
            cmbAdvisorStudent.addItem(list.get(i));
        }
    }

    // --- BASIC DATE VALIDATION (Rejects impossible dates like 45 February / 2026-02-45) ---
    private boolean isValidDate(String dateStr) {
        String[] parts = dateStr.split("-");
        if (parts.length != 3) return false;

        try {
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            if (year < 2024 || year > 2035) return false;
            if (month < 1 || month > 12) return false;

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
                daysInMonth[1] = 29;
            }

            if (day < 1 || day > daysInMonth[month - 1]) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean validateForm() {
        if (txtId.getText().trim().equals("") || txtCode.getText().trim().equals("")
                || txtTitle.getText().trim().equals("") || txtSlot.getText().trim().equals("")) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!");
            return false;
        }

        try {
            int seats = Integer.parseInt(txtSeats.getText().trim());
            if (seats <= 0) {
                JOptionPane.showMessageDialog(this, "Seat limit must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Seat limit must be a valid number.");
            return false;
        }

        if (!isValidDate(txtDeadline.getText().trim())) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Date! Enter a real date in YYYY-MM-DD format (e.g., 2026-02-45 is invalid).");
            return false;
        }
        return true;
    }

    private void createSectionAction() {
        if (!validateForm()) return;

        String id = txtId.getText().trim().toUpperCase();
        String code = txtCode.getText().trim().toUpperCase();
        String title = txtTitle.getText().trim();
        String prereq = txtPrereq.getText().trim().toUpperCase();
        if (prereq.equals("")) prereq = "NONE";
        String slot = txtSlot.getText().trim();
        int seats = Integer.parseInt(txtSeats.getText().trim());
        String deadline = txtDeadline.getText().trim();

        Section s = new Section(id, code, title, prereq, slot, seats, deadline);
        if (!system.createSection(s)) {
            JOptionPane.showMessageDialog(this, "Section ID already exists!");
            return;
        }
        refreshTable();
        JOptionPane.showMessageDialog(this, "Section Created!");
    }

    private void updateSectionAction() {
        if (!validateForm()) return;

        String id = txtId.getText().trim().toUpperCase();
        String code = txtCode.getText().trim().toUpperCase();
        String title = txtTitle.getText().trim();
        String prereq = txtPrereq.getText().trim().toUpperCase();
        if (prereq.equals("")) prereq = "NONE";
        String slot = txtSlot.getText().trim();
        int seats = Integer.parseInt(txtSeats.getText().trim());
        String deadline = txtDeadline.getText().trim();

        if (!system.updateSection(id, code, title, prereq, slot, seats, deadline)) {
            JOptionPane.showMessageDialog(this, "Update failed! Check Section ID or Seat Limit.");
            return;
        }
        refreshTable();
        JOptionPane.showMessageDialog(this, "Section Updated!");
    }

    private void deleteSectionAction() {
        String id = txtId.getText().trim().toUpperCase();
        if (system.deleteSection(id)) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Section Deleted!");
        } else {
            JOptionPane.showMessageDialog(this, "Section ID not found.");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        ArrayList<Section> list = system.getAllSections();
        for (int i = 0; i < list.size(); i++) {
            Section s = list.get(i);
            Object[] row = {
                s.getSectionId(),
                s.getCourseCode(),
                s.getCourseTitle(),
                s.getPrerequisite(),
                s.getTimeSlot(),
                s.getEnrolledCount() + "/" + s.getSeatLimit(),
                s.getWaitlistCount(),
                s.getDeadline()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSampleData() {
        system.createSection(new Section("SEC-01", "CS2001", "Data Structures", "CS1002", "Mon-Wed 09:00", 1, "2026-12-30"));
        system.createSection(new Section("SEC-02", "CS3001", "Software Design", "CS2001", "Tue-Thu 11:00", 2, "2026-12-30"));
        system.createSection(new Section("SEC-03", "CS2005", "Database Systems", "CS1002", "Mon-Wed 09:00", 2, "2026-12-30"));

        Student s1 = new Student("25P-0690", "Saifullah", "saifullah@nu.edu.pk");
        s1.addCompletedCourse("CS1002");

        Student s2 = new Student("25P-0712", "Ali Khan", "ali@nu.edu.pk");
        s2.addCompletedCourse("CS1002");
        s2.addCompletedCourse("CS2001");

        system.addStudent(s1);
        system.addStudent(s2);
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "2");
        CourseRegistrationApp app = new CourseRegistrationApp();
        app.setVisible(true);
    }
}