package com.tasktracker.app.pattern.strategy;

import com.tasktracker.app.entity.Task;
import java.util.List;

public interface TaskSortStrategy {
    List<Task> sort(List<Task> tasks);
    boolean isApplicable(String sortBy);
}
