import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;

// Visa model
class Visa {
    int id;
    String firstName, surname, applicantName, country, visaType, status, amount;
    String birthDate, gender, email, phone, passportId, issueDate;
    boolean parentConsent;
    String flight, boarding;

    public Visa(int id, String firstName, String surname, String applicantName, String country, String visaType,
                String status, String amount, String birthDate, String gender, String email, String phone,
                String passportId, String issueDate, boolean parentConsent, String flight, String boarding) {
        this.id = id;
        this.firstName = firstName;
        this.surname = surname;
        this.applicantName = applicantName;
        this.country = country;
        this.visaType = visaType;
        this.status = status;
        this.amount = amount;
        this.birthDate = birthDate;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.passportId = passportId;
        this.issueDate = issueDate;
        this.parentConsent = parentConsent;
        this.flight = flight;
        this.boarding = boarding;
    }

    @Override
    public String toString() {
        return firstName + " " + surname + " | " + country + " | " + visaType + " | " + amount +
                " | " + birthDate + " | " + gender + " | " + email + " | " + phone +
                " | " + passportId + " | " + issueDate + " | " + parentConsent +
                " | " + flight + " | " + boarding + " | " + status;
    }
}

// Dashboard
public class DashboardPage extends JFrame {

    private String loggedInUser;
    private String currentPassword;
    private ArrayList<Visa> appliedVisas = new ArrayList<>();

    private static final String URL = "jdbc:mysql://localhost:3306/testdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "your_username";
    private static final String PASSWORD = "your_password";
    public DashboardPage(String username, String password) {
        this.loggedInUser = username;
        this.currentPassword = password;
        initUI();
    }

    DashboardPage() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    private void initUI() {
        setTitle("VISA DASHBOARD");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;
        JLayeredPane layeredPane = getLayeredPane();

        // Background image
        ImageIcon bgIcon = new ImageIcon("C:\\Users\\USER\\Desktop\\app.jpg");
        Image bgImage = bgIcon.getImage().getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
        JLabel bgLabel = new JLabel(new ImageIcon(bgImage));
        bgLabel.setBounds(0, 0, screenWidth, screenHeight);
        layeredPane.add(bgLabel, Integer.valueOf(1));

        // Welcome
        JLabel lblWelcome = new JLabel("Welcome " + loggedInUser, SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI Black", Font.BOLD, 50));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setBounds(0, 30, screenWidth, 80);
        layeredPane.add(lblWelcome, Integer.valueOf(2));

        // Menu buttons
        int rightX = screenWidth - 270;
        int topY = 150;
        int buttonHeight = 60;
        int buttonGap = 20;
        String[] menuItems = {"Change Password", "Apply Visa", "View Applied Visa", "Pay Visa", "Extend Visa", "Pay Extended Visa", "Edit Visa"};

        for (int i = 0; i < menuItems.length; i++) {
            JButton btn = new JButton(menuItems[i]);
            btn.setBounds(rightX, topY + i * (buttonHeight + buttonGap), 220, buttonHeight);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(0, 0, 0, 200));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
            btn.setFocusPainted(false);
            final int index = i;
            btn.addActionListener(e -> handleMenuClick(menuItems[index]));
            layeredPane.add(btn, Integer.valueOf(3));
        }

        // Country shortcuts
        String[] countries = {"USA", "UK", "Canada", "Australia", "Germany", "France", "Italy", "Japan"};
        String[] amounts = {"$120", "$100", "$110", "$130", "$125", "$140", "$150", "$135"};

        JPanel countryContainer = new JPanel();
        countryContainer.setLayout(null);
        countryContainer.setBackground(new Color(0, 0, 0, 0));

        int panelWidth = 220;
        int panelHeight = 180;
        int gap = 20;

        for (int i = 0; i < countries.length; i++) {
            JPanel countryPanel = new JPanel(null);
            countryPanel.setBounds(0, i * (panelHeight + gap), panelWidth, panelHeight);
            countryPanel.setBackground(new Color(0, 0, 0, 180));
            countryPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

            JLabel lblCountry = new JLabel(countries[i], SwingConstants.CENTER);
            lblCountry.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblCountry.setForeground(Color.WHITE);
            lblCountry.setBounds(0, 20, panelWidth, 30);

            JLabel lblPlan = new JLabel("Payment: " + amounts[i], SwingConstants.CENTER);
            lblPlan.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblPlan.setForeground(Color.WHITE);
            lblPlan.setBounds(0, 70, panelWidth, 30);

            JButton btnApply = new JButton("Apply Visa");
            btnApply.setBounds(30, 120, 160, 30);
            btnApply.setBackground(new Color(0, 153, 102));
            btnApply.setForeground(Color.WHITE);
            btnApply.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btnApply.setFocusPainted(false);

            final String country = countries[i];
            final String amount = amounts[i];
            btnApply.addActionListener(e -> openVisaFormWithPrefill(country, amount));

            countryPanel.add(lblCountry);
            countryPanel.add(lblPlan);
            countryPanel.add(btnApply);

            countryContainer.add(countryPanel);
        }

        // **Scrollable fix**: set preferred size so JScrollPane works
        int containerHeight = countries.length * (panelHeight + gap);
        countryContainer.setPreferredSize(new Dimension(panelWidth, containerHeight));

        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(countryContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBounds(rightX - panelWidth - 20, topY, panelWidth + 10, 450);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        layeredPane.add(scrollPane, Integer.valueOf(2));

        // Logout
        JButton logoutButton = new JButton("Log Out");
        logoutButton.setBounds(screenWidth - 150, 30, 120, 40);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoutButton.setBackground(Color.RED);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> dispose());
        layeredPane.add(logoutButton, Integer.valueOf(3));

        setVisible(true);
    }

    private void handleMenuClick(String menu) {
        switch (menu) {
            case "Change Password": openChangePasswordForm(); break;
            case "Apply Visa": openVisaFormWithPrefill(null, null); break;
            case "View Applied Visa": openViewVisaForm(); break;
            case "Pay Visa": openPayVisaForm(); break;
            case "Extend Visa": openExtendVisaForm(); break;
            case "Pay Extended Visa": openPayExtendedVisaForm(); break;
            case "Edit Visa": openEditVisaForm(); break;
        }
    }

    private void openVisaFormWithPrefill(String countryPrefill, String amountPrefill) {
        this.setVisible(false);
        SwingUtilities.invokeLater(() -> new VisaApplicationForm(this, loggedInUser, countryPrefill, amountPrefill));
    }

   private void openChangePasswordForm() {
    JFrame frame = new JFrame("Change Password");
    frame.setSize(400, 250);
    frame.setLayout(null);
    frame.setLocationRelativeTo(this);

    JLabel lblOld = new JLabel("Old Password:");
    lblOld.setBounds(30,30,120,30);
    frame.add(lblOld);

    JPasswordField txtOld = new JPasswordField();
    txtOld.setBounds(160,30,180,30);
    frame.add(txtOld);

    JLabel lblNew = new JLabel("New Password:");
    lblNew.setBounds(30,80,120,30);
    frame.add(lblNew);

    JPasswordField txtNew = new JPasswordField();
    txtNew.setBounds(160,80,180,30);
    frame.add(txtNew);

    JButton btn = new JButton("Change");
    btn.setBounds(140,140,120,40);
    frame.add(btn);

    btn.addActionListener(e -> {
        String oldPass = new String(txtOld.getPassword());
        String newPass = new String(txtNew.getPassword());

        if (!oldPass.equals(currentPassword)) {
            JOptionPane.showMessageDialog(frame,"Old password incorrect!");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE users SET password=? WHERE username=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newPass);
            ps.setString(2, loggedInUser);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                currentPassword = newPass;  // update current session password
                JOptionPane.showMessageDialog(frame,"Password changed successfully!");
                frame.dispose();
            } else {
                JOptionPane.showMessageDialog(frame,"Password change failed!");
            }
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame,"Error: " + ex.getMessage());
        }
    });

    frame.setVisible(true);
}


    private void openViewVisaForm() {
        refreshAppliedVisas();
        JFrame frame = new JFrame("View Applied Visas");
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(this);
        JTextArea area = new JTextArea();
        area.setEditable(false);
        if (appliedVisas.isEmpty()) area.setText("No visas applied yet.");
        else appliedVisas.forEach(v -> area.append(v + "\n"));
        frame.add(new JScrollPane(area));
        frame.setVisible(true);
    }

    private void openPayVisaForm() {
        refreshAppliedVisas();
        JFrame frame = new JFrame("Pay Visa");
        frame.setSize(400,250);
        frame.setLayout(null);
        frame.setLocationRelativeTo(this);

        JLabel lbl = new JLabel("Select visa to pay:");
        lbl.setBounds(30,30,200,30);
        frame.add(lbl);

        JComboBox<Visa> cmb = new JComboBox<>();
        for (Visa v : appliedVisas) {
            if (!v.status.equals("Paid")) cmb.addItem(v);
        }
        cmb.setBounds(30,70,300,30);
        frame.add(cmb);

        JButton btnPay = new JButton("Pay Now");
        btnPay.setBounds(130,130,120,40);
        frame.add(btnPay);
        btnPay.addActionListener(e -> {
            Visa selected = (Visa)cmb.getSelectedItem();
            if (selected == null) return;
            updateVisaStatus(selected.id, "Paid");
            JOptionPane.showMessageDialog(frame,"Payment done for: " + selected.applicantName);
            frame.dispose();
        });

        frame.setVisible(true);
    }

    private void openExtendVisaForm() {
        refreshAppliedVisas();
        JFrame frame = new JFrame("Extend Visa");
        frame.setSize(400,250);
        frame.setLayout(null);
        frame.setLocationRelativeTo(this);

        JLabel lbl = new JLabel("Select visa to extend:");
        lbl.setBounds(30,30,200,30);
        frame.add(lbl);

        JComboBox<Visa> cmb = new JComboBox<>();
        for (Visa v : appliedVisas) {
            if (!v.status.equals("Extended")) cmb.addItem(v);
        }
        cmb.setBounds(30,70,300,30);
        frame.add(cmb);

        JButton btn = new JButton("Extend");
        btn.setBounds(130,130,120,40);
        frame.add(btn);
        btn.addActionListener(e -> {
            Visa selected = (Visa)cmb.getSelectedItem();
            if (selected == null) return;
            updateVisaStatus(selected.id, "Extended");
            JOptionPane.showMessageDialog(frame,"Visa Extended: " + selected.applicantName);
            frame.dispose();
        });

        frame.setVisible(true);
    }

    private void openPayExtendedVisaForm() {
        refreshAppliedVisas();
        JFrame frame = new JFrame("Pay Extended Visa");
        frame.setSize(400,250);
        frame.setLayout(null);
        frame.setLocationRelativeTo(this);

        JLabel lbl = new JLabel("Select extended visa to pay:");
        lbl.setBounds(30,30,250,30);
        frame.add(lbl);

        JComboBox<Visa> cmb = new JComboBox<>();
        for (Visa v : appliedVisas) {
            if (v.status.equals("Extended")) cmb.addItem(v);
        }
        cmb.setBounds(30,70,300,30);
        frame.add(cmb);

        JButton btnPay = new JButton("Pay");
        btnPay.setBounds(130,130,120,40);
        frame.add(btnPay);
        btnPay.addActionListener(e -> {
            Visa selected = (Visa)cmb.getSelectedItem();
            if (selected == null) return;
            updateVisaStatus(selected.id, "Paid Extended");
            JOptionPane.showMessageDialog(frame,"Extended Visa Payment done: " + selected.applicantName);
            frame.dispose();
        });

        frame.setVisible(true);
    }

    private void openEditVisaForm() {
        refreshAppliedVisas();
        if (appliedVisas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No visas available to edit.");
            return;
        }

        JFrame frame = new JFrame("Edit Visa");
        frame.setSize(600, 700);
        frame.setLayout(null);
        frame.setLocationRelativeTo(this);

        JLabel lblSelect = new JLabel("Select visa to edit:");
        lblSelect.setBounds(30, 30, 200, 30);
        frame.add(lblSelect);

        JComboBox<Visa> cmbVisas = new JComboBox<>();
        appliedVisas.forEach(cmbVisas::addItem);
        cmbVisas.setBounds(30, 70, 520, 30);
        frame.add(cmbVisas);

        JButton btnLoad = new JButton("Load Visa");
        btnLoad.setBounds(230, 120, 120, 40);
        frame.add(btnLoad);

        btnLoad.addActionListener(e -> {
            Visa selected = (Visa)cmbVisas.getSelectedItem();
            if (selected == null) return;

            int y = 180;

            JLabel lblFirstName = new JLabel("First Name:");
            lblFirstName.setBounds(50, y, 120, 30);
            frame.add(lblFirstName);
            JTextField txtFirstName = new JTextField(selected.firstName);
            txtFirstName.setBounds(180, y, 200, 30);
            frame.add(txtFirstName);
            y += 40;

            JLabel lblSurname = new JLabel("Surname:");
            lblSurname.setBounds(50, y, 120, 30);
            frame.add(lblSurname);
            JTextField txtSurname = new JTextField(selected.surname);
            txtSurname.setBounds(180, y, 200, 30);
            frame.add(txtSurname);
            y += 40;

            JLabel lblApplicantName = new JLabel("Applicant Name:");
            lblApplicantName.setBounds(50, y, 120, 30);
            frame.add(lblApplicantName);
            JTextField txtApplicantName = new JTextField(selected.applicantName);
            txtApplicantName.setBounds(180, y, 200, 30);
            frame.add(txtApplicantName);
            y += 40;

            JLabel lblCountry = new JLabel("Country:");
            lblCountry.setBounds(50, y, 120, 30);
            frame.add(lblCountry);
            JTextField txtCountry = new JTextField(selected.country);
            txtCountry.setBounds(180, y, 200, 30);
            frame.add(txtCountry);
            y += 40;

            JLabel lblVisaType = new JLabel("Visa Type:");
            lblVisaType.setBounds(50, y, 120, 30);
            frame.add(lblVisaType);
            JTextField txtVisaType = new JTextField(selected.visaType);
            txtVisaType.setBounds(180, y, 200, 30);
            frame.add(txtVisaType);
            y += 40;

            JLabel lblAmount = new JLabel("Amount:");
            lblAmount.setBounds(50, y, 120, 30);
            frame.add(lblAmount);
            JTextField txtAmount = new JTextField(selected.amount);
            txtAmount.setBounds(180, y, 200, 30);
            frame.add(txtAmount);
            y += 40;

            JLabel lblEmail = new JLabel("Email:");
            lblEmail.setBounds(50, y, 120, 30);
            frame.add(lblEmail);
            JTextField txtEmail = new JTextField(selected.email);
            txtEmail.setBounds(180, y, 200, 30);
            frame.add(txtEmail);
            y += 40;

            JLabel lblPhone = new JLabel("Phone:");
            lblPhone.setBounds(50, y, 120, 30);
            frame.add(lblPhone);
            JTextField txtPhone = new JTextField(selected.phone);
            txtPhone.setBounds(180, y, 200, 30);
            frame.add(txtPhone);
            y += 40;

            JLabel lblPassport = new JLabel("Passport ID:");
            lblPassport.setBounds(50, y, 120, 30);
            frame.add(lblPassport);
            JTextField txtPassport = new JTextField(selected.passportId);
            txtPassport.setBounds(180, y, 200, 30);
            frame.add(txtPassport);
            y += 40;

            JLabel lblFlight = new JLabel("Flight:");
            lblFlight.setBounds(50, y, 120, 30);
            frame.add(lblFlight);
            JTextField txtFlight = new JTextField(selected.flight);
            txtFlight.setBounds(180, y, 200, 30);
            frame.add(txtFlight);
            y += 40;

            JLabel lblBoarding = new JLabel("Boarding:");
            lblBoarding.setBounds(50, y, 120, 30);
            frame.add(lblBoarding);
            JTextField txtBoarding = new JTextField(selected.boarding);
            txtBoarding.setBounds(180, y, 200, 30);
            frame.add(txtBoarding);
            y += 50;

            JButton btnSave = new JButton("Save Changes");
            btnSave.setBounds(200, y, 180, 40);
            frame.add(btnSave);

            btnSave.addActionListener(ev -> {
                try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                    String sql = "UPDATE applications SET first_name=?, surname=?, applicant_name=?, country=?, visa_type=?," +
                            " amount=?, email=?, phone=?, passport_id=?, flight=?, boarding=? WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, txtFirstName.getText());
                    ps.setString(2, txtSurname.getText());
                    ps.setString(3, txtApplicantName.getText());
                    ps.setString(4, txtCountry.getText());
                    ps.setString(5, txtVisaType.getText());
                    ps.setString(6, txtAmount.getText());
                    ps.setString(7, txtEmail.getText());
                    ps.setString(8, txtPhone.getText());
                    ps.setString(9, txtPassport.getText());
                    ps.setString(10, txtFlight.getText());
                    ps.setString(11, txtBoarding.getText());
                    ps.setInt(12, selected.id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(frame,"Visa details updated successfully!");
                    refreshAppliedVisas();
                    frame.dispose();
                } catch(Exception ex){ ex.printStackTrace(); }
            });

            frame.repaint();
            frame.revalidate();
        });

        frame.setVisible(true);
    }


    private void updateVisaStatus(int id, String newStatus) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement ps = conn.prepareStatement("UPDATE applications SET status=? WHERE id=?");
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception ex) { ex.printStackTrace(); }
        refreshAppliedVisas();
    }

    private void updateVisaFlightBoarding(int id, String flight, String boarding) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement ps = conn.prepareStatement("UPDATE applications SET flight=?, boarding=? WHERE id=?");
            ps.setString(1, flight);
            ps.setString(2, boarding);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (Exception ex) { ex.printStackTrace(); }
        refreshAppliedVisas();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardPage("Sneha", "admin"));
    }

    private void refreshAppliedVisas() {
        appliedVisas.clear(); // Clear old data
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM applications");
            while (rs.next()) {
                Visa visa = new Visa(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("surname"),
                        rs.getString("applicant_name"),
                        rs.getString("country"),
                        rs.getString("visa_type"),
                        rs.getString("status"),
                        rs.getString("amount"),
                        rs.getString("birth_date"),
                        rs.getString("gender"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("passport_id"),
                        rs.getString("issue_date"),
                        rs.getBoolean("parent_consent"),
                        rs.getString("flight"),
                        rs.getString("boarding")
                );
                appliedVisas.add(visa);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
