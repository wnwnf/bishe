package com.bishe.banksystem.entity;

import lombok.Data;

import java.util.List;

@Data
public class SolverRequest {
    private String solverType;
    private String objectiveFunction;
    private EnvironmentData environmentData;
    private ParametersData parametersData;
    private int workpieceCount;

    @Data
    public static class EnvironmentData {
        private Robot robot;
        private List<Machine> machines;
        private List<Feeder> feeders;

        @Data
        public static class Robot {
            private int capacity;
            private int pickTime;
            private int transportTime;
            private int placeTime;
        }

        @Data
        public static class Machine {
            private String name;
            private int processingTime;
        }

        @Data
        public static class Feeder {
            private String name;
            private int supplyRate;
        }
    }

    @Data
    public static class ParametersData {
        private List<Task> tasks;
        private List<Dependency> dependencies;

        @Data
        public static class Task {
            private String name;
            private List<String> devices;
            private String interaction;
        }

        @Data
        public static class Dependency {
            private String predecessor;
            private String successor;
            private String description;
        }
    }
}
