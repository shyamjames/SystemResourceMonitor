package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ProcessDAO {
    private Connection connection;

    public ProcessDAO(Connection connection) {
        this.connection = connection;
    }

    public int insertGlobalSnapshot(int sessionId, double cpu, double mem, double disk) {
        String query = "INSERT INTO global_snapshots (session_id, cpu_usage, mem_usage, disk_usage) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, sessionId);
            stmt.setDouble(2, cpu);
            stmt.setDouble(3, mem);
            stmt.setDouble(4, disk);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public int getOrInsertKnownProcess(String processName) {
        String selectQuery = "SELECT process_id FROM known_processes WHERE process_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectQuery)) {
            stmt.setString(1, processName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("process_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String insertQuery = "INSERT INTO known_processes (process_name) VALUES (?) ON CONFLICT (process_name) DO NOTHING RETURNING process_id";
        try (PreparedStatement stmt = connection.prepareStatement(insertQuery)) {
            stmt.setString(1, processName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("process_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Return from second pass if conflict triggered and RETURNING yielded nothing
        try (PreparedStatement stmt = connection.prepareStatement(selectQuery)) {
            stmt.setString(1, processName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("process_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }

    public void insertProcessLog(int snapshotId, int processId, double cpuPercent, double memMb) {
        String query = "INSERT INTO process_logs (snapshot_id, process_id, cpu_percent, mem_mb) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, snapshotId);
            stmt.setInt(2, processId);
            stmt.setDouble(3, cpuPercent);
            stmt.setDouble(4, memMb);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
