package com.relacionamento.repository;

import com.relacionamento.model.UserLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LikeRepository extends JpaRepository<UserLike, Long> {

    UserLike findByUserIdAndTargetUserId(Long userId, Long targetUserId);

    List<UserLike> findByUserId(Long userId);

    void deleteByUserIdOrTargetUserId(Long userId, Long targetUserId);
}
