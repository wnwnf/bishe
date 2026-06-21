package com.bishe.banksystem.service;

import com.bishe.banksystem.entity.SolverRequest;
import com.bishe.banksystem.entity.SolverResponse;

public interface SolverService {
    SolverResponse solve(SolverRequest request);
}
