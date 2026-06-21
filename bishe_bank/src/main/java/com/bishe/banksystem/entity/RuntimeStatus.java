package com.bishe.banksystem.entity;

import lombok.Data;
import java.util.*;

@Data
public class RuntimeStatus {
    
    @Data
    public static class DeviceStatusUpdate {
        private String deviceId;
        private String status; // idle, processing, completed, error, waiting
        private double progress; // 0-100
        private String currentTaskId;
        private long timestamp;
    }

    @Data
    public static class AGVPositionUpdate {
        private String agvId;
        private Point position;
        private String status; // moving, loading, unloading, waiting, idle
        private String currentTaskId;
        private List<Point> currentPath;
        private int currentPathIndex;
        private double load;
        private long timestamp;
    }

    @Data
    public static class TaskStatusUpdate {
        private String taskId;
        private String status; // pending, in_progress, completed, paused, failed
        private double progress;
        private long timestamp;
    }

    @Data
    public static class MaterialFlowUpdate {
        private String materialId;
        private Point position;
        private String status;
        private String locationId;
        private long timestamp;
    }

    @Data
    public static class ExecutionPlanData {
        private String planId;
        private String name;
        private long startTime;
        private long endTime;
        private long totalDuration;
        private List<PlannedTask> tasks;
        private List<AGVPath> agvPaths;
        private int makespan;
        private Map<String, Double> equipmentUtilization;
    }

    @Data
    public static class PlannedTask {
        private String id;
        private String name;
        private String deviceId;
        private int startTime;
        private int endTime;
        private int duration;
        private String status;
        private List<String> predecessors;
        private List<String> successors;
        private String description;
    }

    @Data
    public static class AGVPath {
        private String agvId;
        private String taskId;
        private List<Point> path;
        private int startTime;
        private int endTime;
        private String action; // load, unload, move
        private String description;
    }

    @Data
    public static class WSMessage {
        private String type;
        private Object data;
        private long timestamp;
    }
}
