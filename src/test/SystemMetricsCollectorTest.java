package test;

import util.SystemMetricsCollector;
import java.util.List;

public class SystemMetricsCollectorTest {
    public static void main(String[] args) {
        System.out.println("Fetching system stats...");
        SystemMetricsCollector.SystemStat sysStat = SystemMetricsCollector.fetchSystemStats();
        System.out.println("CPU Usage: " + sysStat.cpuUsage + "%");
        System.out.println("Memory Usage: " + sysStat.memUsage + "%");
        System.out.println("Disk Usage (Root): " + sysStat.diskUsage + "%");
        
        System.out.println("\nFetching top processes...");
        List<SystemMetricsCollector.ProcessStat> topProcs = SystemMetricsCollector.fetchTopProcesses();
        System.out.printf("%-10s %-20s %-10s %-10s\n", "PID", "Command", "CPU%", "MEM(MB)");
        for (SystemMetricsCollector.ProcessStat p : topProcs) {
            System.out.printf("%-10d %-20s %-10.2f %-10.2f\n", p.pid, p.name, p.cpuPercent, p.memMb);
        }
    }
}
