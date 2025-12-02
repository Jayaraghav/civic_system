package com.visioners.civic.data_analysis_ba.service;

import com.visioners.civic.complaint.entity.Block;
import com.visioners.civic.complaint.repository.BlockRepository;
import com.visioners.civic.data_analysis_ba.dto.*;
import com.visioners.civic.data_analysis_ba.repository.DataAnalysisRepository;
import com.visioners.civic.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service for comprehensive block-level data analysis
 * Handles null values gracefully and provides complete analytics data
 * Uses concurrent query execution for improved performance
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataAnalysisService {

    private final DataAnalysisRepository dataAnalysisRepository;
    private final BlockRepository blockRepository;
    private final BlockAnalysisQueryExecutor queryExecutor;

    /**
     * Get comprehensive data analysis for a block within a date range
     * Executes all queries concurrently for improved performance
     * 
     * @param blockId Block ID
     * @param startDate Start date of analysis period
     * @param endDate End date of analysis period
     * @return Complete data analysis response
     */
    public DataAnalysisResponseDto getComprehensiveAnalysis(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        long startTime = System.currentTimeMillis();
        log.info("Generating comprehensive analysis for block {} from {} to {}", blockId, startDate, endDate);
        
        // Validate block exists
        Block block = blockRepository.findById(blockId)
            .orElseThrow(() -> new EntityNotFoundException("Block not found with id: " + blockId));
        
        DataAnalysisResponseDto response = new DataAnalysisResponseDto();
        
        // Set metadata
        response.setBlockId(blockId.intValue());
        response.setBlockName(block.getName());
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setGeneratedAt(LocalDateTime.now());
        
        try {
            // Execute all queries concurrently
            CompletableFuture<BlockStatsDto> blockStatsFuture = 
                queryExecutor.executeBlockStatsQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<ComplaintTrendDto>> complaintTrendsFuture = 
                queryExecutor.executeComplaintTrendsQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<CategoryStatsDto>> categoryStatsFuture = 
                queryExecutor.executeCategoryStatsQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<SubCategoryPerformanceDto>> subCategoryPerfFuture = 
                queryExecutor.executeSubCategoryPerformanceQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<DepartmentPerformanceDto>> deptPerfFuture = 
                queryExecutor.executeDepartmentPerformanceQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<ReopenAnalysisByCategoryDto>> reopenAnalysisFuture = 
                queryExecutor.executeReopenAnalysisByCategoryQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<ReopenStatusDistributionDto>> reopenStatusFuture = 
                queryExecutor.executeReopenStatusDistributionQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<FeedbackRatingDistributionDto>> feedbackDistFuture = 
                queryExecutor.executeFeedbackRatingDistributionQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<CategoryFeedbackAnalysisDto>> categoryFeedbackFuture = 
                queryExecutor.executeCategoryFeedbackAnalysisQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<SubComplaintOriginAnalysisDto>> subComplaintOriginFuture = 
                queryExecutor.executeSubComplaintOriginAnalysisQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<SubComplaintAssignmentResponseDto>> subComplaintAssignmentFuture = 
                queryExecutor.executeSubComplaintAssignmentResponseQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<WorkloadIntensityDto>> workloadIntensityFuture = 
                queryExecutor.executeWorkloadIntensityQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<StaffPerformanceDto>> staffPerfFuture = 
                queryExecutor.executeStaffPerformanceQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<ComplaintStatusFunnelDto>> statusFunnelFuture = 
                queryExecutor.executeComplaintStatusFunnelQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<SeverityEscalationPatternDto>> severityPatternFuture = 
                queryExecutor.executeSeverityEscalationPatternQuery(blockId, startDate, endDate);
            
            CompletableFuture<List<InterDepartmentCollaborationDto>> interDeptCollabFuture = 
                queryExecutor.executeInterDepartmentCollaborationQuery(blockId, startDate, endDate);
            
            CompletableFuture<PredictivePerformanceIndicatorsDto> predictiveFuture = 
                queryExecutor.executePredictivePerformanceIndicatorsQuery(blockId, startDate, endDate);
            
            // Wait for all queries to complete
            CompletableFuture<Void> allQueries = CompletableFuture.allOf(
                blockStatsFuture, complaintTrendsFuture, categoryStatsFuture, subCategoryPerfFuture,
                deptPerfFuture, reopenAnalysisFuture, reopenStatusFuture, feedbackDistFuture,
                categoryFeedbackFuture, subComplaintOriginFuture, subComplaintAssignmentFuture,
                workloadIntensityFuture, staffPerfFuture, statusFunnelFuture,
                severityPatternFuture, interDeptCollabFuture, predictiveFuture
            );
            
            // Block until all complete
            allQueries.join();
            
            // Collect all results
            response.setBlockStats(blockStatsFuture.get());
            response.setComplaintTrends(complaintTrendsFuture.get());
            response.setCategoryStats(categoryStatsFuture.get());
            response.setSubCategoryPerformance(subCategoryPerfFuture.get());
            response.setDepartmentPerformance(deptPerfFuture.get());
            response.setReopenAnalysisByCategory(reopenAnalysisFuture.get());
            response.setReopenStatusDistribution(reopenStatusFuture.get());
            response.setFeedbackRatingDistribution(feedbackDistFuture.get());
            response.setCategoryFeedbackAnalysis(categoryFeedbackFuture.get());
            response.setSubComplaintOriginAnalysis(subComplaintOriginFuture.get());
            response.setSubComplaintAssignmentResponse(subComplaintAssignmentFuture.get());
            response.setWorkloadIntensity(workloadIntensityFuture.get());
            response.setStaffPerformance(staffPerfFuture.get());
            response.setComplaintStatusFunnel(statusFunnelFuture.get());
            response.setSeverityEscalationPattern(severityPatternFuture.get());
            response.setInterDepartmentCollaboration(interDeptCollabFuture.get());
            response.setPredictivePerformanceIndicators(predictiveFuture.get());
            
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Comprehensive analysis generated successfully for block {} in {} ms", blockId, executionTime);
            
        } catch (Exception e) {
            log.error("Error during concurrent query execution: {}", e.getMessage(), e);
            // Set empty values for failed queries (already handled in executor)
        }
        
        return response;
    }
}
