package com.bishe.banksystem.service;

import com.bishe.banksystem.entity.RuntimeStatus.*;
import com.bishe.banksystem.entity.SolverResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class RuntimeStatusService {

    private final SimpMessagingTemplate messagingTemplate;
    private final Map<String, ExecutionPlanData> activePlans = new ConcurrentHashMap<>();
    private final Map<String, DeviceStatusUpdate> deviceStatuses = new ConcurrentHashMap<>();
    private final Map<String, AGVPositionUpdate> agvPositions = new ConcurrentHashMap<>();
    private final Map<String, TaskStatusUpdate> taskStatuses = new ConcurrentHashMap<>();

    public RuntimeStatusService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // 将求解结果转换为执行规划
    public ExecutionPlanData convertToExecutionPlan(SolverResponse solverResponse, String planName) {
        ExecutionPlanData plan = new ExecutionPlanData();
        plan.setPlanId(UUID.randomUUID().toString());
        plan.setName(planName);

        SolverResponse.ScheduleResult result = solverResponse.getResult();
        if (result == null) return plan;

        List<PlannedTask> tasks = new ArrayList<>();
        List<AGVPath> agvPaths = new ArrayList<>();
        Map<String, Double> utilization = new HashMap<>();

        int totalDuration = 0;
        int taskIdCounter = 1;

        for (SolverResponse.ScheduleResult.MachineSchedule machineSchedule : result.getMachines()) {
            String machineName = machineSchedule.getName();
            
            for (SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule taskSchedule : machineSchedule.getTasks()) {
                PlannedTask task = new PlannedTask();
                task.setId("task-" + taskIdCounter++);
                task.setName(taskSchedule.getName());
                task.setDeviceId(machineName);
                task.setStartTime(taskSchedule.getStartTime());
                task.setEndTime(taskSchedule.getEndTime());
                task.setDuration(taskSchedule.getEndTime() - taskSchedule.getStartTime());
                task.setStatus("pending");
                task.setPredecessors(new ArrayList<>());
                task.setSuccessors(new ArrayList<>());
                task.setDescription("在 " + machineName + " 上执行");
                
                tasks.add(task);
                totalDuration = Math.max(totalDuration, taskSchedule.getEndTime());
            }

            // 计算设备利用率
            if (totalDuration > 0) {
                int machineBusyTime = machineSchedule.getTasks().stream()
                        .mapToInt(t -> t.getEndTime() - t.getStartTime())
                        .sum();
                utilization.put(machineName, (double) machineBusyTime / totalDuration * 100);
            }
        }

        // 生成模拟的AGV路径
        agvPaths = generateMockAGVPaths(tasks);

        plan.setTasks(tasks);
        plan.setAgvPaths(agvPaths);
        plan.setMakespan(result.getBestObjective());
        plan.setEquipmentUtilization(utilization);
        plan.setStartTime(0);
        plan.setEndTime(totalDuration);
        plan.setTotalDuration(totalDuration);

        activePlans.put(plan.getPlanId(), plan);
        return plan;
    }

    // 生成模拟的AGV路径
    private List<AGVPath> generateMockAGVPaths(List<PlannedTask> tasks) {
        List<AGVPath> paths = new ArrayList<>();
        
        // 定义工厂中的关键坐标点
        Map<String, com.bishe.banksystem.entity.Point> locations = Map.of(
                "P1", new com.bishe.banksystem.entity.Point(50, 100),
                "P2", new com.bishe.banksystem.entity.Point(50, 400),
                "T1", new com.bishe.banksystem.entity.Point(400, 100),
                "T2", new com.bishe.banksystem.entity.Point(400, 250),
                "HC1", new com.bishe.banksystem.entity.Point(400, 400),
                "HC2", new com.bishe.banksystem.entity.Point(400, 550),
                "B1", new com.bishe.banksystem.entity.Point(250, 250)
        );

        int pathCounter = 1;
        
        // 为每个任务生成AGV移动路径
        for (int i = 0; i < tasks.size(); i++) {
            PlannedTask task = tasks.get(i);
            String deviceId = task.getDeviceId();
            
            if (deviceId.contains("T1") || deviceId.contains("T2") || 
                deviceId.contains("HC1") || deviceId.contains("HC2")) {
                
                AGVPath path = new AGVPath();
                path.setAgvId("agv-1");
                path.setTaskId(task.getId());
                path.setStartTime(task.getStartTime() - 5);
                path.setEndTime(task.getStartTime());
                path.setAction("move");
                
                // 简单的路径规划
                List<com.bishe.banksystem.entity.Point> pathPoints = new ArrayList<>();
                if (deviceId.contains("T1")) {
                    pathPoints.add(locations.get("P1"));
                    pathPoints.add(locations.get("B1"));
                    pathPoints.add(locations.get("T1"));
                } else if (deviceId.contains("T2")) {
                    pathPoints.add(locations.get("B1"));
                    pathPoints.add(locations.get("T2"));
                } else if (deviceId.contains("HC1")) {
                    pathPoints.add(locations.get("T1"));
                    pathPoints.add(locations.get("B1"));
                    pathPoints.add(locations.get("HC1"));
                } else if (deviceId.contains("HC2")) {
                    pathPoints.add(locations.get("HC1"));
                    pathPoints.add(locations.get("HC2"));
                }
                
                path.setPath(pathPoints);
                path.setDescription("AGV运输物料到 " + deviceId);
                paths.add(path);
            }
        }

        return paths;
    }

    // 发送规划数据到前端
    public void sendPlanData(ExecutionPlanData plan) {
        WSMessage message = new WSMessage();
        message.setType("plan_data");
        message.setData(plan);
        message.setTimestamp(System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/runtime/plan", message);
        log.info("Sent plan data: {}", plan.getPlanId());
    }

    // 开始执行模拟
    @Async
    public void startExecutionSimulation(String planId) {
        ExecutionPlanData plan = activePlans.get(planId);
        if (plan == null) return;

        // 发送开始消息
        WSMessage startMsg = new WSMessage();
        startMsg.setType("plan_start");
        startMsg.setData(plan);
        startMsg.setTimestamp(System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/runtime/plan", startMsg);

        // 模拟执行过程
        simulateExecution(plan);
    }

    // 模拟执行过程
    private void simulateExecution(ExecutionPlanData plan) {
        long startTime = System.currentTimeMillis();
        long totalTime = plan.getTotalDuration();

        for (int currentTime = 0; currentTime <= totalTime; currentTime++) {
            final int time = currentTime;
            
            // 更新任务状态
            for (PlannedTask task : plan.getTasks()) {
                if (task.getStartTime() <= time && time < task.getEndTime()) {
                    // 任务进行中
                    updateTaskStatus(task.getId(), "in_progress", 
                            (double)(time - task.getStartTime()) / task.getDuration() * 100);
                    updateDeviceStatus(task.getDeviceId(), "processing", 
                            (double)(time - task.getStartTime()) / task.getDuration() * 100, task.getId());
                } else if (time >= task.getEndTime()) {
                    // 任务完成
                    updateTaskStatus(task.getId(), "completed", 100);
                    updateDeviceStatus(task.getDeviceId(), "idle", 0, null);
                }
            }

            // 更新AGV位置
            for (AGVPath agvPath : plan.getAgvPaths()) {
                if (agvPath.getStartTime() <= time && time <= agvPath.getEndTime()) {
                    double progress = (double)(time - agvPath.getStartTime()) / 
                            (agvPath.getEndTime() - agvPath.getStartTime());
                    updateAGVPosition(agvPath, progress, time);
                }
            }

            // 发送整体状态更新
            sendStatusUpdate(plan, time);

            // 等待（模拟实时）
            try {
                Thread.sleep(100); // 100ms = 1个时间单位
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void updateTaskStatus(String taskId, String status, double progress) {
        TaskStatusUpdate update = new TaskStatusUpdate();
        update.setTaskId(taskId);
        update.setStatus(status);
        update.setProgress(progress);
        update.setTimestamp(System.currentTimeMillis());
        
        taskStatuses.put(taskId, update);
        
        WSMessage message = new WSMessage();
        message.setType("task_complete");
        message.setData(update);
        message.setTimestamp(System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/runtime/tasks", message);
    }

    private void updateDeviceStatus(String deviceId, String status, double progress, String taskId) {
        DeviceStatusUpdate update = new DeviceStatusUpdate();
        update.setDeviceId(deviceId);
        update.setStatus(status);
        update.setProgress(progress);
        update.setCurrentTaskId(taskId);
        update.setTimestamp(System.currentTimeMillis());
        
        deviceStatuses.put(deviceId, update);
        
        WSMessage message = new WSMessage();
        message.setType("device_status_change");
        message.setData(update);
        message.setTimestamp(System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/runtime/devices", message);
    }

    private void updateAGVPosition(AGVPath agvPath, double progress, int currentTime) {
        AGVPositionUpdate update = new AGVPositionUpdate();
        update.setAgvId(agvPath.getAgvId());
        update.setStatus("moving");
        update.setCurrentTaskId(agvPath.getTaskId());
        update.setCurrentPath(agvPath.getPath());
        
        // 计算当前位置（线性插值）
        List<com.bishe.banksystem.entity.Point> path = agvPath.getPath();
        if (path != null && path.size() >= 2) {
            double totalSegments = path.size() - 1;
            double segmentProgress = progress * totalSegments;
            int segmentIndex = Math.min((int)Math.floor(segmentProgress), path.size() - 2);
            double localProgress = segmentProgress - segmentIndex;
            
            com.bishe.banksystem.entity.Point p1 = path.get(segmentIndex);
            com.bishe.banksystem.entity.Point p2 = path.get(segmentIndex + 1);
            
            double x = p1.getX() + (p2.getX() - p1.getX()) * localProgress;
            double y = p1.getY() + (p2.getY() - p1.getY()) * localProgress;
            
            update.setPosition(new com.bishe.banksystem.entity.Point(x, y));
            update.setCurrentPathIndex(segmentIndex);
        }
        
        update.setLoad(1.0);
        update.setTimestamp(System.currentTimeMillis());
        
        agvPositions.put(agvPath.getAgvId(), update);
        
        WSMessage message = new WSMessage();
        message.setType("agv_move");
        message.setData(update);
        message.setTimestamp(System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/runtime/agvs", message);
    }

    private void sendStatusUpdate(ExecutionPlanData plan, int currentTime) {
        Map<String, Object> statusData = new HashMap<>();
        statusData.put("currentTime", currentTime);
        statusData.put("totalTime", plan.getTotalDuration());
        
        List<String> completed = plan.getTasks().stream()
                .filter(t -> t.getEndTime() <= currentTime)
                .map(PlannedTask::getId)
                .toList();
        List<String> inProgress = plan.getTasks().stream()
                .filter(t -> t.getStartTime() <= currentTime && currentTime < t.getEndTime())
                .map(PlannedTask::getId)
                .toList();
        List<String> pending = plan.getTasks().stream()
                .filter(t -> t.getStartTime() > currentTime)
                .map(PlannedTask::getId)
                .toList();
        
        statusData.put("completedTasks", completed);
        statusData.put("inProgressTasks", inProgress);
        statusData.put("pendingTasks", pending);
        
        WSMessage message = new WSMessage();
        message.setType("status_update");
        message.setData(statusData);
        message.setTimestamp(System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/runtime/status", message);
    }

    // 获取当前执行规划
    public ExecutionPlanData getCurrentPlan() {
        return activePlans.values().stream().findFirst().orElse(null);
    }
}
