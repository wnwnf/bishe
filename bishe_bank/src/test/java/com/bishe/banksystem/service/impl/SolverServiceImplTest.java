package com.bishe.banksystem.service.impl;

import com.bishe.banksystem.entity.SolverRequest;
import com.bishe.banksystem.entity.SolverResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SolverServiceImplTest {

    private final SolverServiceImpl service = new SolverServiceImpl();

    @Test
    void shouldRejectCycleDependencies() {
        SolverRequest request = baseRequest();
        request.getParametersData().setDependencies(List.of(
                dep("TaskA", "TaskB"),
                dep("TaskB", "TaskA")
        ));

        SolverResponse response = service.solve(request);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("cycle"));
    }

    @Test
    void shouldRejectUnknownDependencyReference() {
        SolverRequest request = baseRequest();
        request.getParametersData().setDependencies(List.of(dep("TaskA", "TaskX")));

        SolverResponse response = service.solve(request);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("unknown task"));
    }

    @Test
    void shouldRespectResourceMutexForMultipleWorkpieces() {
        SolverRequest request = baseRequest();
        request.setWorkpieceCount(2);

        SolverResponse response = service.solve(request);
        assertTrue(response.isSuccess());

        for (SolverResponse.ScheduleResult.MachineSchedule machine : response.getResult().getMachines()) {
            List<SolverResponse.ScheduleResult.MachineSchedule.TaskSchedule> tasks = machine.getTasks();
            for (int i = 1; i < tasks.size(); i++) {
                assertTrue(tasks.get(i).getStartTime() >= tasks.get(i - 1).getEndTime(),
                        "machine tasks should not overlap: " + machine.getName());
            }
        }
    }

    @Test
    void shouldSplitAlternativeStage1MachinesAcrossWorkpieces() {
        SolverRequest request = baseRequest();
        request.setWorkpieceCount(2);

        SolverRequest.ParametersData.Task stage1 = task("Stage1", List.of("T1", "T2"));
        SolverRequest.ParametersData params = request.getParametersData();
        params.setTasks(List.of(stage1));
        params.setDependencies(List.of());

        SolverResponse response = service.solve(request);
        assertTrue(response.isSuccess());

        boolean t1HasStage1 = response.getResult().getMachines().stream()
                .filter(m -> "T1".equals(m.getName()))
                .flatMap(m -> m.getTasks().stream())
                .anyMatch(t -> t.getName().contains("Stage1"));

        boolean t2HasStage1 = response.getResult().getMachines().stream()
                .filter(m -> "T2".equals(m.getName()))
                .flatMap(m -> m.getTasks().stream())
                .anyMatch(t -> t.getName().contains("Stage1"));

        assertTrue(t1HasStage1, "T1 should receive at least one Stage1 task");
        assertTrue(t2HasStage1, "T2 should receive at least one Stage1 task");
    }

    @Test
    void shouldPreferLessBusyMachineWhenAlternativeEndTimesTie() {
        SolverRequest request = baseRequest();
        request.setWorkpieceCount(2);

        SolverRequest.ParametersData params = request.getParametersData();
        SolverRequest.ParametersData.Task load = task("Load", List.of("P1", "R1"));
        SolverRequest.ParametersData.Task stage1 = task("Stage1", List.of("T1", "T2"));
        params.setTasks(List.of(load, stage1));
        params.setDependencies(List.of(dep("Load", "Stage1")));
        request.getEnvironmentData().getMachines().stream()
                .filter(machine -> "T2".equals(machine.getName()))
                .findFirst()
                .ifPresent(machine -> machine.setProcessingTime(10));

        SolverResponse response = service.solve(request);
        assertTrue(response.isSuccess());

        long stage1OnT2 = response.getResult().getMachines().stream()
                .filter(m -> "T2".equals(m.getName()))
                .flatMap(m -> m.getTasks().stream())
                .filter(t -> t.getName().contains("Stage1"))
                .count();

        assertTrue(stage1OnT2 >= 1, "At least one Stage1 workpiece should be placed on T2");
    }

    @Test
    void shouldDifferentiateObjectiveValues() {
        SolverRequest makespanReq = baseRequest();
        makespanReq.setObjectiveFunction("makespan");

        SolverRequest flowtimeReq = baseRequest();
        flowtimeReq.setObjectiveFunction("flowtime");

        SolverRequest costReq = baseRequest();
        costReq.setObjectiveFunction("cost");

        SolverResponse makespan = service.solve(makespanReq);
        SolverResponse flowtime = service.solve(flowtimeReq);
        SolverResponse cost = service.solve(costReq);

        assertTrue(makespan.isSuccess());
        assertTrue(flowtime.isSuccess());
        assertTrue(cost.isSuccess());

        assertNotEquals(makespan.getResult().getBestObjective(), flowtime.getResult().getBestObjective());
        assertNotEquals(makespan.getResult().getBestObjective(), cost.getResult().getBestObjective());
    }

    private SolverRequest baseRequest() {
        SolverRequest request = new SolverRequest();
        request.setSolverType("exact");
        request.setObjectiveFunction("makespan");
        request.setWorkpieceCount(1);

        SolverRequest.EnvironmentData env = new SolverRequest.EnvironmentData();
        SolverRequest.EnvironmentData.Robot robot = new SolverRequest.EnvironmentData.Robot();
        robot.setCapacity(1);
        robot.setPickTime(2);
        robot.setTransportTime(3);
        robot.setPlaceTime(2);
        env.setRobot(robot);

        SolverRequest.EnvironmentData.Machine t1 = new SolverRequest.EnvironmentData.Machine();
        t1.setName("T1");
        t1.setProcessingTime(10);

        SolverRequest.EnvironmentData.Machine t2 = new SolverRequest.EnvironmentData.Machine();
        t2.setName("T2");
        t2.setProcessingTime(12);

        env.setMachines(List.of(t1, t2));

        SolverRequest.EnvironmentData.Feeder p1 = new SolverRequest.EnvironmentData.Feeder();
        p1.setName("P1");
        p1.setSupplyRate(5);

        SolverRequest.EnvironmentData.Feeder p2 = new SolverRequest.EnvironmentData.Feeder();
        p2.setName("P2");
        p2.setSupplyRate(6);

        env.setFeeders(List.of(p1, p2));
        request.setEnvironmentData(env);

        SolverRequest.ParametersData params = new SolverRequest.ParametersData();
        SolverRequest.ParametersData.Task a = task("TaskA", List.of("P1", "R1"));
        SolverRequest.ParametersData.Task b = task("TaskB", List.of("R1", "T1"));
        SolverRequest.ParametersData.Task c = task("TaskC", List.of("R1", "T2", "P2"));

        params.setTasks(List.of(a, b, c));
        params.setDependencies(List.of(
                dep("TaskA", "TaskB"),
                dep("TaskB", "TaskC")
        ));
        request.setParametersData(params);
        return request;
    }

    private SolverRequest.ParametersData.Task task(String name, List<String> devices) {
        SolverRequest.ParametersData.Task task = new SolverRequest.ParametersData.Task();
        task.setName(name);
        task.setDevices(devices);
        task.setInteraction("test");
        return task;
    }

    private SolverRequest.ParametersData.Dependency dep(String pred, String succ) {
        SolverRequest.ParametersData.Dependency dep = new SolverRequest.ParametersData.Dependency();
        dep.setPredecessor(pred);
        dep.setSuccessor(succ);
        dep.setDescription("test");
        return dep;
    }
}
