package com.bishe.banksystem.service;

import com.bishe.banksystem.entity.HistoryTask;
import java.util.List;

public interface HistoryTaskService {
    List<HistoryTask> getAllHistoryTasks();
    HistoryTask getHistoryTaskById(Long id);
    HistoryTask saveHistoryTask(HistoryTask historyTask);
    void deleteHistoryTask(Long id);
}
