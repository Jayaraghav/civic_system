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

/**
 * REST Controller for District Analytics.
 * Single API endpoint to execute all 20 PostgreSQL analytics functions concurrently.
 */
@Slf4j
@RestController
@RequestMapping("/api/da/analysis")
@RequiredArgsConstructor
public class DistrictAnalyticsController {

    private final DistrictAnalyticsService analyticsService;
    private final StaffRepository staffRepository;

    /**
     * Execute ALL 20 analytics functions concurrently in multi-threaded execution.
     * 
     * URL: GET /api/da/analysis/all?startDate=2025-11-01T00:00:00&endDate=2025-12-01T23:59:59
     * 
     * This single endpoint executes all analytics functions:
     * - 19 District-level functions
     * - 1 Block-level function (uses district ID as entity ID)
     * 
     * All functions run in parallel using ThreadPoolTaskExecutor with:
     * - Core pool size: 20 (one thread per function)
     * - Max pool size: 25
     * - Each thread uses its own database connection from HikariCP pool
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('DA')")
    public ResponseEntity<AnalyticsResponseDTO> executeAllAnalytics(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            Long districtId = getDistrictIdFromPrincipal(principal);
            
            log.info("Executing all 20 analytics functions - User: {}, District: {}, Start: {}, End: {}", 
                principal.getUsername(), districtId, startDate, endDate);
            
            // Validate date range
            ResponseEntity<AnalyticsResponseDTO> validationError = validateDateRange(startDate, endDate);
            if (validationError != null) return validationError;
            
            // Execute all 20 functions concurrently
            AnalyticsResponseDTO response = analyticsService.executeAllAnalytics(districtId, startDate, endDate);
            return buildResponse(response);
            
        } catch (EntityNotFoundException e) {
            log.error("Entity not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(buildErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error in executeAllAnalytics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    // ==================== HELPER METHODS ====================

    private Long getDistrictIdFromPrincipal(UserPrincipal principal) {
        Staff districtAdmin = staffRepository.findByUser(principal.getUser())
            .orElseThrow(() -> new EntityNotFoundException(
                "District Admin profile not found for user: " + principal.getUsername()));
        
        if (districtAdmin.getDistrict() == null) {
            throw new EntityNotFoundException("No district assigned to this District Admin");
        }
        
        return districtAdmin.getDistrict().getId();
    }

    private ResponseEntity<AnalyticsResponseDTO> validateDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            return ResponseEntity.badRequest().body(
                AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Both startDate and endDate are required")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        }
        
        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().body(
                AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Start date cannot be after end date")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        }
        return null;
    }

    private ResponseEntity<AnalyticsResponseDTO> buildResponse(AnalyticsResponseDTO response) {
        HttpStatus status = switch (response.getStatus()) {
            case "SUCCESS" -> HttpStatus.OK;
            case "PARTIAL_SUCCESS" -> HttpStatus.OK;
            case "ERROR" -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.OK;
        };
        return ResponseEntity.status(status).body(response);
    }

    private AnalyticsResponseDTO buildErrorResponse(String message) {
        return AnalyticsResponseDTO.builder()
            .status("ERROR")
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
