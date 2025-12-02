package com.visioners.civic.data_analysis_ba.controller;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.data_analysis_ba.dto.DataAnalysisResponseDto;
import com.visioners.civic.data_analysis_ba.service.DataAnalysisService;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import com.visioners.civic.exception.EntityNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * REST Controller for Block-Level Data Analysis
 * Provides comprehensive analytics endpoints for Block Admins
 */
@RestController
@RequestMapping("/api/data-analysis/ba")
@PreAuthorize("hasRole('BLOCK_ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class DataAnalysisController {

    private final DataAnalysisService dataAnalysisService;
    private final StaffRepository staffRepository;

    /**
     * Get comprehensive data analysis for the logged-in block admin's block
     */
    @GetMapping("/comprehensive")
    public ResponseEntity<DataAnalysisResponseDto> getComprehensiveAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false, name = "startDate") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false, name = "endDate") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Comprehensive analysis requested by user: {}", principal.getUsername());
        
        // Get block admin's block ID
        Staff blockAdmin = staffRepository.findByUser(principal.getUser())
            .orElseThrow(() -> new EntityNotFoundException("Block Admin profile not found for user: " + principal.getUsername()));
        
        if (blockAdmin.getBlock() == null) {
            throw new EntityNotFoundException("No block assigned to this Block Admin");
        }
        
        Long blockId = blockAdmin.getBlock().getId();
        
        // Set default date range if not provided (last 30 days)
        LocalDateTime start = (startDate != null) 
            ? startDate.atStartOfDay() 
            : LocalDate.now().minusDays(30).atStartOfDay();
        
        LocalDateTime end = (endDate != null) 
            ? endDate.atTime(LocalTime.MAX) 
            : LocalDate.now().atTime(LocalTime.MAX);
        
        log.info("Generating analytics for Block ID: {} from {} to {}", blockId, start, end);
        
        DataAnalysisResponseDto response = dataAnalysisService.getComprehensiveAnalysis(blockId, start, end);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get comprehensive data analysis for a specific date range with date-time precision
     */
    @GetMapping("/comprehensive/datetime")
    public ResponseEntity<DataAnalysisResponseDto> getComprehensiveAnalysisWithDateTime(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(name = "startDateTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDateTime,
            @RequestParam(name = "endDateTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDateTime) {
        
        log.info("Comprehensive analysis with datetime requested by user: {}", principal.getUsername());
        
        // Validate date range
        if (endDateTime.isBefore(startDateTime)) {
            throw new IllegalArgumentException("End date-time must be after start date-time");
        }
        
        // Get block admin's block ID
        Staff blockAdmin = staffRepository.findByUser(principal.getUser())
            .orElseThrow(() -> new EntityNotFoundException("Block Admin profile not found for user: " + principal.getUsername()));
        
        if (blockAdmin.getBlock() == null) {
            throw new EntityNotFoundException("No block assigned to this Block Admin");
        }
        
        Long blockId = blockAdmin.getBlock().getId();
        
        log.info("Generating analytics for Block ID: {} from {} to {}", blockId, startDateTime, endDateTime);
        
        DataAnalysisResponseDto response = dataAnalysisService.getComprehensiveAnalysis(blockId, startDateTime, endDateTime);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get analytics for the current month
     */
    @GetMapping("/current-month")
    public ResponseEntity<DataAnalysisResponseDto> getCurrentMonthAnalysis(
            @AuthenticationPrincipal UserPrincipal principal) {
        
        log.info("Current month analysis requested by user: {}", principal.getUsername());
        
        // Get block admin's block ID
        Staff blockAdmin = staffRepository.findByUser(principal.getUser())
            .orElseThrow(() -> new EntityNotFoundException("Block Admin profile not found for user: " + principal.getUsername()));
        
        if (blockAdmin.getBlock() == null) {
            throw new EntityNotFoundException("No block assigned to this Block Admin");
        }
        
        Long blockId = blockAdmin.getBlock().getId();
        
        // Get first day of current month
        LocalDate now = LocalDate.now();
        LocalDateTime start = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = now.atTime(LocalTime.MAX);
        
        log.info("Generating current month analytics for Block ID: {} from {} to {}", blockId, start, end);
        
        DataAnalysisResponseDto response = dataAnalysisService.getComprehensiveAnalysis(blockId, start, end);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get analytics for the previous month
     */
    @GetMapping("/previous-month")
    public ResponseEntity<DataAnalysisResponseDto> getPreviousMonthAnalysis(
            @AuthenticationPrincipal UserPrincipal principal) {
        
        log.info("Previous month analysis requested by user: {}", principal.getUsername());
        
        // Get block admin's block ID
        Staff blockAdmin = staffRepository.findByUser(principal.getUser())
            .orElseThrow(() -> new EntityNotFoundException("Block Admin profile not found for user: " + principal.getUsername()));
        
        if (blockAdmin.getBlock() == null) {
            throw new EntityNotFoundException("No block assigned to this Block Admin");
        }
        
        Long blockId = blockAdmin.getBlock().getId();
        
        // Get first and last day of previous month
        LocalDate now = LocalDate.now();
        LocalDate firstDayPrevMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayPrevMonth = firstDayPrevMonth.withDayOfMonth(firstDayPrevMonth.lengthOfMonth());
        
        LocalDateTime start = firstDayPrevMonth.atStartOfDay();
        LocalDateTime end = lastDayPrevMonth.atTime(LocalTime.MAX);
        
        log.info("Generating previous month analytics for Block ID: {} from {} to {}", blockId, start, end);
        
        DataAnalysisResponseDto response = dataAnalysisService.getComprehensiveAnalysis(blockId, start, end);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint for data analysis service
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Data Analysis Service is operational");
    }
}
