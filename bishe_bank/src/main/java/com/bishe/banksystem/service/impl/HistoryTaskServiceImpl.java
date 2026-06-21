package com.bishe.banksystem.service.impl;

import com.bishe.banksystem.entity.HistoryTask;
import com.bishe.banksystem.repository.HistoryTaskRepository;
import com.bishe.banksystem.service.HistoryTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoryTaskServiceImpl implements HistoryTaskService {
    
    @Autowired
    private HistoryTaskRepository historyTaskRepository;
    
    @Override
    public List<HistoryTask> getAllHistoryTasks() {
        return historyTaskRepository.findAll();
    }
    
    @Override
    public HistoryTask getHistoryTaskById(Long id) {
        return historyTaskRepository.findById(id).orElse(null);
    }
    
    @Override
    public HistoryTask saveHistoryTask(HistoryTask historyTask) {
        return historyTaskRepository.save(historyTask);
    }
    
    @Override
    public void deleteHistoryTask(Long id) {
        historyTaskRepository.deleteById(id);
    }
}
