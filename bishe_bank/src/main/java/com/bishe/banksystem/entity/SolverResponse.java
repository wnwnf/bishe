package com.bishe.banksystem.entity;

import lombok.Data;

import java.util.List;

@Data
public class SolverResponse {
    private boolean success;
    private String message;
    private ScheduleResult result;

    @Data
    public static class ScheduleResult {
        private int solutionCount;
        private int bestObjective;
        private boolean feasible;
        private long solveTimeMs;
        private int constraintCount;
        private List<MachineSchedule> machines;

        @Data
        public static class MachineSchedule {
            private String name;
            private List<TaskSchedule> tasks;

            @Data
            public static class TaskSchedule {
                private int id;
                private String name;
                private int startTime;
                private int endTime;
                private String processedWorkpiece;
                private String nextMachine;
            }
        }
    }
}
