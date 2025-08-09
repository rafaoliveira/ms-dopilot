package com.impacta.dopilot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * DTO genérico para representar recursos paginados na API.
 * Segue as melhores práticas de mercado para paginação em APIs REST.
 *
 * @param <T> O tipo do conteúdo paginado
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageDTO<T> {
    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean empty;
    private PageMetadata metadata;

    /**
     * Classe interna para representar metadados da paginação,
     * útil para incluir links HATEOAS ou outros metadados relevantes.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageMetadata {
        private String sort;
        private String sortDirection;
    }

    /**
     * Método de fábrica para converter um objeto Page do Spring em PageDTO
     */
    public static <U> PageDTO<U> fromPage(Page<U> page, String sort, String direction) {
        PageMetadata metadata = PageMetadata.builder()
                .sort(sort)
                .sortDirection(direction)
                .build();

        return PageDTO.<U>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .empty(page.isEmpty())
                .metadata(metadata)
                .build();
    }
}
