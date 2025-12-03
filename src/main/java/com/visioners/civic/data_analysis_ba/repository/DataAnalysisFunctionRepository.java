package com.visioners.civic.data_analysis_ba.repository;

import com.visioners.civic.data_analysis_ba.dto.*;
import com.visioners.civic.data_analysis_ba.repository.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for executing PostgreSQL functions for data analysis
 * Uses JdbcTemplate for direct function calls with proper error handling
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DataAnalysisFunctionRepository {

    private final JdbcTemplate jdbcTemplate;
    
    /**
     * Execute get_block_stats_fixed function
     */
    public BlockStatsDto getBlockStats(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_block_stats_fixed(?, ?, ?)";
            
            return jdbcTemplate.queryForObject(sql, 
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new BlockStatsRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_block_stats_fixed: blockId={}, error={}", blockId, e.getMessage(), e);
            throw new DataAnalysisFunctionException("Failed to get block stats", e);
        }
    }
    
    /**
     * Execute get_complaint_trends function
     */
    public List<ComplaintTrendDto> getComplaintTrends(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_complaint_trends(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new ComplaintTrendRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_complaint_trends: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_category_stats function
     */
    public List<CategoryStatsDto> getCategoryStats(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_category_stats(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new CategoryStatsRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_category_stats: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_sub_category_performance function
     */
    public List<SubCategoryPerformanceDto> getSubCategoryPerformance(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_sub_category_performance(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new SubCategoryPerformanceRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_sub_category_performance: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_department_performance function
     */
    public List<DepartmentPerformanceDto> getDepartmentPerformance(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_department_performance(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new DepartmentPerformanceRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_department_performance: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_reopen_analysis_by_category function
     */
    public List<ReopenAnalysisByCategoryDto> getReopenAnalysisByCategory(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_reopen_analysis_by_category(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new ReopenAnalysisByCategoryRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_reopen_analysis_by_category: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_reopen_status_distribution function
     */
    public List<ReopenStatusDistributionDto> getReopenStatusDistribution(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_reopen_status_distribution(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new ReopenStatusDistributionRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_reopen_status_distribution: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_feedback_rating_distribution function
     */
    public List<FeedbackRatingDistributionDto> getFeedbackRatingDistribution(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_feedback_rating_distribution(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new FeedbackRatingDistributionRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_feedback_rating_distribution: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_category_feedback_analysis function
     */
    public List<CategoryFeedbackAnalysisDto> getCategoryFeedbackAnalysis(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_category_feedback_analysis(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new CategoryFeedbackAnalysisRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_category_feedback_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_sub_complaint_origin_analysis function
     */
    public List<SubComplaintOriginAnalysisDto> getSubComplaintOriginAnalysis(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_sub_complaint_origin_analysis(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new SubComplaintOriginAnalysisRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_sub_complaint_origin_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_sub_complaint_assignment_response function
     */
    public List<SubComplaintAssignmentResponseDto> getSubComplaintAssignmentResponse(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_sub_complaint_assignment_response(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new SubComplaintAssignmentResponseRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_sub_complaint_assignment_response: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_workload_intensity function
     */
    public List<WorkloadIntensityDto> getWorkloadIntensity(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_workload_intensity(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new WorkloadIntensityRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_workload_intensity: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_staff_performance function
     */
    public List<StaffPerformanceDto> getStaffPerformance(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_staff_performance(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new StaffPerformanceRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_staff_performance: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_complaint_status_funnel function
     */
    public List<ComplaintStatusFunnelDto> getComplaintStatusFunnel(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_complaint_status_funnel(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new ComplaintStatusFunnelRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_complaint_status_funnel: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_severity_escalation_pattern function
     */
    public List<SeverityEscalationPatternDto> getSeverityEscalationPattern(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_severity_escalation_pattern(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new SeverityEscalationPatternRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_severity_escalation_pattern: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_inter_department_collaboration function
     */
    public List<InterDepartmentCollaborationDto> getInterDepartmentCollaboration(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_inter_department_collaboration(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new InterDepartmentCollaborationRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_inter_department_collaboration: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Execute get_predictive_performance_indicators function
     */
    public PredictivePerformanceIndicatorsDto getPredictivePerformanceIndicators(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_predictive_performance_indicators(?, ?, ?)";
            
            return jdbcTemplate.queryForObject(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new PredictivePerformanceIndicatorsRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_predictive_performance_indicators: blockId={}, error={}", blockId, e.getMessage(), e);
            throw new DataAnalysisFunctionException("Failed to get predictive performance indicators", e);
        }
    }
    
    /**
     * Execute get_department_comparative_analysis function
     */
    public List<DepartmentComparativeAnalysisDto> getDepartmentComparativeAnalysis(Long blockId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            String sql = "SELECT * FROM get_department_comparative_analysis(?, ?, ?)";
            
            return jdbcTemplate.query(sql,
                new Object[]{blockId, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)},
                new DepartmentComparativeAnalysisRowMapper());
                
        } catch (Exception e) {
            log.error("Error executing get_department_comparative_analysis: blockId={}, error={}", blockId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}
