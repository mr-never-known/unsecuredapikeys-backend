package com.unsecuredapikeys.controller;

import com.unsecuredapikeys.model.ScannedRepo;
import com.unsecuredapikeys.model.dto.ApiResponse;
import com.unsecuredapikeys.repository.ScannedRepoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${app.api.prefix}/scanned-repos")
@RequiredArgsConstructor
public class ScannedRepoController {

    private final ScannedRepoRepository scannedRepoRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ScannedRepo>>> getScannedRepos(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean hasFindings,
            @RequestParam(required = false) Long scanId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        // Pre-format name for case-insensitive LIKE search to avoid Postgres type issues
        String searchName = (name != null && !name.trim().isEmpty()) 
            ? "%" + name.trim().toLowerCase() + "%" 
            : null;
        
        Page<ScannedRepo> result = scannedRepoRepository.findWithFilters(searchName, hasFindings, scanId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
