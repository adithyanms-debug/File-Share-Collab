package com.example.FileShareCollab.service.jwt;

import com.example.FileShareCollab.dto.authDto.AuthenticationResponse;
import com.example.FileShareCollab.dto.authDto.RegisterRequestDto;
import com.example.FileShareCollab.dto.userDto.UserDto;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.RefreshToken;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.UserRole;
import com.example.FileShareCollab.repository.FolderRepository;
import com.example.FileShareCollab.repository.RefreshTokenRepository;
import com.example.FileShareCollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final FolderRepository folderRepository;

    @Transactional
    public AuthenticationResponse registerUser(RegisterRequestDto registerRequestDto) {
        User user = User.builder()
                .username(registerRequestDto.getUsername())
                .email(registerRequestDto.getEmail())
                .password(passwordEncoder.encode(registerRequestDto.getPassword()))
                .role(UserRole.USER)
                .storageUsed(0L)
                .storageQuota(5L * 1024 * 1024 * 1024)
                .build();

        // Save user and flush so the generated id is available immediately
        User savedUser = userRepository.saveAndFlush(user);

        Folder rootFolder = Folder.builder()
                .name("root")
                .path("/root")
                .isRoot(true)
                .owner(savedUser)
                .build();

        Folder savedRoot = folderRepository.save(rootFolder);

        // Debug prints to verify persistence (can be removed later)
        try {
            System.out.println("SAVED USER ID → " + savedUser.getId());
            System.out.println("SAVED ROOT FOLDER ID → " + savedRoot.getId());
        } catch (Exception ignored) {
        }

        // Use the persisted user when generating tokens
        String accessToken = jwtService.generateAccessToken(savedUser);
        String refreshToken = jwtService.generateRefreshToken(savedUser);

        return new AuthenticationResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthenticationResponse loginUser(RegisterRequestDto registerRequestDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registerRequestDto.getEmail(),
                        registerRequestDto.getPassword()
                )
        );

        User user = userRepository.findByEmail(registerRequestDto.getEmail())
                .orElseThrow(() -> new RuntimeException());

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Transactional
    public AuthenticationResponse refreshToken(String requestToken) {
        RefreshToken refreshToken = refreshTokenService.findByToken(requestToken)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();

        String newAccessToken = jwtService.generateAccessToken(user);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);

        refreshTokenRepository.delete(refreshToken);

        return AuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .build();
    }

    public UserDto getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found"));

        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .storageUsed(user.getStorageUsed())
                .StorageQuota(user.getStorageQuota())
                .build();
    }
}
