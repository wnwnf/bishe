import axios from 'axios';

const api = axios.create({
  baseURL: '/api/runtime'
});

export const runtimeApi = {
  // 从求解结果创建执行规划
  createPlanFromSolver(solverResponse, planName = '执行规划') {
    return api.post('/plan/from-solver', solverResponse, {
      params: { planName }
    });
  },

  // 获取当前执行规划
  getCurrentPlan() {
    return api.get('/plan/current');
  },

  // 开始执行规划模拟
  startExecution(planId) {
    return api.post(`/plan/${planId}/start`);
  },

  // 获取工厂布局
  getFactoryLayout() {
    return api.get('/layout');
  }
};
