package util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedList;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class ResourceGraphPanel extends JPanel {
    private LinkedList<Double> cpuHistory;
    private LinkedList<Double> diskHistory;
    private final int MAX_DATAPOINTS = 60; // 2 minutes history at 2s interval
    
    public ResourceGraphPanel() {
        cpuHistory = new LinkedList<>();
        diskHistory = new LinkedList<>();
        for (int i = 0; i < MAX_DATAPOINTS; i++) {
            cpuHistory.add(0.0);
            diskHistory.add(0.0);
        }
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("CPU & Root Disk Usage History (%)"));
    }
    
    public void addData(double cpuUsage, double diskUsage) {
        cpuHistory.add(cpuUsage);
        diskHistory.add(diskUsage);
        if (cpuHistory.size() > MAX_DATAPOINTS) {
            cpuHistory.removeFirst();
        }
        if (diskHistory.size() > MAX_DATAPOINTS) {
            diskHistory.removeFirst();
        }
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        int padding = 30;
        int graphWidth = width - 2 * padding;
        int graphHeight = height - 2 * padding;
        
        if (graphWidth <= 0 || graphHeight <= 0) return;
        
        // Draw Y and X axis
        g2.setColor(Color.BLACK);
        g2.drawLine(padding, padding, padding, height - padding); // Y axis
        g2.drawLine(padding, height - padding, width - padding, height - padding); // X axis
        
        // Draw Y axis labels & grid lines
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i <= 10; i++) {
            int y = height - padding - (i * graphHeight / 10);
            g2.drawLine(padding, y, width - padding, y);
            
            String label = (i * 10) + "%";
            int labelWidth = fm.stringWidth(label);
            g2.setColor(Color.BLACK);
            g2.drawString(label, padding - labelWidth - 5, y + 4);
            g2.setColor(Color.LIGHT_GRAY);
        }
        
        // Draw Data Lines
        if (cpuHistory.size() > 1) {
            drawDataLine(g2, cpuHistory, new Color(220, 50, 47), padding, height, graphWidth, graphHeight);
        }
        if (diskHistory.size() > 1) {
            drawDataLine(g2, diskHistory, new Color(38, 139, 210), padding, height, graphWidth, graphHeight);
        }
        
        // Legend
        int legendX = padding + 10;
        int legendY = padding;
        g2.setColor(new Color(220, 50, 47));
        g2.fillRect(legendX, legendY, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("CPU %", legendX + 15, legendY + 10);
        
        g2.setColor(new Color(38, 139, 210));
        g2.fillRect(legendX + 60, legendY, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("Disk %", legendX + 75, legendY + 10);
    }
    
    private void drawDataLine(Graphics2D g2, LinkedList<Double> data, Color color, int padding, int height, int graphWidth, int graphHeight) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f));
        
        int points = data.size();
        double xStep = (double) graphWidth / (MAX_DATAPOINTS - 1);
        
        int prevX = padding;
        int prevY = height - padding - (int)(data.get(0) * graphHeight / 100.0);
        
        for (int i = 1; i < points; i++) {
            int x = padding + (int) (i * xStep);
            int y = height - padding - (int) (data.get(i) * graphHeight / 100.0);
            
            g2.drawLine(prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
    }
}
