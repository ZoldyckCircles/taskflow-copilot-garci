package com.taskflow.unit;

import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project project = new Project(2L, "App Móvil", "d", 1L, null);

    @Test
    void resumen_cuentaEstadosYVencidas() throws TaskValidationException {
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),
                tarea(2L, TaskStatus.IN_PROGRESS, null),
                tarea(3L, TaskStatus.DONE, LocalDate.now().minusDays(1))));

        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        byStatus.put(TaskStatus.TODO, 1L);
        byStatus.put(TaskStatus.IN_PROGRESS, 1L);
        byStatus.put(TaskStatus.DONE, 1L);
        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 3, byStatus, 1),
                service.resumen(project));
    }

    @Test
    void resumen_sinTareas_devuelveCerosEnTodosLosEstados() {
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of());

        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        byStatus.put(TaskStatus.TODO, 0L);
        byStatus.put(TaskStatus.IN_PROGRESS, 0L);
        byStatus.put(TaskStatus.DONE, 0L);
        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 0, byStatus, 0),
                service.resumen(project));
    }

    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", status, Priority.MED, 2L, 1L, dueDate);
    }
}
