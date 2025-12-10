import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class StudentDBManagerGUI extends JFrame {

    JTextField tfFirst, tfLast, tfAge, tfEmail, tfSearchID;
    JTable table;
    JTextArea status;

    public StudentDBManagerGUI() {
        setTitle("StudentDB Manager");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // ---------- Top Panel (Professional Layout) ----------
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // First Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("First Name:"), gbc);

        gbc.gridx = 1;
        tfFirst = new JTextField(15);
        inputPanel.add(tfFirst, gbc);

        // Last Name
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Last Name:"), gbc);

        gbc.gridx = 3;
        tfLast = new JTextField(15);
        inputPanel.add(tfLast, gbc);

        // Age
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Age:"), gbc);

        gbc.gridx = 1;
        tfAge = new JTextField(10);
        inputPanel.add(tfAge, gbc);

        // Email
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 3;
        tfEmail = new JTextField(20);
        inputPanel.add(tfEmail, gbc);

        // Search ID
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(new JLabel("Search ID:"), gbc);

        gbc.gridx = 1;
        tfSearchID = new JTextField(10);
        inputPanel.add(tfSearchID, gbc);

        // Buttons Row
        gbc.gridy = 3;

        gbc.gridx = 0;
        JButton btnAdd = new JButton("Add Student");
        inputPanel.add(btnAdd, gbc);

        gbc.gridx = 1;
        JButton btnView = new JButton("View Students");
        inputPanel.add(btnView, gbc);

        gbc.gridx = 2;
        JButton btnSearch = new JButton("Search by ID");
        inputPanel.add(btnSearch, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // ---------- TABLE ----------
        table = new JTable(new DefaultTableModel(
                new String[]{"ID", "First Name", "Last Name", "Age", "Email"}, 0));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------- STATUS AREA ----------
        status = new JTextArea(5, 20);
        status.setEditable(false);
        add(new JScrollPane(status), BorderLayout.SOUTH);

        // ---------- ACTION LISTENERS ----------
        btnAdd.addActionListener(e -> addStudent());
        btnView.addActionListener(e -> viewStudents());
        btnSearch.addActionListener(e -> searchStudent());
    }

    // ================= ADD STUDENT ======================
    private void addStudent() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            protected Void doInBackground() {

                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "INSERT INTO students(first_name, last_name, age, email) VALUES (?, ?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(sql);

                    ps.setString(1, tfFirst.getText());
                    ps.setString(2, tfLast.getText());
                    ps.setInt(3, Integer.parseInt(tfAge.getText()));
                    ps.setString(4, tfEmail.getText());

                    ps.executeUpdate();

                    status.append("Student Added Successfully!\n");

                } catch (Exception ex) {
                    status.append("Error: " + ex.getMessage() + "\n");
                }
                return null;
            }
        };
        worker.execute();
    }

    // ================= VIEW STUDENTS ====================
    private void viewStudents() {

        SwingWorker<Void, Void> worker = new SwingWorker<>() {

            protected Void doInBackground() {

                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "SELECT * FROM students";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    model.setRowCount(0);

                    while (rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("first_name"));
                        row.add(rs.getString("last_name"));
                        row.add(rs.getInt("age"));
                        row.add(rs.getString("email"));

                        model.addRow(row);
                    }

                    status.append("Students Loaded Successfully.\n");

                } catch (Exception ex) {
                    status.append("Error: " + ex.getMessage() + "\n");
                }
                return null;
            }
        };

        worker.execute();
    }

    // ================= SEARCH STUDENT ====================
    private void searchStudent() {

        SwingWorker<Void, Void> worker = new SwingWorker<>() {

            protected Void doInBackground() {

                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "SELECT * FROM students WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, Integer.parseInt(tfSearchID.getText()));

                    ResultSet rs = ps.executeQuery();

                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    model.setRowCount(0);

                    if (rs.next()) {
                        model.addRow(new Object[]{
                                rs.getInt("id"),
                                rs.getString("first_name"),
                                rs.getString("last_name"),
                                rs.getInt("age"),
                                rs.getString("email")
                        });

                        status.append("Student Found.\n");

                    } else {
                        status.append("No student found.\n");
                    }

                } catch (Exception ex) {
                    status.append("Error: " + ex.getMessage() + "\n");
                }
                return null;
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDBManagerGUI().setVisible(true));
    }
}
