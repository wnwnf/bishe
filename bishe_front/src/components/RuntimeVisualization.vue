<template>
  <div class="runtime-visualization">
    <div class="visualization-header">
        <div class="header-left">
          <h3>工厂运行状态可视化</h3>
          <div class="plan-info" v-if="currentPlan">
                <span class="plan-name">规划方案: {{ currentPlan.name }}</span>
                <span class="plan-makespan">总工期: {{ currentPlan.makespan }}s</span>
                <span class="task-count">任务数: {{ allTasks.length }}</span>
              </div>
              <div v-else class="no-plan-warning">
                <span>⚠️ 暂无规划数据，请先运行执行规划</span>
                <span v-if="!props.solverResponse">(未收到 solverResponse)</span>
                <span v-else>(solverResponse 已收到但未解析成功)</span>
              </div>
        </div>
      
      <div class="controls">
        <div class="status-indicators">
          <span :class="{ active: wsConnected, error: wsError }" class="indicator">
            <span class="dot"></span> WebSocket {{ getConnectionStatusText() }}
          </span>
        </div>
        
        <div class="timeline-controls">
          <span class="time-display">时间: {{ currentTime }}s / {{ totalTime }}s</span>
          <button @click="resetSimulation" class="control-btn" :disabled="!hasPlan">
            <span class="icon">⟲</span>
          </button>
          <button @click="togglePlay" class="control-btn play-btn" :disabled="!hasPlan">
            <span class="icon">{{ isPlaying ? '⏸' : '▶' }}</span>
          </button>
        </div>
      </div>
    </div>

    <div class="visualization-main">
      <div class="factory-section">
        <div class="factory-canvas">
          <svg width="900" height="600" @mousedown="startPan" @mousemove="pan" @mouseup="endPan" @mouseleave="endPan" @wheel="zoom">
            <defs>
              <pattern id="grid" width="20" height="20" patternUnits="userSpaceOnUse">
                <path d="M 20 0 L 0 0 0 20" fill="none" stroke="#e0e0e0" stroke-width="1"/>
              </pattern>
              <marker id="arrowhead" markerWidth="10" markerHeight="7" refX="9" refY="3.5" orient="auto">
                <polygon points="0 0, 10 3.5, 0 7" fill="#BDBDBD"/>
              </marker>
            </defs>
            
            <g :transform="'translate(' + panX + ',' + panY + ') scale(' + scale + ')'">
              <rect width="100%" height="100%" fill="url(#grid)" />
              
              <rect x="60" y="80" width="80" height="60" :fill="getDeviceColor('上料P1')" stroke="#333" stroke-width="2" rx="6" />
              <text x="100" y="118" text-anchor="middle" fill="white" font-weight="bold" font-size="14">P1</text>
              <text x="100" y="135" text-anchor="middle" fill="#666" font-size="11">上料站</text>
              
              <rect x="60" y="460" width="80" height="60" :fill="getDeviceColor('下料P2')" stroke="#333" stroke-width="2" rx="6" />
              <text x="100" y="498" text-anchor="middle" fill="white" font-weight="bold" font-size="14">P2</text>
              <text x="100" y="515" text-anchor="middle" fill="#666" font-size="11">下料站</text>
              
              <g v-for="machine in machines" :key="machine.id">
                <rect :x="machine.x" :y="machine.y" width="80" height="60" :fill="getDeviceColor(machine.id)" stroke="#333" stroke-width="2" rx="6" />
                <text :x="machine.x + 40" :y="machine.y + 38" text-anchor="middle" fill="white" font-weight="bold" font-size="14">{{ machine.displayName }}</text>
                <text :x="machine.x + 40" :y="machine.y + 55" text-anchor="middle" fill="#666" font-size="11">加工设备</text>
                <rect v-if="getDeviceProgress(machine.id) > 0" :x="machine.x" :y="machine.y + 60" width="80" height="6" fill="#e0e0e0" rx="3" />
                <rect v-if="getDeviceProgress(machine.id) > 0" :x="machine.x" :y="machine.y + 60" :width="getDeviceProgress(machine.id) * 0.8" height="6" fill="#4CAF50" rx="3" />
              </g>
              
              <g class="robot" :transform="'translate(' + robotPosition.x + ',' + robotPosition.y + ')'">
                <circle r="40" :fill="getRobotColor()" stroke="#333" stroke-width="2" />
                <text x="0" y="5" text-anchor="middle" fill="white" font-weight="bold" font-size="16">R1</text>
                <text x="0" y="55" text-anchor="middle" fill="#666" font-size="11">机械手</text>
                <circle v-if="robotLoaded" r="12" cx="0" cy="-25" fill="#FF9800" stroke="#F57C00" stroke-width="2" />
              </g>
              
              <g class="workstation" transform="translate(60, 150)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">上料工位</text>
              </g>
              
              <g class="workstation" transform="translate(280, 150)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">加工工位1</text>
              </g>
              
              <g class="workstation" transform="translate(450, 150)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">加工工位2</text>
              </g>
              
              <g class="workstation" transform="translate(280, 520)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">加工工位3</text>
              </g>
              
              <g class="workstation" transform="translate(450, 520)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">加工工位4</text>
              </g>
              
              <g class="workstation" transform="translate(60, 520)">
                <rect width="80" height="40" fill="#ECEFF1" stroke="#90A4AE" stroke-width="1" rx="4" />
                <text x="40" y="27" text-anchor="middle" fill="#607D8B" font-size="12">下料工位</text>
              </g>
              
              <g class="material-flow" v-if="currentPath && currentPath.length > 1">
                <polyline :points="pathPoints" fill="none" stroke="#4CAF50" stroke-width="3" stroke-dasharray="10,5" opacity="0.6">
                  <animate attributeName="stroke-dashoffset" from="30" to="0" dur="1s" repeatCount="indefinite"/>
                </polyline>
              </g>
            </g>
          </svg>
        </div>
      </div>
      
      <div class="info-section">
        <div class="info-card">
          <h4>当前任务</h4>
          <div class="info-content">
            <div v-if="activeTasks.length > 0" class="task-list">
              <div v-for="task in activeTasks" :key="task.id" class="task-item active">
                <span class="task-id">{{ task.id }}</span>
                <span class="task-name">{{ task.name }}</span>
                <span class="task-progress">{{ Math.round(getTaskProgress(task)) }}%</span>
              </div>
            </div>
            <div v-else class="empty-state">暂无进行中的任务</div>
          </div>
        </div>
        
        <div class="info-card">
          <h4>设备状态</h4>
          <div class="info-content">
            <div class="status-list">
              <div v-for="(status, id) in deviceStatuses" :key="id" class="status-item">
                <span class="device-id">{{ id }}</span>
                <span class="device-status" :class="status">{{ getStatusText(status) }}</span>
              </div>
              <div class="status-item">
                <span class="device-id">R1</span>
                <span class="device-status" :class="robotState">{{ getRobotStatusText() }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="info-card">
          <h4>执行统计</h4>
          <div class="info-content">
            <div class="stat-item">
              <span class="stat-label">已完成</span>
              <span class="stat-value">{{ completedTasks.length }} / {{ allTasks.length }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">进行中</span>
              <span class="stat-value">{{ activeTasks.length }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">待执行</span>
              <span class="stat-value">{{ pendingTasks.length }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">完成度</span>
              <span class="stat-value">{{ totalTime > 0 ? Math.round((currentTime / totalTime) * 100) : 0 }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue';

const props = defineProps({
  solverResponse: {
    type: Object,
    default: null
  }
});

const wsConnected = ref(false);
const wsError = ref(false);
const isPlaying = ref(false);
const currentTime = ref(0);
const totalTime = ref(0);
const currentPlan = ref(null);
const allTasks = ref([]);
const deviceStatuses = ref({});
const deviceProgress = ref({});
const robotState = ref('idle');
const robotPosition = ref({ x: 350, y: 270 });
const robotTarget = ref(null);
const robotLoaded = ref(false);
const currentPath = ref([]);
const scale = ref(1);
const panX = ref(0);
const panY = ref(0);
const isPanning = ref(false);
const lastMousePos = ref({ x: 0, y: 0 });

const machines = ref([
  { id: '加工设备T1', displayName: 'T1', x: 280, y: 80 },
  { id: '加工设备T2', displayName: 'T2', x: 450, y: 80 },
  { id: '加工设备T3', displayName: 'T3', x: 280, y: 460 },
  { id: '加工设备T4', displayName: 'T4', x: 450, y: 460 }
]);

const devicePositions = {
  '上料P1': { x: 100, y: 110 },
  '下料P2': { x: 100, y: 490 },
  '加工设备T1': { x: 320, y: 110 },
  '加工设备T2': { x: 490, y: 110 },
  '加工设备T3': { x: 320, y: 490 },
  '加工设备T4': { x: 490, y: 490 },
  'home': { x: 350, y: 270 }
};

const pathPoints = computed(() => {
  if (!currentPath.value || currentPath.value.length < 2) return '';
  return currentPath.value.map(p => `${p.x},${p.y}`).join(' ');
});

const hasPlan = computed(() => currentPlan.value !== null);

const completedTasks = computed(() => {
  return allTasks.value.filter(t => t.endTime <= currentTime.value);
});

const activeTasks = computed(() => {
  return allTasks.value.filter(t => t.startTime <= currentTime.value && t.endTime > currentTime.value);
});

const pendingTasks = computed(() => {
  return allTasks.value.filter(t => t.startTime > currentTime.value);
});

const getConnectionStatusText = () => {
  if (wsConnected.value) return '已连接';
  if (wsError.value) return '连接失败';
  return '未连接';
};

const getDeviceColor = (deviceId) => {
  const status = deviceStatuses.value[deviceId];
  if (status === 'processing') return '#4CAF50';
  if (status === 'completed') return '#2196F3';
  if (status === 'error') return '#F44336';
  if (status === 'waiting') return '#FFC107';
  return '#9E9E9E';
};

const getDeviceProgress = (deviceId) => {
  return deviceProgress.value[deviceId] || 0;
};

const getRobotColor = () => {
  if (robotState.value === 'transporting') return '#4CAF50';
  if (robotState.value === 'picking' || robotState.value === 'placing') return '#2196F3';
  if (robotState.value === 'waiting') return '#FFC107';
  if (robotState.value === 'error') return '#F44336';
  return '#607D8B';
};

const getRobotStatusText = () => {
  const statusMap = {
    'idle': '空闲',
    'picking': '取料中',
    'transporting': '运输中',
    'placing': '放料中',
    'waiting': '等待中',
    'working': '工作中',
    'error': '错误'
  };
  return statusMap[robotState.value] || '未知';
};

const getStatusText = (status) => {
  const statusMap = {
    'idle': '空闲',
    'processing': '加工中',
    'completed': '已完成',
    'error': '错误',
    'waiting': '等待中'
  };
  return statusMap[status] || '未知';
};

const getTaskProgress = (task) => {
  if (currentTime.value < task.startTime) return 0;
  if (currentTime.value >= task.endTime) return 100;
  return ((currentTime.value - task.startTime) / (task.endTime - task.startTime)) * 100;
};

const togglePlay = () => {
  if (!hasPlan.value) return;
  isPlaying.value = !isPlaying.value;
};

const resetSimulation = () => {
  isPlaying.value = false;
  currentTime.value = 0;
  updateStates();
  robotPosition.value = { x: 350, y: 270 };
  robotState.value = 'idle';
  robotLoaded.value = false;
  currentPath.value = [];
};

const jumpToTask = (task) => {
  if (!hasPlan.value) return;
  isPlaying.value = false;
  currentTime.value = task.startTime;
  updateStates();
};

const updateStates = () => {
  allTasks.value.forEach(task => {
    const deviceId = task.deviceId;
    if (currentTime.value < task.startTime) {
      deviceStatuses.value[deviceId] = 'idle';
      deviceProgress.value[deviceId] = 0;
    } else if (currentTime.value >= task.startTime && currentTime.value < task.endTime) {
      deviceStatuses.value[deviceId] = 'processing';
      deviceProgress.value[deviceId] = ((currentTime.value - task.startTime) / (task.endTime - task.startTime)) * 100;
    } else {
      deviceStatuses.value[deviceId] = 'completed';
      deviceProgress.value[deviceId] = 100;
    }
  });
  
  updateRobotState();
};

// 添加一个调试函数，显示当前执行状态
const getExecutionSummary = () => {
  const active = activeTasks.value;
  const completed = completedTasks.value;
  const pending = pendingTasks.value;
  return {
    currentTime: currentTime.value,
    totalTime: totalTime.value,
    activeTasks: active.map(t => `${t.name} (${t.deviceId})`),
    completedCount: completed.length,
    pendingCount: pending.length,
    robotState: robotState.value,
    robotPosition: robotPosition.value
  };
};

const updateRobotState = () => {
  const time = currentTime.value;
  const robotTasks = generateRobotTasks();
  
  let currentRobotTask = null;
  for (const rt of robotTasks) {
    if (time >= rt.startTime && time <= rt.endTime) {
      currentRobotTask = rt;
      break;
    }
  }
  
  if (currentRobotTask) {
    const progress = (time - currentRobotTask.startTime) / (currentRobotTask.endTime - currentRobotTask.startTime);
    robotState.value = currentRobotTask.action;
    
    if (currentRobotTask.action === 'transporting' && currentRobotTask.path) {
      currentPath.value = currentRobotTask.path;
      const startPos = currentRobotTask.path[0];
      const endPos = currentRobotTask.path[currentRobotTask.path.length - 1];
      robotPosition.value = {
        x: startPos.x + (endPos.x - startPos.x) * progress,
        y: startPos.y + (endPos.y - startPos.y) * progress
      };
      
      if (currentRobotTask.loading !== undefined) {
        robotLoaded.value = progress < 0.5 ? currentRobotTask.loading : !currentRobotTask.loading;
      }
    } else {
      currentPath.value = [];
      if (currentRobotTask.position) {
        robotPosition.value = currentRobotTask.position;
      }
      if (currentRobotTask.loading !== undefined) {
        robotLoaded.value = currentRobotTask.loading;
      }
    }
  } else {
    robotState.value = 'idle';
    currentPath.value = [];
    robotPosition.value = { x: 350, y: 270 };
  }
};

const generateRobotTasks = () => {
  const tasks = [];
  const sortedTasks = [...allTasks.value].sort((a, b) => a.startTime - b.startTime);
  
  let lastPosition = devicePositions['home'];
  let lastTime = 0;
  let hasMaterial = false;
  
  for (let i = 0; i < sortedTasks.length; i++) {
    const task = sortedTasks[i];
    const deviceId = task.deviceId;
    const targetPos = devicePositions[deviceId] || devicePositions['home'];
    
    if (!hasMaterial) {
      if (task.startTime > lastTime) {
        tasks.push({
          startTime: lastTime,
          endTime: task.startTime - 8,
          action: 'idle',
          position: lastPosition
        });
      }
      
      const goToP1Time = task.startTime - 8;
      if (goToP1Time > lastTime) {
        tasks.push({
          startTime: goToP1Time,
          endTime: task.startTime - 5,
          action: 'transporting',
          path: [lastPosition, devicePositions['上料P1']],
          loading: false
        });
        
        tasks.push({
          startTime: task.startTime - 5,
          endTime: task.startTime - 3,
          action: 'picking',
          position: devicePositions['上料P1'],
          loading: true
        });
        
        tasks.push({
          startTime: task.startTime - 3,
          endTime: task.startTime,
          action: 'transporting',
          path: [devicePositions['上料P1'], targetPos],
          loading: true
        });
      }
      
      hasMaterial = true;
      lastPosition = targetPos;
      lastTime = task.startTime;
    }
    
    tasks.push({
      startTime: task.startTime,
      endTime: task.endTime,
      action: 'waiting',
      position: targetPos,
      loading: true
    });
    
    const nextTask = sortedTasks[i + 1];
    let nextDeviceId = '下料P2';
    let nextTargetPos = devicePositions['下料P2'];
    
    if (nextTask) {
      nextDeviceId = nextTask.deviceId;
      nextTargetPos = devicePositions[nextDeviceId] || devicePositions['下料P2'];
    }
    
    tasks.push({
      startTime: task.endTime,
      endTime: task.endTime + 3,
      action: 'picking',
      position: targetPos,
      loading: true
    });
    
    tasks.push({
      startTime: task.endTime + 3,
      endTime: task.endTime + 6,
      action: 'transporting',
      path: [targetPos, nextTargetPos],
      loading: true
    });
    
    tasks.push({
      startTime: task.endTime + 6,
      endTime: task.endTime + 8,
      action: 'placing',
      position: nextTargetPos,
      loading: false
    });
    
    hasMaterial = false;
    lastPosition = nextTargetPos;
    lastTime = task.endTime + 8;
  }
  
  if (lastTime < totalTime.value) {
    tasks.push({
      startTime: lastTime,
      endTime: totalTime.value,
      action: 'idle',
      position: devicePositions['home']
    });
  }
  
  return tasks;
};

const processSolverResponse = (response) => {
  console.log('=== 收到执行规划数据 ===', response);
  console.log('响应数据类型:', typeof response);
  console.log('响应数据键值:', Object.keys(response || {}));
  
  if (!response) {
    console.error('没有收到响应数据');
    alert('没有收到执行规划数据，请先运行执行规划！');
    return;
  }
  
  if (!response.result) {
    console.error('响应数据中没有 result 字段', response);
    console.log('检查是否有其他字段包含数据...');
    console.log('response.data:', response.data);
    if (response.data && response.data.result) {
      console.log('发现数据在 response.data.result 中');
      return processSolverResponse(response.data);
    }
    alert('执行规划数据格式不正确，请检查后端返回！');
    return;
  }
  
  const result = response.result;
  const tasks = [];
  let maxEndTime = 0;
  
  console.log('result 对象:', result);
  console.log('result.machines:', result.machines);
  console.log('result.machines 类型:', typeof result.machines);
  console.log('result.machines 长度:', result.machines ? result.machines.length : 'undefined');
  
  // 打印每个机器的详细信息
  if (result.machines && result.machines.length > 0) {
    console.log('=== 机器详细信息 ===');
    result.machines.forEach((machine, index) => {
      console.log(`机器 ${index}:`, machine);
      console.log(`机器名称:`, machine.name);
      console.log(`机器任务:`, machine.tasks);
      console.log(`任务数量:`, machine.tasks ? machine.tasks.length : 0);
    });
  }
  
  if (!result.machines || result.machines.length === 0) {
    console.error('result.machines 为空或不存在', result);
    alert('执行规划中没有设备数据！');
    return;
  }
  
  console.log('解析执行规划中的设备:', result.machines);
  result.machines.forEach((machineSchedule, machineIdx) => {
    console.log(`处理设备 ${machineIdx}:`, machineSchedule);
    
    // 跳过机械手设备
    if (machineSchedule.name === '机械手R1') {
      console.log(`跳过机械手设备 ${machineSchedule.name}`);
      return;
    }
    
    if (!machineSchedule.tasks || machineSchedule.tasks.length === 0) {
      console.warn(`设备 ${machineSchedule.name} 没有任务`);
      return;
    }
    
    console.log(`设备 ${machineSchedule.name} 有 ${machineSchedule.tasks.length} 个任务`);
    machineSchedule.tasks.forEach((taskSchedule) => {
      const task = {
        id: `task-${taskSchedule.id || tasks.length + 1}`,
        name: taskSchedule.name || `任务 ${taskSchedule.id || tasks.length + 1}`,
        deviceId: machineSchedule.name || `M${machineIdx + 1}`,
        startTime: taskSchedule.startTime || 0,
        endTime: taskSchedule.endTime || 0,
        duration: (taskSchedule.endTime || 0) - (taskSchedule.startTime || 0),
        processedWorkpiece: taskSchedule.processedWorkpiece,
        nextMachine: taskSchedule.nextMachine
      };
      console.log('添加任务:', task);
      tasks.push(task);
      maxEndTime = Math.max(maxEndTime, task.endTime);
    });
  });
  
  if (tasks.length === 0) {
    console.error('解析后任务列表为空！');
    alert('执行规划中没有找到任何任务！');
    return;
  }
  
  console.log('成功解析执行规划，共', tasks.length, '个任务');
  
  allTasks.value = tasks;
  totalTime.value = maxEndTime || 100;
  currentPlan.value = {
    name: '执行规划方案',
    makespan: result.bestObjective || totalTime.value,
    tasks: tasks
  };
  
  console.log('任务列表:', tasks);
  console.log('总工期:', totalTime.value);
  console.log('设备位置配置:', devicePositions);
  console.log('任务设备ID列表:', [...new Set(tasks.map(t => t.deviceId))]);
  
  resetSimulation();
};

const zoom = (e) => {
  e.preventDefault();
  const delta = e.deltaY > 0 ? 0.9 : 1.1;
  scale.value = Math.max(0.5, Math.min(2, scale.value * delta));
};

const startPan = (e) => {
  isPanning.value = true;
  lastMousePos.value = { x: e.clientX, y: e.clientY };
};

const pan = (e) => {
  if (!isPanning.value) return;
  const dx = e.clientX - lastMousePos.value.x;
  const dy = e.clientY - lastMousePos.value.y;
  panX.value += dx;
  panY.value += dy;
  lastMousePos.value = { x: e.clientX, y: e.clientY };
};

const endPan = () => {
  isPanning.value = false;
};

let animationFrame = null;
let lastTimestamp = 0;

const animate = (timestamp) => {
  if (isPlaying.value && hasPlan.value) {
    if (lastTimestamp === 0) lastTimestamp = timestamp;
    const delta = timestamp - lastTimestamp;
    
    if (delta >= 100) {
      currentTime.value = Math.min(currentTime.value + 1, totalTime.value);
      updateStates();
      lastTimestamp = timestamp;
      
      if (currentTime.value >= totalTime.value) {
        isPlaying.value = false;
      }
    }
  }
  
  animationFrame = requestAnimationFrame(animate);
};

const connectWebSocket = async () => {
  try {
    const { default: WebSocketService } = await import('../services/websocket.js');
    await WebSocketService.connect();
    
    wsConnected.value = true;
    wsError.value = false;
    
    WebSocketService.subscribe('/topic/runtime/plan', (data) => {
      console.log('Plan data:', data);
    });
    
    WebSocketService.subscribe('/topic/runtime/devices', (data) => {
      if (data && data.data && data.data.deviceId) {
        const update = data.data;
        deviceStatuses.value[update.deviceId] = update.status;
        deviceProgress.value[update.deviceId] = update.progress;
      }
    });
    
    WebSocketService.subscribe('/topic/runtime/agvs', (data) => {
      if (data && data.data && data.data.position) {
        robotPosition.value = { x: data.data.position.x, y: data.data.position.y };
      }
    });
  } catch (error) {
    console.error('WebSocket connection failed:', error);
    wsConnected.value = false;
    wsError.value = true;
  }
};

watch(() => props.solverResponse, (newVal, oldVal) => {
  console.log('=== RuntimeVisualization 检测到 solverResponse 变化');
  console.log('旧值:', oldVal);
  console.log('新值:', newVal);
  console.log('新值类型:', typeof newVal);
  console.log('新值键值:', newVal ? Object.keys(newVal) : 'null');
  if (newVal) {
    console.log('准备调用 processSolverResponse');
    processSolverResponse(newVal);
  } else {
    console.log('新值为空，不处理');
  }
}, { immediate: true, deep: true });

onMounted(() => {
  animationFrame = requestAnimationFrame(animate);
  setTimeout(connectWebSocket, 500);
  
  if (props.solverResponse) {
    processSolverResponse(props.solverResponse);
  }
});

onUnmounted(() => {
  if (animationFrame) {
    cancelAnimationFrame(animationFrame);
  }
  
  try {
    import('../services/websocket.js').then(({ default: WebSocketService }) => {
      WebSocketService.disconnect();
    });
  } catch (e) {
    console.error('Error disconnecting:', e);
  }
});
</script>

<style scoped>
.runtime-visualization {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f5f5;
}

.visualization-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: white;
  border-bottom: 1px solid #e0e0e0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-left h3 {
  margin: 0;
  color: #333;
}

.plan-info {
  display: flex;
  gap: 15px;
  font-size: 14px;
}

.plan-name {
  color: #1976D2;
  font-weight: 500;
}

.plan-makespan {
  color: #666;
}

.task-count {
  color: #666;
}

.no-plan-warning {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 14px;
  color: #F57C00;
  background: #FFF3E0;
  padding: 10px 15px;
  border-radius: 6px;
  border: 1px solid #FFE0B2;
}

.controls {
  display: flex;
  align-items: center;
  gap: 20px;
}

.status-indicators {
  display: flex;
  align-items: center;
  gap: 15px;
}

.indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.indicator.active { color: #4CAF50; }
.indicator.error { color: #F44336; }

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ccc;
}

.indicator.active .dot { background: #4CAF50; animation: pulse 2s infinite; }
.indicator.error .dot { background: #F44336; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.timeline-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.time-display {
  font-size: 14px;
  color: #666;
  min-width: 100px;
  text-align: right;
}

.control-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: #2196F3;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.control-btn:hover:not(:disabled) {
  background: #1976D2;
  transform: scale(1.1);
}

.control-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.play-btn {
  width: 44px;
  height: 44px;
}

.visualization-main {
  display: flex;
  flex: 1;
  gap: 15px;
  padding: 15px;
  overflow: hidden;
}

.factory-section {
  flex: 2;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.factory-canvas {
  flex: 1;
  overflow: hidden;
  background: #fafafa;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
}

.factory-canvas:active {
  cursor: grabbing;
}

.robot {
  transition: all 0.1s linear;
}

.info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.info-card h4 {
  margin: 0;
  padding: 15px;
  border-bottom: 1px solid #e0e0e0;
  color: #333;
  font-size: 14px;
}

.info-content {
  padding: 15px;
  max-height: 150px;
  overflow-y: auto;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 13px;
}

.task-item.active {
  background: #E8F5E9;
  border-left: 3px solid #4CAF50;
}

.task-id {
  font-weight: 600;
  color: #666;
  min-width: 50px;
}

.task-name {
  flex: 1;
  color: #333;
}

.task-progress {
  color: #4CAF50;
  font-weight: 500;
}

.status-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 13px;
}

.device-id {
  font-weight: 600;
  color: #333;
}

.device-status {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  text-transform: uppercase;
}

.device-status.idle { background: #eee; color: #666; }
.device-status.processing { background: #E8F5E9; color: #4CAF50; }
.device-status.completed { background: #E3F2FD; color: #2196F3; }
.device-status.error { background: #FFEBEE; color: #F44336; }
.device-status.waiting { background: #FFF8E1; color: #FFC107; }
.device-status.transporting { background: #E8F5E9; color: #4CAF50; }
.device-status.picking { background: #E3F2FD; color: #2196F3; }
.device-status.placing { background: #E3F2FD; color: #2196F3; }

.stat-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 13px;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  color: #666;
}

.stat-value {
  font-weight: 600;
  color: #333;
}

.empty-state {
  color: #999;
  text-align: center;
  padding: 20px;
  font-size: 13px;
}
</style>
