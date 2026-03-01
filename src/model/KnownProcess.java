package model;

public class KnownProcess {
    private int processId;
    private String processName;

    public KnownProcess(int processId, String processName) {
        this.processId = processId;
        this.processName = processName;
    }

    public int getProcessId() { return processId; }
    public void setProcessId(int processId) { this.processId = processId; }
    public String getProcessName() { return processName; }
    public void setProcessName(String processName) { this.processName = processName; }
}
