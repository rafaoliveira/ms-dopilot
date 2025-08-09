package com.impacta.dopilot.mapper;

import com.impacta.dopilot.dto.DeviceTokenResponseDTO;
import com.impacta.dopilot.model.DeviceToken;

/**
 * Classe responsável por mapear entidades DeviceToken para DTOs e vice-versa.
 */
public class DeviceTokenMapper {

    /**
     * Converte uma entidade DeviceToken para DeviceTokenResponseDTO
     */
    public static DeviceTokenResponseDTO toDto(DeviceToken entity) {
        if (entity == null) {
            return null;
        }

        return DeviceTokenResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .token(entity.getToken())
                .deviceId(entity.getDeviceId())
                .deviceModel(entity.getDeviceModel())
                .platform(entity.getPlatform())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
