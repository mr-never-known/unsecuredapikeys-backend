package com.unsecuredapikeys.model.dto;

import com.unsecuredapikeys.model.Scan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanResponse {

    private Long id;
    private Scan.ScanStatus status;
    private String query;
    private Integer reposScanned;
    private Integer findingsCount;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;

    public static ScanResponse fromEntity(Scan scan) {
        return ScanResponse.builder()
                .id(scan.getId())
                .status(scan.getStatus())
                .query(scan.getQuery())
                .reposScanned(scan.getReposScanned())
                .findingsCount(scan.getFindingsCount())
                .startedAt(scan.getStartedAt())
                .completedAt(scan.getCompletedAt())
                .createdAt(scan.getCreatedAt())
                .build();
    }
}
