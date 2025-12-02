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
import java.util.ArrayList;
import java.util.List;

/**
 * Service for comprehensive block-level data analysis
 * Handles null values gracefully and provides complete analytics data
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataAnalysisService {

    private final DataAnalysisRepository dataAnalysisRepository;
    private final BlockRepository blockRepository;

    /**
     * Get comprehensive data analysis for a block within a date range
     * 
     * @param blockId Block ID
     * @param startDate Start date of analysis period
     * @param endDate End date of analysis period
     * @return Complete data analysis response
     */
    public DataAnalysisResponseDto getComprehensiveAnalysis(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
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
        
        // Query 1: Block Statistics (always single result)
        try {
            BlockStatsDto blockStats = dataAnalysisRepository.getBlockStats(blockId, startDate, endDate)
                .orElse(createEmptyBlockStats());
            response.setBlockStats(blockStats);
            log.debug("Block stats retrieved successfully");
        } catch (Exception e) {
            log.error("Error fetching block stats: {}", e.getMessage());
            response.setBlockStats(createEmptyBlockStats());
        }
        
        // Query 2: Daily Complaint Trend
        try {
            List<ComplaintTrendDto> trends = dataAnalysisRepository.getComplaintTrends(blockId, startDate, endDate);
            response.setComplaintTrends(trends != null ? trends : new ArrayList<>());
            log.debug("Complaint trends retrieved: {} records", trends != null ? trends.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching complaint trends: {}", e.getMessage());
            response.setComplaintTrends(new ArrayList<>());
        }
        
        // Query 3: Category Statistics
        try {
            List<CategoryStatsDto> categoryStats = dataAnalysisRepository.getCategoryStats(blockId, startDate, endDate);
            response.setCategoryStats(categoryStats != null ? categoryStats : new ArrayList<>());
            log.debug("Category stats retrieved: {} records", categoryStats != null ? categoryStats.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching category stats: {}", e.getMessage());
            response.setCategoryStats(new ArrayList<>());
        }
        
        // Query 4: Sub-Category Performance
        try {
            List<SubCategoryPerformanceDto> subCategoryPerf = dataAnalysisRepository.getSubCategoryPerformance(blockId, startDate, endDate);
            response.setSubCategoryPerformance(subCategoryPerf != null ? subCategoryPerf : new ArrayList<>());
            log.debug("Sub-category performance retrieved: {} records", subCategoryPerf != null ? subCategoryPerf.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching sub-category performance: {}", e.getMessage());
            response.setSubCategoryPerformance(new ArrayList<>());
        }
        
        // Query 5: Department Performance
        try {
            List<DepartmentPerformanceDto> deptPerf = dataAnalysisRepository.getDepartmentPerformance(blockId, startDate, endDate);
            response.setDepartmentPerformance(deptPerf != null ? deptPerf : new ArrayList<>());
            log.debug("Department performance retrieved: {} records", deptPerf != null ? deptPerf.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching department performance: {}", e.getMessage());
            response.setDepartmentPerformance(new ArrayList<>());
        }
        
        // Query 6: Reopen Analysis by Category
        try {
            List<ReopenAnalysisByCategoryDto> reopenAnalysis = dataAnalysisRepository.getReopenAnalysisByCategory(blockId, startDate, endDate);
            response.setReopenAnalysisByCategory(reopenAnalysis != null ? reopenAnalysis : new ArrayList<>());
            log.debug("Reopen analysis retrieved: {} records", reopenAnalysis != null ? reopenAnalysis.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching reopen analysis: {}", e.getMessage());
            response.setReopenAnalysisByCategory(new ArrayList<>());
        }
        
        // Query 7: Reopen Status Distribution
        try {
            List<ReopenStatusDistributionDto> reopenStatus = dataAnalysisRepository.getReopenStatusDistribution(blockId, startDate, endDate);
            response.setReopenStatusDistribution(reopenStatus != null ? reopenStatus : new ArrayList<>());
            log.debug("Reopen status distribution retrieved: {} records", reopenStatus != null ? reopenStatus.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching reopen status distribution: {}", e.getMessage());
            response.setReopenStatusDistribution(new ArrayList<>());
        }
        
        // Query 8: Feedback Rating Distribution
        try {
            List<FeedbackRatingDistributionDto> feedbackDist = dataAnalysisRepository.getFeedbackRatingDistribution(blockId, startDate, endDate);
            response.setFeedbackRatingDistribution(feedbackDist != null ? feedbackDist : new ArrayList<>());
            log.debug("Feedback rating distribution retrieved: {} records", feedbackDist != null ? feedbackDist.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching feedback rating distribution: {}", e.getMessage());
            response.setFeedbackRatingDistribution(new ArrayList<>());
        }
        
        // Query 9: Category Feedback Analysis
        try {
            List<CategoryFeedbackAnalysisDto> categoryFeedback = dataAnalysisRepository.getCategoryFeedbackAnalysis(blockId, startDate, endDate);
            response.setCategoryFeedbackAnalysis(categoryFeedback != null ? categoryFeedback : new ArrayList<>());
            log.debug("Category feedback analysis retrieved: {} records", categoryFeedback != null ? categoryFeedback.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching category feedback analysis: {}", e.getMessage());
            response.setCategoryFeedbackAnalysis(new ArrayList<>());
        }
        
        // Query 10: Sub-Complaint Origin Analysis
        try {
            List<SubComplaintOriginAnalysisDto> subComplaintOrigin = dataAnalysisRepository.getSubComplaintOriginAnalysis(blockId, startDate, endDate);
            response.setSubComplaintOriginAnalysis(subComplaintOrigin != null ? subComplaintOrigin : new ArrayList<>());
            log.debug("Sub-complaint origin analysis retrieved: {} records", subComplaintOrigin != null ? subComplaintOrigin.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching sub-complaint origin analysis: {}", e.getMessage());
            response.setSubComplaintOriginAnalysis(new ArrayList<>());
        }
        
        // Query 11: Sub-Complaint Assignment Response
        try {
            List<SubComplaintAssignmentResponseDto> subComplaintAssignment = dataAnalysisRepository.getSubComplaintAssignmentResponse(blockId, startDate, endDate);
            response.setSubComplaintAssignmentResponse(subComplaintAssignment != null ? subComplaintAssignment : new ArrayList<>());
            log.debug("Sub-complaint assignment response retrieved: {} records", subComplaintAssignment != null ? subComplaintAssignment.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching sub-complaint assignment response: {}", e.getMessage());
            response.setSubComplaintAssignmentResponse(new ArrayList<>());
        }
        
        // Query 15: Workload Intensity
        try {
            log.info("Fetching workload intensity for blockId={}, startDate={}, endDate={}", blockId, startDate, endDate);
            List<WorkloadIntensityDto> workloadIntensity = dataAnalysisRepository.getWorkloadIntensity(blockId, startDate, endDate);
            response.setWorkloadIntensity(workloadIntensity != null ? workloadIntensity : new ArrayList<>());
            log.info("Workload intensity retrieved: {} records", workloadIntensity != null ? workloadIntensity.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching workload intensity: {}", e.getMessage(), e);
            response.setWorkloadIntensity(new ArrayList<>());
        }
        
        // Query 16: Staff Performance
        try {
            List<StaffPerformanceDto> staffPerf = dataAnalysisRepository.getStaffPerformance(blockId, startDate, endDate);
            response.setStaffPerformance(staffPerf != null ? staffPerf : new ArrayList<>());
            log.debug("Staff performance retrieved: {} records", staffPerf != null ? staffPerf.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching staff performance: {}", e.getMessage());
            response.setStaffPerformance(new ArrayList<>());
        }
        
        // Query 17: Complaint Status Funnel
        try {
            List<ComplaintStatusFunnelDto> statusFunnel = dataAnalysisRepository.getComplaintStatusFunnel(blockId, startDate, endDate);
            response.setComplaintStatusFunnel(statusFunnel != null ? statusFunnel : new ArrayList<>());
            log.debug("Complaint status funnel retrieved: {} records", statusFunnel != null ? statusFunnel.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching complaint status funnel: {}", e.getMessage());
            response.setComplaintStatusFunnel(new ArrayList<>());
        }
        
        // Query 18: Severity Escalation Pattern
        try {
            List<SeverityEscalationPatternDto> severityPattern = dataAnalysisRepository.getSeverityEscalationPattern(blockId, startDate, endDate);
            response.setSeverityEscalationPattern(severityPattern != null ? severityPattern : new ArrayList<>());
            log.debug("Severity escalation pattern retrieved: {} records", severityPattern != null ? severityPattern.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching severity escalation pattern: {}", e.getMessage());
            response.setSeverityEscalationPattern(new ArrayList<>());
        }
        
        // Query 19: Inter-Department Collaboration
        try {
            List<InterDepartmentCollaborationDto> interDeptCollab = dataAnalysisRepository.getInterDepartmentCollaboration(blockId, startDate, endDate);
            response.setInterDepartmentCollaboration(interDeptCollab != null ? interDeptCollab : new ArrayList<>());
            log.debug("Inter-department collaboration retrieved: {} records", interDeptCollab != null ? interDeptCollab.size() : 0);
        } catch (Exception e) {
            log.error("Error fetching inter-department collaboration: {}", e.getMessage());
            response.setInterDepartmentCollaboration(new ArrayList<>());
        }
        
        // Query 20: Predictive Performance Indicators
        try {
            PredictivePerformanceIndicatorsDto predictive = dataAnalysisRepository.getPredictivePerformanceIndicators(blockId, startDate, endDate)
                .orElse(createEmptyPredictiveIndicators());
            response.setPredictivePerformanceIndicators(predictive);
            log.debug("Predictive performance indicators retrieved successfully");
        } catch (Exception e) {
            log.error("Error fetching predictive performance indicators: {}", e.getMessage());
            response.setPredictivePerformanceIndicators(createEmptyPredictiveIndicators());
        }
        
        log.info("Comprehensive analysis generated successfully for block {}", blockId);
        return response;
    }
    
    /**
     * Create empty block stats for cases where no data exists
     */
    private BlockStatsDto createEmptyBlockStats() {
        return new BlockStatsDto(0L, 0L, 0L, null, null, null, 0L);
    }
    
    /**
     * Create empty predictive indicators for cases where no data exists
     */
    private PredictivePerformanceIndicatorsDto createEmptyPredictiveIndicators() {
        return new PredictivePerformanceIndicatorsDto(null, null, null, null, null, null);
    }
}
