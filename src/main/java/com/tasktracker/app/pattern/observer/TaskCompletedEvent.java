package com.tasktracker.app.pattern.observer;

import com.tasktracker.app.entity.Task;
import org.springframework.context.ApplicationEvent;

public class TaskCompletedEvent extends ApplicationEvent {
    private final Task task;

    public TaskCompletedEvent(Object source, Task task) {
        super(source);
        this.task = task;
    }

    public Task getTask() {
        return task;
    }
}
