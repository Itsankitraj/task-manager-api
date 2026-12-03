package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.dto.TaskStatsResponse;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.model.Priority;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = Task.builder()
                .id(1L)
                .title("Write unit tests")
                .description("Cover service layer with JUnit 5 and Mockito")
                .priority(Priority.HIGH)
                .status(TaskStatus.TODO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllTasks_noFilters_returnsAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<TaskResponse> result = taskService.getAllTasks(null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Write unit tests");
        verify(taskRepository).findAll();
    }

    @Test
    void getAllTasks_withStatusFilter_returnsFilteredTasks() {
        when(taskRepository.findByStatus(TaskStatus.TODO)).thenReturn(List.of(sampleTask));

        List<TaskResponse> result = taskService.getAllTasks(TaskStatus.TODO, null);

        assertThat(result).hasSize(1);
        verify(taskRepository).findByStatus(TaskStatus.TODO);
    }

    @Test
    void getAllTasks_withPriorityFilter_returnsFilteredTasks() {
        when(taskRepository.findByPriority(Priority.HIGH)).thenReturn(List.of(sampleTask));

        List<TaskResponse> result = taskService.getAllTasks(null, Priority.HIGH);

        assertThat(result).hasSize(1);
        verify(taskRepository).findByPriority(Priority.HIGH);
    }

    @Test
    void getTaskById_existingId_returnsTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        TaskResponse result = taskService.getTaskById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Write unit tests");
    }

    @Test
    void getTaskById_nonExistingId_throwsResourceNotFoundException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createTask_validRequest_returnsSavedTask() {
        TaskRequest request = TaskRequest.builder()
                .title("Write unit tests")
                .description("Cover service layer with JUnit 5 and Mockito")
                .priority(Priority.HIGH)
                .status(TaskStatus.TODO)
                .build();

        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskResponse result = taskService.createTask(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_existingId_updatesAndReturnsTask() {
        TaskRequest request = TaskRequest.builder()
                .title("Updated title")
                .description("Updated description")
                .priority(Priority.LOW)
                .status(TaskStatus.DONE)
                .build();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskResponse result = taskService.updateTask(1L, request);

        assertThat(result.getTitle()).isEqualTo("Updated title");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
        verify(taskRepository).save(sampleTask);
    }

    @Test
    void deleteTask_existingId_deletesTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(sampleTask);
    }

    @Test
    void getTaskStats_returnsCorrectCounts() {
        when(taskRepository.countByStatus(TaskStatus.TODO)).thenReturn(2L);
        when(taskRepository.countByStatus(TaskStatus.IN_PROGRESS)).thenReturn(1L);
        when(taskRepository.countByStatus(TaskStatus.DONE)).thenReturn(3L);

        TaskStatsResponse stats = taskService.getTaskStats();

        assertThat(stats.getTotalTasks()).isEqualTo(6L);
        assertThat(stats.getTodoCount()).isEqualTo(2L);
        assertThat(stats.getInProgressCount()).isEqualTo(1L);
        assertThat(stats.getDoneCount()).isEqualTo(3L);
    }
}
