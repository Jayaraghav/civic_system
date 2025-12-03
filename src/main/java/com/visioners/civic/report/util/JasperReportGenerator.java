package com.visioners.civic.report.util;

import com.visioners.civic.report.dto.ReportDataDTO;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
@Slf4j
public class JasperReportGenerator {

    private final ReportChartGenerator chartGenerator;

    public JasperReportGenerator(ReportChartGenerator chartGenerator) {
        this.chartGenerator = chartGenerator;
    }

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    public byte[] generatePdfReport(ReportDataDTO reportData, String templateName) {
        try {
            log.info("Generating PDF report with template: {}", templateName);

            // Load and compile the JRXML template
            InputStream templateStream = new ClassPathResource("reports/" + templateName + ".jrxml")
                    .getInputStream();
            JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);

            // Prepare parameters
            Map<String, Object> parameters = prepareParameters(reportData);

            // Create data source
            JRBeanCollectionDataSource dataSource = createDataSource(reportData);

            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            // Export to PDF
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

            SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
            exporter.setConfiguration(configuration);
            exporter.exportReport();

            log.info("PDF report generated successfully, size: {} bytes", outputStream.size());
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error generating PDF report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> prepareParameters(ReportDataDTO reportData) {
        Map<String, Object> parameters = new HashMap<>();

        // Basic report info
        parameters.put("REPORT_TITLE", reportData.getReportTitle());
        parameters.put("REPORT_TYPE", reportData.getReportType());
        parameters.put("LOCATION_NAME", reportData.getLocationName());
        parameters.put("LOCATION_ID", reportData.getLocationId());
        parameters.put("START_DATE", reportData.getStartDate().format(DATE_FORMATTER));
        parameters.put("END_DATE", reportData.getEndDate().format(DATE_FORMATTER));
        parameters.put("GENERATED_AT", reportData.getGeneratedAt().format(DATETIME_FORMATTER));
        parameters.put("GENERATED_BY", reportData.getGeneratedBy());

        // Summary metrics
        Map<String, Object> summaryMetrics = reportData.getSummaryMetrics();
        if (summaryMetrics != null) {
            log.info("Summary metrics available: {}", summaryMetrics.keySet());
            summaryMetrics.forEach((key, value) -> {
                String paramKey = camelToUpperSnake(key);
                parameters.put(paramKey, value);
                log.debug("Parameter set: {} = {}", paramKey, value);
            });
            
            // Generate charts for district report
            if ("DISTRICT".equals(reportData.getReportType())) {
                try {
                    log.info("Generating charts for district report...");
                    
                    // Status distribution chart
                    BufferedImage statusChart = chartGenerator.createStatusPieChart(summaryMetrics);
                    parameters.put("STATUS_CHART", statusChart);
                    log.info("Status chart generated: {}x{}", statusChart.getWidth(), statusChart.getHeight());
                    
                    // Severity distribution chart
                    BufferedImage severityChart = chartGenerator.createSeverityPieChart(summaryMetrics);
                    parameters.put("SEVERITY_CHART", severityChart);
                    log.info("Severity chart generated: {}x{}", severityChart.getWidth(), severityChart.getHeight());
                    
                    // Department performance chart
                    Map<String, Object> detailedData = reportData.getDetailedData();
                    if (detailedData != null) {
                        log.info("Detailed data keys available: {}", detailedData.keySet());
                        
                        // Department performance chart
                        if (detailedData.containsKey("department_performance_comparison")) {
                            List<Map<String, Object>> deptData = (List<Map<String, Object>>) detailedData.get("department_performance_comparison");
                            log.info("Department data records: {}", deptData != null ? deptData.size() : 0);
                            BufferedImage deptChart = chartGenerator.createDepartmentBarChart(deptData);
                            parameters.put("DEPARTMENT_CHART", deptChart);
                            log.info("Department chart generated: {}x{}", deptChart.getWidth(), deptChart.getHeight());
                        } else {
                            log.warn("No department_performance_comparison data found");
                            parameters.put("DEPARTMENT_CHART", chartGenerator.createDepartmentBarChart(new ArrayList<>()));
                        }
                        
                        // Block-wise analysis chart
                        if (detailedData.containsKey("block_wise_analysis")) {
                            List<Map<String, Object>> blockData = (List<Map<String, Object>>) detailedData.get("block_wise_analysis");
                            log.info("Block data records: {}", blockData != null ? blockData.size() : 0);
                            BufferedImage blockChart = chartGenerator.createBlockBarChart(blockData);
                            parameters.put("BLOCK_CHART", blockChart);
                            log.info("Block chart generated: {}x{}", blockChart.getWidth(), blockChart.getHeight());
                        } else {
                            log.warn("No block_wise_analysis data found");
                            parameters.put("BLOCK_CHART", chartGenerator.createBlockBarChart(new ArrayList<>()));
                        }
                        
                        // Category analysis chart - try different data sources
                        List<Map<String, Object>> categoryData = null;
                        if (detailedData.containsKey("category_analysis")) {
                            categoryData = (List<Map<String, Object>>) detailedData.get("category_analysis");
                        } else if (detailedData.containsKey("complaint_category_distribution")) {
                            categoryData = (List<Map<String, Object>>) detailedData.get("complaint_category_distribution");
                        }
                        if (categoryData != null && !categoryData.isEmpty()) {
                            log.info("Category data records: {}", categoryData.size());
                            BufferedImage categoryChart = chartGenerator.createCategoryPieChart(categoryData);
                            parameters.put("CATEGORY_CHART", categoryChart);
                            log.info("Category chart generated: {}x{}", categoryChart.getWidth(), categoryChart.getHeight());
                        } else {
                            log.warn("No category analysis data found");
                            parameters.put("CATEGORY_CHART", chartGenerator.createCategoryPieChart(new ArrayList<>()));
                        }
                        
                        // Staff workload analysis chart
                        if (detailedData.containsKey("staff_workload_analysis")) {
                            List<Map<String, Object>> staffData = (List<Map<String, Object>>) detailedData.get("staff_workload_analysis");
                            log.info("Staff data records: {}", staffData != null ? staffData.size() : 0);
                            BufferedImage staffChart = chartGenerator.createStaffWorkloadChart(staffData);
                            parameters.put("STAFF_CHART", staffChart);
                            log.info("Staff chart generated: {}x{}", staffChart.getWidth(), staffChart.getHeight());
                        } else {
                            log.warn("No staff_workload_analysis data found");
                            parameters.put("STAFF_CHART", chartGenerator.createStaffWorkloadChart(new ArrayList<>()));
                        }
                        
                        // Escalation analysis chart
                        if (detailedData.containsKey("complaint_escalation_analysis")) {
                            List<Map<String, Object>> escalationData = (List<Map<String, Object>>) detailedData.get("complaint_escalation_analysis");
                            log.info("Escalation data records: {}", escalationData != null ? escalationData.size() : 0);
                            BufferedImage escalationChart = chartGenerator.createEscalationChart(escalationData);
                            parameters.put("ESCALATION_CHART", escalationChart);
                            log.info("Escalation chart generated: {}x{}", escalationChart.getWidth(), escalationChart.getHeight());
                        } else {
                            log.warn("No complaint_escalation_analysis data found");
                            parameters.put("ESCALATION_CHART", chartGenerator.createEscalationChart(new ArrayList<>()));
                        }
                        
                    } else {
                        log.warn("No detailed data available");
                        parameters.put("DEPARTMENT_CHART", chartGenerator.createDepartmentBarChart(new ArrayList<>()));
                        parameters.put("BLOCK_CHART", chartGenerator.createBlockBarChart(new ArrayList<>()));
                        parameters.put("CATEGORY_CHART", chartGenerator.createCategoryPieChart(new ArrayList<>()));
                        parameters.put("STAFF_CHART", chartGenerator.createStaffWorkloadChart(new ArrayList<>()));
                        parameters.put("ESCALATION_CHART", chartGenerator.createEscalationChart(new ArrayList<>()));
                    }
                    
                    // Trend chart (placeholder for now)
                    parameters.put("MONTHLY_TREND_CHART", chartGenerator.createTrendLineChart(new ArrayList<>()));
                    
                } catch (Exception e) {
                    log.error("Error generating charts: {}", e.getMessage(), e);
                }
            }
        } else {
            log.warn("No summary metrics available for report");
        }

        // Add detailed data as sub-datasets
        if (reportData.getDetailedData() != null) {
            reportData.getDetailedData().forEach((key, value) -> {
                if (value instanceof List) {
                    parameters.put("DATA_" + key.toUpperCase(), 
                            new JRBeanCollectionDataSource((List<?>) value));
                }
            });
        }

        return parameters;
    }

    private String camelToUpperSnake(String camel) {
        if (camel == null || camel.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < camel.length(); i++) {
            char c = camel.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                sb.append('_');
            }
            sb.append(Character.toUpperCase(c));
        }
        return sb.toString();
    }

    private JRBeanCollectionDataSource createDataSource(ReportDataDTO reportData) {
        // Create a single-item collection for the main report
        List<ReportDataDTO> dataList = Collections.singletonList(reportData);
        return new JRBeanCollectionDataSource(dataList);
    }

    public byte[] generateBlockReport(ReportDataDTO reportData) {
        return generatePdfReport(reportData, "block_report_template");
    }

    public byte[] generateDistrictReport(ReportDataDTO reportData) {
        return generatePdfReport(reportData, "district_report_enhanced");
    }
    
    public byte[] generateDistrictReportSimple(ReportDataDTO reportData) {
        return generatePdfReport(reportData, "district_report_template");
    }
}