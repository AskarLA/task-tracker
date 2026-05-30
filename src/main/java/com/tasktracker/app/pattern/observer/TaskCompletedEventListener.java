package com.tasktracker.app.pattern.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TaskCompletedEventListener {

    private static final Logger log = LoggerFactory.getLogger(TaskCompletedEventListener.class);

    @EventListener
    public void handleTaskCompletedEvent(TaskCompletedEvent event) {
        log.info("OBSERVER NOTIFICATION: Task with ID {} was completed. Title: {}", 
                event.getTask().getId(), event.getTask().getTitle());
    }
}
