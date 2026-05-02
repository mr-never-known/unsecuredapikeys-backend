package com.unsecuredapikeys.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {

    private long totalScans;
    private long completedScans;
    private long runningScans;
    private long totalFindings;
    private long totalReposScanned;
    private long activePatterns;
    private Map<String, Long> findingsByType;
    private Map<String, Long> findingsByDay;
}
