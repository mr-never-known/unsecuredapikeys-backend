package com.unsecuredapikeys.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scanned_repos", indexes = {
    @Index(name = "idx_scanned_repo_name", columnList = "repoName")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScannedRepo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long scanId;

    @Column(nullable = false)
    private String repoName;

    @Column(nullable = false)
    private String repoUrl;

    @Column(nullable = false)
    private LocalDateTime scannedAt;

    @Column(nullable = false)
    private boolean hasFindings;
}
