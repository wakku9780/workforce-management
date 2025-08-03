package com.workforcemgmt.api.service;

import com.workforcemgmt.api.dto.CommentRequest;
import com.workforcemgmt.api.dto.CreateTaskRequest;
import com.workforcemgmt.api.dto.TaskDto;
import com.workforcemgmt.api.dto.UpdatePriorityRequest;
import com.workforcemgmt.api.model.ActivityLog;
import com.workforcemgmt.api.model.Comment;
import com.workforcemgmt.api.model.Staff;
import com.workforcemgmt.api.model.Task;
import com.workforcemgmt.api.model.enums.Priority;
import com.workforcemgmt.api.model.enums.Status;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

// service/TaskService.java
@Service
public class TaskService {

    private final Map<Long, Task> taskStorage = new HashMap<>();
    private final Map<Long, Staff> staffStorage = new HashMap<>();
    private final AtomicLong taskIdCounter = new AtomicLong(1);

    public TaskService() {
        // Dummy staff setup
        staffStorage.put(1L, new Staff() {{
            setId(1L);
            setName("Hashim");
            setRole("Team Lead");
        }});
        staffStorage.put(2L, new Staff() {{
            setId(2L);
            setName("Waqar");
            setRole("Developer");
        }});
    }

    public TaskDto createTask(CreateTaskRequest request) {
        Task task = new Task();
        task.setId(taskIdCounter.getAndIncrement());
        task.setTitle(request.getTitle());
        task.setStartDate(request.getStartDate());
        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority());
        task.setStatus(Status.ACTIVE);

        Staff staff = staffStorage.get(request.getStaffId());
        task.setAssignedStaff(staff);
        task.setActivityHistory(new ArrayList<>(List.of("Task created")));

        taskStorage.put(task.getId(), task);
        return mapToDto(task);
    }

    public List<TaskDto> getAllTasks() {
        return taskStorage.values().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public TaskDto getTaskById(Long id) {
        Task task = taskStorage.get(id);
        return task != null ? mapToDto(task) : null;
    }

    public TaskDto reassignTask(Long taskId, Long newStaffId) {
        Task oldTask = taskStorage.get(taskId);
        Staff newStaff = staffStorage.get(newStaffId);

        if (oldTask != null && newStaff != null) {
            // Cancel old task
            oldTask.setStatus(Status.CANCELLED);
            oldTask.getActivityHistory().add("Task cancelled due to reassignment");

            // Create new task with same info but new staff
            Task newTask = new Task();
            newTask.setId(taskIdCounter.getAndIncrement());
            newTask.setTitle(oldTask.getTitle());
            newTask.setStartDate(oldTask.getStartDate());
            newTask.setDueDate(oldTask.getDueDate());
            newTask.setPriority(oldTask.getPriority());
            newTask.setStatus(Status.ACTIVE);
            newTask.setAssignedStaff(newStaff);
            newTask.setComments(new ArrayList<>(oldTask.getComments()));
            newTask.setActivityHistory(new ArrayList<>(oldTask.getActivityHistory()));
            newTask.getActivityHistory().add("Task reassigned to " + newStaff.getName());

            taskStorage.put(newTask.getId(), newTask);
            return mapToDto(newTask);
        }
        return null;
    }



//    public TaskDto reassignTask(Long taskId, Long newStaffId) {
//        Task task = taskStorage.get(taskId);
//        Staff newStaff = staffStorage.get(newStaffId);
//        if (task != null && newStaff != null) {
//            task.setAssignedStaff(newStaff);
//            task.getActivityHistory().add("Task reassigned to " + newStaff.getName());
//            return mapToDto(task);
//        }
//        return null;
//    }

    public List<TaskDto> getTasksInRange(LocalDate start, LocalDate end) {
        return taskStorage.values().stream()
                .filter(task -> task.getStatus() != Status.CANCELLED)
                .filter(task ->
                        (task.getStartDate().isAfter(start.minusDays(1)) && task.getStartDate().isBefore(end.plusDays(1)))
                                || (task.getStartDate().isBefore(start) && task.getStatus() == Status.ACTIVE))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }




//    public List<TaskDto> getTasksInRange(LocalDate start, LocalDate end) {
//        return taskStorage.values().stream()
//                .filter(task -> !task.getStartDate().isBefore(start) && !task.getDueDate().isAfter(end))
//                .map(this::mapToDto)
//                .collect(Collectors.toList());
//    }

    public List<TaskDto> getTasksByPriority(Priority priority) {
        return taskStorage.values().stream()
                .filter(task -> task.getPriority() == priority)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public TaskDto updatePriority(Long taskId, Priority newPriority) {
        Task task = taskStorage.get(taskId);
        if (task != null) {
            task.setPriority(newPriority);
            task.getActivityHistory().add("Priority changed to " + newPriority);
            return mapToDto(task);
        }
        return null;
    }

    public TaskDto addComment(Long taskId, String comment) {
        Task task = taskStorage.get(taskId);
        if (task != null) {
            task.getComments().add(comment);
            task.getActivityHistory().add("Comment added: " + comment);
            return mapToDto(task);
        }
        return null;
    }

    private TaskDto mapToDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setStartDate(task.getStartDate());
        dto.setDueDate(task.getDueDate());
        dto.setStaffName(task.getAssignedStaff() != null ? task.getAssignedStaff().getName() : null);
        dto.setComments(task.getComments());
        dto.setActivityHistory(task.getActivityHistory());
        return dto;
    }
}