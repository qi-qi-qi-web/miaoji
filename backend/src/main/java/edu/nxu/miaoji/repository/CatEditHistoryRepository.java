package edu.nxu.miaoji.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import edu.nxu.miaoji.entity.CatEditHistory;

public interface CatEditHistoryRepository extends JpaRepository<CatEditHistory, Long> {

    Page<CatEditHistory> findByCatId(Long catId, Pageable pageable);
}
