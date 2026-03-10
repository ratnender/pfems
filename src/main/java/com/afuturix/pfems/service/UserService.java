package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.AuthResponseDTO;
import com.afuturix.pfems.entity.ProfileType;
import com.afuturix.pfems.entity.User;
import com.afuturix.pfems.entity.UserProfile;
import com.afuturix.pfems.repository.UserProfileRepository;
import com.afuturix.pfems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    /**
     * Constructs an AuthResponseDTO containing the JWT token, user details, and default profile ID.
     * If no SELF profile exists for this user, one is auto-created.
     */
    @Transactional
    public AuthResponseDTO getAuthResponse(String token, UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find or create the SELF profile
        UserProfile selfProfile = userProfileRepository
                .findByUserIdAndProfileType(user.getId(), ProfileType.SELF)
                .orElseGet(() -> {
                    log.info("Auto-creating SELF profile for user {}", user.getUsername());
                    UserProfile newProfile = UserProfile.builder()
                            .user(user)
                            .profileType(ProfileType.SELF)
                            .fullName(user.getUsername())
                            .build();
                    return userProfileRepository.save(newProfile);
                });

        return AuthResponseDTO.builder()
                .token(token)
                .userId(user.getId())
                .profileId(selfProfile.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .build();
    }
}
