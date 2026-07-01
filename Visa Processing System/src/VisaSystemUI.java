import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class VisaSystemUI extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/testdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "your_username";
    private static final String PASSWORD = "your_password";

    JTextField txtName, txtUser, txtUserLogin;
    JPasswordField txtPass, txtConfirm, txtPassLogin;

    public VisaSystemUI() {
        setTitle("eVISA INDIA");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        // --------- BACKGROUND IMAGE ---------
        ImageIcon bgImage = new ImageIcon("C:\\Users\\USER\\Desktop\\plane.jpg");
        JLabel bgLabel = new JLabel(bgImage);
        bgLabel.setBounds(0, 0, Toolkit.getDefaultToolkit().getScreenSize().width,
                Toolkit.getDefaultToolkit().getScreenSize().height);
        add(bgLabel);

        JLayeredPane layeredPane = getLayeredPane();

        // --------- TOP NAV BAR ---------
        JPanel navBar = new JPanel(null);
        navBar.setBackground(new Color(0, 0, 0, 180));
        navBar.setBounds(0, 0, Toolkit.getDefaultToolkit().getScreenSize().width, 60);

        JLabel lblLogo = new JLabel("VISA");
        lblLogo.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(20, 0, 150, 60);

        JLabel lblTitle = new JLabel("eVISA INDIA", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(Toolkit.getDefaultToolkit().getScreenSize().width / 2 - 150, 0, 300, 60);

        navBar.add(lblLogo);
        navBar.add(lblTitle);
        layeredPane.add(navBar, Integer.valueOf(2));

        // --------- LOGIN/REGISTER PANEL ---------
        int panelWidth = 500;
        int panelHeight = 450;
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds((screenWidth - panelWidth) / 2, (screenHeight - panelHeight) / 2, panelWidth, panelHeight);
        tabs.setOpaque(false);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 18));

        // Custom tab style
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? new Color(255, 255, 255, 220) : new Color(255, 255, 255, 180));
                g.fillRoundRect(x + 5, y + 5, w - 10, h - 10, 30, 30);
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}
        });

        // ---------------- LOGIN PANEL -----------------
        JPanel loginPanel = new RoundedPanel(25, new Color(255, 255, 255, 220));
        loginPanel.setLayout(null);

        JLabel lblLoginTitle = new JLabel("Login", SwingConstants.CENTER);
        lblLoginTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblLoginTitle.setForeground(Color.DARK_GRAY);
        lblLoginTitle.setBounds(150, 20, 200, 40);
        loginPanel.add(lblLoginTitle);

        JLabel lblUserLogin = new JLabel("Username:");
        lblUserLogin.setBounds(70, 100, 120, 30);
        lblUserLogin.setForeground(Color.DARK_GRAY);
        lblUserLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtUserLogin = new RoundedTextField(25);
        txtUserLogin.setBounds(200, 100, 250, 35);
        txtUserLogin.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel lblPassLogin = new JLabel("Password:");
        lblPassLogin.setBounds(70, 160, 120, 30);
        lblPassLogin.setForeground(Color.DARK_GRAY);
        lblPassLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtPassLogin = new RoundedPasswordField(25);
        txtPassLogin.setBounds(200, 160, 250, 35);
        txtPassLogin.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        RoundedButton btnLogin = new RoundedButton("Log In", new Color(0, 153, 255), Color.WHITE);
        btnLogin.setBounds(180, 230, 180, 45);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 20));

        loginPanel.add(lblUserLogin);
        loginPanel.add(txtUserLogin);
        loginPanel.add(lblPassLogin);
        loginPanel.add(txtPassLogin);
        loginPanel.add(btnLogin);

        // ---------------- REGISTER PANEL -----------------
        JPanel registerPanel = new RoundedPanel(25, new Color(255, 255, 255, 220));
        registerPanel.setLayout(null);

        JLabel lblRegisterTitle = new JLabel("Register", SwingConstants.CENTER);
        lblRegisterTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblRegisterTitle.setForeground(Color.DARK_GRAY);
        lblRegisterTitle.setBounds(150, 20, 200, 40);
        registerPanel.add(lblRegisterTitle);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(70, 80, 120, 30);
        lblName.setForeground(Color.DARK_GRAY);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtName = new RoundedTextField(25);
        txtName.setBounds(200, 80, 250, 35);
        txtName.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(70, 140, 120, 30);
        lblUser.setForeground(Color.DARK_GRAY);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtUser = new RoundedTextField(25);
        txtUser.setBounds(200, 140, 250, 35);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(70, 200, 120, 30);
        lblPass.setForeground(Color.DARK_GRAY);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtPass = new RoundedPasswordField(25);
        txtPass.setBounds(200, 200, 250, 35);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setBounds(70, 260, 150, 30);
        lblConfirm.setForeground(Color.DARK_GRAY);
        lblConfirm.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtConfirm = new RoundedPasswordField(25);
        txtConfirm.setBounds(200, 260, 250, 35);
        txtConfirm.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        RoundedButton btnSignUp = new RoundedButton("Sign Up", new Color(0, 120, 215), Color.WHITE);
        btnSignUp.setBounds(180, 330, 180, 45);
        btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 20));

        registerPanel.add(lblName);
        registerPanel.add(txtName);
        registerPanel.add(lblUser);
        registerPanel.add(txtUser);
        registerPanel.add(lblPass);
        registerPanel.add(txtPass);
        registerPanel.add(lblConfirm);
        registerPanel.add(txtConfirm);
        registerPanel.add(btnSignUp);

        tabs.addTab("Login", loginPanel);
        tabs.addTab("Register", registerPanel);
        layeredPane.add(tabs, Integer.valueOf(3));

        // ---------------- ACTIONS -----------------
        btnLogin.addActionListener(e -> {
            String userLogin = txtUserLogin.getText().trim();
            String passLogin = new String(txtPassLogin.getPassword()).trim();

            if (userLogin.equals("admin") && passLogin.equals("1234")) {
                new AdminDashboard(); // your existing admin dashboard
                dispose();
            } else {
                try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                     PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {

                    ps.setString(1, userLogin);
                    ps.setString(2, passLogin);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        new DashboardPage(); // your existing user dashboard
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid username or password!");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error!");
                }
            }
        });

        btnSignUp.addActionListener(e -> {
            String name = txtName.getText().trim();
            String username = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            String confirm = new String(txtConfirm.getPassword()).trim();

            if (name.isEmpty() || username.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(null, "All fields are required!");
                return;
            }
            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(null, "Passwords do not match!");
                return;
            }

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO users(name, username, password) VALUES (?, ?, ?)")) {

                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, pass);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(null, "Registration Successful!");
                tabs.setSelectedIndex(0);

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database error during registration!");
            }
        });

        setVisible(true);
    }

    // ---------------- ROUNDED COMPONENTS -----------------
    static class RoundedPanel extends JPanel {
        private Color backgroundColor;
        private int cornerRadius;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            cornerRadius = radius;
            backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        }
    }

    static class RoundedTextField extends JTextField {
        private int radius;
        public RoundedTextField(int radius) { super(); this.radius = radius; setOpaque(false); }
        protected void paintComponent(Graphics g) { g.setColor(getBackground()); g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); super.paintComponent(g); }
        protected void paintBorder(Graphics g) { g.setColor(Color.GRAY); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius); }
    }

    static class RoundedPasswordField extends JPasswordField {
        private int radius;
        public RoundedPasswordField(int radius) { super(); this.radius = radius; setOpaque(false); }
        protected void paintComponent(Graphics g) { g.setColor(getBackground()); g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); super.paintComponent(g); }
        protected void paintBorder(Graphics g) { g.setColor(Color.GRAY); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius); }
    }

    static class RoundedButton extends JButton {
        private Color bgColor;
        private int radius = 25;
        public RoundedButton(String text, Color bg, Color fg) { super(text); bgColor = bg; setContentAreaFilled(false); setFocusPainted(false); setForeground(fg); }
        protected void paintComponent(Graphics g) { Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(bgColor); g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); super.paintComponent(g); }
        protected void paintBorder(Graphics g) { g.setColor(bgColor.darker()); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VisaSystemUI::new);
    }
}