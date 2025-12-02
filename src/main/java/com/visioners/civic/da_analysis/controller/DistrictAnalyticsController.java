package com.visioners.civic.da_analysis.controller;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.da_analysis.dto.AnalyticsResponseDTO;
import com.visioners.civic.da_analysis.service.DistrictAnalyticsService;
import com.visioners.civic.exception.EntityNotFoundException;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/da/analysis")
@RequiredArgsConstructor
public class DistrictAnalyticsController {

    private final DistrictAnalyticsService analyticsService;
    private final StaffRepository staffRepository;

    @GetMapping("/all")
    @PreAuthorize("hasRole('DA')")
    public ResponseEntity<AnalyticsResponseDTO> getAllAnalytics(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            // Get district admin's district ID
            Staff districtAdmin = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("District Admin profile not found for user: " + principal.getUsername()));
            
            if (districtAdmin.getDistrict() == null) {
                throw new EntityNotFoundException("No district assigned to this District Admin");
            }
            
            Long districtId = districtAdmin.getDistrict().getId();
            
            log.info("Received request for all analytics - User: {}, District: {}, Start: {}, End: {}", 
                principal.getUsername(), districtId, startDate, endDate);
            
            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest().body(
                    AnalyticsResponseDTO.builder()
                        .status("ERROR")
                        .message("Start date cannot be after end date")
                        .timestamp(LocalDateTime.now())
                        .build()
                );
            }
            
            AnalyticsResponseDTO response = analyticsService.executeAllAnalytics(districtId, startDate, endDate);
            
            // Return appropriate status code based on response status
            HttpStatus status = switch (response.getStatus()) {
                case "SUCCESS" -> HttpStatus.OK;
                case "PARTIAL_SUCCESS" -> HttpStatus.OK;
                case "ERROR" -> HttpStatus.INTERNAL_SERVER_ERROR;
                default -> HttpStatus.OK;
            };
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            log.error("Unexpected error in getAllAnalytics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Internal server error: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        }
    }

    @GetMapping("/query/{queryName}")
    @PreAuthorize("hasRole('DA')")
    public ResponseEntity<AnalyticsResponseDTO> getSingleAnalytics(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String queryName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            // Get district admin's district ID
            Staff districtAdmin = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("District Admin profile not found for user: " + principal.getUsername()));
            
            if (districtAdmin.getDistrict() == null) {
                throw new EntityNotFoundException("No district assigned to this District Admin");
            }
            
            Long districtId = districtAdmin.getDistrict().getId();
            
            log.info("Received request for query: {} - User: {}, District: {}, Start: {}, End: {}", 
                queryName, principal.getUsername(), districtId, startDate, endDate);
            
            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest().body(
                    AnalyticsResponseDTO.builder()
                        .status("ERROR")
                        .message("Start date cannot be after end date")
                        .timestamp(LocalDateTime.now())
                        .build()
                );
            }
            
            AnalyticsResponseDTO response = analyticsService.executeSingleQuery(
                queryName, districtId, startDate, endDate
            );
            
            HttpStatus status = "ERROR".equals(response.getStatus()) 
                ? HttpStatus.INTERNAL_SERVER_ERROR 
                : HttpStatus.OK;
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            log.error("Unexpected error in getSingleAnalytics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Internal server error: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        }
    }

    @GetMapping("/health")
    @PreAuthorize("hasRole('DA')")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "District Analytics",
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}
