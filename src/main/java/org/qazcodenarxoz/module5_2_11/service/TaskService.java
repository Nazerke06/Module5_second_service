package org.qazcodenarxoz.module5_2_11.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.qazcodenarxoz.module5_2_11.controller.dto.StatusUpdateRequest;
import org.qazcodenarxoz.module5_2_11.controller.dto.TaskCreateRequest;
import org.qazcodenarxoz.module5_2_11.entity.Task;
import org.qazcodenarxoz.module5_2_11.enums.Status;
import org.qazcodenarxoz.module5_2_11.repository.TaskRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;

    public Task create(TaskCreateRequest request, Jwt jwt) {
        String username = extractUsername(jwt);
        extractUserId(jwt);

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
        extractUserId(jwt);

        Task task = getById(id);
        task.setStatus(request.status());
        task.setUpdatedBy(username);
        task.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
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
            } catch (NumberFormatException ex) {
                log.warn("Invalid userId claim format: userId='{}'", s, ex);
            }
        }
        throw new InvalidTokenClaimsException("Missing/invalid userId claim");
    }
}
