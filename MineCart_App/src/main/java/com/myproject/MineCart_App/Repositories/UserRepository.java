package com.myproject.MineCart_App.Repositories;

import com.myproject.MineCart_App.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository <User, Integer> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);
}
