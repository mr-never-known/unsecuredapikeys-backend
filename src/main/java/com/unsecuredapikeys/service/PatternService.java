package com.unsecuredapikeys.service;

import com.unsecuredapikeys.exception.ResourceNotFoundException;
import com.unsecuredapikeys.model.Pattern;
import com.unsecuredapikeys.repository.PatternRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatternService {

    private final PatternRepository patternRepository;

    @Transactional(readOnly = true)
    public List<Pattern> getAllPatterns() {
        return patternRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pattern getPatternById(Long id) {
        return patternRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pattern", id));
    }

    @Transactional
    public Pattern createPattern(Pattern pattern) {
        if (patternRepository.existsByName(pattern.getName())) {
            throw new IllegalArgumentException("Pattern with name '" + pattern.getName() + "' already exists");
        }
        // Validate regex compiles
        try {
            java.util.regex.Pattern.compile(pattern.getRegex());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid regex pattern: " + e.getMessage());
        }
        return patternRepository.save(pattern);
    }

    @Transactional
    public Pattern updatePattern(Long id, Pattern updated) {
        Pattern existing = getPatternById(id);
        existing.setName(updated.getName());
        existing.setSecretType(updated.getSecretType());
        existing.setRegex(updated.getRegex());
        existing.setDescription(updated.getDescription());
        existing.setEnabled(updated.getEnabled());
        return patternRepository.save(existing);
    }

    @Transactional
    public void deletePattern(Long id) {
        if (!patternRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pattern", id);
        }
        patternRepository.deleteById(id);
    }

    @Transactional
    public Pattern togglePattern(Long id) {
        Pattern pattern = getPatternById(id);
        pattern.setEnabled(!pattern.getEnabled());
        return patternRepository.save(pattern);
    }
}
