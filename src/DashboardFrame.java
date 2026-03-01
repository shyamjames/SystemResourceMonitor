import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.JSplitPane;

import util.SystemMetricsCollector;
import util.SystemMetricsCollector.ProcessStat;
import util.SystemMetricsCollector.SystemStat;
import util.ResourceGraphPanel;
import dao.SessionDAO;
import dao.ProcessDAO;
import model.User;

public class DashboardFrame extends JFrame {
    private User currentUser;
    private Connection connection;

    private JProgressBar cpuBar;
    private JProgressBar memBar;
    private JProgressBar diskBar;
    private JTable processTable;
    private DefaultTableModel tableModel;
    private ResourceGraphPanel graphPanel;

    private JButton btnStartSession;
    private JButton btnStopSession;
    private JButton btnHistory;
    private JButton btnAdmin;
    private JButton btnLogout;

    private Timer refreshTimer;
    private int currentSessionId = -1;
    private boolean isRecording = false;

    private SessionDAO sessionDAO;
    private ProcessDAO processDAO;

    public DashboardFrame(User user, Connection connection) {
        this.currentUser = user;
        this.connection = connection;
        this.sessionDAO = new SessionDAO(connection);
        this.processDAO = new ProcessDAO(connection);

        setTitle("System Resource Monitor - Dashboard (User: " + user.getUsername() + ")");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        startMonitoring();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel for system metrics
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Live System Usage"));

        topPanel.add(new JLabel("CPU Usage (%):"));
        cpuBar = new JProgressBar(0, 100);
        cpuBar.setStringPainted(true);
        topPanel.add(cpuBar);

        topPanel.add(new JLabel("Memory Usage (%):"));
        memBar = new JProgressBar(0, 100);
        memBar.setStringPainted(true);
        topPanel.add(memBar);

        topPanel.add(new JLabel("Disk I/O Usage (%):"));
        diskBar = new JProgressBar(0, 100);
        diskBar.setStringPainted(true);
        topPanel.add(diskBar);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel for Process Table & Graph
        String[] columns = {"PID", "Process Name", "CPU (%)", "Memory (MB)"};
        tableModel = new DefaultTableModel(columns, 0);
        processTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(processTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Top Processes"));
        
        graphPanel = new ResourceGraphPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPane, graphPanel);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Bottom Panel for controls
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnStartSession = new JButton("Start Recording Session");
        btnStopSession = new JButton("Stop Recording");
        btnStopSession.setEnabled(false);
        btnHistory = new JButton("View History");
        btnAdmin = new JButton("Admin Panel");
        btnLogout = new JButton("Logout");

        btnStartSession.addActionListener(e -> startRecording());
        btnStopSession.addActionListener(e -> stopRecording());
        btnHistory.addActionListener(e -> openHistory());
        btnAdmin.addActionListener(e -> openAdmin());
        btnLogout.addActionListener(e -> logout());

        bottomPanel.add(btnStartSession);
        bottomPanel.add(btnStopSession);
        bottomPanel.add(btnHistory);
        if ("admin".equalsIgnoreCase(currentUser.getUsername())) {
            bottomPanel.add(btnAdmin);
        }
        bottomPanel.add(btnLogout);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void startMonitoring() {
        refreshTimer = new Timer(2000, e -> updateMetrics());
        refreshTimer.start();
    }

    private void updateMetrics() {
        // Run metric fetching on separate thread to avoid freezing UI
        new Thread(() -> {
            SystemStat sysStat = SystemMetricsCollector.fetchSystemStats();
            List<ProcessStat> topProcs = SystemMetricsCollector.fetchTopProcesses();

            SwingUtilities.invokeLater(() -> {
                cpuBar.setValue((int) sysStat.cpuUsage);
                cpuBar.setString(String.format("%.1f %%", sysStat.cpuUsage));

                memBar.setValue((int) sysStat.memUsage);
                memBar.setString(String.format("%.1f %%", sysStat.memUsage));

                diskBar.setValue((int) sysStat.diskUsage);
                diskBar.setString(String.format("%.1f %%", sysStat.diskUsage));

                tableModel.setRowCount(0);
                for (ProcessStat p : topProcs) {
                    tableModel.addRow(new Object[]{p.pid, p.name, String.format("%.1f", p.cpuPercent), String.format("%.1f", p.memMb)});
                }
                
                graphPanel.addData(sysStat.cpuUsage, sysStat.diskUsage);
            });

            // If recording, log to database
            if (isRecording && currentSessionId != -1) {
                // Record global snapshot
                int snapshotId = processDAO.insertGlobalSnapshot(currentSessionId, sysStat.cpuUsage, sysStat.memUsage, sysStat.diskUsage);
                if (snapshotId != -1) {
                    for (ProcessStat p : topProcs) {
                        int processId = processDAO.getOrInsertKnownProcess(p.name);
                        if (processId != -1) {
                            processDAO.insertProcessLog(snapshotId, processId, p.cpuPercent, p.memMb);
                        }
                    }
                }
            }
        }).start();
    }

    private void startRecording() {
        currentSessionId = sessionDAO.startSession(currentUser.getUserId());
        if (currentSessionId != -1) {
            isRecording = true;
            btnStartSession.setEnabled(false);
            btnStopSession.setEnabled(true);
            JOptionPane.showMessageDialog(this, "Recording Session Started!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to start session.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stopRecording() {
        if (isRecording && currentSessionId != -1) {
            boolean success = sessionDAO.endSession(currentSessionId);
            if (success) {
                isRecording = false;
                currentSessionId = -1;
                btnStartSession.setEnabled(true);
                btnStopSession.setEnabled(false);
                JOptionPane.showMessageDialog(this, "Recording Session Stopped & Saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to stop session properly.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openHistory() {
        HistoryExplorer history = new HistoryExplorer(connection);
        history.setVisible(true);
    }

    private void openAdmin() {
        AdminPanel admin = new AdminPanel(connection);
        admin.setVisible(true);
    }

    private void logout() {
        if (isRecording) {
            stopRecording();
        }
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        LoginFrame login = new LoginFrame();
        login.setVisible(true);
        this.dispose();
    }
}
