package com.unsecuredapikeys.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "findings", indexes = {
        @Index(name = "idx_findings_scan_id", columnList = "scan_id"),
        @Index(name = "idx_findings_secret_type", columnList = "secret_type"),
        @Index(name = "idx_findings_repo_url", columnList = "repo_url")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Finding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scan_id")
    private Scan scan;

    @Column(name = "repo_url", nullable = false, columnDefinition = "TEXT")
    private String repoUrl;

    @Column(name = "repo_name")
    private String repoName;

    @Column(name = "file_path", nullable = false, columnDefinition = "TEXT")
    private String filePath;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(name = "secret_type", nullable = false, length = 100)
    private String secretType;

    @Column(name = "matched_pattern")
    private String matchedPattern;

    @Column(name = "masked_value", nullable = false, columnDefinition = "TEXT")
    private String maskedValue;

    @Column(name = "unmasked_value", columnDefinition = "TEXT")
    private String unmaskedValue;

    @Column(name = "entropy")
    private Double entropy;

    @Column(name = "committed_at")
    private LocalDateTime committedAt;

    @Column(name = "author")
    private String author;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
