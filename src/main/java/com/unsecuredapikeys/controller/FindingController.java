package com.unsecuredapikeys.controller;

import com.unsecuredapikeys.exception.UnauthorizedException;
import com.unsecuredapikeys.model.dto.ApiResponse;
import com.unsecuredapikeys.model.dto.FindingResponse;
import com.unsecuredapikeys.service.FindingService;
import com.unsecuredapikeys.util.AuthorizationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${app.api.prefix}/findings")
@RequiredArgsConstructor
public class FindingController {

    private final FindingService findingService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FindingResponse>>> getAllFindings(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Long scanId,
            @RequestParam(required = false) String secretType,
            @RequestParam(required = false) String repo
    ) {
        Page<FindingResponse> results;

        if (scanId != null) {
            results = findingService.getFindingsByScanId(scanId, pageable);
        } else if (secretType != null) {
            results = findingService.getFindingsByType(secretType, pageable);
        } else if (repo != null) {
            results = findingService.searchByRepo(repo, pageable);
        } else {
            results = findingService.getAllFindings(pageable);
        }

        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FindingResponse>> getFindingById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(findingService.getFindingById(id)));
    }

    /**
     * Get finding with unmasked value (admin only)
     */
    @GetMapping("/{id}/unmasked")
    public ResponseEntity<ApiResponse<FindingResponse>> getFindingUnmasked(@PathVariable Long id) {
        // Verify admin access
        if (!AuthorizationUtil.isCurrentUserAdmin()) {
            throw new UnauthorizedException("Only administrators can view unmasked secrets");
        }

        FindingResponse finding = findingService.getFindingById(id);
        return ResponseEntity.ok(ApiResponse.ok(
                finding,
                "Unmasked secret value is included in response"
        ));
    }

    /**
     * Export findings by scan with unmasked values (admin only)
     */
    @GetMapping("/scan/{scanId}/export")
    public ResponseEntity<ApiResponse<Page<FindingResponse>>> exportFindingsUnmasked(
            @PathVariable Long scanId,
            @PageableDefault(size = 100) Pageable pageable
    ) {
        // Verify admin access
        if (!AuthorizationUtil.isCurrentUserAdmin()) {
            throw new UnauthorizedException("Only administrators can export unmasked secrets");
        }

        Page<FindingResponse> results = findingService.getFindingsByScanId(scanId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(
                results,
                "Exported findings with unmasked values for admin user"
        ));
    }
}
