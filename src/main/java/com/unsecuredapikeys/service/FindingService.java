package com.unsecuredapikeys.service;

import com.unsecuredapikeys.exception.ResourceNotFoundException;
import com.unsecuredapikeys.model.dto.FindingResponse;
import com.unsecuredapikeys.repository.FindingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindingService {

    private final FindingRepository findingRepository;

    @Transactional(readOnly = true)
    public Page<FindingResponse> getAllFindings(Pageable pageable) {
        return findingRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(FindingResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public FindingResponse getFindingById(Long id) {
        return findingRepository.findById(id)
                .map(FindingResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Finding", id));
    }

    @Transactional(readOnly = true)
    public Page<FindingResponse> getFindingsByScanId(Long scanId, Pageable pageable) {
        return findingRepository.findByScanIdOrderByCreatedAtDesc(scanId, pageable)
                .map(FindingResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<FindingResponse> getFindingsByType(String secretType, Pageable pageable) {
        return findingRepository.findBySecretTypeOrderByCreatedAtDesc(secretType, pageable)
                .map(FindingResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<FindingResponse> searchByRepo(String repoUrl, Pageable pageable) {
        return findingRepository.findByRepoUrlContaining(repoUrl, pageable)
                .map(FindingResponse::fromEntity);
    }
}
