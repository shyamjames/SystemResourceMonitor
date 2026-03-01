package model;

public class ProcessLog {
    private int logId;
    private int snapshotId;
    private int processId;
    private double cpuPercent;
    private double memMb;

    public ProcessLog(int logId, int snapshotId, int processId, double cpuPercent, double memMb) {
        this.logId = logId;
        this.snapshotId = snapshotId;
        this.processId = processId;
        this.cpuPercent = cpuPercent;
        this.memMb = memMb;
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public int getSnapshotId() { return snapshotId; }
    public void setSnapshotId(int snapshotId) { this.snapshotId = snapshotId; }
    public int getProcessId() { return processId; }
    public void setProcessId(int processId) { this.processId = processId; }
    public double getCpuPercent() { return cpuPercent; }
    public void setCpuPercent(double cpuPercent) { this.cpuPercent = cpuPercent; }
    public double getMemMb() { return memMb; }
    public void setMemMb(double memMb) { this.memMb = memMb; }
}
