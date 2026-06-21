package com.bishe.banksystem.repository;

import com.bishe.banksystem.entity.HistoryTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoryTaskRepository extends JpaRepository<HistoryTask, Long> {
}
