package com.relacionamento.repository;

import com.relacionamento.model.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterestRepository extends JpaRepository<Interest, Long> {

    Interest findByName(String name);
}
