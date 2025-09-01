package com.taskmanagement;

import com.taskmanagement.common.TaskStatus;
import com.taskmanagement.dto.TaskRequestDto;
import com.taskmanagement.dto.TaskRequestUpdateDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.exception.TaskNotFoundException;
import com.taskmanagement.model.Task;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskManagementApplicationTests {

	@Mock
	private TaskRepository taskRepository;

	@InjectMocks
	private TaskService taskService;

	private Task task;

	@BeforeEach
	void setUp() {

		task = new Task();
		task.setId("123");
		task.setTitle("Test Task");
		task.setDescription("Test Description");
		task.setStatus(TaskStatus.PENDING);
		task.setCreatedDate(LocalDateTime.now());
	}

	@Test
	void createTask() {
		TaskRequestDto request = new TaskRequestDto("New Task", "New Desc", null);
		when(taskRepository.save(any(Task.class))).thenReturn(task);

		ResponseEntity<TaskResponseDto> response = taskService.createTask(request);

		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getTitle()).isEqualTo("Test Task");

		ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
		verify(taskRepository).save(captor.capture());
		assertThat(captor.getValue().getTitle()).isEqualTo("New Task");
	}

	@Test
	void getAllTasks() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<Task> page = new PageImpl<>(List.of(task));
		when(taskRepository.findAll(pageable)).thenReturn(page);

		ResponseEntity<Page<TaskResponseDto>> response = taskService.getAllTasks(pageable);

		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getContent()).hasSize(1);
	}

	@Test
	void getTaskById() {
		when(taskRepository.findById("123")).thenReturn(Optional.of(task));

		ResponseEntity<TaskResponseDto> response = taskService.getTaskById("123");

		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getId()).isEqualTo("123");
	}

	@Test
	void getTaskByIdNotFound() {
		when(taskRepository.findById("999")).thenReturn(Optional.empty());

		assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById("999"));
	}

	@Test
	void updateTask() {
		TaskRequestUpdateDto updateRequest = new TaskRequestUpdateDto("Updated Task", "Updated Desc", TaskStatus.COMPLETED);
		when(taskRepository.findById("123")).thenReturn(Optional.of(task));
		when(taskRepository.save(any(Task.class))).thenReturn(task);

		ResponseEntity<TaskResponseDto> response = taskService.updateTask("123", updateRequest);

		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getStatus()).isEqualTo(TaskStatus.COMPLETED);
	}

	@Test
	void deleteTask() {
		when(taskRepository.existsById("123")).thenReturn(true);

		ResponseEntity<String> response = taskService.deleteTask("123");

		assertThat(response.getBody()).isEqualTo("Deleted the task with ID: 123");
		verify(taskRepository).deleteById("123");
	}

	@Test
	void deleteTaskNotFound() {
		when(taskRepository.existsById("999")).thenReturn(false);

		assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask("999"));
	}

}
