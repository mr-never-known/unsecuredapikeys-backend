package com.unsecuredapikeys.service;

import com.unsecuredapikeys.exception.ResourceNotFoundException;
import com.unsecuredapikeys.model.Finding;
import com.unsecuredapikeys.model.Scan;
import com.unsecuredapikeys.model.dto.ScanRequest;
import com.unsecuredapikeys.model.dto.ScanResponse;
import com.unsecuredapikeys.repository.ScanRepository;
import com.unsecuredapikeys.repository.ScannedRepoRepository;
import com.unsecuredapikeys.scanner.SecretScanner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScanService {

    private final ScanRepository scanRepository;
    private final GitHubApiClient gitHubApiClient;
    private final SecretScanner secretScanner;
    private final ScannedRepoRepository scannedRepoRepository;

    @Transactional(readOnly = true)
    public Page<ScanResponse> getAllScans(Pageable pageable) {
        return scanRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(ScanResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ScanResponse getScanById(Long id) {
        Scan scan = scanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scan", id));
        return ScanResponse.fromEntity(scan);
    }

    /**
     * Trigger a new scan. Creates the scan record synchronously,
     * then runs the actual scanning asynchronously.
     */
    @Transactional
    public ScanResponse triggerScan(ScanRequest request) {
        Scan scan = Scan.builder()
                .query(request.getQuery())
                .status(Scan.ScanStatus.PENDING)
                .build();
        scan = scanRepository.save(scan);
        log.info("Scan created id={} query={}", scan.getId(), scan.getQuery());

        // Kick off async scan
        executeScanAsync(scan.getId(), request);

        return ScanResponse.fromEntity(scan);
    }

    /**
     * Execute scan asynchronously using virtual threads.
     * This method runs in a separate thread and won't block the API response.
     */
    @Async
    @Transactional
    public void executeScanAsync(Long scanId, ScanRequest request) {
        Scan scan = scanRepository.findById(scanId).orElse(null);
        if (scan == null) {
            log.error("Scan not found for async execution: id={}", scanId);
            return;
        }

        try {
            scan.setStatus(Scan.ScanStatus.RUNNING);
            scan.setStartedAt(LocalDateTime.now());
            scanRepository.save(scan);

            log.info("Scan started id={} query={}", scanId, request.getQuery());

            // Search GitHub for repositories matching the query
            int maxRepos = request.getMaxRepos() != null ? request.getMaxRepos() : 5;
            List<Map<String, Object>> repos = gitHubApiClient.searchRepositories(
                    request.getQuery(),
                    request.getLanguage(),
                    maxRepos
            );

            int totalFindings = 0;

            for (Map<String, Object> repo : repos) {
                String repoFullName = (String) repo.get("full_name");
                String repoUrl = (String) repo.get("html_url");

                // Skip if repo was previously scanned and found clean
                if (scannedRepoRepository.existsByRepoNameAndHasFindingsIsFalse(repoFullName)) {
                    log.info("Skipping clean repo (already scanned): {}", repoFullName);
                    continue;
                }

                log.info("Scanning repo: {}", repoFullName);

                // Get file contents from the repo
                String defaultBranch = (String) repo.get("default_branch");
                List<Map<String, Object>> files = gitHubApiClient.getRepositoryFiles(repoFullName, defaultBranch);

                int repoFindings = 0;

                for (Map<String, Object> file : files) {
                    String filePath = (String) file.get("path");
                    String content = gitHubApiClient.getFileContent(repoFullName, filePath);

                    if (content == null || content.isBlank()) continue;

                    // Run secret scanner
                    var matches = secretScanner.scan(content, filePath);

                    for (var match : matches) {
                        Finding finding = Finding.builder()
                                .scan(scan)
                                .repoUrl(repoUrl)
                                .repoName(repoFullName)
                                .filePath(match.filePath())
                                .lineNumber(match.lineNumber())
                                .secretType(match.secretType())
                                .matchedPattern(match.patternName())
                                .unmaskedValue(match.unmaskedValue())
                                .maskedValue(match.maskedValue())
                                .entropy(match.entropy())
                                .build();
                        scan.getFindings().add(finding);
                        totalFindings++;
                        repoFindings++;
                    }
                }

                // Update scan history for this repo
                var scannedRepo = scannedRepoRepository.findByRepoName(repoFullName)
                        .orElse(com.unsecuredapikeys.model.ScannedRepo.builder().repoName(repoFullName).build());
                
                scannedRepo.setScanId(scanId);
                scannedRepo.setRepoUrl(repoUrl);
                scannedRepo.setScannedAt(LocalDateTime.now());
                scannedRepo.setHasFindings(repoFindings > 0);
                scannedRepoRepository.save(scannedRepo);
            }

            scan.setReposScanned(repos.size());
            scan.setFindingsCount(totalFindings);
            scan.setStatus(Scan.ScanStatus.COMPLETED);
            scan.setCompletedAt(LocalDateTime.now());
            scanRepository.save(scan);

            log.info("Scan completed id={} repos={} findings={}", scanId, repos.size(), totalFindings);

        } catch (Exception e) {
            log.error("Scan failed id={}: {}", scanId, e.getMessage(), e);
            scan.setStatus(Scan.ScanStatus.FAILED);
            scan.setCompletedAt(LocalDateTime.now());
            scanRepository.save(scan);
        }
    }

    /**
     * Trigger an automated scan (e.g., from scheduler).
     * Similar to triggerScan but for background/admin-initiated scans.
     */
    @Transactional
    public void triggerAutoScan(ScanRequest request) {
        Scan scan = Scan.builder()
                .query(request.getQuery())
                .status(Scan.ScanStatus.PENDING)
                .build();
        scan = scanRepository.save(scan);
        log.info("Auto-scan created id={} query={}", scan.getId(), scan.getQuery());

        // Kick off async scan
        executeScanAsync(scan.getId(), request);
    }
}
