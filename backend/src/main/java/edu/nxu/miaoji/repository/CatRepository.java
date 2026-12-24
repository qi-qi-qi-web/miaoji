package edu.nxu.miaoji.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import edu.nxu.miaoji.entity.Cat;

public interface CatRepository extends JpaRepository<Cat, Long>, JpaSpecificationExecutor<Cat> {

    @EntityGraph(attributePaths = {"spot", "createdBy"})
    Optional<Cat> findWithDetailsById(Long id);

    long countBySpotIdAndLifeStatus(Long spotId, String lifeStatus);
}
