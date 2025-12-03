package com.visioners.civic.report.service;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.report.dto.ReportDataDTO;
import com.visioners.civic.report.util.JasperReportGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportGenerationService {

    private final BlockReportService blockReportService;
    private final DistrictReportService districtReportService;
    private final JasperReportGenerator jasperReportGenerator;

    public byte[] generateBlockAdminReport(UserPrincipal principal, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating Block Admin Report for user: {}", principal.getUsername());
        
        try {
            // Get report data
            ReportDataDTO reportData = blockReportService.generateBlockReport(principal, startDate, endDate);
            
            // Generate PDF
            byte[] pdfBytes = jasperReportGenerator.generateBlockReport(reportData);
            
            log.info("Block Admin Report generated successfully");
            return pdfBytes;
            
        } catch (Exception e) {
            log.error("Error generating Block Admin Report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate Block Admin Report", e);
        }
    }

    public byte[] generateDistrictAdminReport(UserPrincipal principal, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating District Admin Report for user: {}", principal.getUsername());
        
        try {
            // Get report data
            ReportDataDTO reportData = districtReportService.generateDistrictReport(principal, startDate, endDate);
            
            // Generate PDF
            byte[] pdfBytes = jasperReportGenerator.generateDistrictReport(reportData);
            
            log.info("District Admin Report generated successfully");
            return pdfBytes;
            
        } catch (Exception e) {
            log.error("Error generating District Admin Report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate District Admin Report", e);
        }
    }
}
