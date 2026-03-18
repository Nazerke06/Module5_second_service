package org.qazcodenarxoz.module5_2_11.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qazcodenarxoz.module5_2_11.controller.dto.StatusUpdateRequest;
import org.qazcodenarxoz.module5_2_11.controller.dto.TaskCreateRequest;
import org.qazcodenarxoz.module5_2_11.controller.dto.TaskResponse;
import org.qazcodenarxoz.module5_2_11.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskCreateRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return TaskResponse.from(taskService.create(request, jwt));
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable long id) {
        return TaskResponse.from(taskService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public TaskResponse updateStatus(@PathVariable long id,
                                     @Valid @RequestBody StatusUpdateRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return TaskResponse.from(taskService.updateStatus(id, request, jwt));
    }
}
