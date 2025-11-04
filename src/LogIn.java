import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import com.toedter.calendar.JDateChooser;
import java.util.Date;

public class LogIn extends JFrame {
    private JTextField txtApplicantID;
    private JTextField txtApplicantName;
    private JTextField txtPosition;
    private JDateChooser dateChooser;  // JCalendar date picker
    private JButton btnAdd, btnEdit, btnUndo, btnCancel;

    // Database connection info
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/samplesql";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password"; // change this to your MySQL password

    public LogIn() {
        setTitle("Applicant Management");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create panel for fields
        JPanel panelFields = new JPanel(new GridLayout(4, 2, 10, 10));
        panelFields.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panelFields.add(new JLabel("Applicant ID:"));
        txtApplicantID = new JTextField();
        panelFields.add(txtApplicantID);

        panelFields.add(new JLabel("Applicant Name:"));
        txtApplicantName = new JTextField();
        panelFields.add(txtApplicantName);

        panelFields.add(new JLabel("Position:"));
        txtPosition = new JTextField();
        panelFields.add(txtPosition);

        // Add JDateChooser after Position field
        panelFields.add(new JLabel("Date of Application:"));
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setDate(new Date()); // Set default to current date
        panelFields.add(dateChooser);

        // Create panel for buttons
        JPanel panelButtons = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnEdit = new JButton("Edit");
        btnUndo = new JButton("Undo");
        btnCancel = new JButton("Cancel");

        panelButtons.add(btnAdd);
        panelButtons.add(btnEdit);
        panelButtons.add(btnUndo);
        panelButtons.add(btnCancel);

        // Add panels to frame
        add(panelFields, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        // ✅ ADD BUTTON: Insert applicant data into database
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = txtApplicantID.getText().trim();
                String name = txtApplicantName.getText().trim();
                String position = txtPosition.getText().trim();
                Date selectedDate = dateChooser.getDate();

                if (id.isEmpty() || name.isEmpty() || position.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill out all fields!");
                    return;
                }

                if (selectedDate == null) {
                    JOptionPane.showMessageDialog(null, "Please select a date!");
                    return;
                }

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    // Convert java.util.Date to java.sql.Date
                    java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

                    String sql = "INSERT INTO applicants (applicant_id, applicant_name, position, status, date_of_application) VALUES (?, ?, ?, 'Pending', ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, Integer.parseInt(id));
                    stmt.setString(2, name);
                    stmt.setString(3, position);
                    stmt.setDate(4, sqlDate);

                    int rows = stmt.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(null, "Applicant successfully added on " + sqlDate + "!");
                        txtApplicantID.setText("");
                        txtApplicantName.setText("");
                        txtPosition.setText("");
                        dateChooser.setDate(new Date()); // Reset to current date

                        // Open ApplicationForm after insert
                        ApplicationForm appForm = new ApplicationForm();
                        appForm.setVisible(true);
                        dispose();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Applicant ID must be a number.");
                }
            }
        });

        // ✅ UNDO BUTTON: Clears input fields
        btnUndo.addActionListener(e -> {
            txtApplicantID.setText("");
            txtApplicantName.setText("");
            txtPosition.setText("");
            dateChooser.setDate(new Date()); // Reset to current date
        });

        // ✅ CANCEL BUTTON: Closes the form
        btnCancel.addActionListener(e -> dispose());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LogIn().setVisible(true));
    }
}