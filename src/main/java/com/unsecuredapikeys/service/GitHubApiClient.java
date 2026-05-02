package com.unsecuredapikeys.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

/**
 * GitHub API client using WebClient for non-blocking HTTP calls.
 * Handles authentication, rate limiting, and content fetching.
 */
@Slf4j
@Service
public class GitHubApiClient {

    private final WebClient webClient;
    private final String token;

    // File extensions to scan
    private static final Set<String> SCANNABLE_EXTENSIONS = Set.of(
            ".env", ".yml", ".yaml", ".json", ".xml", ".properties",
            ".cfg", ".conf", ".ini", ".toml", ".tf", ".tfvars",
            ".py", ".js", ".ts", ".java", ".go", ".rb", ".php",
            ".sh", ".bash", ".zsh", ".dockerfile", ".docker-compose.yml"
    );

    // Max file size to scan (100KB)
    private static final int MAX_FILE_SIZE = 100 * 1024;

    public GitHubApiClient(
            @Value("${app.github.base-url}") String baseUrl,
            @Value("${app.github.token:}") String token
    ) {
        this.token = token;
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json")
                .defaultHeader(HttpHeaders.USER_AGENT, "UnsecuredApiKeys-Scanner/1.0")
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024));

        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            log.info("GitHub API client initialized with authentication");
        } else {
            log.warn("GitHub API client initialized WITHOUT authentication — rate limit: 60 req/hr");
        }

        this.webClient = builder.build();
    }

    /**
     * Search for public repositories matching the query.
     */
    public List<Map<String, Object>> searchRepositories(String query, String language, int maxResults) {
        try {
            String searchQuery = (language != null && !language.isBlank()) ? query + " language:" + language : query;

            Map<String, Object> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/repositories")
                            .queryParam("q", searchQuery)
                            .queryParam("sort", "updated")
                            .queryParam("per_page", Math.min(maxResults, 100))
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response != null && response.containsKey("items")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
                log.info("Found {} repositories for query: {}", items.size(), searchQuery);
                return items;
            }
        } catch (Exception e) {
            log.error("GitHub search failed for query '{}': {}", query, e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * Get the file tree of a repository (top-level + common config directories).
     */
    public List<Map<String, Object>> getRepositoryFiles(String repoFullName, String branch) {
        List<Map<String, Object>> scannableFiles = new ArrayList<>();

        try {
            // Get the repo tree recursively
            String treeSha = (branch != null) ? branch : "HEAD";
            List<Map<String, Object>> tree = webClient.get()
                    .uri("/repos/{repo}/git/trees/{sha}?recursive=1", repoFullName, treeSha)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .map(response -> {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> t = (List<Map<String, Object>>) response.get("tree");
                        return t != null ? t : Collections.<Map<String, Object>>emptyList();
                    })
                    .block();

            if (tree != null) {
                for (Map<String, Object> item : tree) {
                    String type = (String) item.get("type");
                    String path = (String) item.get("path");
                    Object sizeObj = item.get("size");

                    if (!"blob".equals(type) || path == null) continue;

                    // Check file size
                    int size = sizeObj instanceof Number ? ((Number) sizeObj).intValue() : 0;
                    if (size > MAX_FILE_SIZE) continue;

                    // Check if file extension is scannable
                    if (isScannableFile(path)) {
                        scannableFiles.add(item);
                    }
                }
            }

            log.debug("Found {} scannable files in {}", scannableFiles.size(), repoFullName);
        } catch (Exception e) {
            log.error("Failed to get files for repo {}: {}", repoFullName, e.getMessage());
        }

        // Limit to first 50 files per repo to avoid rate limit exhaustion
        return scannableFiles.stream().limit(50).toList();
    }

    /**
     * Get the content of a specific file.
     */
    public String getFileContent(String repoFullName, String filePath) {
        try {
            Map<String, Object> response = webClient.get()
                    .uri("/repos/{repo}/contents/{path}", repoFullName, filePath)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response != null && response.containsKey("content")) {
                String content = (String) response.get("content");
                String encoding = (String) response.get("encoding");

                if ("base64".equals(encoding)) {
                    // GitHub returns content as base64 with newlines
                    content = content.replaceAll("\\s", "");
                    return new String(Base64.getDecoder().decode(content));
                }
                return content;
            }
        } catch (Exception e) {
            log.debug("Failed to get content for {}/{}: {}", repoFullName, filePath, e.getMessage());
        }
        return null;
    }

    private boolean isScannableFile(String path) {
        String lowerPath = path.toLowerCase();

        // Always scan dotfiles and specific names
        String fileName = lowerPath.contains("/") ? lowerPath.substring(lowerPath.lastIndexOf('/') + 1) : lowerPath;
        if (fileName.startsWith(".env") || fileName.equals("dockerfile") ||
                fileName.equals("docker-compose.yml") || fileName.equals("docker-compose.yaml")) {
            return true;
        }

        // Check extension
        for (String ext : SCANNABLE_EXTENSIONS) {
            if (lowerPath.endsWith(ext)) return true;
        }
        return false;
    }
}
