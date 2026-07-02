package com.example.Task_Management.Entity;
import java.util.*;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Task {
    @OneToMany(mappedBy = "task",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<TaskChecklist> checklists = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;
    private String taskTitle;

    @Column(length = 1000)
    private String description;

    private String priority;      // High, Medium, Low

    private String status;        // Pending, In Progress, Completed

    private LocalDate deadline;

    // Attachment (Optional)
    private String attachmentName;


    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    private Integer progress = 0;
    private String attachmentPath;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private project project;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getAttachmentName() {
        return attachmentName;
    }

    public void setAttachmentName(String attachmentName) {
        this.attachmentName = attachmentName;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }

    public com.example.Task_Management.Entity.project getProject() {
        return project;
    }

    public void setProject(com.example.Task_Management.Entity.project project) {
        this.project = project;
    }
    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

}
