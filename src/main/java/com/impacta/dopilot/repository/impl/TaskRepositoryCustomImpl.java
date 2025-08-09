package com.impacta.dopilot.repository.impl;

import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import com.impacta.dopilot.repository.TaskRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Slf4j
public class TaskRepositoryCustomImpl implements TaskRepositoryCustom {

    private final EntityManager entityManager;

    @Override
    public Page<Task> findTasksWithFilters(String userId, TaskStatus status,
                                         LocalDate startDate, LocalDate endDate, String title,
                                         Pageable pageable) {

        log.debug("findTasksWithFilters called with userId: {}, status: {}, startDate: {}, endDate: {}, title: {}",
                  userId, status, startDate, endDate, title);

        System.out.println("====================================================");
        System.out.println(userId);

        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Task> query = cb.createQuery(Task.class);
            Root<Task> task = query.from(Task.class);

            List<Predicate> predicates = new ArrayList<>();

            // Filtro obrigatório por userId
            predicates.add(cb.equal(task.get("userId"), userId));

            // Filtro opcional por status
            if (status != null) {
                predicates.add(cb.equal(task.get("status"), status));
            }

            // Filtro opcional por data de início
            if (startDate != null) {
                LocalDateTime startDateTime = startDate.atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(task.get("dueDate"), startDateTime));
            }

            // Filtro opcional por data de fim
            if (endDate != null) {
                LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
                predicates.add(cb.lessThanOrEqualTo(task.get("dueDate"), endDateTime));
            }

            // Filtro opcional por título (busca parcial, case-insensitive)
            if (title != null && !title.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(task.get("title")), "%" + title.toLowerCase() + "%"));
            }

            // Aplicar todos os predicates
            query.where(predicates.toArray(new Predicate[0]));

            // Aplicar ordenação
            if (pageable.getSort().isSorted()) {
                List<Order> orders = new ArrayList<>();
                pageable.getSort().forEach(order -> {
                    if (order.isAscending()) {
                        orders.add(cb.asc(task.get(order.getProperty())));
                    } else {
                        orders.add(cb.desc(task.get(order.getProperty())));
                    }
                });
                query.orderBy(orders);
            } else {
                // Ordenação padrão por dueDate
                query.orderBy(cb.asc(task.get("dueDate")));
            }

            // Executar query com paginação
            TypedQuery<Task> typedQuery = entityManager.createQuery(query);
            typedQuery.setFirstResult((int) pageable.getOffset());
            typedQuery.setMaxResults(pageable.getPageSize());

            log.debug("Executing query with offset: {} and maxResults: {}", pageable.getOffset(), pageable.getPageSize());

            List<Task> tasks = typedQuery.getResultList();

            log.debug("Found {} tasks", tasks.size());

            // Contar total de elementos
            long total = countTasksWithFilters(userId, status, startDate, endDate, title);

            log.debug("Total count: {}", total);

            return new PageImpl<>(tasks, pageable, total);

        } catch (Exception e) {
            log.error("Error in findTasksWithFilters", e);
            throw new RuntimeException("Erro ao buscar tarefas", e);
        }
    }

    private long countTasksWithFilters(String userId, TaskStatus status,
                                     LocalDate startDate, LocalDate endDate, String title) {

        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
            Root<Task> task = countQuery.from(Task.class);

            List<Predicate> predicates = new ArrayList<>();

            // Mesmos filtros da query principal
            predicates.add(cb.equal(task.get("userId"), userId));

            if (status != null) {
                predicates.add(cb.equal(task.get("status"), status));
            }

            if (startDate != null) {
                LocalDateTime startDateTime = startDate.atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(task.get("dueDate"), startDateTime));
            }

            if (endDate != null) {
                LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
                predicates.add(cb.lessThanOrEqualTo(task.get("dueDate"), endDateTime));
            }

            // Filtro opcional por título (busca parcial, case-insensitive)
            if (title != null && !title.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(task.get("title")), "%" + title.toLowerCase() + "%"));
            }

            countQuery.select(cb.count(task));
            countQuery.where(predicates.toArray(new Predicate[0]));

            return entityManager.createQuery(countQuery).getSingleResult();

        } catch (Exception e) {
            log.error("Error in countTasksWithFilters", e);
            throw new RuntimeException("Erro ao contar tarefas", e);
        }
    }
}
