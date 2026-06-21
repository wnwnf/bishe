package com.bishe.banksystem.controller;

import com.bishe.banksystem.entity.ApiCode;
import com.bishe.banksystem.entity.ApiResponse;
import com.bishe.banksystem.entity.HistoryTask;
import com.bishe.banksystem.service.HistoryTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryTaskController {

    @Autowired
    private HistoryTaskService historyTaskService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<HistoryTask>>> getAllHistoryTasks() {
        try {
            List<HistoryTask> historyTasks = historyTaskService.getAllHistoryTasks();
            return ResponseEntity.ok(ApiResponse.success(historyTasks));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ApiCode.DB_ERROR, "Load history tasks failed: " + ex.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HistoryTask>> saveHistoryTask(@RequestBody HistoryTask historyTask) {
        if (historyTask == null || historyTask.getName() == null || historyTask.getName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(ApiCode.PARAM_INVALID, "task name is required"));
        }

        try {
            HistoryTask savedTask = historyTaskService.saveHistoryTask(historyTask);
            return ResponseEntity.ok(ApiResponse.success(savedTask));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ApiCode.DB_ERROR, "Save history task failed: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteHistoryTask(@PathVariable Long id) {
        try {
            historyTaskService.deleteHistoryTask(id);
            return ResponseEntity.ok(ApiResponse.success(Boolean.TRUE));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ApiCode.DB_ERROR, "Delete history task failed: " + ex.getMessage()));
        }
    }
}
