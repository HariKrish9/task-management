package com.taskmanagement.dto;

import com.taskmanagement.common.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponseDto {
    private String id;
    private String title;
    private String description;
    private TaskStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
