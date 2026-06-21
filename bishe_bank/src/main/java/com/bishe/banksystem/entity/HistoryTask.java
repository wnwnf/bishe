package com.bishe.banksystem.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "history_tasks")
public class HistoryTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    private LocalDateTime timestamp;
    
    @Column(columnDefinition = "TEXT")
    private String environmentData;
    
    @Column(columnDefinition = "TEXT")
    private String parametersData;
    
    @Column(columnDefinition = "TEXT")
    private String solution;
    
    // Getters and setters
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
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getEnvironmentData() {
        return environmentData;
    }
    
    public void setEnvironmentData(String environmentData) {
        this.environmentData = environmentData;
    }
    
    public String getParametersData() {
        return parametersData;
    }
    
    public void setParametersData(String parametersData) {
        this.parametersData = parametersData;
    }
    
    public String getSolution() {
        return solution;
    }
    
    public void setSolution(String solution) {
        this.solution = solution;
    }
}