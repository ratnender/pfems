package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.ProfileType;
import com.afuturix.pfems.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    @Query("SELECT p FROM UserProfile p WHERE p.user.id = :userId AND p.deletedAt IS NULL")
    List<UserProfile> findActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT p FROM UserProfile p WHERE p.user.id = :userId AND p.profileType = :profileType AND p.deletedAt IS NULL")
    Optional<UserProfile> findByUserIdAndProfileType(@Param("userId") Long userId, @Param("profileType") ProfileType profileType);

    Optional<UserProfile> findByPanNumber(String panNumber);
}

