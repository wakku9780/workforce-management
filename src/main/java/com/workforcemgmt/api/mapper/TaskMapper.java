package com.workforcemgmt.api.mapper;

import com.workforcemgmt.api.dto.TaskDto;
import com.workforcemgmt.api.model.Task;

public class TaskMapper {
    public static TaskDto toDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setStatus(task.getStatus());
        dto.setStartDate(task.getStartDate());
        dto.setDueDate(task.getDueDate());
        dto.setPriority(task.getPriority());
        dto.setStaffName(task.getAssignedStaff() != null ? task.getAssignedStaff().getName() : null);
        dto.setComments(task.getComments());
        dto.setActivityHistory(task.getActivityHistory());
        return dto;
    }
}