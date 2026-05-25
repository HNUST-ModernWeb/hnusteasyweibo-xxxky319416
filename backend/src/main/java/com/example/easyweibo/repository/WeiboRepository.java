
package com.example.easyweibo.repository;

import com.example.easyweibo.entity.Weibo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeiboRepository extends JpaRepository<Weibo, Long> {

    Page<Weibo> findByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    List<Weibo> findByUserIdAndDeletedFalseOrderByCreatedAtDesc(Long userId);

    Page<Weibo> findByUserIdAndDeletedFalseOrderByCreatedAtDesc(Long userId, Pageable pageable);
}