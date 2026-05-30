package com.tasktracker.app.entity;

public enum TaskStatus {
    TODO {
        @Override
        public TaskStatus next() {
            return IN_PROGRESS;
        }
    },
    IN_PROGRESS {
        @Override
        public TaskStatus next() {
            return DONE;
        }
    },
    DONE {
        @Override
        public TaskStatus next() {
            return DONE;
        }
    };

    public abstract TaskStatus next();
}
