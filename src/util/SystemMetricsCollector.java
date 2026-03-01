package util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class SystemMetricsCollector {

    private static long lastTotalCpuTime = -1;
    private static long lastIdleCpuTime = -1;
    
    private static long lastDiskIoMs = -1;
    private static long lastDiskCheckNs = -1;

    public static class ProcessStat {
        public int pid;
        public String name;
        public double cpuPercent;
        public double memMb;

        public ProcessStat(int pid, String name, double cpuPercent, double memMb) {
            this.pid = pid;
            this.name = name;
            this.cpuPercent = cpuPercent;
            this.memMb = memMb;
        }
    }

    public static class SystemStat {
        public double cpuUsage;
        public double memUsage;
        public double diskUsage;

        public SystemStat(double cpuUsage, double memUsage, double diskUsage) {
            this.cpuUsage = cpuUsage;
            this.memUsage = memUsage;
            this.diskUsage = diskUsage;
        }
    }

    public static SystemStat fetchSystemStats() {
        double cpu = getCpuUsage();
        double mem = getMemUsage();
        double disk = getDiskUsage();
        return new SystemStat(cpu, mem, disk);
    }

    private static double getCpuUsage() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"bash", "-c", "head -1 /proc/stat"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            if (line != null && line.startsWith("cpu ")) {
                String[] parts = line.trim().split("\\s+");
                long user = Long.parseLong(parts[1]);
                long nice = Long.parseLong(parts[2]);
                long system = Long.parseLong(parts[3]);
                long idle = Long.parseLong(parts[4]);
                long iowait = Long.parseLong(parts[5]);
                long irq = Long.parseLong(parts[6]);
                long softirq = Long.parseLong(parts[7]);
                long steal = Long.parseLong(parts[8]);

                long totalCpuTime = user + nice + system + idle + iowait + irq + softirq + steal;
                long idleCpuTime = idle + iowait;

                if (lastTotalCpuTime == -1) {
                    lastTotalCpuTime = totalCpuTime;
                    lastIdleCpuTime = idleCpuTime;
                    return 0.0;
                }

                long totalDelta = totalCpuTime - lastTotalCpuTime;
                long idleDelta = idleCpuTime - lastIdleCpuTime;

                lastTotalCpuTime = totalCpuTime;
                lastIdleCpuTime = idleCpuTime;

                if (totalDelta > 0) {
                    return ((totalDelta - idleDelta) * 100.0) / totalDelta;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private static double getMemUsage() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"bash", "-c", "free -m | grep Mem | awk '{print ($3/$2)*100}'"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            if (line != null && !line.isEmpty()) {
                return Double.parseDouble(line.trim());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private static double getDiskUsage() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"bash", "-c", "cat /proc/diskstats | awk '$3 ~ /^(sd[a-z]|nvme[0-9]n[0-9]|vd[a-z])$/ {sum += $13} END {print sum}'"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            if (line != null && !line.isEmpty()) {
                long currentIoMs = Long.parseLong(line.trim());
                long currentTimeNs = System.nanoTime();
                
                if (lastDiskIoMs == -1) {
                    lastDiskIoMs = currentIoMs;
                    lastDiskCheckNs = currentTimeNs;
                    return 0.0;
                }
                
                long deltaIoMs = currentIoMs - lastDiskIoMs;
                long deltaNs = currentTimeNs - lastDiskCheckNs;
                double deltaTimeMs = deltaNs / 1_000_000.0;
                
                lastDiskIoMs = currentIoMs;
                lastDiskCheckNs = currentTimeNs;
                
                if (deltaTimeMs > 0) {
                    double util = (deltaIoMs / deltaTimeMs) * 100.0;
                    return Math.min(100.0, util); // Cap at 100% just in case
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public static List<ProcessStat> fetchTopProcesses() {
        List<ProcessStat> list = new ArrayList<>();
        try {
            // Get top 10 processes by CPU usage, rss is in KB so we divide by 1024
            Process p = Runtime.getRuntime().exec(new String[]{"bash", "-c", "ps -eo pid,comm,%cpu,rss --sort=-%cpu | head -n 11"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length >= 4) {
                    try {
                        int pid = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        double cpu = Double.parseDouble(parts[2]);
                        double memKb = Double.parseDouble(parts[3]);
                        list.add(new ProcessStat(pid, name, cpu, memKb / 1024.0));
                    } catch (NumberFormatException nfe) {
                        // ignore parsing error for a row
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
