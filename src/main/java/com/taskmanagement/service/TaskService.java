package com.taskmanagement.service;

import com.taskmanagement.common.TaskStatus;
import com.taskmanagement.dto.TaskRequestDto;
import com.taskmanagement.dto.TaskRequestUpdateDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.model.Task;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.taskmanagement.exception.TaskNotFoundException;
import com.taskmanagement.repository.TaskRepository;

import java.time.LocalDateTime;

@Service
public class TaskService {
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    //Method to create a task
    public ResponseEntity<TaskResponseDto> createTask(TaskRequestDto request) {
        logger.info("Creating new task with title: {}", request.getTitle());

        Task task = new Task();
        //Id will be auto-generated
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING);
        task.setCreatedDate(LocalDateTime.now());
        task.setUpdatedDate(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);
        logger.info("Task created successfully with ID: {}", savedTask.getId());

        return ResponseEntity.ok(toResponseDto(savedTask));
    }
    //Method to update the task
    public ResponseEntity<Page<TaskResponseDto>> getAllTasks(Pageable pageable) {
        logger.info("Retrieving all tasks with pagination");
        Page<Task> taskPage = taskRepository.findAll(pageable);
        return ResponseEntity.ok(taskPage.map(this::toResponseDto));
    }
    //Method to fetch task by Id
    public ResponseEntity<TaskResponseDto> getTaskById(String id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " not found"));
        return ResponseEntity.ok(toResponseDto(task));
    }

    //Method to update a task
    public ResponseEntity<TaskResponseDto> updateTask(String id, TaskRequestUpdateDto request) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " not found"));

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            existingTask.setTitle(request.getTitle());
        }

        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            existingTask.setDescription(request.getDescription());
        }

        if (request.getStatus() != null) {
            existingTask.setStatus(request.getStatus());
        }

        existingTask.setUpdatedDate(LocalDateTime.now());

        Task updatedTask = taskRepository.save(existingTask);
        logger.info("Task updated successfully with ID: {}", updatedTask.getId());

        return ResponseEntity.ok(toResponseDto(updatedTask));
    }
    //Method to delete a task
    public ResponseEntity<String> deleteTask(String id){
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task with ID " + id + " not found");
        }
        taskRepository.deleteById(id);
        return ResponseEntity.ok("Deleted the task with ID: " + id);
    }

    //Utility method to convert entity to dto
    private TaskResponseDto toResponseDto(Task task){
        TaskResponseDto taskResponseDto = new TaskResponseDto();
        taskResponseDto.setId(task.getId());
        taskResponseDto.setTitle(task.getTitle());
        taskResponseDto.setDescription(task.getDescription());
        taskResponseDto.setStatus(task.getStatus());
        taskResponseDto.setCreatedDate(task.getCreatedDate());
        taskResponseDto.setUpdatedDate(task.getUpdatedDate());
        return taskResponseDto;
    }
}
