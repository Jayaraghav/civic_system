package com.visioners.civic.data_analysis_ba.service;

import com.visioners.civic.data_analysis_ba.dto.*;
import com.visioners.civic.data_analysis_ba.repository.DataAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Executor service for running block analysis queries concurrently
 * Uses async thread pool to execute multiple database queries in parallel
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlockAnalysisQueryExecutor {

    private final DataAnalysisRepository dataAnalysisRepository;

    @Async("blockAnalysisExecutor")
    public CompletableFuture<BlockStatsDto> executeBlockStatsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing block stats query for blockId: {}", blockId);
                return dataAnalysisRepository.getBlockStats(blockId, startDate, endDate)
                        .orElse(createEmptyBlockStats());
            } catch (Exception e) {
                log.error("Error executing block stats query: {}", e.getMessage(), e);
                return createEmptyBlockStats();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ComplaintTrendDto>> executeComplaintTrendsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing complaint trends query for blockId: {}", blockId);
                List<ComplaintTrendDto> trends = dataAnalysisRepository.getComplaintTrends(blockId, startDate, endDate);
                return trends != null ? trends : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing complaint trends query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<CategoryStatsDto>> executeCategoryStatsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing category stats query for blockId: {}", blockId);
                List<CategoryStatsDto> stats = dataAnalysisRepository.getCategoryStats(blockId, startDate, endDate);
                return stats != null ? stats : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing category stats query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubCategoryPerformanceDto>> executeSubCategoryPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing sub-category performance query for blockId: {}", blockId);
                List<SubCategoryPerformanceDto> performance = dataAnalysisRepository.getSubCategoryPerformance(blockId, startDate, endDate);
                return performance != null ? performance : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing sub-category performance query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<DepartmentPerformanceDto>> executeDepartmentPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing department performance query for blockId: {}", blockId);
                List<DepartmentPerformanceDto> performance = dataAnalysisRepository.getDepartmentPerformance(blockId, startDate, endDate);
                return performance != null ? performance : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing department performance query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ReopenAnalysisByCategoryDto>> executeReopenAnalysisByCategoryQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing reopen analysis by category query for blockId: {}", blockId);
                List<ReopenAnalysisByCategoryDto> analysis = dataAnalysisRepository.getReopenAnalysisByCategory(blockId, startDate, endDate);
                return analysis != null ? analysis : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing reopen analysis by category query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ReopenStatusDistributionDto>> executeReopenStatusDistributionQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing reopen status distribution query for blockId: {}", blockId);
                List<ReopenStatusDistributionDto> distribution = dataAnalysisRepository.getReopenStatusDistribution(blockId, startDate, endDate);
                return distribution != null ? distribution : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing reopen status distribution query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<FeedbackRatingDistributionDto>> executeFeedbackRatingDistributionQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing feedback rating distribution query for blockId: {}", blockId);
                List<FeedbackRatingDistributionDto> distribution = dataAnalysisRepository.getFeedbackRatingDistribution(blockId, startDate, endDate);
                return distribution != null ? distribution : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing feedback rating distribution query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<CategoryFeedbackAnalysisDto>> executeCategoryFeedbackAnalysisQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing category feedback analysis query for blockId: {}", blockId);
                List<CategoryFeedbackAnalysisDto> analysis = dataAnalysisRepository.getCategoryFeedbackAnalysis(blockId, startDate, endDate);
                return analysis != null ? analysis : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing category feedback analysis query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubComplaintOriginAnalysisDto>> executeSubComplaintOriginAnalysisQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing sub-complaint origin analysis query for blockId: {}", blockId);
                List<SubComplaintOriginAnalysisDto> analysis = dataAnalysisRepository.getSubComplaintOriginAnalysis(blockId, startDate, endDate);
                return analysis != null ? analysis : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing sub-complaint origin analysis query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SubComplaintAssignmentResponseDto>> executeSubComplaintAssignmentResponseQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing sub-complaint assignment response query for blockId: {}", blockId);
                List<SubComplaintAssignmentResponseDto> response = dataAnalysisRepository.getSubComplaintAssignmentResponse(blockId, startDate, endDate);
                return response != null ? response : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing sub-complaint assignment response query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<WorkloadIntensityDto>> executeWorkloadIntensityQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing workload intensity query for blockId: {}", blockId);
                List<WorkloadIntensityDto> intensity = dataAnalysisRepository.getWorkloadIntensity(blockId, startDate, endDate);
                return intensity != null ? intensity : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing workload intensity query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<StaffPerformanceDto>> executeStaffPerformanceQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing staff performance query for blockId: {}", blockId);
                List<StaffPerformanceDto> performance = dataAnalysisRepository.getStaffPerformance(blockId, startDate, endDate);
                return performance != null ? performance : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing staff performance query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<ComplaintStatusFunnelDto>> executeComplaintStatusFunnelQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing complaint status funnel query for blockId: {}", blockId);
                List<ComplaintStatusFunnelDto> funnel = dataAnalysisRepository.getComplaintStatusFunnel(blockId, startDate, endDate);
                return funnel != null ? funnel : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing complaint status funnel query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<SeverityEscalationPatternDto>> executeSeverityEscalationPatternQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing severity escalation pattern query for blockId: {}", blockId);
                List<SeverityEscalationPatternDto> pattern = dataAnalysisRepository.getSeverityEscalationPattern(blockId, startDate, endDate);
                return pattern != null ? pattern : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing severity escalation pattern query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<List<InterDepartmentCollaborationDto>> executeInterDepartmentCollaborationQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing inter-department collaboration query for blockId: {}", blockId);
                List<InterDepartmentCollaborationDto> collaboration = dataAnalysisRepository.getInterDepartmentCollaboration(blockId, startDate, endDate);
                return collaboration != null ? collaboration : new ArrayList<>();
            } catch (Exception e) {
                log.error("Error executing inter-department collaboration query: {}", e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    @Async("blockAnalysisExecutor")
    public CompletableFuture<PredictivePerformanceIndicatorsDto> executePredictivePerformanceIndicatorsQuery(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.debug("Executing predictive performance indicators query for blockId: {}", blockId);
                return dataAnalysisRepository.getPredictivePerformanceIndicators(blockId, startDate, endDate)
                        .orElse(createEmptyPredictiveIndicators());
            } catch (Exception e) {
                log.error("Error executing predictive performance indicators query: {}", e.getMessage(), e);
                return createEmptyPredictiveIndicators();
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
