package com.unsecuredapikeys.controller;

import com.unsecuredapikeys.model.Pattern;
import com.unsecuredapikeys.model.dto.ApiResponse;
import com.unsecuredapikeys.service.PatternService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${app.api.prefix}/patterns")
@RequiredArgsConstructor
public class PatternController {

    private final PatternService patternService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Pattern>>> getAllPatterns() {
        return ResponseEntity.ok(ApiResponse.ok(patternService.getAllPatterns()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Pattern>> getPatternById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(patternService.getPatternById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Pattern>> createPattern(@Valid @RequestBody Pattern pattern) {
        Pattern created = patternService.createPattern(pattern);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created, "Pattern created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Pattern>> updatePattern(
            @PathVariable Long id,
            @Valid @RequestBody Pattern pattern
    ) {
        return ResponseEntity.ok(ApiResponse.ok(patternService.updatePattern(id, pattern)));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<Pattern>> togglePattern(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(patternService.togglePattern(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePattern(@PathVariable Long id) {
        patternService.deletePattern(id);
        return ResponseEntity.noContent().build();
    }
}
