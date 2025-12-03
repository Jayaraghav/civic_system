package com.visioners.civic.report.controller;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.report.service.ReportGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/da/generate-report")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('DA')")
public class DistrictAdminReportController {

    private final ReportGenerationService reportGenerationService;

    @GetMapping
    public ResponseEntity<byte[]> generateDistrictReport(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            log.info("District Admin Report request received from user: {} for period {} to {}", 
                    principal.getUsername(), startDate, endDate);

            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest().build();
            }

            // Generate report
            byte[] reportPdf = reportGenerationService.generateDistrictAdminReport(principal, startDate, endDate);

            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "District_Report_" + System.currentTimeMillis() + ".pdf");
            headers.setContentLength(reportPdf.length);

            log.info("District Admin Report generated successfully, size: {} bytes", reportPdf.length);

            return new ResponseEntity<>(reportPdf, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error generating District Admin Report: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
