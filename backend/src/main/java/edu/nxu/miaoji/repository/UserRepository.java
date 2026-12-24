package edu.nxu.miaoji.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.nxu.miaoji.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
