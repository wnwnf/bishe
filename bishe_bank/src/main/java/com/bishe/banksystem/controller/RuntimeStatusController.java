package com.bishe.banksystem.controller;

import com.bishe.banksystem.entity.RuntimeStatus.*;
import com.bishe.banksystem.entity.SolverResponse;
import com.bishe.banksystem.service.RuntimeStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/runtime")
@CrossOrigin(origins = "*")
@Slf4j
public class RuntimeStatusController {

    private final RuntimeStatusService runtimeStatusService;

    public RuntimeStatusController(RuntimeStatusService runtimeStatusService) {
        this.runtimeStatusService = runtimeStatusService;
    }

    // 从求解结果创建执行规划
    @PostMapping("/plan/from-solver")
    public ResponseEntity<Map<String, Object>> createPlanFromSolver(
            @RequestBody SolverResponse solverResponse,
            @RequestParam(defaultValue = "执行规划") String planName) {
        
        try {
            ExecutionPlanData plan = runtimeStatusService.convertToExecutionPlan(solverResponse, planName);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("plan", plan);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Failed to create execution plan", e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    // 获取当前执行规划
    @GetMapping("/plan/current")
    public ResponseEntity<Map<String, Object>> getCurrentPlan() {
        ExecutionPlanData plan = runtimeStatusService.getCurrentPlan();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", plan != null);
        result.put("plan", plan);
        
        return ResponseEntity.ok(result);
    }

    // 开始执行规划模拟
    @PostMapping("/plan/{planId}/start")
    public ResponseEntity<Map<String, Object>> startExecution(@PathVariable String planId) {
        try {
            runtimeStatusService.startExecutionSimulation(planId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Execution simulation started");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Failed to start execution", e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    // 获取工厂布局数据
    @GetMapping("/layout")
    public ResponseEntity<Map<String, Object>> getFactoryLayout() {
        Map<String, Object> layout = new HashMap<>();
        layout.put("width", 800);
        layout.put("height", 600);
        
        // 设备
        Map<String, Object> devices = new HashMap<>();
        devices.put("machines", new Object[]{
                createDevice("T1", "加工设备T1", "machine", 400, 100),
                createDevice("T2", "加工设备T2", "machine", 400, 250),
                createDevice("HC1", "加工设备HC1", "machine", 400, 400),
                createDevice("HC2", "加工设备HC2", "machine", 400, 550)
        });
        devices.put("feeders", new Object[]{
                createDevice("P1", "上料P1", "feeder", 50, 100),
                createDevice("P2", "下料P2", "feeder", 50, 400)
        });
        devices.put("buffers", new Object[]{
                createDevice("B1", "暂存B1", "buffer", 250, 250)
        });
        
        // AGV
        Map<String, Object> agvs = new HashMap<>();
        agvs.put("agvs", new Object[]{
                createAGV("agv-1", "AGV-1", 250, 250)
        });
        
        layout.put("devices", devices);
        layout.put("agvs", agvs);
        
        return ResponseEntity.ok(layout);
    }

    private Map<String, Object> createDevice(String id, String name, String type, double x, double y) {
        Map<String, Object> device = new HashMap<>();
        device.put("id", id);
        device.put("name", name);
        device.put("type", type);
        
        Map<String, Double> position = new HashMap<>();
        position.put("x", x);
        position.put("y", y);
        device.put("position", position);
        
        return device;
    }

    private Map<String, Object> createAGV(String id, String name, double x, double y) {
        Map<String, Object> agv = new HashMap<>();
        agv.put("id", id);
        agv.put("name", name);
        
        Map<String, Double> position = new HashMap<>();
        position.put("x", x);
        position.put("y", y);
        agv.put("position", position);
        
        return agv;
    }
}
