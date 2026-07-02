package com.example.Task_Management.DTO;


public class ProjectProgressDTO {

    private String projectName;
    private int progress;

    public ProjectProgressDTO(String projectName, int progress) {
        this.projectName = projectName;
        this.progress = progress;
    }

    public String getProjectName() {
        return projectName;
    }

    public int getProgress() {
        return progress;
    }

}
