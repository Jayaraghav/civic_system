package com.visioners.civic.data_analysis_ba.service;

import com.visioners.civic.data_analysis_ba.dto.*;
import com.visioners.civic.data_analysis_ba.repository.DataAnalysisFunctionRepository;
import com.visioners.civic.data_analysis_ba.repository.DataAnalysisFunctionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import java.util.concurrent.CompletableFuture;

/**
 * Executor service for running block analysis queries concurrently
 * Uses async thread pool to execute PostgreSQL functions in parallel
 * All queries now use database functions for better performance and easier parameter handling
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlockAnalysisQueryExecutor {

    private final DataAnalysisFunctionRepository functionRepository;

    @Async("blockAnalysisExecutor")
    public CompletableFuture<BlockStatsDto> executeBlockStatsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_block_stats_fixed function for blockId: {}", blockId);
                return functionRepository.getBlockStats(blockId, startDate, endDate);
            } catch (DataAnalysisFunctionException e) {
                log.error("Error executing get_block_stats_fixed: blockId={}, error={}", blockId, e.getMessage(), e);
                return createEmptyBlockStats();
            } catch (Exception e) {
                log.error("Unexpected error executing get_block_stats_fixed: {}", e.getMessage(), e);
                return createEmptyBlockStats();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ComplaintTrendDto>> executeComplaintTrendsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_complaint_trends function for blockId: {}", blockId);
                return functionRepository.getComplaintTrends(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_complaint_trends: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<CategoryStatsDto>> executeCategoryStatsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_category_stats function for blockId: {}", blockId);
                return functionRepository.getCategoryStats(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_category_stats: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubCategoryPerformanceDto>> executeSubCategoryPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_sub_category_performance function for blockId: {}", blockId);
                return functionRepository.getSubCategoryPerformance(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_sub_category_performance: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<DepartmentPerformanceDto>> executeDepartmentPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_department_performance function for blockId: {}", blockId);
                return functionRepository.getDepartmentPerformance(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_department_performance: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ReopenAnalysisByCategoryDto>> executeReopenAnalysisByCategoryQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_reopen_analysis_by_category function for blockId: {}", blockId);
                return functionRepository.getReopenAnalysisByCategory(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_reopen_analysis_by_category: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ReopenStatusDistributionDto>> executeReopenStatusDistributionQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_reopen_status_distribution function for blockId: {}", blockId);
                return functionRepository.getReopenStatusDistribution(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_reopen_status_distribution: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<FeedbackRatingDistributionDto>> executeFeedbackRatingDistributionQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_feedback_rating_distribution function for blockId: {}", blockId);
                return functionRepository.getFeedbackRatingDistribution(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_feedback_rating_distribution: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<CategoryFeedbackAnalysisDto>> executeCategoryFeedbackAnalysisQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_category_feedback_analysis function for blockId: {}", blockId);
                return functionRepository.getCategoryFeedbackAnalysis(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_category_feedback_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubComplaintOriginAnalysisDto>> executeSubComplaintOriginAnalysisQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_sub_complaint_origin_analysis function for blockId: {}", blockId);
                return functionRepository.getSubComplaintOriginAnalysis(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_sub_complaint_origin_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubComplaintAssignmentResponseDto>> executeSubComplaintAssignmentResponseQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_sub_complaint_assignment_response function for blockId: {}", blockId);
                return functionRepository.getSubComplaintAssignmentResponse(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_sub_complaint_assignment_response: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<WorkloadIntensityDto>> executeWorkloadIntensityQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_workload_intensity function for blockId: {}", blockId);
                return functionRepository.getWorkloadIntensity(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_workload_intensity: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<StaffPerformanceDto>> executeStaffPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_staff_performance function for blockId: {}", blockId);
                return functionRepository.getStaffPerformance(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_staff_performance: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ComplaintStatusFunnelDto>> executeComplaintStatusFunnelQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_complaint_status_funnel function for blockId: {}", blockId);
                return functionRepository.getComplaintStatusFunnel(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_complaint_status_funnel: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SeverityEscalationPatternDto>> executeSeverityEscalationPatternQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_severity_escalation_pattern function for blockId: {}", blockId);
                return functionRepository.getSeverityEscalationPattern(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_severity_escalation_pattern: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<InterDepartmentCollaborationDto>> executeInterDepartmentCollaborationQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_inter_department_collaboration function for blockId: {}", blockId);
                return functionRepository.getInterDepartmentCollaboration(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_inter_department_collaboration: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<PredictivePerformanceIndicatorsDto> executePredictivePerformanceIndicatorsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_predictive_performance_indicators function for blockId: {}", blockId);
                return functionRepository.getPredictivePerformanceIndicators(blockId, startDate, endDate);
            } catch (DataAnalysisFunctionException e) {
                log.error("Error executing get_predictive_performance_indicators: blockId={}, error={}", blockId, e.getMessage(), e);
                return createEmptyPredictiveIndicators();
            } catch (Exception e) {
                log.error("Unexpected error executing get_predictive_performance_indicators: {}", e.getMessage(), e);
                return createEmptyPredictiveIndicators();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<DepartmentComparativeAnalysisDto>> executeDepartmentComparativeAnalysisQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing get_department_comparative_analysis function for blockId: {}", blockId);
                return functionRepository.getDepartmentComparativeAnalysis(blockId, startDate, endDate);
            } catch (Exception e) {
                log.error("Error executing get_department_comparative_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    private BlockStatsDto createEmptyBlockStats() {
        return new BlockStatsDto(0L, 0L, 0L, null, null, null, 0L);
    }

    private PredictivePerformanceIndicatorsDto createEmptyPredictiveIndicators() {
        return new PredictivePerformanceIndicatorsDto(null, null, null, null, null, null);
    }
}
