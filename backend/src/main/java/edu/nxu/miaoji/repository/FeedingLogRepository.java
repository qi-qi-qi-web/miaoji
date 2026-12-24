package edu.nxu.miaoji.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import edu.nxu.miaoji.entity.FeedingLog;

public interface FeedingLogRepository extends JpaRepository<FeedingLog, Long> {

    Page<FeedingLog> findByCatId(Long catId, Pageable pageable);

    Page<FeedingLog> findByUserId(Long userId, Pageable pageable);

    List<FeedingLog> findTop3ByCatIdOrderByFedAtDescIdDesc(Long catId);
}
