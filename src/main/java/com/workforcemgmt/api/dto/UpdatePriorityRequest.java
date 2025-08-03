package com.workforcemgmt.api.dto;

import com.workforcemgmt.api.model.enums.Priority;

public class UpdatePriorityRequest {
    private Long taskId;
    private Priority priority;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
