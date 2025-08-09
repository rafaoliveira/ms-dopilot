package com.impacta.dopilot.repository;

import com.impacta.dopilot.model.Task;
import com.impacta.dopilot.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TaskRepositoryCustom {

    Page<Task> findTasksWithFilters(String userId, TaskStatus status,
                                  LocalDate startDate, LocalDate endDate, String title,
                                  Pageable pageable);
}
