package com.bishe.banksystem.controller;

import com.bishe.banksystem.entity.ApiCode;
import com.bishe.banksystem.entity.ApiResponse;
import com.bishe.banksystem.entity.SolverRequest;
import com.bishe.banksystem.entity.SolverResponse;
import com.bishe.banksystem.service.SolverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/solver")
public class SolverController {

    @Autowired
    private SolverService solverService;

    @PostMapping("/solve")
    public ResponseEntity<ApiResponse<SolverResponse>> solve(@RequestBody SolverRequest request) {
        try {
            SolverResponse result = solverService.solve(request);
            if (!result.isSuccess()) {
                if (result.getMessage() != null && result.getMessage().startsWith("Invalid request:")) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(ApiResponse.error(ApiCode.PARAM_INVALID, result.getMessage()));
                }
                if (result.getMessage() != null && result.getMessage().startsWith("Unsolvable request:")) {
                    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                            .body(ApiResponse.error(ApiCode.SOLVER_FAILED, result.getMessage()));
                }
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ApiResponse.error(ApiCode.SOLVER_FAILED, result.getMessage()));
            }
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ApiCode.SOLVER_FAILED, "Solve failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/solve")
    public String solveGet() {
        return "Solver API: POST required. Use POST /api/solver/solve with JSON body.";
    }

    @GetMapping("/")
    public String solverRoot() {
        return "Solver API is running. Use POST /api/solver/solve to solve problems.";
    }
}
