package com.impacta.dopilot.service.impl;

import com.impacta.dopilot.dto.DeviceTokenResponseDTO;
import com.impacta.dopilot.model.DeviceToken;
import com.impacta.dopilot.service.MappingService;
import org.springframework.stereotype.Service;

/**
 * Implementação do serviço responsável por converter entidades em DTOs e vice-versa
 */
@Service
public class MappingServiceImpl implements MappingService {

    /**
     * Converte uma entidade DeviceToken para DeviceTokenResponseDTO
     *
     * @param entity a entidade DeviceToken a ser convertida
     * @return o DTO correspondente
     */
    @Override
    public DeviceTokenResponseDTO toDeviceTokenResponseDTO(DeviceToken entity) {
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
