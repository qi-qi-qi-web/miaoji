package edu.nxu.miaoji.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.nxu.miaoji.entity.CatPhoto;

public interface CatPhotoRepository extends JpaRepository<CatPhoto, Long> {

    List<CatPhoto> findByCatIdOrderBySortOrderAscIdAsc(Long catId);
}
