package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.dto.TaskStatsResponse;
import com.example.taskmanager.model.Priority;
import com.example.taskmanager.model.TaskStatus;

import java.util.List;

public interface TaskService {

    List<TaskResponse> getAllTasks(TaskStatus status, Priority priority);

    TaskResponse getTaskById(Long id);

    TaskResponse createTask(TaskRequest request);

    TaskResponse updateTask(Long id, TaskRequest request);

    void deleteTask(Long id);

    TaskStatsResponse getTaskStats();
}
