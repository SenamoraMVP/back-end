package com.relacionamento.repository;

import com.relacionamento.model.UserMatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<UserMatch, Long> {

    boolean existsByUser1IdAndUser2Id(Long user1Id, Long user2Id);

    List<UserMatch> findByUser1IdOrUser2IdOrderByCreatedAtDesc(Long user1Id, Long user2Id);

    void deleteByUser1IdOrUser2Id(Long user1Id, Long user2Id);
}
