package com.impacta.dopilot.service;

import com.impacta.dopilot.dto.DeviceTokenResponseDTO;
import com.impacta.dopilot.model.DeviceToken;

/**
 * Interface do serviço responsável por converter entidades em DTOs e vice-versa
 */
public interface MappingService {

    /**
     * Converte uma entidade DeviceToken para DeviceTokenResponseDTO
     *
     * @param entity a entidade DeviceToken a ser convertida
     * @return o DTO correspondente
     */
    DeviceTokenResponseDTO toDeviceTokenResponseDTO(DeviceToken entity);
}
