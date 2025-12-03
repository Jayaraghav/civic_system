package com.visioners.civic.report.util;

import lombok.extern.slf4j.Slf4j;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/**
 * Utility class for generating JFreeChart images for Jasper Reports
 */
@Slf4j
@Component
public class ReportChartGenerator {

    private static final int CHART_WIDTH = 500;
    private static final int CHART_HEIGHT = 350;
    
    // Color scheme for charts
    private static final Color COLOR_RESOLVED = new Color(56, 142, 60);     // Green
    private static final Color COLOR_OPEN = new Color(245, 124, 0);         // Orange
    private static final Color COLOR_IN_PROGRESS = new Color(194, 24, 91);  // Pink
    private static final Color COLOR_HIGH = new Color(211, 47, 47);         // Red
    private static final Color COLOR_MEDIUM = new Color(255, 152, 0);       // Amber
    private static final Color COLOR_LOW = new Color(76, 175, 80);          // Light Green
    private static final Color COLOR_PRIMARY = new Color(21, 101, 192);     // Blue

    private String wrapLabel(String label, int maxLineLength) {
        if (label == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < label.length()) {
            int end = Math.min(i + maxLineLength, label.length());
            int wrapPos = end;
            for (int j = end - 1; j >= i; j--) {
                if (label.charAt(j) == ' ') {
                    wrapPos = j + 1;
                    break;
                }
            }
            sb.append(label.substring(i, wrapPos));
            if (wrapPos < label.length()) sb.append("\n");
            i = wrapPos;
        }
        return sb.toString().trim();
    }

    /**
     * Create a pie chart for status distribution
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public BufferedImage createStatusPieChart(Map<String, Object> metrics) {
        try {
            if (metrics == null || metrics.isEmpty()) {
                log.warn("No metrics available for status chart");
                return createPlaceholderImage("No Status Data Available");
            }
            
            DefaultPieDataset dataset = new DefaultPieDataset();
            
            // Add data from metrics - try different field name patterns
            Number resolved = getNumberValue(metrics, "resolvedComplaints", "resolved_complaints", "resolved");
            Number open = getNumberValue(metrics, "openComplaints", "open_complaints", "open");
            Number inProgress = getNumberValue(metrics, "inProgressComplaints", "in_progress_complaints", "inProgress");
            
            boolean hasData = false;
            if (resolved != null && resolved.intValue() > 0) {
                dataset.setValue("Resolved", resolved);
                hasData = true;
            }
            if (open != null && open.intValue() > 0) {
                dataset.setValue("Open", open);
                hasData = true;
            }
            if (inProgress != null && inProgress.intValue() > 0) {
                dataset.setValue("In Progress", inProgress);
                hasData = true;
            }
            
            if (!hasData) {
                return createPlaceholderImage("No Status Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createPieChart(
                null,  // No title (already in template)
                dataset,
                true,  // Include legend
                true,  // Tooltips
                false  // URLs
            );
            
            // Customize chart appearance
            chart.setBackgroundPaint(Color.WHITE);
            
            PiePlot plot = (PiePlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setLabelBackgroundPaint(Color.WHITE);
            plot.setLabelFont(new Font("SansSerif", Font.BOLD, 10));
            plot.setLabelGap(0.02);
            
            // Add percentage labels with value: "Label: Value (Percent%)"
            plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {1} ({2})", 
                new DecimalFormat("0"), 
                new DecimalFormat("0.0%")
            ));
            
            // Set section colors
            plot.setSectionPaint("Resolved", COLOR_RESOLVED);
            plot.setSectionPaint("Open", COLOR_OPEN);
            plot.setSectionPaint("In Progress", COLOR_IN_PROGRESS);
            
            return chart.createBufferedImage(260, 195);  // Match template size
            
        } catch (Exception e) {
            log.error("Error creating status pie chart: {}", e.getMessage(), e);
            return createErrorImage("Status Chart Error");
        }
    }

    /**
     * Create a pie chart for severity distribution
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public BufferedImage createSeverityPieChart(Map<String, Object> metrics) {
        try {
            if (metrics == null || metrics.isEmpty()) {
                log.warn("No metrics available for severity chart");
                return createPlaceholderImage("No Severity Data Available");
            }
            
            DefaultPieDataset dataset = new DefaultPieDataset();
            
            // Add data from metrics - try different field name patterns
            Number high = getNumberValue(metrics, "highSeverity", "high_severity", "high");
            Number medium = getNumberValue(metrics, "mediumSeverity", "medium_severity", "medium");
            Number low = getNumberValue(metrics, "lowSeverity", "low_severity", "low");
            
            boolean hasData = false;
            if (high != null && high.intValue() > 0) {
                dataset.setValue("High", high);
                hasData = true;
            }
            if (medium != null && medium.intValue() > 0) {
                dataset.setValue("Medium", medium);
                hasData = true;
            }
            if (low != null && low.intValue() > 0) {
                dataset.setValue("Low", low);
                hasData = true;
            }
            
            if (!hasData) {
                return createPlaceholderImage("No Severity Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createPieChart(
                null,
                dataset,
                true,
                true,
                false
            );
            
            // Customize chart appearance
            chart.setBackgroundPaint(Color.WHITE);
            
            PiePlot plot = (PiePlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setLabelBackgroundPaint(Color.WHITE);
            plot.setLabelFont(new Font("SansSerif", Font.BOLD, 10));
            plot.setLabelGap(0.02);
            
            // Add percentage labels with value: "Label: Value (Percent%)"
            plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {1} ({2})", 
                new DecimalFormat("0"), 
                new DecimalFormat("0.0%")
            ));
            
            // Set section colors
            plot.setSectionPaint("High", COLOR_HIGH);
            plot.setSectionPaint("Medium", COLOR_MEDIUM);
            plot.setSectionPaint("Low", COLOR_LOW);
            
            return chart.createBufferedImage(260, 195);  // Match template size
            
        } catch (Exception e) {
            log.error("Error creating severity pie chart: {}", e.getMessage(), e);
            return createErrorImage("Severity Chart Error");
        }
    }

    /**
     * Create a bar chart for department performance
     */
    public BufferedImage createDepartmentBarChart(List<Map<String, Object>> departmentData) {
        try {
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            
            if (departmentData == null || departmentData.isEmpty()) {
                log.warn("No department data available for chart");
                return createPlaceholderImage("No Department Data Available");
            }
            
            // Get top 10 departments by complaint count
            int count = 0;
            for (Map<String, Object> dept : departmentData) {
                if (count >= 10) break;
                
                // Try different field name patterns
                String deptName = getStringValue(dept, "department_name", "departmentName", "name");
                Number resolved = getNumberValue(dept, "resolved_complaints", "resolvedComplaints", "resolved");
                Number pending = getNumberValue(dept, "pending_complaints", "pendingComplaints", "pending");
                
                if (deptName == null || deptName.isEmpty()) {
                    deptName = "Unknown " + (count + 1);
                }
                
                // Wrap long department names for better display
                String wrappedName = wrapLabel(deptName, 15);
                
                dataset.addValue(resolved != null ? resolved : 0, "Resolved", wrappedName);
                dataset.addValue(pending != null ? pending : 0, "Pending", wrappedName);
                
                count++;
            }
            
            if (count == 0) {
                return createPlaceholderImage("No Department Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createBarChart(
                null,  // No title
                "Department",
                "Complaints",
                dataset,
                PlotOrientation.VERTICAL,
                true,  // Include legend
                true,  // Tooltips
                false  // URLs
            );
            
            // Customize chart appearance
            chart.setBackgroundPaint(Color.WHITE);
            
            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            
            // Customize bar renderer
            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, COLOR_RESOLVED);
            renderer.setSeriesPaint(1, COLOR_OPEN);
            renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
            
            // Rotate category labels for better readability
            plot.getDomainAxis().setCategoryLabelPositions(
                org.jfree.chart.axis.CategoryLabelPositions.UP_45
            );
            plot.getDomainAxis().setMaximumCategoryLabelWidthRatio(0.8f);
            
            return chart.createBufferedImage(535, 200);  // Size to fit in PDF page
            
        } catch (Exception e) {
            log.error("Error creating department bar chart: {}", e.getMessage(), e);
            return createErrorImage("Department Chart Error");
        }
    }
    
    private String getStringValue(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }
    
    private Number getNumberValue(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value instanceof Number) {
                return (Number) value;
            } else if (value != null) {
                try {
                    return Double.parseDouble(value.toString());
                } catch (NumberFormatException ignored) {}
            }
        }
        return 0;
    }

    /**
     * Create a bar chart for block-wise analysis
     */
    public BufferedImage createBlockBarChart(List<Map<String, Object>> blockData) {
        try {
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            
            // Get top 10 blocks by complaint count
            int count = 0;
            for (Map<String, Object> block : blockData) {
                if (count >= 10) break;
                
                String blockName = (String) block.get("block_name");
                Number complaintCount = (Number) block.getOrDefault("complaint_count", 0);
                Number resolved = (Number) block.getOrDefault("resolved_count", 0);
                
                // Wrap long block names for better display\n                blockName = wrapLabel(blockName, 15);
                
                dataset.addValue(complaintCount, "Total", blockName);
                dataset.addValue(resolved, "Resolved", blockName);
                
                count++;
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createBarChart(
                null,
                "Block",
                "Complaints",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
            );
            
            // Customize chart appearance
            chart.setBackgroundPaint(Color.WHITE);
            
            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            
            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, COLOR_PRIMARY);
            renderer.setSeriesPaint(1, COLOR_RESOLVED);
            renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
            
            plot.getDomainAxis().setCategoryLabelPositions(
                org.jfree.chart.axis.CategoryLabelPositions.STANDARD
            );
            plot.getDomainAxis().setMaximumCategoryLabelWidthRatio(0.8f);
            
            return chart.createBufferedImage(535, 180);
            
        } catch (Exception e) {
            log.error("Error creating block bar chart: {}", e.getMessage(), e);
            return createErrorImage("Block Chart Error");
        }
    }
    
    /**
     * Create a bar chart for category-wise analysis
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public BufferedImage createCategoryPieChart(List<Map<String, Object>> categoryData) {
        try {
            if (categoryData == null || categoryData.isEmpty()) {
                log.warn("No category data available for chart");
                return createPlaceholderImage("No Category Data Available");
            }
            
            DefaultPieDataset dataset = new DefaultPieDataset();
            
            // Color palette for categories
            Color[] colors = {
                new Color(21, 101, 192),   // Blue
                new Color(56, 142, 60),    // Green
                new Color(245, 124, 0),    // Orange
                new Color(194, 24, 91),    // Pink
                new Color(123, 31, 162),   // Purple
                new Color(0, 131, 143),    // Cyan
                new Color(255, 152, 0),    // Amber
                new Color(211, 47, 47),    // Red
            };
            
            int count = 0;
            for (Map<String, Object> category : categoryData) {
                if (count >= 8) break;
                
                String categoryName = getStringValue(category, "category_name", "categoryName", "category", "name");
                Number complaintCount = getNumberValue(category, "complaint_count", "complaintCount", "count", "total");
                
                if (categoryName == null || categoryName.isEmpty()) {
                    categoryName = "Category " + (count + 1);
                }
                
                // Truncate long names
                if (categoryName.length() > 18) {
                    categoryName = categoryName.substring(0, 15) + "...";
                }
                
                if (complaintCount != null && complaintCount.intValue() > 0) {
                    dataset.setValue(categoryName, complaintCount);
                    count++;
                }
            }
            
            if (count == 0) {
                return createPlaceholderImage("No Category Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createPieChart(
                null,
                dataset,
                true,  // Legend
                true,
                false
            );
            
            chart.setBackgroundPaint(Color.WHITE);
            
            PiePlot plot = (PiePlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setLabelBackgroundPaint(Color.WHITE);
            plot.setLabelFont(new Font("SansSerif", Font.BOLD, 9));
            plot.setLabelGap(0.02);
            
            // Add percentage labels
            plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {2}", 
                new DecimalFormat("0"), 
                new DecimalFormat("0.0%")
            ));
            
            // Set colors for each section
            java.util.Iterator iterator = dataset.getKeys().iterator();
            int colorIndex = 0;
            while (iterator.hasNext() && colorIndex < colors.length) {
                Comparable key = (Comparable) iterator.next();
                plot.setSectionPaint(key, colors[colorIndex % colors.length]);
                colorIndex++;
            }
            
            return chart.createBufferedImage(535, 180);
            
        } catch (Exception e) {
            log.error("Error creating category pie chart: {}", e.getMessage(), e);
            return createErrorImage("Category Chart Error");
        }
    }
    
    /**
     * Create a bar chart for staff workload analysis
     */
    public BufferedImage createStaffWorkloadChart(List<Map<String, Object>> staffData) {
        try {
            if (staffData == null || staffData.isEmpty()) {
                log.warn("No staff data available for chart");
                return createPlaceholderImage("No Staff Data Available");
            }
            
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            
            int count = 0;
            for (Map<String, Object> staff : staffData) {
                if (count >= 8) break;
                
                String staffName = getStringValue(staff, "staff_name", "staffName", "name", "assigned_to");
                Number assigned = getNumberValue(staff, "assigned_complaints", "assignedComplaints", "assigned", "total_assigned");
                Number resolved = getNumberValue(staff, "resolved_complaints", "resolvedComplaints", "resolved", "total_resolved");
                
                if (staffName == null || staffName.isEmpty()) {
                    staffName = "Staff " + (count + 1);
                }
                
                // Truncate long names
                if (staffName.length() > 15) {
                    staffName = staffName.substring(0, 12) + "...";
                }
                
                dataset.addValue(assigned != null ? assigned : 0, "Assigned", staffName);
                dataset.addValue(resolved != null ? resolved : 0, "Resolved", staffName);
                
                count++;
            }
            
            if (count == 0) {
                return createPlaceholderImage("No Staff Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createBarChart(
                null,
                "Staff Member",
                "Complaints",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
            );
            
            chart.setBackgroundPaint(Color.WHITE);
            
            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            
            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, COLOR_PRIMARY);
            renderer.setSeriesPaint(1, COLOR_RESOLVED);
            renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
            
            plot.getDomainAxis().setCategoryLabelPositions(
                org.jfree.chart.axis.CategoryLabelPositions.UP_45
            );
            
            return chart.createBufferedImage(535, 100);
            
        } catch (Exception e) {
            log.error("Error creating staff workload chart: {}", e.getMessage(), e);
            return createErrorImage("Staff Chart Error");
        }
    }
    
    /**
     * Create a bar chart for escalation analysis
     */
    public BufferedImage createEscalationChart(List<Map<String, Object>> escalationData) {
        try {
            if (escalationData == null || escalationData.isEmpty()) {
                log.warn("No escalation data available for chart");
                return createPlaceholderImage("No Escalation Data Available");
            }
            
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            
            int count = 0;
            for (Map<String, Object> item : escalationData) {
                if (count >= 6) break;
                
                String escalationType = getStringValue(item, "escalation_level", "escalationLevel", "level", "type");
                Number escalationCount = getNumberValue(item, "escalation_count", "escalationCount", "count", "total");
                
                if (escalationType == null || escalationType.isEmpty()) {
                    escalationType = "Level " + (count + 1);
                }
                
                dataset.addValue(escalationCount != null ? escalationCount : 0, "Escalations", escalationType);
                count++;
            }
            
            if (count == 0) {
                return createPlaceholderImage("No Escalation Data Available");
            }
            
            // Create chart
            JFreeChart chart = ChartFactory.createBarChart(
                null,
                "Escalation Level",
                "Count",
                dataset,
                PlotOrientation.HORIZONTAL,
                true,
                true,
                false
            );
            
            chart.setBackgroundPaint(Color.WHITE);
            
            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            
            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, COLOR_HIGH);
            renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
            
            return chart.createBufferedImage(535, 150);
            
        } catch (Exception e) {
            log.error("Error creating escalation chart: {}", e.getMessage(), e);
            return createErrorImage("Escalation Chart Error");
        }
    }

    /**
     * Create a line chart for complaint trends
     */
    public BufferedImage createTrendLineChart(List<Map<String, Object>> trendData) {
        try {
            // This would require time-series data
            // For now, return a placeholder
            log.warn("Trend chart not yet implemented");
            return createPlaceholderImage("Trend Chart Coming Soon");
            
        } catch (Exception e) {
            log.error("Error creating trend line chart: {}", e.getMessage(), e);
            return createErrorImage("Trend Chart Error");
        }
    }

    /**
     * Create a placeholder image
     */
    private BufferedImage createPlaceholderImage(String message) {
        BufferedImage image = new BufferedImage(CHART_WIDTH, CHART_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // Fill background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, CHART_WIDTH, CHART_HEIGHT);
        
        // Draw border
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawRect(0, 0, CHART_WIDTH - 1, CHART_HEIGHT - 1);
        
        // Draw message
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (CHART_WIDTH - fm.stringWidth(message)) / 2;
        int y = CHART_HEIGHT / 2;
        g2d.drawString(message, x, y);
        
        g2d.dispose();
        return image;
    }

    /**
     * Create an error image
     */
    private BufferedImage createErrorImage(String message) {
        BufferedImage image = new BufferedImage(CHART_WIDTH, CHART_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // Fill background
        g2d.setColor(new Color(255, 245, 245));
        g2d.fillRect(0, 0, CHART_WIDTH, CHART_HEIGHT);
        
        // Draw border
        g2d.setColor(new Color(211, 47, 47));
        g2d.drawRect(0, 0, CHART_WIDTH - 1, CHART_HEIGHT - 1);
        
        // Draw error message
        g2d.setColor(new Color(211, 47, 47));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (CHART_WIDTH - fm.stringWidth(message)) / 2;
        int y = CHART_HEIGHT / 2;
        g2d.drawString(message, x, y);
        
        g2d.dispose();
        return image;
    }
}
