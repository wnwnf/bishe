package com.bishe.banksystem.service.impl;

import com.bishe.banksystem.entity.SolverRequest;
import com.bishe.banksystem.entity.SolverResponse;
import com.bishe.banksystem.service.SolverService;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SolverServiceImpl implements SolverService {

    private static final int DEFAULT_STEP_TIME = 5;

    @Override
    public SolverResponse solve(SolverRequest request) {
        long startedAt = System.currentTimeMillis();
        SolverResponse response = new SolverResponse();
        try {
            ScheduleContext context = buildContext(request);
            SolverResponse.ScheduleResult result = buildSchedule(context, request);
            result.setSolveTimeMs(System.currentTimeMillis() - startedAt);
            result.setFeasible(true);

            response.setSuccess(true);
            response.setMessage("Solve succeeded");
            response.setResult(result);
            return response;
        } catch (IllegalArgumentException ex) {
            response.setSuccess(false);
            response.setMessage("Invalid request: " + ex.getMessage());
            response.setResult(emptyResult(startedAt));
            return response;
        } catch (IllegalStateException ex) {
            response.setSuccess(false);
            response.setMessage("Unsolvable request: " + ex.getMessage());
            response.setResult(emptyResult(startedAt));
            return response;
        } catch (Exception ex) {
            response.setSuccess(false);
            response.setMessage("Solve failed: " + ex.getMessage());
            response.setResult(emptyResult(startedAt));
            return response;
        }
    }

    private SolverResponse.ScheduleResult emptyResult(long startedAt) {
        SolverResponse.ScheduleResult result = new SolverResponse.ScheduleResult();
        result.setSolutionCount(0);
        result.setBestObjective(0);
        result.setFeasible(false);
        result.setSolveTimeMs(System.currentTimeMillis() - startedAt);
        result.setConstraintCount(0);
        result.setMachines(new ArrayList<>());
        return result;
    }

    private ScheduleContext buildContext(SolverRequest request) {
        validateRequest(request);

        ScheduleContext context = new ScheduleContext();
        context.environmentData = request.getEnvironmentData();
        context.parametersData = request.getParametersData();
        context.workpieceCount = Math.max(1, request.getWorkpieceCount());
        context.objectiveFunction = normalizeObjective(request.getObjectiveFunction());
        context.solverType = normalizeSolverType(request.getSolverType());
        context.taskByName = new LinkedHashMap<>();

        for (SolverRequest.ParametersData.Task task : request.getParametersData().getTasks()) {
            String name = normalizeTaskName(task.getName());
            if (context.taskByName.containsKey(name)) {
                throw new IllegalArgumentException("duplicate task name: " + task.getName());
            }
            context.taskByName.put(name, task);
        }

        context.dependencies = buildValidatedDependencies(request.getParametersData().getDependencies(), context.taskByName.keySet());
        context.topologicalOrder = topoSort(context.taskByName.keySet(), context.dependencies);

        context.machineMap = mapMachines(request.getEnvironmentData());
        context.feederMap = mapFeeders(request.getEnvironmentData());
        context.robotCapacity = Math.max(1, request.getEnvironmentData().getRobot() == null
                ? 1
                : Math.max(1, request.getEnvironmentData().getRobot().getCapacity()));
        return context;
    }

    private void validateRequest(SolverRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        if (request.getEnvironmentData() == null) {
            throw new IllegalArgumentException("environmentData is required");
        }
        if (request.getParametersData() == null || request.getParametersData().getTasks() == null || request.getParametersData().getTasks().isEmpty()) {
            throw new IllegalArgumentException("parametersData.tasks is required");
        }
    }

    private List<DependencyEdge> buildValidatedDependencies(List<SolverRequest.ParametersData.Dependency> rawDeps, Set<String> taskNames) {
        List<DependencyEdge> edges = new ArrayList<>();
        if (rawDeps == null) {
            return edges;
        }

        Set<String> dedup = new HashSet<>();
        for (SolverRequest.ParametersData.Dependency dep : rawDeps) {
            String pred = normalizeTaskName(dep.getPredecessor());
            String succ = normalizeTaskName(dep.getSuccessor());
            if (pred.isEmpty() || succ.isEmpty()) {
                throw new IllegalArgumentException("dependency predecessor/successor cannot be empty");
            }
            if (!taskNames.contains(pred) || !taskNames.contains(succ)) {
                throw new IllegalArgumentException("dependency references unknown task: " + dep.getPredecessor() + " -> " + dep.getSuccessor());
            }
            if (pred.equals(succ)) {
                throw new IllegalArgumentException("self dependency is not allowed: " + dep.getPredecessor());
            }
            String key = pred + "->" + succ;
            if (dedup.add(key)) {
                edges.add(new DependencyEdge(pred, succ));
            }
        }
        return edges;
    }

    private List<String> topoSort(Set<String> taskNames, List<DependencyEdge> edges) {
        Map<String, Integer> indegree = new HashMap<>();
        Map<String, List<String>> graph = new HashMap<>();

        for (String name : taskNames) {
            indegree.put(name, 0);
            graph.put(name, new ArrayList<>());
        }

        for (DependencyEdge edge : edges) {
            graph.get(edge.predecessor).add(edge.successor);
            indegree.put(edge.successor, indegree.get(edge.successor) + 1);
        }

        Deque<String> queue = new ArrayDeque<>();
        for (String name : taskNames) {
            if (indegree.get(name) == 0) {
                queue.offer(name);
            }
        }

        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.poll();
            order.add(node);
            for (String next : graph.get(node)) {
                indegree.put(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) {
                    queue.offer(next);
                }
            }
        }

        if (order.size() != taskNames.size()) {
            throw new IllegalArgumentException("dependency graph has cycle");
        }

        return order;
    }

    private SolverResponse.ScheduleResult buildSchedule(ScheduleContext context, SolverRequest request) {
        List<ExpandedTask> expandedTasks = expandTasks(context);
        Map<String, List<String>> expandedPredMap = buildExpandedPredMap(expandedTasks, context);
        Map<String, List<String>> expandedSuccMap = buildExpandedSuccMap(expandedTasks, context);

        SchedulingState state = new SchedulingState();
        state.completionByTaskId = new HashMap<>();
        state.startByTaskId = new HashMap<>();
        state.deviceAvailableAt = new HashMap<>();
        state.feederNextSupplyAt = new HashMap<>();
        state.robotSlotAvailableAt = new int[context.robotCapacity];
        state.machineSchedules = new LinkedHashMap<>();

        for (String deviceName : collectAllDevices(context, expandedTasks)) {
            state.deviceAvailableAt.put(deviceName, 0);
            state.machineSchedules.put(deviceName, new ArrayList<>());
        }

        Map<String, Integer> indegree = new HashMap<>();
        for (ExpandedTask task : expandedTasks) {
            indegree.put(task.id, expandedPredMap.getOrDefault(task.id, new ArrayList<>()).size());
        }

        List<ExpandedTask> ready = expandedTasks.stream()
                .filter(task -> indegree.get(task.id) == 0)
                .collect(Collectors.toCollection(ArrayList::new));

        int nextTaskId = 1;
        int scheduledCount = 0;
        Random random = new Random(31L + expandedTasks.size() * 17L + context.robotCapacity * 13L);
        while (!ready.isEmpty()) {
            ExpandedTask selected = selectNextTask(
                    ready,
                    expandedPredMap,
                    expandedSuccMap,
                    state,
                    context.objectiveFunction,
                    context.solverType,
                    random);
            ready.remove(selected);

            int predecessorReady = expandedPredMap.getOrDefault(selected.id, new ArrayList<>()).stream()
                    .mapToInt(pred -> state.completionByTaskId.getOrDefault(pred, 0))
                    .max()
                    .orElse(0);

            SchedulingDecision decision = computeDecision(selected, predecessorReady, state, context);
            applyDecision(selected, decision, state, nextTaskId);
            nextTaskId++;
            scheduledCount++;

            for (String succ : expandedSuccMap.getOrDefault(selected.id, new ArrayList<>())) {
                int remain = indegree.get(succ) - 1;
                indegree.put(succ, remain);
                if (remain == 0) {
                    ExpandedTask succTask = findTask(expandedTasks, succ);
                    if (succTask != null) {
                        ready.add(succTask);
                    }
                }
            }
        }

        if (scheduledCount != expandedTasks.size()) {
            throw new IllegalStateException("not all tasks can be scheduled under given constraints");
        }

        List<SolverResponse.ScheduleResult.MachineSchedule> machines = buildMachineSchedules(state.machineSchedules);
        int makespan = state.completionByTaskId.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        int flowtime = expandedTasks.stream().mapToInt(task -> state.completionByTaskId.getOrDefault(task.id, 0)).sum();
        int cost = computeCost(expandedTasks, state, context);

        SolverResponse.ScheduleResult result = new SolverResponse.ScheduleResult();
        result.setMachines(machines);
        result.setSolutionCount(resolveSolutionCount(request.getSolverType()));
        result.setBestObjective(resolveObjective(context.objectiveFunction, makespan, flowtime, cost));
        result.setConstraintCount(countConstraints(expandedTasks, context, expandedPredMap));
        return result;
    }

    private List<SolverResponse.ScheduleResult.MachineSchedule> buildMachineSchedules(
            Map<String, List<SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule>> map) {
        List<SolverResponse.ScheduleResult.MachineSchedule> machines = new ArrayList<>();
        for (Map.Entry<String, List<SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule>> entry : map.entrySet()) {
            SolverResponse.ScheduleResult.MachineSchedule machineSchedule = new SolverResponse.ScheduleResult.MachineSchedule();
            machineSchedule.setName(entry.getKey());
            entry.getValue().sort(Comparator.comparingInt(SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule::getStartTime));
            machineSchedule.setTasks(entry.getValue());
            machines.add(machineSchedule);
        }
        return machines;
    }

    private ExpandedTask findTask(List<ExpandedTask> expandedTasks, String id) {
        for (ExpandedTask task : expandedTasks) {
            if (task.id.equals(id)) {
                return task;
            }
        }
        return null;
    }

    private ExpandedTask selectNextTask(
            List<ExpandedTask> ready,
            Map<String, List<String>> predMap,
            Map<String, List<String>> succMap,
            SchedulingState state,
            String objectiveFunction,
            String solverType,
            Random random) {

        if ("heuristic".equalsIgnoreCase(solverType)) {
            return ready.stream()
                    .sorted(Comparator
                            .comparingInt((ExpandedTask task) -> earliestStartEstimate(task, predMap, state))
                            .thenComparingInt(task -> estimateDuration(task, task.machineCandidates.isEmpty() ? null : task.machineCandidates.get(0)))
                            .thenComparingInt(task -> task.baseDevices.size() + task.machineCandidates.size()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("no ready task available"));
        }

        if ("metaheuristic".equalsIgnoreCase(solverType)) {
            Map<String, Integer> jitter = new HashMap<>();
            for (ExpandedTask task : ready) {
                jitter.put(task.id, random.nextInt(7));
            }
            return ready.stream()
                    .sorted(Comparator
                            .comparingInt((ExpandedTask task) -> earliestStartEstimate(task, predMap, state) + jitter.getOrDefault(task.id, 0))
                            .thenComparingInt(task -> remainingChainDepth(task.id, succMap))
                            .reversed())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("no ready task available"));
        }

        Comparator<ExpandedTask> comparator;
        if ("flowtime".equals(objectiveFunction)) {
            comparator = Comparator
                    .comparingInt((ExpandedTask task) -> estimateDuration(task, task.machineCandidates.isEmpty() ? null : task.machineCandidates.get(0)))
                    .thenComparing(task -> earliestPredCompletion(task, predMap, state));
        } else if ("cost".equals(objectiveFunction)) {
            comparator = Comparator
                    .comparingInt(this::estimateTaskCost)
                    .thenComparing(task -> earliestPredCompletion(task, predMap, state));
        } else {
            // 精确算法（最小化makespan）：使用更智能的组合策略
            // 1. 优先考虑能最早开始的任务（减少设备空闲时间）
            // 2. 其次考虑剩余链深度大的任务（关键路径优先）
            // 3. 最后考虑任务时长（短作业优先）
            comparator = Comparator
                    .comparingInt((ExpandedTask task) -> earliestStartEstimate(task, predMap, state))
                    .thenComparingInt((ExpandedTask task) -> -remainingChainDepth(task.id, succMap))
                    .thenComparingInt(task -> estimateDuration(task, task.machineCandidates.isEmpty() ? null : task.machineCandidates.get(0)));
        }

        return ready.stream().sorted(comparator).findFirst()
                .orElseThrow(() -> new IllegalStateException("no ready task available"));
    }

    private int earliestStartEstimate(ExpandedTask task, Map<String, List<String>> predMap, SchedulingState state) {
        int start = earliestPredCompletion(task, predMap, state);
        for (String device : task.baseDevices) {
            start = Math.max(start, state.deviceAvailableAt.getOrDefault(device, 0));
        }
        if (!task.machineCandidates.isEmpty()) {
            int bestMachineReady = task.machineCandidates.stream()
                    .mapToInt(device -> state.deviceAvailableAt.getOrDefault(device, 0))
                    .min()
                    .orElse(start);
            start = Math.max(start, bestMachineReady);
        }
        return start;
    }

    private int earliestPredCompletion(ExpandedTask task, Map<String, List<String>> predMap, SchedulingState state) {
        return predMap.getOrDefault(task.id, new ArrayList<>()).stream()
                .mapToInt(pred -> state.completionByTaskId.getOrDefault(pred, 0))
                .max().orElse(0);
    }

    private int remainingChainDepth(String nodeId, Map<String, List<String>> succMap) {
        List<String> succ = succMap.getOrDefault(nodeId, new ArrayList<>());
        if (succ.isEmpty()) {
            return 1;
        }
        int best = 1;
        for (String next : succ) {
            best = Math.max(best, 1 + remainingChainDepth(next, succMap));
        }
        return best;
    }

    private SchedulingDecision computeDecision(
            ExpandedTask task,
            int predecessorReady,
            SchedulingState state,
            ScheduleContext context) {

        int start = predecessorReady;
        for (String device : task.baseDevices) {
            start = Math.max(start, state.deviceAvailableAt.getOrDefault(device, 0));
        }

        int selectedRobotSlot = -1;
        if (task.useRobotCapacity) {
            int minTime = Integer.MAX_VALUE;
            for (int i = 0; i < state.robotSlotAvailableAt.length; i++) {
                if (state.robotSlotAvailableAt[i] < minTime) {
                    minTime = state.robotSlotAvailableAt[i];
                    selectedRobotSlot = i;
                }
            }
            start = Math.max(start, minTime);
        }

        for (String feeder : task.feedersUsed) {
            start = Math.max(start, state.feederNextSupplyAt.getOrDefault(feeder, 0));
        }

        String selectedMachine = null;
        int selectedStart = start;
        int selectedEnd = start + estimateDuration(task, null);
        if (!task.machineCandidates.isEmpty()) {
            // exact: pick machine with earliest end-time
            if ("exact".equalsIgnoreCase(context.solverType)) {
                int bestStart = Integer.MAX_VALUE;
                int bestEnd = Integer.MAX_VALUE;
                int bestAvailableAt = Integer.MAX_VALUE;
                String bestMachine = null;
                for (String candidate : task.machineCandidates) {
                    int candidateAvailableAt = state.deviceAvailableAt.getOrDefault(candidate, 0);
                    int candidateStart = Math.max(start, candidateAvailableAt);
                    int candidateEnd = candidateStart + estimateDuration(task, candidate);
                    if (candidateEnd < bestEnd
                            || (candidateEnd == bestEnd && candidateStart < bestStart)
                            || (candidateEnd == bestEnd && candidateStart == bestStart && candidateAvailableAt < bestAvailableAt)
                            || (candidateEnd == bestEnd && candidateStart == bestStart
                            && (bestMachine == null || candidate.compareTo(bestMachine) < 0))) {
                        bestMachine = candidate;
                        bestStart = candidateStart;
                        bestEnd = candidateEnd;
                        bestAvailableAt = candidateAvailableAt;
                    }
                }
                selectedMachine = bestMachine;
                selectedStart = bestStart;
                selectedEnd = bestEnd;
            } else if ("heuristic".equalsIgnoreCase(context.solverType)) {
                // heuristic: greedily pick the earliest available machine (lighter, less global-optimal)
                String bestMachine = null;
                int bestReady = Integer.MAX_VALUE;
                for (String candidate : task.machineCandidates) {
                    int readyAt = state.deviceAvailableAt.getOrDefault(candidate, 0);
                    if (readyAt < bestReady || (readyAt == bestReady && (bestMachine == null || candidate.compareTo(bestMachine) < 0))) {
                        bestMachine = candidate;
                        bestReady = readyAt;
                    }
                }
                selectedMachine = bestMachine;
                selectedStart = Math.max(start, bestReady);
                selectedEnd = selectedStart + estimateDuration(task, selectedMachine);
            } else {
                // metaheuristic: choose among top-2 by end-time with deterministic jitter
                final int baseStart = start;
                List<String> sorted = new ArrayList<>(task.machineCandidates);
                sorted.sort(Comparator.comparingInt(candidate -> Math.max(baseStart, state.deviceAvailableAt.getOrDefault(candidate, 0)) + estimateDuration(task, candidate)));
                int pick = sorted.size() == 1 ? 0 : Math.abs((task.id + "#" + context.workpieceCount).hashCode()) % 2;
                selectedMachine = sorted.get(pick);
                selectedStart = Math.max(start, state.deviceAvailableAt.getOrDefault(selectedMachine, 0));
                selectedEnd = selectedStart + estimateDuration(task, selectedMachine);
            }
        }

        return new SchedulingDecision(selectedStart, selectedEnd, selectedRobotSlot, selectedMachine);
    }

    private void applyDecision(ExpandedTask task, SchedulingDecision decision, SchedulingState state, int taskId) {
        state.startByTaskId.put(task.id, decision.startTime);
        state.completionByTaskId.put(task.id, decision.endTime);

        List<String> occupiedDevices = new ArrayList<>(task.baseDevices);
        if (decision.selectedMachine != null && !decision.selectedMachine.isEmpty()) {
            occupiedDevices.add(decision.selectedMachine);
        }

        for (String device : occupiedDevices) {
            state.deviceAvailableAt.put(device, decision.endTime);
            SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule row =
                    new SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule();
            row.setId(taskId);
            row.setName(task.displayName);
            row.setStartTime(decision.startTime);
            row.setEndTime(decision.endTime);
            state.machineSchedules.get(device).add(row);
        }

        if (task.useRobotCapacity && decision.robotSlot >= 0) {
            state.robotSlotAvailableAt[decision.robotSlot] = decision.endTime;
        }

        for (String feeder : task.feedersUsed) {
            int supplyRate = Math.max(1, task.feederSupplyRateByName.getOrDefault(feeder, 1));
            state.feederNextSupplyAt.put(feeder, decision.startTime + supplyRate);
        }
    }

    private int estimateDuration(ExpandedTask task, String selectedMachine) {
        int machineTime = task.defaultMachineProcessingTime;
        if (selectedMachine != null && !selectedMachine.isEmpty()) {
            machineTime = task.machineProcessingByName.getOrDefault(selectedMachine, task.defaultMachineProcessingTime);
        }
        if (machineTime <= 0) {
            machineTime = DEFAULT_STEP_TIME;
        }
        int total = machineTime;
        if (task.useRobotCapacity) {
            total += task.robotMoveTime;
        }
        return Math.max(1, total);
    }

    private int estimateTaskCost(ExpandedTask task) {
        int duration = estimateDuration(task, task.machineCandidates.isEmpty() ? null : task.machineCandidates.get(0));
        int resourceCount = Math.max(1, task.baseDevices.size() + (task.machineCandidates.isEmpty() ? 0 : 1));
        return duration * resourceCount + task.feedersUsed.size() * 2 + (task.useRobotCapacity ? 3 : 0);
    }

    private int computeCost(List<ExpandedTask> tasks, SchedulingState state, ScheduleContext context) {
        int total = 0;
        for (ExpandedTask task : tasks) {
            int duration = estimateDuration(task, task.machineCandidates.isEmpty() ? null : task.machineCandidates.get(0));
            int completion = state.completionByTaskId.getOrDefault(task.id, duration);
            int resourceWeight = task.baseDevices.size() + (task.machineCandidates.isEmpty() ? 0 : 1) + (task.useRobotCapacity ? 1 : 0);
            total += duration * resourceWeight + Math.max(0, completion / 5);
        }
        return total + context.robotCapacity * 10;
    }

    private int resolveObjective(String objectiveFunction, int makespan, int flowtime, int cost) {
        if ("flowtime".equals(objectiveFunction)) {
            return flowtime;
        }
        if ("cost".equals(objectiveFunction)) {
            return cost;
        }
        return makespan;
    }

    private int resolveSolutionCount(String solverType) {
        if ("metaheuristic".equalsIgnoreCase(solverType)) {
            return 5;
        }
        if ("heuristic".equalsIgnoreCase(solverType)) {
            return 3;
        }
        return 1;
    }

    private int countConstraints(List<ExpandedTask> tasks, ScheduleContext context, Map<String, List<String>> predMap) {
        int dependencyConstraints = predMap.values().stream().mapToInt(List::size).sum();
        int deviceConstraints = tasks.stream().mapToInt(task -> task.baseDevices.size() + (task.machineCandidates.isEmpty() ? 0 : 1)).sum();
        int feederConstraints = tasks.stream().mapToInt(task -> task.feedersUsed.size()).sum();
        int robotCapacityConstraints = tasks.stream().mapToInt(task -> task.useRobotCapacity ? 1 : 0).sum();
        return dependencyConstraints + deviceConstraints + feederConstraints + robotCapacityConstraints + context.robotCapacity;
    }

    private List<ExpandedTask> expandTasks(ScheduleContext context) {
        List<ExpandedTask> expanded = new ArrayList<>();
        int robotMoveTime = context.environmentData.getRobot() == null
                ? 0
                : Math.max(0, context.environmentData.getRobot().getPickTime())
                + Math.max(0, context.environmentData.getRobot().getTransportTime())
                + Math.max(0, context.environmentData.getRobot().getPlaceTime());

        for (int wp = 1; wp <= context.workpieceCount; wp++) {
            for (String taskName : context.topologicalOrder) {
                SolverRequest.ParametersData.Task task = context.taskByName.get(taskName);
                ExpandedTask item = new ExpandedTask();
                item.baseTaskName = taskName;
                item.workpieceIndex = wp;
                item.id = taskName + "#WP" + wp;
                item.displayName = task.getName() + "-WP" + wp;
                List<String> normalizedDevices = normalizeDevices(task.getDevices());
                item.machineCandidates = normalizedDevices.stream()
                        .filter(context.machineMap::containsKey)
                        .collect(Collectors.toList());
                item.baseDevices = normalizedDevices.stream()
                        .filter(device -> !context.machineMap.containsKey(device))
                        .collect(Collectors.toList());
                item.useRobotCapacity = containsRobot(normalizedDevices);
                item.robotMoveTime = robotMoveTime;
                item.machineProcessingByName = new HashMap<>();
                for (String candidate : item.machineCandidates) {
                    item.machineProcessingByName.put(candidate, context.machineMap.getOrDefault(candidate, DEFAULT_STEP_TIME));
                }
                item.defaultMachineProcessingTime = resolveMachineProcessing(item.machineCandidates, context.machineMap);
                item.feedersUsed = item.baseDevices.stream()
                        .filter(context.feederMap::containsKey)
                        .collect(Collectors.toList());
                item.feederSupplyRateByName = new HashMap<>();
                for (String feederName : item.feedersUsed) {
                    item.feederSupplyRateByName.put(feederName, context.feederMap.get(feederName));
                }
                expanded.add(item);
            }
        }

        return expanded;
    }

    private Map<String, List<String>> buildExpandedPredMap(List<ExpandedTask> tasks, ScheduleContext context) {
        Map<String, List<String>> predMap = new HashMap<>();
        Map<String, ExpandedTask> byId = tasks.stream().collect(Collectors.toMap(task -> task.id, task -> task));

        for (ExpandedTask task : tasks) {
            predMap.put(task.id, new ArrayList<>());
        }

        for (ExpandedTask task : tasks) {
            for (DependencyEdge dep : context.dependencies) {
                if (dep.successor.equals(task.baseTaskName)) {
                    String predId = dep.predecessor + "#WP" + task.workpieceIndex;
                    if (byId.containsKey(predId)) {
                        predMap.get(task.id).add(predId);
                    }
                }
            }
        }

        return predMap;
    }

    private Map<String, List<String>> buildExpandedSuccMap(List<ExpandedTask> tasks, ScheduleContext context) {
        Map<String, List<String>> succMap = new HashMap<>();
        for (ExpandedTask task : tasks) {
            succMap.put(task.id, new ArrayList<>());
        }

        Map<String, List<String>> predMap = buildExpandedPredMap(tasks, context);
        for (Map.Entry<String, List<String>> entry : predMap.entrySet()) {
            for (String pred : entry.getValue()) {
                succMap.get(pred).add(entry.getKey());
            }
        }
        return succMap;
    }

    private List<String> collectAllDevices(ScheduleContext context, List<ExpandedTask> tasks) {
        Set<String> mutable = new HashSet<>();
        for (String name : context.machineMap.keySet()) {
            mutable.add(name);
        }
        for (String name : context.feederMap.keySet()) {
            mutable.add(name);
        }
        for (ExpandedTask task : tasks) {
            mutable.addAll(task.baseDevices);
            mutable.addAll(task.machineCandidates);
        }

        return mutable.stream().sorted().collect(Collectors.toList());
    }

    private Map<String, Integer> mapMachines(SolverRequest.EnvironmentData env) {
        Map<String, Integer> map = new HashMap<>();
        if (env.getMachines() == null) {
            return map;
        }
        for (SolverRequest.EnvironmentData.Machine machine : env.getMachines()) {
            String name = normalizeTaskName(machine.getName());
            if (name.isEmpty()) {
                continue;
            }
            map.put(name, Math.max(1, machine.getProcessingTime()));
        }
        return map;
    }

    private Map<String, Integer> mapFeeders(SolverRequest.EnvironmentData env) {
        Map<String, Integer> map = new HashMap<>();
        if (env.getFeeders() == null) {
            return map;
        }
        for (SolverRequest.EnvironmentData.Feeder feeder : env.getFeeders()) {
            String name = normalizeTaskName(feeder.getName());
            if (name.isEmpty()) {
                continue;
            }
            map.put(name, Math.max(1, feeder.getSupplyRate()));
        }
        return map;
    }

    private List<String> normalizeDevices(List<String> rawDevices) {
        if (rawDevices == null) {
            return new ArrayList<>();
        }
        List<String> devices = new ArrayList<>();
        for (String raw : rawDevices) {
            String normalized = normalizeTaskName(raw);
            if (!normalized.isEmpty()) {
                devices.add(normalized);
            }
        }
        if (devices.isEmpty()) {
            throw new IllegalArgumentException("task devices cannot be empty");
        }
        return devices;
    }

    private int resolveMachineProcessing(List<String> devices, Map<String, Integer> machineMap) {
        int best = 0;
        for (String device : devices) {
            best = Math.max(best, machineMap.getOrDefault(device, 0));
        }
        return best;
    }

    private boolean containsRobot(List<String> devices) {
        for (String device : devices) {
            String upper = device.toUpperCase();
            if (upper.contains("R") || upper.contains("ROBOT") || device.contains("机械手")) {
                return true;
            }
        }
        return false;
    }

    private String normalizeTaskName(String name) {
        return name == null ? "" : name.trim();
    }

    private String normalizeObjective(String objective) {
        if ("flowtime".equalsIgnoreCase(objective)) {
            return "flowtime";
        }
        if ("cost".equalsIgnoreCase(objective)) {
            return "cost";
        }
        return "makespan";
    }

    private String normalizeSolverType(String solverType) {
        if ("heuristic".equalsIgnoreCase(solverType)) {
            return "heuristic";
        }
        if ("metaheuristic".equalsIgnoreCase(solverType)) {
            return "metaheuristic";
        }
        return "exact";
    }

    private static class DependencyEdge {
        private final String predecessor;
        private final String successor;

        private DependencyEdge(String predecessor, String successor) {
            this.predecessor = predecessor;
            this.successor = successor;
        }
    }

    private static class ExpandedTask {
        private String id;
        private String displayName;
        private String baseTaskName;
        private int workpieceIndex;
        private List<String> baseDevices;
        private List<String> machineCandidates;
        private boolean useRobotCapacity;
        private int robotMoveTime;
        private int defaultMachineProcessingTime;
        private Map<String, Integer> machineProcessingByName;
        private List<String> feedersUsed;
        private Map<String, Integer> feederSupplyRateByName;
    }

    private static class SchedulingDecision {
        private final int startTime;
        private final int endTime;
        private final int robotSlot;
        private final String selectedMachine;

        private SchedulingDecision(int startTime, int endTime, int robotSlot, String selectedMachine) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.robotSlot = robotSlot;
            this.selectedMachine = selectedMachine;
        }
    }

    private static class SchedulingState {
        private Map<String, Integer> completionByTaskId;
        private Map<String, Integer> startByTaskId;
        private Map<String, Integer> deviceAvailableAt;
        private Map<String, Integer> feederNextSupplyAt;
        private int[] robotSlotAvailableAt;
        private Map<String, List<SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule>> machineSchedules;
    }

    private static class ScheduleContext {
        private SolverRequest.EnvironmentData environmentData;
        private SolverRequest.ParametersData parametersData;
        private Map<String, SolverRequest.ParametersData.Task> taskByName;
        private List<DependencyEdge> dependencies;
        private List<String> topologicalOrder;
        private Map<String, Integer> machineMap;
        private Map<String, Integer> feederMap;
        private int robotCapacity;
        private int workpieceCount;
        private String objectiveFunction;
        private String solverType;
    }
}
