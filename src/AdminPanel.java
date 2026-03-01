import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.UserDAO;
import model.User;

public class AdminPanel extends JFrame {
    private Connection connection;
    private UserDAO userDAO;

    // User Tab Components
    private JTable userTable;
    private DefaultTableModel userTableModel;

    // Process Tab Components
    private JTable processTable;
    private DefaultTableModel processTableModel;

    public AdminPanel(Connection connection) {
        this.connection = connection;
        this.userDAO = new UserDAO(connection);
        setTitle("System Resource Monitor - Admin Panel");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadUsers();
        loadProcesses();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // 1. User Management Tab
        JPanel userPanel = new JPanel(new BorderLayout());
        String[] userCols = {"User ID", "Username", "Full Name"};
        userTableModel = new DefaultTableModel(userCols, 0);
        userTable = new JTable(userTableModel);
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel userControls = new JPanel(new FlowLayout());
        JButton btnAddUser = new JButton("Add User");
        JButton btnUpdatePass = new JButton("Update Password");
        JButton btnDeleteUser = new JButton("Delete User");

        btnAddUser.addActionListener(e -> addUser());
        btnUpdatePass.addActionListener(e -> updatePassword());
        btnDeleteUser.addActionListener(e -> deleteUser());

        userControls.add(btnAddUser);
        userControls.add(btnUpdatePass);
        userControls.add(btnDeleteUser);
        userPanel.add(userControls, BorderLayout.SOUTH);

        tabbedPane.addTab("Manage Users", userPanel);

        // 2. Known Processes Tab
        JPanel processPanel = new JPanel(new BorderLayout());
        String[] processCols = {"Process ID", "Process Name"};
        processTableModel = new DefaultTableModel(processCols, 0);
        processTable = new JTable(processTableModel);
        processPanel.add(new JScrollPane(processTable), BorderLayout.CENTER);

        tabbedPane.addTab("Known Processes", processPanel);

        // 3. System Tab (Danger Zone)
        JPanel systemPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton btnClearDB = new JButton("Clear All History (Danger)");
        btnClearDB.addActionListener(e -> clearDatabase());
        systemPanel.add(btnClearDB);

        tabbedPane.addTab("System Actions", systemPanel);

        add(tabbedPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = new JButton("Close Admin Panel");
        btnClose.addActionListener(e -> this.dispose());
        bottomPanel.add(btnClose);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        userTableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User u : users) {
            userTableModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName()});
        }
    }

    private void addUser() {
        JTextField fldUsername = new JTextField();
        JPasswordField fldPassword = new JPasswordField();
        JTextField fldFullName = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Username:"));
        panel.add(fldUsername);
        panel.add(new JLabel("Password:"));
        panel.add(fldPassword);
        panel.add(new JLabel("Full Name:"));
        panel.add(fldFullName);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = fldUsername.getText().trim();
            String password = new String(fldPassword.getPassword()).trim();
            String fullName = fldFullName.getText().trim();

            if (!username.isEmpty() && !password.isEmpty()) {
                if (userDAO.createUser(username, password, fullName)) {
                    JOptionPane.showMessageDialog(this, "User added successfully.");
                    loadUsers();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add user. Username might exist.");
                }
            }
        }
    }

    private void updatePassword() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user.");
            return;
        }
        int userId = (int) userTableModel.getValueAt(row, 0);
        String username = (String) userTableModel.getValueAt(row, 1);

        JPasswordField pf = new JPasswordField();
        int okCxl = JOptionPane.showConfirmDialog(this, pf, "Enter new password for " + username + ":", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (okCxl == JOptionPane.OK_OPTION) {
            String password = new String(pf.getPassword()).trim();
            if (!password.isEmpty()) {
                if (userDAO.updateUserPassword(userId, password)) {
                    JOptionPane.showMessageDialog(this, "Password updated successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update password.");
                }
            }
        }
    }

    private void deleteUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user.");
            return;
        }
        int userId = (int) userTableModel.getValueAt(row, 0);
        String username = (String) userTableModel.getValueAt(row, 1);

        if (username.equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(this, "Cannot delete the default admin user.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete user: " + username + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(userId)) {
                JOptionPane.showMessageDialog(this, "User deleted.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user. (They might have history records tied to them).");
            }
        }
    }

    private void loadProcesses() {
        processTableModel.setRowCount(0);
        String query = "SELECT process_id, process_name FROM known_processes ORDER BY process_name ASC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                processTableModel.addRow(new Object[]{rs.getInt("process_id"), rs.getString("process_name")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearDatabase() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete all historical records?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("DELETE FROM process_logs");
                stmt.executeUpdate("DELETE FROM known_processes");
                stmt.executeUpdate("DELETE FROM global_snapshots");
                stmt.executeUpdate("DELETE FROM monitor_sessions");
                JOptionPane.showMessageDialog(this, "All history successfully cleared.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadProcesses(); // refresh process tab
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error clearing database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
