package com.taskflow.dto;

/**
 * Progreso de las tareas de un proyecto para GET /reports/progress.
 */
public record ProjectProgressResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        long doneTasks,
        double percentDone
) {
}
