export function buildSolverRequest({ solverType, objectiveFunction, environmentData, parametersData, workpieceCount }) {
  const validSolverTypes = ['exact', 'heuristic', 'metaheuristic'];
  const validObjectives = ['makespan', 'flowtime', 'cost'];
  
  if (!validSolverTypes.includes(solverType)) {
    throw new Error(`无效的求解器类型: ${solverType}。有效值: ${validSolverTypes.join(', ')}`);
  }
  
  if (!validObjectives.includes(objectiveFunction)) {
    throw new Error(`无效的目标函数: ${objectiveFunction}。有效值: ${validObjectives.join(', ')}`);
  }
  
  if (!environmentData || typeof environmentData !== 'object') {
    throw new Error('设备环境数据必须是有效的对象');
  }
  
  if (!parametersData || typeof parametersData !== 'object') {
    throw new Error('任务参数数据必须是有效的对象');
  }
  
  if (!Number.isInteger(workpieceCount) || workpieceCount <= 0) {
    throw new Error('工件数量必须是正整数');
  }
  
  return {
    solverType,
    objectiveFunction,
    environmentData,
    parametersData,
    workpieceCount
  }
}

export function normalizeSolverResult(payload) {
  if (!payload || typeof payload !== 'object') {
    return {
      solutionCount: 0,
      bestObjective: 0,
      machines: [],
      feasible: false,
      solveTimeMs: 0,
      constraintCount: 0
    };
  }
  
  const result = payload?.result || {};
  return {
    solutionCount: Number(result.solutionCount || 0),
    bestObjective: Number(result.bestObjective || 0),
    machines: Array.isArray(result.machines) ? result.machines : [],
    feasible: result.feasible !== false,
    solveTimeMs: Number(result.solveTimeMs || 0),
    constraintCount: Number(result.constraintCount || 0)
  }
}
