package com.impacta.dopilot.repository;

import com.impacta.dopilot.model.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {

    List<DeviceToken> findByUserIdAndActiveTrue(String userId);

    Optional<DeviceToken> findByToken(String token);

    Optional<DeviceToken> findByDeviceIdAndUserId(String deviceId, String userId);

    void deleteByUserId(String userId);

    void deleteByToken(String token);
}
