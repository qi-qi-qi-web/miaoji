package edu.nxu.miaoji.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.nxu.miaoji.entity.Spot;

public interface SpotRepository extends JpaRepository<Spot, Long> {

    List<Spot> findAllByPublicVisibleOrderByIdAsc(Boolean publicVisible);

    Optional<Spot> findByIdAndPublicVisible(Long id, Boolean publicVisible);
}
