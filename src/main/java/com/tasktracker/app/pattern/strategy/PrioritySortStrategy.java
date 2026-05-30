package com.tasktracker.app.pattern.strategy;

import com.tasktracker.app.entity.Task;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PrioritySortStrategy implements TaskSortStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort((t1, t2) -> t2.getPriority().compareTo(t1.getPriority()));
        return sorted;
    }

    @Override
    public boolean isApplicable(String sortBy) {
        return "priority".equalsIgnoreCase(sortBy);
    }
}
