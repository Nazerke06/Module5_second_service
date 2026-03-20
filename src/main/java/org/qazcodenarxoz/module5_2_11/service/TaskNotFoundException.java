package org.qazcodenarxoz.module5_2_11.service;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(long id) {
        super("Task not found: " + id);
    }
}

