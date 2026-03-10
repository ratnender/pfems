package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findByToken(String token);

    @Query("SELECT o FROM PasswordResetOtp o WHERE o.token = :token AND o.status = 'PENDING'")
    Optional<PasswordResetOtp> findPendingByToken(@Param("token") String token);

    @Query("SELECT o FROM PasswordResetOtp o WHERE o.token = :token AND o.status = 'VERIFIED'")
    Optional<PasswordResetOtp> findVerifiedByToken(@Param("token") String token);

    @Query("SELECT o FROM PasswordResetOtp o WHERE o.user.id = :userId AND o.status = 'PENDING' AND o.expiresAt > :now")
    List<PasswordResetOtp> findActivePendingByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(o) FROM PasswordResetOtp o WHERE o.user.id = :userId AND o.createdAt > :since")
    long countRecentRequestsByUserId(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    @Modifying
    @Query("UPDATE PasswordResetOtp o SET o.status = 'EXPIRED' WHERE o.status = 'PENDING' AND o.expiresAt < :now")
    int expireOldOtps(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE PasswordResetOtp o SET o.status = 'EXPIRED' WHERE o.user.id = :userId AND o.status = 'PENDING'")
    int invalidateAllPendingForUser(@Param("userId") Long userId);
}

