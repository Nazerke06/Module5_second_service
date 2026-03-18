package org.qazcodenarxoz.module5_2_11.repository;

import org.qazcodenarxoz.module5_2_11.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
