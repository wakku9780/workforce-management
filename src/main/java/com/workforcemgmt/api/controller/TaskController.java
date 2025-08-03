package com.workforcemgmt.api.controller;

import com.workforcemgmt.api.dto.CommentRequest;
import com.workforcemgmt.api.dto.CreateTaskRequest;
import com.workforcemgmt.api.dto.TaskDto;
import com.workforcemgmt.api.dto.UpdatePriorityRequest;
import com.workforcemgmt.api.model.enums.Priority;
import com.workforcemgmt.api.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    // ✅ 1. Create Task
    @PostMapping
    public TaskDto createTask(@RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    // ✅ 2. Get All Tasks
    @GetMapping
    public List<TaskDto> getAllTasks() {
        return taskService.getAllTasks();
    }

    // ✅ 3. Get Task by ID
    @GetMapping("/{id}")
    public TaskDto getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    // ✅ 4. Reassign Task
    @PutMapping("/{taskId}/reassign/{newStaffId}")
    public TaskDto reassignTask(@PathVariable Long taskId, @PathVariable Long newStaffId) {
        return taskService.reassignTask(taskId, newStaffId);
    }

    // ✅ 5. Get Tasks by Date Range
    @GetMapping("/date-range")
    public List<TaskDto> getTasksInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return taskService.getTasksInRange(start, end);
    }

    // ✅ 6. Get Tasks by Priority
    @GetMapping("/priority")
    public List<TaskDto> getTasksByPriority(@RequestParam Priority priority) {
        return taskService.getTasksByPriority(priority);
    }

    // ✅ 7. Update Task Priority
    @PutMapping("/{taskId}/priority")
    public TaskDto updatePriority(@PathVariable Long taskId, @RequestBody UpdatePriorityRequest request) {
        return taskService.updatePriority(taskId, request.getPriority());
    }

    // ✅ 8. Add Comment to Task
    @PostMapping("/{taskId}/comments")
    public TaskDto addComment(@PathVariable Long taskId, @RequestBody CommentRequest request) {
        return taskService.addComment(taskId, request.getComment());
    }
}