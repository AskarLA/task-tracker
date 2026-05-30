package com.tasktracker.app.pattern.strategy;

import com.tasktracker.app.entity.Task;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class DueDateSortStrategy implements TaskSortStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())));
        return sorted;
    }

    @Override
    public boolean isApplicable(String sortBy) {
        return "dueDate".equalsIgnoreCase(sortBy);
    }
}
