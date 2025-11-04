import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ApplicationForm extends JFrame {
    private JTable table;
    private JComboBox<String> cmbApplicant;
    private JTextField txtDate;
    private DefaultTableModel model;
    private JButton btnSearch, btnReload;

    // Dark Mode Color Palette
    private static final Color PRIMARY_COLOR = new Color(129, 140, 248);
    private static final Color BACKGROUND_COLOR = new Color(17, 24, 39);
    private static final Color PANEL_COLOR = new Color(31, 41, 55);
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private static final Color SECONDARY_COLOR = new Color(168, 85, 247);
    private static final Color DANGER_COLOR = new Color(248, 113, 113);
    private static final Color TEXT_COLOR = new Color(243, 244, 246);
    private static final Color BORDER_COLOR = new Color(55, 65, 81);

    // Database connection info
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/samplesql";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    public ApplicationForm() {
        setTitle("Applicant Management System");
        setSize(1050, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(10, 10));

        // LEFT LABEL PANEL
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(BACKGROUND_COLOR);
        JLabel lblTitle = new JLabel("Applicant Display", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(PRIMARY_COLOR);
        leftPanel.add(lblTitle, BorderLayout.CENTER);

        // TOP FILTER PANEL
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        filterPanel.setBackground(BACKGROUND_COLOR);

        // Applicant ComboBox
        JLabel lblApplicant = new JLabel("Applicant:");
        lblApplicant.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblApplicant.setForeground(TEXT_COLOR);
        filterPanel.add(lblApplicant);

        cmbApplicant = new JComboBox<>();
        cmbApplicant.addItem("-- Select Applicant --");
        cmbApplicant.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbApplicant.setBackground(PANEL_COLOR);
        cmbApplicant.setForeground(TEXT_COLOR);
        cmbApplicant.setPreferredSize(new Dimension(150, 28));
        filterPanel.add(cmbApplicant);

        // Date Display Field - Label adjusted for clarity
        JLabel lblDate = new JLabel("Latest Date:");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(TEXT_COLOR);
        filterPanel.add(lblDate);

        txtDate = new JTextField(10);
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDate.setBackground(PANEL_COLOR);
        txtDate.setForeground(TEXT_COLOR);
        txtDate.setEditable(false);
        filterPanel.add(txtDate);

        // Buttons
        btnSearch = new JButton("Search");
        styleButton(btnSearch, SUCCESS_COLOR);
        filterPanel.add(btnSearch);

        btnReload = new JButton("Reload");
        styleButton(btnReload, SECONDARY_COLOR);
        filterPanel.add(btnReload);

        // TABLE SETUP
        String[] columnNames = {"Applicant ID", "Applicant Name", "Position", "Date of Application", "Status", "Action"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(BORDER_COLOR);
        table.setBackground(PANEL_COLOR);
        table.setForeground(TEXT_COLOR);
        table.setSelectionBackground(new Color(55, 65, 81));
        table.setSelectionForeground(TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(PANEL_COLOR);
        scrollPane.getViewport().setBackground(PANEL_COLOR);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(new Color(17, 24, 39));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        // Add buttons renderer and editor
        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));

        // Combine panels
        add(leftPanel, BorderLayout.WEST);
        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Initial setup
        loadApplicantNames();
        model.setRowCount(0);
        txtDate.setText("");

        // Listeners
        btnSearch.addActionListener(e -> filterApplicants());
        btnReload.addActionListener(e -> {
            cmbApplicant.setSelectedIndex(0);
            model.setRowCount(0);
            txtDate.setText("");
        });
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
    }

    // --- Load applicant names for combo box ---
    private void loadApplicantNames() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT applicant_name FROM applicants ORDER BY applicant_name ASC")) {

            while (rs.next()) {
                cmbApplicant.addItem(rs.getString("applicant_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading applicant names: " + e.getMessage());
        }
    }

    // --- Filter applicants by name and display latest application date ---
    private void filterApplicants() {
        model.setRowCount(0);
        txtDate.setText("");
        String selectedName = (String) cmbApplicant.getSelectedItem();

        if (selectedName == null || selectedName.equals("-- Select Applicant --")) {
            JOptionPane.showMessageDialog(this, "Please select an applicant.");
            return;
        }

        // Query to get all applications for the selected applicant, ordered by date DESC
        String query = "SELECT applicant_id, applicant_name, position, date_of_application, " +
                "COALESCE(status, 'Pending') AS status FROM applicants WHERE applicant_name = ? ORDER BY date_of_application DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, selectedName);

            ResultSet rs = stmt.executeQuery();
            Date latestDate = null;

            while (rs.next()) {
                Date currentDate = rs.getDate("date_of_application");
                if (latestDate == null) {
                    // Capture the date from the first (most recent) row
                    latestDate = currentDate;
                }

                // Add row to table
                model.addRow(new Object[]{
                        rs.getInt("applicant_id"),
                        rs.getString("applicant_name"),
                        rs.getString("position"),
                        currentDate,
                        rs.getString("status"),
                        "✓ / ✗"
                });
            }

            if (latestDate != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                txtDate.setText(dateFormat.format(latestDate));
            } else {
                JOptionPane.showMessageDialog(this, "No records found for the selected applicant.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    // --- ButtonRenderer Class ---
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton btnHire = new JButton("✓");
        private final JButton btnReject = new JButton("✗");

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setBackground(PANEL_COLOR);
            styleButton(btnHire, SUCCESS_COLOR);
            styleButton(btnReject, DANGER_COLOR);
            add(btnHire);
            add(btnReject);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            return this;
        }

        private void styleButton(JButton btn, Color color) {
            btn.setForeground(Color.WHITE);
            btn.setBackground(color);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(40, 25));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    // --- ButtonEditor Class ---
    class ButtonEditor extends DefaultCellEditor {
        protected JPanel panel;
        protected JButton btnHire, btnReject;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(PANEL_COLOR);
            btnHire = new JButton("✓");
            btnReject = new JButton("✗");
            styleButton(btnHire, SUCCESS_COLOR);
            styleButton(btnReject, DANGER_COLOR);

            btnHire.addActionListener(e -> updateStatus("Hired"));
            btnReject.addActionListener(e -> updateStatus("Rejected"));

            panel.add(btnHire);
            panel.add(btnReject);
        }

        private void updateStatus(String newStatus) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) table.getValueAt(row, 0);
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    String updateSQL = "UPDATE applicants SET status = ? WHERE applicant_id = ?";
                    PreparedStatement pst = conn.prepareStatement(updateSQL);
                    pst.setString(1, newStatus);
                    pst.setInt(2, id);
                    pst.executeUpdate();
                    table.setValueAt(newStatus, row, 4);
                    JOptionPane.showMessageDialog(null, "Applicant ID " + id + " marked as " + newStatus);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error updating: " + ex.getMessage());
                }
            }
        }

        private void styleButton(JButton btn, Color color) {
            btn.setForeground(Color.WHITE);
            btn.setBackground(color);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(40, 25));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(color.darker());
                }
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(color);
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    public static void main(String[] args) {
        // Step 1: Explicitly load the MySQL Driver (Good Practice)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found. Please add the Connector/J JAR to your classpath.", "Database Error", JOptionPane.ERROR_MESSAGE);
            return; // Exit if driver is missing
        }

        // Step 2: Set Look and Feel and run the GUI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new ApplicationForm().setVisible(true));
    }
}