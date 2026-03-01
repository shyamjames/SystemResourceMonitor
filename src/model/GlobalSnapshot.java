package model;

import java.sql.Timestamp;

public class GlobalSnapshot {
    private int snapshotId;
    private int sessionId;
    private double cpuUsage;
    private double memUsage;
    private double diskUsage;
    private Timestamp logTime;

    public GlobalSnapshot(int snapshotId, int sessionId, double cpuUsage, double memUsage, double diskUsage, Timestamp logTime) {
        this.snapshotId = snapshotId;
        this.sessionId = sessionId;
        this.cpuUsage = cpuUsage;
        this.memUsage = memUsage;
        this.diskUsage = diskUsage;
        this.logTime = logTime;
    }

    // Getters and setters
    public int getSnapshotId() { return snapshotId; }
    public void setSnapshotId(int snapshotId) { this.snapshotId = snapshotId; }
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    public double getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(double cpuUsage) { this.cpuUsage = cpuUsage; }
    public double getMemUsage() { return memUsage; }
    public void setMemUsage(double memUsage) { this.memUsage = memUsage; }
    public double getDiskUsage() { return diskUsage; }
    public void setDiskUsage(double diskUsage) { this.diskUsage = diskUsage; }
    public Timestamp getLogTime() { return logTime; }
    public void setLogTime(Timestamp logTime) { this.logTime = logTime; }
}
