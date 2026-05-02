package com.unsecuredapikeys.scanner;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.unsecuredapikeys.model.Pattern;
import com.unsecuredapikeys.repository.PatternRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Loads secret detection patterns from YAML file at startup
 * and seeds the database if patterns don't already exist.
 */
@Slf4j
@Component
@Lazy(false)
@RequiredArgsConstructor
public class PatternLoader {

    private final PatternRepository patternRepository;

    @PostConstruct
    public void loadPatterns() {
        if (patternRepository.count() > 0) {
            log.info("Patterns already loaded in database, skipping YAML seed");
            return;
        }

        try {
            var mapper = new ObjectMapper(new YAMLFactory());
            var resource = new ClassPathResource("patterns/secret-patterns.yml");

            try (InputStream is = resource.getInputStream()) {
                @SuppressWarnings("unchecked")
                Map<String, List<Map<String, String>>> root = mapper.readValue(is, Map.class);
                List<Map<String, String>> patternList = root.get("patterns");

                if (patternList == null || patternList.isEmpty()) {
                    log.warn("No patterns found in secret-patterns.yml");
                    return;
                }

                List<Pattern> entities = new ArrayList<>();
                for (var p : patternList) {
                    Pattern pattern = Pattern.builder()
                            .name(p.get("name"))
                            .secretType(p.get("secretType"))
                            .regex(p.get("regex"))
                            .description(p.get("description"))
                            .enabled(true)
                            .build();
                    entities.add(pattern);
                }

                patternRepository.saveAll(entities);
                log.info("Loaded {} secret detection patterns from YAML", entities.size());
            }
        } catch (Exception e) {
            log.error("Failed to load secret patterns from YAML: {}", e.getMessage(), e);
        }
    }

    /**
     * Get all enabled patterns as compiled SecretPattern records.
     */
    public List<SecretPattern> getEnabledPatterns() {
        return patternRepository.findByEnabledTrue().stream()
                .map(p -> new SecretPattern(p.getName(), p.getSecretType(), p.getRegex(), p.getDescription()))
                .toList();
    }
}
