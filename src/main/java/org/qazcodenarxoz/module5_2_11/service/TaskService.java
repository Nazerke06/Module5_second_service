package org.qazcodenarxoz.module5_2_11.service;

import lombok.RequiredArgsConstructor;
import org.qazcodenarxoz.module5_2_11.controller.dto.StatusUpdateRequest;
import org.qazcodenarxoz.module5_2_11.controller.dto.TaskCreateRequest;
import org.qazcodenarxoz.module5_2_11.entity.Task;
import org.qazcodenarxoz.module5_2_11.enums.Status;
import org.qazcodenarxoz.module5_2_11.repository.TaskRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public Task create(TaskCreateRequest request, Jwt jwt) {
        String username = extractUsername(jwt);
        extractUserId(jwt); // required claim, used for validation/logic

        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(Status.NEW);
        task.setCreatedBy(username);

        return taskRepository.save(task);
    }

    public Task getById(long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task updateStatus(long id, StatusUpdateRequest request, Jwt jwt) {
        String username = extractUsername(jwt);
        extractUserId(jwt); // required claim, used for validation/logic

        Task task = getById(id);
        task.setStatus(request.status());
        task.setUpdatedBy(username);
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    private static String extractUsername(Jwt jwt) {
        String sub = jwt.getSubject();
        if (sub == null || sub.isBlank()) {
            throw new InvalidTokenClaimsException("Missing sub claim");
        }
        return sub;
    }

    private static long extractUserId(Jwt jwt) {
        Object claim = jwt.getClaims().get("userId");
        if (claim instanceof Number n) {
            return n.longValue();
        }
        if (claim instanceof String s) {
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ignored) {
                // fallthrough
            }
        }
        throw new InvalidTokenClaimsException("Missing/invalid userId claim");
    }
}

