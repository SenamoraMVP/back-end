package com.relacionamento.repository;

import com.relacionamento.model.Preference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenceRepository extends JpaRepository<Preference, Long> {

    Preference findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
