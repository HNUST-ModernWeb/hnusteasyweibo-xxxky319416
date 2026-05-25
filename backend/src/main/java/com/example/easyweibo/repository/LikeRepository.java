
package com.example.easyweibo.repository;

import com.example.easyweibo.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserIdAndWeiboId(Long userId, Long weiboId);

    boolean existsByUserIdAndWeiboId(Long userId, Long weiboId);

    long countByWeiboId(Long weiboId);
}