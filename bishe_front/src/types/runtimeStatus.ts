// 工厂布局元素类型定义

// 设备状态枚举
export enum DeviceStatus {
  IDLE = 'idle',        // 待机
  PROCESSING = 'processing', // 加工中
  COMPLETED = 'completed', // 已完成
  ERROR = 'error',       // 故障
  WAITING = 'waiting'    // 等待
}

// AGV状态枚举（保留向后兼容）
export enum AGVStatus {
  MOVING = 'moving',
  LOADING = 'loading',
  UNLOADING = 'unloading',
  WAITING = 'waiting',
  IDLE = 'idle'
}

// 机器人（机械手）状态枚举
export enum RobotStatus {
  IDLE = 'idle',           // 空闲
  PICKING = 'picking',     // 抓取中
  TRANSPORTING = 'transporting', // 运输中
  PLACING = 'placing',     // 放置中
  WAITING = 'waiting',     // 等待
  WORKING = 'working'      // 工作中
}

// 任务状态枚举
export enum TaskStatus {
  PENDING = 'pending',
  IN_PROGRESS = 'in_progress',
  COMPLETED = 'completed',
  PAUSED = 'paused',
  FAILED = 'failed'
}

// 坐标点
export interface Point {
  x: number;
  y: number;
}

// 设备定义
export interface Device {
  id: string;
  name: string;
  type: 'machine' | 'feeder' | 'buffer';
  position: Point;
  status: DeviceStatus;
  currentTask?: string;
  progress?: number; // 0-100
  capacity?: number;
  processingTime?: number;
}

// AGV定义（保留向后兼容）
export interface AGV {
  id: string;
  name: string;
  position: Point;
  status: AGVStatus;
  currentPath: Point[];
  currentPathIndex: number;
  currentTaskId?: string;
  load: number; // 载重
}

// 机器人（机械手）定义
export interface Robot {
  id: string;
  name: string;
  position: Point;
  targetPosition?: Point;
  status: RobotStatus;
  currentTask?: string;
  loaded: boolean;
}

// 物料定义
export interface Material {
  id: string;
  type: 'raw' | 'semi' | 'finished';
  position: Point;
  currentLocationId?: string;
}

// 工位定义
export interface Station {
  id: string;
  name: string;
  position: Point;
  devices: string[];
}

// 产线定义
export interface ProductionLine {
  id: string;
  name: string;
  stations: string[];
}

// 工厂布局
export interface FactoryLayout {
  width: number;
  height: number;
  devices: Device[];
  agvs: AGV[];           // 保留向后兼容
  robots: Robot[];       // 新增：机器人/机械手列表
  stations: Station[];
  productionLines: ProductionLine[];
  materials: Material[];
}

// 规划任务
export interface PlannedTask {
  id: string;
  name: string;
  deviceId: string;
  machine?: string;      // 设备名称
  startTime: number;
  endTime: number;
  duration: number;
  status: TaskStatus;
  predecessors: string[];
  successors: string[];
  processedWorkpiece?: string;
  nextMachine?: string;  // 下一工序设备
  description?: string;
}

// AGV路径规划（保留向后兼容）
export interface AGVPath {
  agvId: string;
  taskId: string;
  path: Point[];
  startTime: number;
  endTime: number;
  action: 'load' | 'unload' | 'move';
  description?: string;
}

// 执行规划方案
export interface ExecutionPlan {
  id: string;
  name: string;
  startTime: number;
  endTime: number;
  totalDuration: number;
  tasks: PlannedTask[];
  agvPaths: AGVPath[];
  makespan: number;
  equipmentUtilization: Record<string, number>;
}

// 实时执行状态
export interface ExecutionState {
  currentTime: number;
  totalTime: number;
  completedTasks: string[];
  inProgressTasks: string[];
  pendingTasks: string[];
  deviceStates: Record<string, DeviceStatus>;
  agvStates: Record<string, AGVStatus>;           // 保留向后兼容
  robotStates: Record<string, RobotStatus>;       // 新增：机器人状态
  agvPositions: Record<string, Point>;            // 保留向后兼容
  robotPositions: Record<string, Point>;          // 新增：机器人位置
  materialPositions: Record<string, Point>;
  isPlaying: boolean;
  playbackSpeed: number;
}

// WebSocket消息类型
export enum WSMessageType {
  PLAN_START = 'plan_start',
  PLAN_DATA = 'plan_data',
  STATUS_UPDATE = 'status_update',
  TASK_COMPLETE = 'task_complete',
  DEVICE_STATUS_CHANGE = 'device_status_change',
  AGV_MOVE = 'agv_move',
  ROBOT_UPDATE = 'robot_update',                  // 新增：机器人更新
  MATERIAL_FLOW = 'material_flow',
  ERROR = 'error'
}

// WebSocket消息
export interface WSMessage {
  type: WSMessageType;
  data: any;
  timestamp: number;
}

// 图层控制
export interface LayerControl {
  devices: boolean;
  agvs: boolean;           // 保留向后兼容
  robots: boolean;         // 新增：机器手图层
  materials: boolean;
  stations: boolean;
  tasks: boolean;          // 新增：任务流程图层
  productionLines: boolean;
}

// 时间轴控制
export interface TimelineControl {
  isPlaying: boolean;
  currentTime: number;
  totalTime: number;
  speed: number; // 0.5, 1, 2, 4
}
