package com.unsecuredapikeys.repository;

import com.unsecuredapikeys.model.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatternRepository extends JpaRepository<Pattern, Long> {

    List<Pattern> findByEnabledTrue();

    Optional<Pattern> findByName(String name);

    boolean existsByName(String name);

    long countByEnabledTrue();
}
