import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard extends JFrame {

    private int totalApplications = 0;
    private int approved = 0, pending = 0, rejected = 0, onHold = 0;
    private Object[][] recentData = {};

    // DB settings - keep same as your project
    private String DB_URL = "jdbc:mysql://localhost:3306/testdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "your_username";
    private static final String PASSWORD = "your_password";

    // New officer field and label
    private String officerName = "Officer";
    private JLabel lblOfficer;

    // Constructor that accepts officer name
    public AdminDashboard(String officerName) {
        this.officerName = (officerName == null || officerName.isEmpty()) ? "Officer" : officerName;
        setTitle("Admin Dashboard - Officer: " + this.officerName);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // load DB values
        loadDashboardData();

        // prepare UI
        initUI();
    }

    // Default constructor uses generic officer label
    public AdminDashboard() {
        this("Officer");
    }

    // Initialize UI separated from constructor for clarity
    private void initUI() {
        // Background Panel
        BackgroundPanel bgPanel = new BackgroundPanel("C:\\Users\\USER\\Desktop\\admin.jpg");
        bgPanel.setLayout(new GridBagLayout());
        setContentPane(bgPanel);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;

        // Top Officer Label (full width)
        lblOfficer = new JLabel("Officer: " + officerName, SwingConstants.CENTER);
        lblOfficer.setFont(new Font("Segoe UI Black", Font.BOLD, 32));
        lblOfficer.setForeground(Color.WHITE);
        lblOfficer.setPreferredSize(new Dimension(1000, 60));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1; gbc.weighty = 0.05;
        bgPanel.add(lblOfficer, gbc);

        // Add Cards
        JPanel totalCard = createTotalApplicationsCard();
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.6; gbc.weighty = 0.45;
        bgPanel.add(totalCard, gbc);

        JPanel statusCard = createStatusCard(); // pie chart and legend
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.4; gbc.weighty = 0.45;
        bgPanel.add(statusCard, gbc);

        JPanel recentCard = createRecentActivityCard();
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.6; gbc.weighty = 0.45;
        bgPanel.add(recentCard, gbc);

        JPanel workloadCard = createWorkloadCard();
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.4; gbc.weighty = 0.45;
        bgPanel.add(workloadCard, gbc);

        pack();
        setVisible(true);
    }

    // Load dashboard data from DB
    private void loadDashboardData() {
        List<Object[]> dataList = new ArrayList<>();
        totalApplications = 0;
        approved = pending = rejected = onHold = 0;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement st = conn.createStatement()) {

            // Total
            ResultSet rsTotal = st.executeQuery("SELECT COUNT(*) FROM applications");
            if (rsTotal.next()) totalApplications = rsTotal.getInt(1);

            // Status counts
            ResultSet rsStatus = st.executeQuery("SELECT status, COUNT(*) FROM applications GROUP BY status");
            while (rsStatus.next()) {
                String status = rsStatus.getString(1);
                int count = rsStatus.getInt(2);
                if (status == null) continue;
                switch (status.toLowerCase()) {
                    case "approved": approved = count; break;
                    case "pending": pending = count; break;
                    case "rejected": rejected = count; break;
                    case "on hold": onHold = count; break;
                    default: break;
                }
            }

            // Recent activity (applicant name, last_updated, officer if exists)
            // If your table doesn't have officer stored, you can use the passed officerName as default.
            String recentQuery = "SELECT CONCAT(first_name,' ',surname) AS applicant_name, " +
                                 "COALESCE(last_updated, '') AS last_updated, " +
                                 "COALESCE(officer_name, ?) AS officer " +
                                 "FROM applications " +
                                 "ORDER BY last_updated DESC LIMIT 6";

            try (PreparedStatement ps = conn.prepareStatement(recentQuery)) {
                ps.setString(1, officerName);
                ResultSet rsRecent = ps.executeQuery();
                while (rsRecent.next()) {
                    dataList.add(new Object[]{
                            rsRecent.getString("applicant_name"),
                            rsRecent.getString("last_updated"),
                            rsRecent.getString("officer")
                    });
                }
            }

            recentData = dataList.toArray(new Object[0][]);

        } catch (SQLException e) {
            e.printStackTrace();
            // safe default values already set; recentData stays empty if error
        }
    }

    // Background panel helper class
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel(String path) {
            try {
                backgroundImage = new ImageIcon(path).getImage();
            } catch (Exception e) {
                backgroundImage = null;
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.setColor(new Color(32,34,37));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    // Create "Total Applications" card
    private JPanel createTotalApplicationsCard() {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 153, 255), 0, getHeight(), new Color(0, 102, 204));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(900, 300));

        JLabel lblTitle = new JLabel("Total Applications");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI Black", Font.BOLD, 36));
        lblTitle.setBounds(20, 20, 700, 50);

        JLabel lblNumber = new JLabel(String.valueOf(totalApplications));
        lblNumber.setForeground(Color.YELLOW);
        lblNumber.setFont(new Font("Segoe UI Black", Font.BOLD, 80));
        lblNumber.setBounds(20, 90, 300, 100);

        JLabel lblDesc = new JLabel("Applications registered in the system.");
        lblDesc.setForeground(Color.LIGHT_GRAY);
        lblDesc.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        lblDesc.setBounds(20, 200, 600, 30);

        panel.add(lblTitle);
        panel.add(lblNumber);
        panel.add(lblDesc);

        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showApplications("all");
            }
        });

        return panel;
    }

    // Create status card with pie chart and legend (single method – no duplicates)
    private JPanel createStatusCard() {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // Draw a larger clearer pie chart
                int pieX = 40, pieY = 30, pieSize = Math.min(getWidth(), getHeight()) - 140;
                if (pieSize < 120) pieSize = 120;

                int total = approved + pending + rejected + onHold;
                if (total == 0) total = 1;

                double a = approved / (double) total;
                double b = pending / (double) total;
                double c = rejected / (double) total;
                double d = onHold / (double) total;

                int start = 0;
                // Approved - blue
                int arc = (int) Math.round(a * 360);
                g.setColor(Color.BLUE);
                g.fillArc(pieX, pieY, pieSize, pieSize, start, arc);
                start += arc;

                // Pending - green
                arc = (int) Math.round(b * 360);
                g.setColor(Color.GREEN);
                g.fillArc(pieX, pieY, pieSize, pieSize, start, arc);
                start += arc;

                // Rejected - red
                arc = (int) Math.round(c * 360);
                g.setColor(Color.RED);
                g.fillArc(pieX, pieY, pieSize, pieSize, start, arc);
                start += arc;

                // On Hold - orange
                arc = (int) Math.round(d * 360);
                g.setColor(Color.ORANGE);
                g.fillArc(pieX, pieY, pieSize, pieSize, start, arc);

                // Draw white border around pie
                g.setColor(Color.WHITE);
                ((Graphics2D) g).setStroke(new BasicStroke(3f));
                g.drawOval(pieX, pieY, pieSize, pieSize);

            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(500, 300));

        JLabel lblTitle = new JLabel("Applications by Status");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI Black", Font.BOLD, 30));
        lblTitle.setBounds(20, 10, 400, 40);
        panel.add(lblTitle);

        // Legend (placed to the right/below the pie)
        JLabel lblLegend = new JLabel();
        lblLegend.setText(String.format(
                "<html><body style='color:white;font-family:Segoe UI;'>" +
                        "<div style='font-size:14pt;'><span style='color:blue;'>■ Approved %d</span> &nbsp;&nbsp;" +
                        "<span style='color:green;'>■ Pending %d</span></div>" +
                        "<div style='font-size:14pt; margin-top:8px;'><span style='color:red;'>■ Rejected %d</span> &nbsp;&nbsp;" +
                        "<span style='color:orange;'>■ On Hold %d</span></div>" +
                        "</body></html>", approved, pending, rejected, onHold));
        lblLegend.setBounds(310, 60, 300, 100);
        panel.add(lblLegend);

        // Make panel clickable to show approved filtered
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showApplications("approved");
            }
        });

        return panel;
    }

    // Recent activity card with table
    private JPanel createRecentActivityCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel lblTitle = new JLabel("Recent Activity", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI Black", Font.BOLD, 32));
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Applicant Name", "Last Updated", "Officer"};
        DefaultTableModel model = new DefaultTableModel(recentData, columns);
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        table.setRowHeight(30);

        // Improve table appearance
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // Placeholder workload card
    private JPanel createWorkloadCard() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        JLabel lbl = new JLabel("<html><div style='color:white;font-size:18pt;'>Workload & Actions</div></html>");
        lbl.setBounds(20, 20, 400, 30);
        panel.add(lbl);

        JButton btnShowAll = new JButton("Show All Applications");
        btnShowAll.setBounds(20, 80, 220, 40);
        btnShowAll.addActionListener(e -> showApplications("all"));
        panel.add(btnShowAll);

        JButton btnDeleteAll = new JButton("Delete All Applicants (Danger!)");
        btnDeleteAll.setBounds(20, 140, 300, 40);
        btnDeleteAll.setForeground(Color.WHITE);
        btnDeleteAll.setBackground(Color.RED);
        btnDeleteAll.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to DELETE ALL applications? This action cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                deleteAllApplications();
                loadDashboardData();
                // refresh UI
                getContentPane().removeAll();
                initUI();
                revalidate();
                repaint();
            }
        });
        panel.add(btnDeleteAll);

        return panel;
    }

    // Delete all applications (used by admin)
    private void deleteAllApplications() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM applications");
            JOptionPane.showMessageDialog(this, "All applications deleted.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting applications: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Show applications in a dialog with actions
    private void showApplications(String statusFilter) {
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM applications")) {

            while (rs.next()) {
                String status = rs.getString("status");
                if (status == null) status = "pending";
                String statusLower = status.toLowerCase();
                if (statusFilter.equals("all") || statusLower.equals(statusFilter)) {
                    list.add(new Object[]{
                            rs.getString("first_name"),
                            rs.getString("surname"),
                            rs.getString("birth_date"),
                            rs.getString("gender"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("country"),
                            rs.getString("visa_type"),
                            rs.getString("passport_id"),
                            rs.getString("issue_date"),
                            rs.getBoolean("parent_consent"),
                            status
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] columns = {"First Name", "Surname", "Birth Date", "Gender", "Email", "Phone", "Country", "Visa Type", "Passport ID", "Issue Date", "Parent Consent", "Status"};
        DefaultTableModel model = new DefaultTableModel(list.toArray(new Object[0][]), columns);
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setRowHeight(28);

        // Column width tuning
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] colWidths = {120, 120, 100, 80, 180, 120, 120, 100, 120, 100, 100, 100};
        for (int i = 0; i < Math.min(colWidths.length, table.getColumnCount()); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1200, 600));

        // Action buttons panel
        JButton btnApprove = new JButton("Approve");
        JButton btnReject = new JButton("Reject");
        JButton btnPending = new JButton("Pending");
        JPanel btnPanel = new JPanel();
        btnPanel.add(btnApprove);
        btnPanel.add(btnReject);
        btnPanel.add(btnPending);

        btnApprove.addActionListener(e -> updateStatus(table, "approved"));
        btnReject.addActionListener(e -> updateStatus(table, "rejected"));
        btnPending.addActionListener(e -> updateStatus(table, "pending"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Applications - " + statusFilter, JOptionPane.PLAIN_MESSAGE);
    }

    // Update selected application status (find by id would be better; here we update by first+surname)
    private void updateStatus(JTable table, String newStatus) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }
        String firstName = table.getValueAt(row, 0).toString();
        String surname = table.getValueAt(row, 1).toString();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement("UPDATE applications SET status=?, last_updated=CURRENT_TIMESTAMP, officer_name=? WHERE first_name=? AND surname=?")) {
            ps.setString(1, newStatus);
            ps.setString(2, officerName); // set the officer who updated
            ps.setString(3, firstName);
            ps.setString(4, surname);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                table.setValueAt(newStatus, row, 11);
                JOptionPane.showMessageDialog(this, "Status updated to " + newStatus);
                loadDashboardData(); // refresh counts
                // refresh top cards visually (rebuild UI)
                getContentPane().removeAll();
                initUI();
                revalidate();
                repaint();
            } else {
                JOptionPane.showMessageDialog(this, "Update failed. No matching row found in DB.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Main — pass officer name to constructor to display
    public static void main(String[] args) {
        // example: pass "Sneha" as officer name
        SwingUtilities.invokeLater(() -> new AdminDashboard("Sneha"));
    }
}
