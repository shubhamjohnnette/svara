package com.resuming.svara.repo;

import com.resuming.svara.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface UserRepo extends JpaRepository<Users, String> {
    Users findByUsername(String username);
}
