package com.example.FileShareCollab.repository;

import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.RefreshToken;
import com.example.FileShareCollab.entity.User;
import jdk.dynalink.linker.LinkerServices;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}
