package com.unsecuredapikeys.model.dto;

import com.unsecuredapikeys.model.Finding;
import com.unsecuredapikeys.util.AuthorizationUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindingResponse {

    private Long id;
    private Long scanId;
    private String repoUrl;
    private String repoName;
    private String filePath;
    private Integer lineNumber;
    private String secretType;
    private String matchedPattern;
    private String maskedValue;
    private String unmaskedValue;  // Only shown to admins
    private Double entropy;
    private String author;
    private LocalDateTime committedAt;
    private LocalDateTime createdAt;

    public static FindingResponse fromEntity(Finding finding) {
        FindingResponse response = FindingResponse.builder()
                .id(finding.getId())
                .scanId(finding.getScan() != null ? finding.getScan().getId() : null)
                .repoUrl(finding.getRepoUrl())
                .repoName(finding.getRepoName())
                .filePath(finding.getFilePath())
                .lineNumber(finding.getLineNumber())
                .secretType(finding.getSecretType())
                .matchedPattern(finding.getMatchedPattern())
                .maskedValue(finding.getMaskedValue())
                .entropy(finding.getEntropy())
                .author(finding.getAuthor())
                .committedAt(finding.getCommittedAt())
                .createdAt(finding.getCreatedAt())
                .build();

        // Only include unmasked value if user is admin
        if (AuthorizationUtil.isCurrentUserAdmin()) {
            response.setUnmaskedValue(finding.getUnmaskedValue());
        }

        return response;
    }

    public static FindingResponse fromEntity(Finding finding, boolean includeUnmasked) {
        FindingResponse response = FindingResponse.builder()
                .id(finding.getId())
                .scanId(finding.getScan() != null ? finding.getScan().getId() : null)
                .repoUrl(finding.getRepoUrl())
                .repoName(finding.getRepoName())
                .filePath(finding.getFilePath())
                .lineNumber(finding.getLineNumber())
                .secretType(finding.getSecretType())
                .matchedPattern(finding.getMatchedPattern())
                .maskedValue(finding.getMaskedValue())
                .entropy(finding.getEntropy())
                .author(finding.getAuthor())
                .committedAt(finding.getCommittedAt())
                .createdAt(finding.getCreatedAt())
                .build();

        if (includeUnmasked && AuthorizationUtil.isCurrentUserAdmin()) {
            response.setUnmaskedValue(finding.getUnmaskedValue());
        }

        return response;
    }
}
