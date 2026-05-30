package com.tasktracker.app.dto;

public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private String projectKey;

    public ProjectResponse() {}

    public ProjectResponse(Long id, String name, String description, String projectKey) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.projectKey = projectKey;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private String projectKey;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder projectKey(String projectKey) {
            this.projectKey = projectKey;
            return this;
        }

        public ProjectResponse build() {
            return new ProjectResponse(id, name, description, projectKey);
        }
    }
}
