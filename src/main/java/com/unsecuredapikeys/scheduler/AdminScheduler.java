package com.unsecuredapikeys.scheduler;

import com.unsecuredapikeys.model.dto.ScanRequest;
import com.unsecuredapikeys.service.ScanService;
import com.unsecuredapikeys.util.AuthorizationUtil;
import com.unsecuredapikeys.model.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Scheduled tasks for administrative actions
 * - Runs automated scans every 2 hours targeting ~5000 popular repositories
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminScheduler {

    private final ScanService scanService;
    private static final int AUTO_SCAN_REPO_LIMIT = 5000;

    /**
     * Auto-scan popular repositories every 2 hours
     * Targets high-visibility repos to maximize detection of exposed secrets
     * Triggered at: 00:00, 02:00, 04:00, etc. UTC
     */
    @Scheduled(cron = "0 0 */2 * * *", zone = "UTC")
    public void triggerAutoScan() {
        try {
            log.info("Starting automated 2-hour scan for {} repositories", AUTO_SCAN_REPO_LIMIT);

            // Create admin context
            AuthorizationUtil.setCurrentUserRole(UserRole.ADMIN);

            // Build scan request for popular repos
            ScanRequest scanRequest = ScanRequest.builder()
                    .query("stars:>10000 language:java language:python language:javascript")
                    .maxRepos(AUTO_SCAN_REPO_LIMIT)
                    .build();

            // Trigger scan
            scanService.triggerAutoScan(scanRequest);

            log.info("Automated scan triggered successfully");

        } catch (Exception e) {
            log.error("Error during automated scan execution: {}", e.getMessage(), e);
        } finally {
            // Clean up context
            AuthorizationUtil.clearCurrentUser();
        }
    }

    /**
     * Alternative auto-scan targeting specific languages/frameworks
     * Can be enabled by adding another @Scheduled method
     */
    @Scheduled(cron = "0 0 4 * * *", zone = "UTC") // Runs daily at 4 AM UTC
    public void triggerLanguageSpecificAutoScan() {
        try {
            log.info("Starting language-specific automated scan");

            AuthorizationUtil.setCurrentUserRole(UserRole.ADMIN);

            // Focus on high-risk languages for secret exposure
            String[] queries = {
                    "stars:>5000 language:go", // Go - often has config files
                    "stars:>5000 language:rust", // Rust - rising popularity
                    "stars:>5000 language:typescript", // TypeScript - web development
            };

            // Distribute across multiple scans to avoid overwhelming the system
            for (String query : queries) {
                try {
                    ScanRequest scanRequest = ScanRequest.builder()
                            .query(query)
                            .maxRepos(1000)
                            .build();

                    scanService.triggerAutoScan(scanRequest);
                    log.info("Triggered scan for query: {}", query);

                    // Add small delay between scans (1 second)
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Language-specific scan interrupted");
                    break;
                }
            }

            log.info("Language-specific automated scans completed");

        } catch (Exception e) {
            log.error("Error during language-specific scan execution: {}", e.getMessage(), e);
        } finally {
            AuthorizationUtil.clearCurrentUser();
        }
    }
}
