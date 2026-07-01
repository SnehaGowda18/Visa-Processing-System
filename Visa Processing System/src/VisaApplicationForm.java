import java.awt.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;

public class VisaApplicationForm extends JFrame {

    private DashboardPage dashboard;  // reference to dashboard
    private String loggedInUser;
    private JTextField txtAmount;
    private JTextField txtBoardingTime;
    private JComboBox<String> cmbFlights;

    // MySQL connection info
    private static final String URL = "jdbc:mysql://localhost:3306/testdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
     private static final String USER = "your_username";
     private static final String PASSWORD = "your_password";

    public VisaApplicationForm(DashboardPage dashboard, String loggedInUser, String countryPrefill, String amountPrefill) {
        this.dashboard = dashboard;
        this.loggedInUser = loggedInUser;

        setTitle("Visa Application Form");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);

        initUI(countryPrefill, amountPrefill);
    }

    private void initUI(String countryPrefill, String amountPrefill) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        JPanel backgroundPanel = new JPanel() {
            Image bgImage = new ImageIcon("C:\\Users\\USER\\Desktop\\flightt.jpg").getImage();
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bgImage, 0, 0, screenWidth, screenHeight, this);
            }
        };
        backgroundPanel.setBounds(0, 0, screenWidth, screenHeight);
        backgroundPanel.setLayout(null);
        add(backgroundPanel);

        JLabel lblTitle = new JLabel("Visa Application Form", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(Color.BLACK);
        lblTitle.setBounds(0, 20, screenWidth, 60);
        backgroundPanel.add(lblTitle);

        JPanel formPanel = new JPanel(null);
        formPanel.setBounds(100, 120, screenWidth - 200, screenHeight - 200);
        formPanel.setBackground(new Color(0, 0, 0, 180));
        formPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        backgroundPanel.add(formPanel);

        int labelX = 50, labelWidth = 200;
        int fieldX = 300, fieldWidth = 300;
        int y = 30, height = 40, gap = 70;

        JLabel lblFirstName = new JLabel("First Name:");
        lblFirstName.setForeground(Color.WHITE);
        lblFirstName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblFirstName.setBounds(labelX, y, labelWidth, height);
        JTextField txtFirstName = new JTextField(loggedInUser != null ? loggedInUser : "");
        txtFirstName.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblFirstName);
        formPanel.add(txtFirstName);

        y += gap;
        JLabel lblSurname = new JLabel("Surname:");
        lblSurname.setForeground(Color.WHITE);
        lblSurname.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblSurname.setBounds(labelX, y, labelWidth, height);
        JTextField txtSurname = new JTextField();
        txtSurname.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblSurname);
        formPanel.add(txtSurname);

        y += gap;
        JLabel lblBirthDate = new JLabel("Birth Date:");
        lblBirthDate.setForeground(Color.WHITE);
        lblBirthDate.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBirthDate.setBounds(labelX, y, labelWidth, height);
        JTextField txtBirthDate = new JTextField("dd/mm/yyyy");
        txtBirthDate.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblBirthDate);
        formPanel.add(txtBirthDate);

        y += gap;
        JLabel lblGender = new JLabel("Gender:");
        lblGender.setForeground(Color.WHITE);
        lblGender.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGender.setBounds(labelX, y, labelWidth, height);
        JComboBox<String> cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbGender.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblGender);
        formPanel.add(cmbGender);

        y += gap;
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setForeground(Color.WHITE);
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblEmail.setBounds(labelX, y, labelWidth, height);
        JTextField txtEmail = new JTextField();
        txtEmail.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblEmail);
        formPanel.add(txtEmail);

        y += gap;
        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setForeground(Color.WHITE);
        lblPhone.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblPhone.setBounds(labelX, y, labelWidth, height);
        JTextField txtPhone = new JTextField();
        txtPhone.setBounds(fieldX, y, fieldWidth, height);
        formPanel.add(lblPhone);
        formPanel.add(txtPhone);

        int rightLabelX = 700, rightFieldX = 900;
        int rightY = 30;

        JLabel lblCountry = new JLabel("Country:");
        lblCountry.setForeground(Color.WHITE);
        lblCountry.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblCountry.setBounds(rightLabelX, rightY, labelWidth, height);
        JComboBox<String> cmbCountry = new JComboBox<>();
        for (String code : Locale.getISOCountries()) {
            cmbCountry.addItem(new Locale("", code).getDisplayCountry());
        }
        cmbCountry.setBounds(rightFieldX, rightY, fieldWidth, height);
        formPanel.add(lblCountry);
        formPanel.add(cmbCountry);

        rightY += gap;
        JLabel lblVisaType = new JLabel("Visa Type:");
        lblVisaType.setForeground(Color.WHITE);
        lblVisaType.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblVisaType.setBounds(rightLabelX, rightY, labelWidth, height);
        JComboBox<String> cmbVisaType = new JComboBox<>(new String[]{"Tourist", "Business", "Student"});
        cmbVisaType.setBounds(rightFieldX, rightY, fieldWidth, height);
        formPanel.add(lblVisaType);
        formPanel.add(cmbVisaType);

        rightY += gap;
        JLabel lblPassport = new JLabel("Passport ID:");
        lblPassport.setForeground(Color.WHITE);
        lblPassport.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblPassport.setBounds(rightLabelX, rightY, labelWidth, height);
        JTextField txtPassport = new JTextField();
        txtPassport.setBounds(rightFieldX, rightY, fieldWidth, height);
        formPanel.add(lblPassport);
        formPanel.add(txtPassport);

        rightY += gap;
        JLabel lblIssueDate = new JLabel("Issue Date:");
        lblIssueDate.setForeground(Color.WHITE);
        lblIssueDate.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblIssueDate.setBounds(rightLabelX, rightY, labelWidth, height);
        JTextField txtIssueDate = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        txtIssueDate.setBounds(rightFieldX, rightY, fieldWidth, height);
        txtIssueDate.setEditable(false);
        formPanel.add(lblIssueDate);
        formPanel.add(txtIssueDate);

        rightY += gap;
        JLabel lblAmount = new JLabel("Amount:");
        lblAmount.setForeground(Color.WHITE);
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblAmount.setBounds(rightLabelX, rightY, labelWidth, height);
        txtAmount = new JTextField();
        txtAmount.setBounds(rightFieldX, rightY, fieldWidth, height);
        txtAmount.setEditable(false);
        if (amountPrefill != null) txtAmount.setText(amountPrefill);
        formPanel.add(lblAmount);
        formPanel.add(txtAmount);

        rightY += gap;
        JLabel lblFlight = new JLabel("Available Flights:");
        lblFlight.setForeground(Color.WHITE);
        lblFlight.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblFlight.setBounds(rightLabelX, rightY, labelWidth, height);
        cmbFlights = new JComboBox<>();
        cmbFlights.setBounds(rightFieldX, rightY, fieldWidth, height);
        formPanel.add(lblFlight);
        formPanel.add(cmbFlights);

        rightY += gap;
        JLabel lblBoarding = new JLabel("Boarding Date & Time:");
        lblBoarding.setForeground(Color.WHITE);
        lblBoarding.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBoarding.setBounds(rightLabelX, rightY, labelWidth + 100, height);
        txtBoardingTime = new JTextField();
        txtBoardingTime.setBounds(rightFieldX, rightY, fieldWidth, height);
        txtBoardingTime.setEditable(false);
        formPanel.add(lblBoarding);
        formPanel.add(txtBoardingTime);

        cmbCountry.addActionListener(ev -> fillFlightsAndAmount(cmbCountry));
        cmbFlights.addActionListener(ev -> fillBoardingTime(cmbCountry, cmbFlights));
        if (countryPrefill != null) cmbCountry.setSelectedItem(countryPrefill);

        rightY += gap + 10;
        JCheckBox chkParentConsent = new JCheckBox("Parent Consent");
        chkParentConsent.setBounds(rightFieldX, rightY, 250, 40);
        chkParentConsent.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formPanel.add(chkParentConsent);

        rightY += gap + 20;
        JButton btnSubmit = new JButton("Submit");
        btnSubmit.setBounds(rightFieldX, rightY, 250, 50);
        btnSubmit.setBackground(Color.RED);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 20));
        formPanel.add(btnSubmit);

        // NEW: Submit action saves to DB and returns to dashboard
        btnSubmit.addActionListener(e -> submitApplication(txtFirstName, txtSurname, txtBirthDate, cmbGender, txtEmail, txtPhone, cmbCountry, cmbVisaType, txtPassport, txtIssueDate, txtAmount, cmbFlights, txtBoardingTime, chkParentConsent));

        setVisible(true);
    }

    private void fillFlightsAndAmount(JComboBox<String> cmbCountry) {
        String country = (String) cmbCountry.getSelectedItem();
        txtAmount.setText("$" + (100 + Math.abs(country.hashCode()) % 150));
        cmbFlights.removeAllItems();
        final String[] airlines = {"Air India", "Emirates", "Qatar Airways", "Lufthansa", "Singapore Airlines"};
        Random r = new Random(country.hashCode());
        for (int i = 0; i < 3; i++) {
            String airline = airlines[Math.abs(r.nextInt()) % airlines.length];
            int flightNum = 100 + Math.abs(r.nextInt()) % 900;
            cmbFlights.addItem(airline + " " + flightNum);
        }
        fillBoardingTime(cmbCountry, cmbFlights);
    }

    private void fillBoardingTime(JComboBox<String> cmbCountry, JComboBox<String> cmbFlights) {
        String country = (String) cmbCountry.getSelectedItem();
        String flight = (String) cmbFlights.getSelectedItem();
        if (country != null && flight != null) {
            Random r2 = new Random((country + flight).hashCode());
            int daysToAdd = 1 + Math.abs(r2.nextInt()) % 120;
            LocalDate date = LocalDate.of(2025,10,1).plusDays(daysToAdd);
            int hour = 5 + Math.abs(r2.nextInt()) % 18;
            int minute = (Math.abs(r2.nextInt()) % 2 == 0) ? 0 : 30;
            txtBoardingTime.setText(date.atTime(hour, minute).format(DateTimeFormatter.ofPattern("dd MMM yyyy – hh:mm a")));
        }
    }

    private void submitApplication(JTextField txtFirstName, JTextField txtSurname, JTextField txtBirthDate, JComboBox<String> cmbGender,
                                   JTextField txtEmail, JTextField txtPhone, JComboBox<String> cmbCountry, JComboBox<String> cmbVisaType,
                                   JTextField txtPassport, JTextField txtIssueDate, JTextField txtAmount, JComboBox<String> cmbFlights,
                                   JTextField txtBoardingTime, JCheckBox chkParentConsent) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            // 🔹 Added age validation
            String birthDateInput = txtBirthDate.getText().trim();
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate birthDate = LocalDate.parse(birthDateInput, formatter);
                int age = Period.between(birthDate, LocalDate.now()).getYears();
                if (age < 18 && !chkParentConsent.isSelected()) {
                    JOptionPane.showMessageDialog(null, "Parent consent required for applicants under 18 years old!");
                    return; // Stop submission
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Please enter a valid birth date in dd/MM/yyyy format.");
                return;
            }

            String sql = "INSERT INTO applications (first_name, surname, applicant_name, country, visa_type, status, amount, birth_date, gender, email, phone, passport_id, issue_date, parent_consent, flight, boarding) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            String firstName = txtFirstName.getText().trim();
            String surname = txtSurname.getText().trim();
            String applicantName = firstName + " " + surname;
            String country = (String) cmbCountry.getSelectedItem();
            String visaType = (String) cmbVisaType.getSelectedItem();
            String status = "Applied";
            String amount = txtAmount.getText().trim();
            String birthDate = txtBirthDate.getText().trim();
            String gender = (String) cmbGender.getSelectedItem();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String passportId = txtPassport.getText().trim();
            String issueDate = txtIssueDate.getText().trim();
            boolean parentConsent = chkParentConsent.isSelected();
            String flight = (String) cmbFlights.getSelectedItem();
            String boarding = txtBoardingTime.getText().trim();

            ps.setString(1, firstName);
            ps.setString(2, surname);
            ps.setString(3, applicantName);
            ps.setString(4, country);
            ps.setString(5, visaType);
            ps.setString(6, status);
            ps.setString(7, amount);
            ps.setString(8, birthDate);
            ps.setString(9, gender);
            ps.setString(10, email);
            ps.setString(11, phone);
            ps.setString(12, passportId);
            ps.setString(13, issueDate);
            ps.setBoolean(14, parentConsent);
            ps.setString(15, flight);
            ps.setString(16, boarding);

            int inserted = ps.executeUpdate();
            if (inserted > 0) {
                JOptionPane.showMessageDialog(null, "Application Submitted Successfully!\nFlight: " + flight + "\nBoarding: " + boarding);
                this.dispose();
                if (dashboard != null) dashboard.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, "Submission failed. Try again.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
        }
    }

    // Standalone main method for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VisaApplicationForm(null, "Sneha", "India", "$120"));
    }
}
