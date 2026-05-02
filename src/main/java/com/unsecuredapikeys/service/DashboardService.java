package com.unsecuredapikeys.service;

import com.unsecuredapikeys.model.dto.DashboardStats;
import com.unsecuredapikeys.model.Scan;
import com.unsecuredapikeys.repository.FindingRepository;
import com.unsecuredapikeys.repository.PatternRepository;
import com.unsecuredapikeys.repository.ScanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ScanRepository scanRepository;
    private final FindingRepository findingRepository;
    private final PatternRepository patternRepository;

    @Transactional(readOnly = true)
    public DashboardStats getStats() {
        // Findings by type
        Map<String, Long> findingsByType = new LinkedHashMap<>();
        for (Object[] row : findingRepository.countBySecretType()) {
            findingsByType.put((String) row[0], (Long) row[1]);
        }

        // Findings by day
        Map<String, Long> findingsByDay = new LinkedHashMap<>();
        for (Object[] row : findingRepository.countByDay()) {
            findingsByDay.put(row[0].toString(), (Long) row[1]);
        }

        return DashboardStats.builder()
                .totalScans(scanRepository.count())
                .completedScans(scanRepository.countByStatus(Scan.ScanStatus.COMPLETED))
                .runningScans(scanRepository.countByStatus(Scan.ScanStatus.RUNNING))
                .totalFindings(findingRepository.count())
                .totalReposScanned(scanRepository.sumReposScanned())
                .activePatterns(patternRepository.countByEnabledTrue())
                .findingsByType(findingsByType)
                .findingsByDay(findingsByDay)
                .build();
    }
}
