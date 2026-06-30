package com.example.FileShareCollab.repository;

import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
    Optional<UserRole> findByRole(UserRole role);

}
