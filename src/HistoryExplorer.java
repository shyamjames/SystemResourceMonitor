import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class HistoryExplorer extends JFrame {
    private Connection connection;
    private JComboBox<String> comboSessions;
    private JTable snapshotTable;
    private DefaultTableModel tableModel;
    private JButton btnLoad;
    private JButton btnBack;

    public HistoryExplorer(Connection connection) {
        this.connection = connection;
        setTitle("System Resource Monitor - History Explorer");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadSessions();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Session:"));
        comboSessions = new JComboBox<>();
        topPanel.add(comboSessions);

        btnLoad = new JButton("Load Snapshots");
        btnLoad.addActionListener(e -> loadSnapshots());
        topPanel.add(btnLoad);

        btnBack = new JButton("Back to Dashboard");
        btnBack.addActionListener(e -> this.dispose());
        topPanel.add(btnBack);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Snapshot ID", "Log Time", "CPU (%)", "Memory (%)", "Disk (%)"};
        tableModel = new DefaultTableModel(columns, 0);
        snapshotTable = new JTable(tableModel);
        add(new JScrollPane(snapshotTable), BorderLayout.CENTER);
    }

    private void loadSessions() {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT session_id, start_time FROM monitor_sessions ORDER BY start_time DESC")) {
            while (rs.next()) {
                comboSessions.addItem(rs.getInt("session_id") + " - " + rs.getTimestamp("start_time"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSnapshots() {
        String selected = (String) comboSessions.getSelectedItem();
        if (selected == null) return;
        
        int sessionId = Integer.parseInt(selected.split(" - ")[0]);
        tableModel.setRowCount(0);

        String query = "SELECT snapshot_id, log_time, cpu_usage, mem_usage, disk_usage FROM global_snapshots WHERE session_id = ? ORDER BY log_time ASC";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, sessionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("snapshot_id"),
                    rs.getTimestamp("log_time"),
                    rs.getDouble("cpu_usage"),
                    rs.getDouble("mem_usage"),
                    rs.getDouble("disk_usage")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading snapshots.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
