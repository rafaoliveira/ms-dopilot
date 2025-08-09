package com.impacta.dopilot.dto;

/**
 * Enum que representa as possíveis categorias de uma tarefa na camada de apresentação.
 * Isso evita o vazamento da entidade Task para os controladores e DTOs.
 */
public enum TaskCategoryDTO {
    TRABALHO,
    PESSOAL,
    SAUDE,
    ESTUDOS
}
