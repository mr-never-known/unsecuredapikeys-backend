package com.unsecuredapikeys.controller;

import com.unsecuredapikeys.model.dto.ApiResponse;
import com.unsecuredapikeys.model.dto.ScanRequest;
import com.unsecuredapikeys.model.dto.ScanResponse;
import com.unsecuredapikeys.service.ScanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${app.api.prefix}/scans")
@RequiredArgsConstructor
public class ScanController {

    private final ScanService scanService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ScanResponse>>> getAllScans(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(scanService.getAllScans(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScanResponse>> getScanById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(scanService.getScanById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScanResponse>> triggerScan(
            @Valid @RequestBody ScanRequest request
    ) {
        ScanResponse response = scanService.triggerScan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Scan triggered successfully"));
    }
}
