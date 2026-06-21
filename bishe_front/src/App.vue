<template>
  <div id="app">
    <h1 class="system-title">资源受限的任务调度展示系统</h1>
    
    <div class="main-container">
      <!-- 左侧导航栏 -->
      <div class="sidebar">
        <div class="nav-item" :class="{ active: activeModule === 'environment' }" @click="activeModule = 'environment'">设备环境定义</div>
        <div class="nav-item" :class="{ active: activeModule === 'parameters' }" @click="activeModule = 'parameters'">任务参数定义</div>
        <div class="nav-item" :class="{ active: activeModule === 'execution' }" @click="activeModule = 'execution'">执行规划</div>
        <div class="nav-item" :class="{ active: activeModule === 'planning' }" @click="activeModule = 'planning'">执行规划分析</div>
        <div class="nav-item" :class="{ active: activeModule === 'status' }" @click="activeModule = 'status'">运行状态展示</div>
        <div class="nav-item" :class="{ active: activeModule === 'history' }" @click="activeModule = 'history'">历史任务查询</div>
      </div>
      
      <!-- 右侧主内容区 -->
      <div class="content">
        <!-- 设备环境定义模块 -->
        <div v-if="activeModule === 'environment'" class="module-content">
          <h2 class="content-title">设备环境定义</h2>
          
          <div class="environment-container">
            <!-- 左边：展示文件内容 -->
            <div class="environment-left">
              <h3>设备参数展示</h3>
              
              <div v-if="environmentData" class="parameters-section">
                <div class="edit-actions" style="margin-bottom: 15px; text-align: right;">
                  <button class="btn btn-primary" @click="saveEnvironmentData">保存修改</button>
                  <button class="btn" @click="downloadEnvironmentData" style="margin-left: 10px;">下载JSON</button>
                </div>
                <div class="parameters-grid">
                  <div class="parameter-card">
                    <h4>机械手</h4>
                    <div class="parameter-item">
                      <span class="parameter-label">传输能力:</span>
                      <input type="number" v-model.number="environmentData.robot.capacity" class="edit-input" min="1">
                    </div>
                    <div class="parameter-item">
                      <span class="parameter-label">抓取时间:</span>
                      <input type="number" v-model.number="environmentData.robot.pickTime" class="edit-input" min="0"> 秒
                    </div>
                    <div class="parameter-item">
                      <span class="parameter-label">运输时间:</span>
                      <input type="number" v-model.number="environmentData.robot.transportTime" class="edit-input" min="0"> 秒
                    </div>
                    <div class="parameter-item">
                      <span class="parameter-label">放下时间:</span>
                      <input type="number" v-model.number="environmentData.robot.placeTime" class="edit-input" min="0"> 秒
                    </div>
                  </div>
                  
                  <div class="parameter-card">
                    <h4>加工设备</h4>
                    <div v-for="(machine, index) in environmentData.machines" :key="index" class="machine-item">
                      <div class="machine-name">
                        <input type="text" v-model="machine.name" class="edit-input name-input">
                      </div>
                      <div class="parameter-item">
                        <span class="parameter-label">加工时间:</span>
                        <input type="number" v-model.number="machine.processingTime" class="edit-input" min="1"> 秒
                      </div>
                    </div>
                    <div class="add-item-actions">
                      <button class="btn btn-small" @click="addMachine">+ 添加设备</button>
                    </div>
                  </div>
                  
                  <div class="parameter-card">
                    <h4>上料设备</h4>
                    <div v-for="(feeder, index) in environmentData.feeders" :key="index" class="feeder-item">
                      <div class="feeder-name">
                        <input type="text" v-model="feeder.name" class="edit-input name-input">
                      </div>
                      <div class="parameter-item">
                        <span class="parameter-label">供应速度:</span>
                        <input type="number" v-model.number="feeder.supplyRate" class="edit-input" min="1"> 个/分钟
                      </div>
                    </div>
                    <div class="add-item-actions">
                      <button class="btn btn-small" @click="addFeeder">+ 添加设备</button>
                    </div>
                  </div>
                </div>
              </div>
              
              <div v-else-if="environmentFileName" class="loading-section">
                <p>正在解析文件...</p>
              </div>
              
              <div v-else class="empty-section">
                <p>请上传设备环境定义文件</p>
              </div>
            </div>
            
            <!-- 右边：文件上传 -->
            <div class="environment-right">
              <h3>上传设备环境定义文件</h3>
              <div class="upload-area">
                <input type="file" class="file-input" @change="handleFileUpload('environment', $event)" accept=".json,.txt">
                <label class="file-label">
                  <span class="upload-icon">📁</span>
                  <span class="upload-text">{{ environmentFileName || '点击或拖拽文件到此处上传' }}</span>
                </label>
              </div>
              
              <div class="file-info" v-if="environmentFileName">
                <h4>上传的文件</h4>
                <p>{{ environmentFileName }}</p>
                <button class="reset-btn" @click="resetEnvironment">重置</button>
              </div>
              
              <div class="file-format">
                <h4>文件格式说明</h4>
                <pre class="format-example">{
  "robot": {
    "capacity": 1,
    "pickTime": 2,
    "transportTime": 3,
    "placeTime": 2
  },
  "machines": [
    { "name": "加工设备T1", "processingTime": 10 },
    { "name": "加工设备T2", "processingTime": 15 }
  ],
  "feeders": [
    { "name": "上料P1", "supplyRate": 30 },
    { "name": "上料P2", "supplyRate": 25 }
  ]
}</pre>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 任务参数定义模块 -->
        <div v-if="activeModule === 'parameters'" class="module-content">
          <h2 class="content-title">任务参数定义</h2>
          
          <div class="parameters-container">
            <!-- 左边：展示文件内容 -->
            <div class="parameters-left">
              <h3>任务参数展示</h3>
              
              <div v-if="parametersData" class="parameters-section">
                <div class="edit-actions" style="margin-bottom: 15px; text-align: right;">
                  <button class="btn btn-primary" @click="saveParametersData">保存修改</button>
                  <button class="btn" @click="downloadParametersData" style="margin-left: 10px;">下载JSON</button>
                </div>
                <div class="tasks-section">
                  <h4>任务定义</h4>
                  <div class="tasks-list">
                    <div v-for="(task, index) in parametersData.tasks" :key="index" class="task-card">
                      <div class="task-header">
                        <input type="text" v-model="task.name" class="edit-input task-name-input" placeholder="任务名称">
                        <button class="btn btn-danger btn-small" @click="removeTask(index)">删除</button>
                      </div>
                      <div class="task-content">
                        <div class="parameter-item">
                          <span class="parameter-label">涉及设备:</span>
                          <input type="text" v-model="task.devicesText" @change="updateTaskDevices(task)" class="edit-input devices-input" placeholder="设备1, 设备2">
                        </div>
                        <div class="parameter-item">
                          <span class="parameter-label">互动关系:</span>
                          <input type="text" v-model="task.interaction" class="edit-input interaction-input" placeholder="描述任务互动关系">
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="add-item-actions">
                    <button class="btn btn-small" @click="addTask">+ 添加任务</button>
                  </div>
                </div>
                
                <div class="dependencies-section">
                  <h4>任务依赖关系</h4>
                  <div class="dependencies-list">
                    <div v-for="(dependency, index) in parametersData.dependencies" :key="index" class="dependency-item">
                      <div class="dependency-edit">
                        <select v-model="dependency.predecessor" class="edit-select">
                          <option value="">选择前置任务</option>
                          <option v-for="task in parametersData.tasks" :key="task.name" :value="task.name">{{ task.name }}</option>
                        </select>
                        <span>→</span>
                        <select v-model="dependency.successor" class="edit-select">
                          <option value="">选择后置任务</option>
                          <option v-for="task in parametersData.tasks" :key="task.name" :value="task.name">{{ task.name }}</option>
                        </select>
                        <input type="text" v-model="dependency.description" class="edit-input desc-input" placeholder="依赖描述">
                        <button class="btn btn-danger btn-small" @click="removeDependency(index)">删除</button>
                      </div>
                    </div>
                  </div>
                  <div class="add-item-actions">
                    <button class="btn btn-small" @click="addDependency">+ 添加依赖</button>
                  </div>
                </div>
              </div>
              
              <div v-else-if="parametersFileName" class="loading-section">
                <p>正在解析文件...</p>
              </div>
              
              <div v-else class="empty-section">
                <p>请上传任务参数定义文件</p>
              </div>
            </div>
            
            <!-- 右边：文件上传 -->
            <div class="parameters-right">
              <h3>上传任务参数定义文件</h3>
              <div class="upload-area">
                <input type="file" class="file-input" @change="handleFileUpload('parameters', $event)" accept=".json,.txt">
                <label class="file-label">
                  <span class="upload-icon">📁</span>
                  <span class="upload-text">{{ parametersFileName || '点击或拖拽文件到此处上传' }}</span>
                </label>
              </div>
              
              <div class="file-info" v-if="parametersFileName">
                <h4>上传的文件</h4>
                <p>{{ parametersFileName }}</p>
                <button class="reset-btn" @click="resetParameters">重置</button>
              </div>
              
              <div class="file-format">
                <h4>文件格式说明</h4>
                <pre class="format-example">{
  "tasks": [
    {
      "name": "任务1",
      "devices": ["上料P1", "机械手R1"],
      "interaction": "机械手从P1取料"
    },
    {
      "name": "任务2",
      "devices": ["机械手R1", "加工设备T1"],
      "interaction": "机械手将料放入T1"
    }
  ],
  "dependencies": [
    {
      "predecessor": "任务1",
      "successor": "任务2",
      "description": "必须先从P1取料才能放入T1"
    }
  ]
}</pre>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 执行规划模块 -->
        <div v-if="activeModule === 'execution'" class="module-content">
          <h2 class="content-title">执行规划</h2>
          
          <!-- 执行控制区 -->
          <div class="control-panel">
            <div class="control-group">
              <label for="solver-select">求解器:</label>
              <select id="solver-select" v-model="solverType" class="form-select">
                <option value="exact">精确算法</option>
                <option value="heuristic">启发式算法</option>
                <option value="metaheuristic">元启发式算法</option>
              </select>
            </div>
            
            <div class="control-group">
              <label for="objective-select">目标函数:</label>
              <select id="objective-select" v-model="objectiveFunction" class="form-select">
                <option value="makespan">最小化最大完成时间</option>
                <option value="flowtime">最小化总流程时间</option>
                <option value="cost">最小化成本</option>
              </select>
            </div>
            
            <div class="control-group">
              <label for="workpiece-count">待加工工件数量:</label>
              <input type="number" id="workpiece-count" v-model.number="workpieceCount" class="form-input" min="1" step="1">
            </div>
            
            <div class="control-group">
              <label for="task-name">任务名:</label>
              <input type="text" id="task-name" v-model="taskName" class="form-input" placeholder="请输入任务名">
            </div>
            
            <div class="control-buttons">
              <button class="control-btn start-btn" @click="startPlanning" :disabled="isRunning">开始规划</button>
              <button class="control-btn pause-btn" @click="pausePlanning" :disabled="!isRunning">暂停</button>
              <button class="control-btn reset-btn" @click="resetPlanning">重置参数</button>
              <button class="control-btn save-btn" @click="saveCurrentTask">保存任务</button>
            </div>
          </div>
          
          <!-- 方案展示区 -->
          <div class="solution-panel">
            <div class="progress-section">
              <h3>求解进度</h3>
              <div class="progress-container">
                <div class="progress-bar" :style="{ width: progress + '%' }"></div>
              </div>
              <div class="progress-info">
                <span>当前进度: {{ progress }}%</span>
                <span>已生成方案: {{ solutionCount }}</span>
                <span>最优目标值: {{ bestObjective }}</span>
              </div>
            </div>
            
            <div class="status-section">
              <h3>求解状态</h3>
              <div class="status-indicator" :class="statusClass">
                {{ statusText }}
              </div>
            </div>
          </div>
          
          <!-- 方案详细展示与交互区 -->
          <div class="detail-panel">
            <h3>方案详细信息</h3>
            
            <div class="schedule-chart">
              <h4>调度甘特图</h4>
              <div class="chart-wrapper">
                <div class="chart-content">
                  <div class="chart-header">
                    <div class="chart-fixed">设备</div>
                    <div class="chart-scrollable">
                      <div class="time-markers">
                        <div v-for="i in 30" :key="i" class="time-marker">
                          {{ i * 10 }}
                        </div>
                      </div>
                    </div>
                  </div>
                  <div v-for="(machine, index) in machines" :key="index" class="machine-row">
                    <div class="chart-fixed machine-name">{{ machine.name }}</div>
                    <div class="chart-scrollable">
                      <div class="time-line">
                        <div 
                          v-for="task in machine.tasks" 
                          :key="task.id"
                          class="task-block"
                          :style="{
                            left: task.startTime * 10 + 'px',
                            width: (task.endTime - task.startTime) * 10 + 'px'
                          }"
                          :class="{ active: selectedTask === task.id }"
                          @click="selectTask(task.id)"
                        >
                          {{ task.name }}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="task-list">
              <h4>任务分配列表</h4>
              <div class="list-container">
                <div 
                  v-for="task in allTasks" 
                  :key="task.id"
                  class="task-item"
                  :class="{ active: selectedTask === task.id }"
                  @click="selectTask(task.id)"
                >
                  <div class="task-info">
                    <span class="task-id">{{ task.id }}</span>
                    <span class="task-name">{{ task.name }}</span>
                    <span class="task-machine">{{ task.machine }}</span>
                  </div>
                  <div class="task-time">
                    <input 
                      type="number" 
                      v-model.number="task.startTime" 
                      @change="updateTask(task.id)"
                      class="time-input"
                    >
                    <span>-</span>
                    <input 
                      type="number" 
                      v-model.number="task.endTime" 
                      @change="updateTask(task.id)"
                      class="time-input"
                    >
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 执行规划分析模块 -->
        <div v-if="activeModule === 'planning'" class="module-content">
          <h2 class="content-title">执行规划分析</h2>
          
          <div class="planning-container">
            <!-- 规划方案比较部分 -->
            <div v-if="environmentData && parametersData" class="plan-comparison-wrapper">
              <h3 class="section-title">规划方案比较</h3>
              <div class="plan-cards">
                <!-- 方案1 -->
                <div class="plan-card">
                  <div class="plan-card-header">
                    <h4>{{ plan1.name }}</h4>
                    <p class="plan-description">{{ plan1.description }}</p>
                  </div>
                  <div class="plan-card-body">
                    <div class="plan-metric">
                      <span class="metric-label">完成时间</span>
                      <span class="metric-value">{{ plan1.completionTime }} 分钟</span>
                    </div>
                    <div class="plan-metric">
                      <span class="metric-label">设备利用率</span>
                      <span class="metric-value">{{ plan1.equipmentUtilization }}%</span>
                    </div>
                    <div class="plan-metric">
                      <span class="metric-label">任务总数</span>
                      <span class="metric-value">{{ plan1.totalTasks }} 个</span>
                    </div>
                    <div class="plan-chart">
                      <div class="chart-item">
                        <div class="chart-label">完成时间</div>
                        <div class="chart-bar-container">
                          <div class="chart-bar" :style="{ width: (plan1.completionTime / Math.max(plan1.completionTime, plan2.completionTime)) * 100 + '%' }"></div>
                        </div>
                        <div class="chart-value">{{ plan1.completionTime }}分钟</div>
                      </div>
                      <div class="chart-item">
                        <div class="chart-label">设备利用率</div>
                        <div class="chart-bar-container">
                          <div class="chart-bar" :style="{ width: (plan1.equipmentUtilization / 100) * 100 + '%' }"></div>
                        </div>
                        <div class="chart-value">{{ plan1.equipmentUtilization }}%</div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <!-- 方案2 -->
                <div class="plan-card">
                  <div class="plan-card-header">
                    <h4>{{ plan2.name }}</h4>
                    <p class="plan-description">{{ plan2.description }}</p>
                  </div>
                  <div class="plan-card-body">
                    <div class="plan-metric">
                      <span class="metric-label">完成时间</span>
                      <span class="metric-value">{{ plan2.completionTime }} 分钟</span>
                    </div>
                    <div class="plan-metric">
                      <span class="metric-label">设备利用率</span>
                      <span class="metric-value">{{ plan2.equipmentUtilization }}%</span>
                    </div>
                    <div class="plan-metric">
                      <span class="metric-label">任务总数</span>
                      <span class="metric-value">{{ plan2.totalTasks }} 个</span>
                    </div>
                    <div class="plan-chart">
                      <div class="chart-item">
                        <div class="chart-label">完成时间</div>
                        <div class="chart-bar-container">
                          <div class="chart-bar" :style="{ width: (plan2.completionTime / Math.max(plan1.completionTime, plan2.completionTime)) * 100 + '%' }"></div>
                        </div>
                        <div class="chart-value">{{ plan2.completionTime }}分钟</div>
                      </div>
                      <div class="chart-item">
                        <div class="chart-label">设备利用率</div>
                        <div class="chart-bar-container">
                          <div class="chart-bar" :style="{ width: (plan2.equipmentUtilization / 100) * 100 + '%' }"></div>
                        </div>
                        <div class="chart-value">{{ plan2.equipmentUtilization }}%</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 分析表格部分 -->
            <div v-if="environmentData && parametersData" class="analysis-wrapper">
              <h3 class="section-title">方案对比分析</h3>
              
              <!-- 对比分析表格 -->
              <div class="comparison-table-wrapper">
                <div class="comparison-table">
                  <div class="comparison-header">
                    <div class="comparison-cell metric-cell">指标</div>
                    <div class="comparison-cell plan1-cell">{{ plan1.name }}</div>
                    <div class="comparison-cell plan2-cell">{{ plan2.name }}</div>
                    <div class="comparison-cell diff-cell">差异</div>
                    <div class="comparison-cell advantage-cell">优势分析</div>
                  </div>
                  
                  <div class="comparison-row">
                    <div class="comparison-cell metric-cell">完成时间</div>
                    <div class="comparison-cell plan1-cell">{{ plan1.completionTime }} 分钟</div>
                    <div class="comparison-cell plan2-cell">{{ plan2.completionTime }} 分钟</div>
                    <div class="comparison-cell diff-cell" :class="getTimeDiffClass()">
                      {{ getTimeDiff() }}
                    </div>
                    <div class="comparison-cell advantage-cell">
                      {{ getTimeAdvantage() }}
                    </div>
                  </div>
                  
                  <div class="comparison-row">
                    <div class="comparison-cell metric-cell">设备利用率</div>
                    <div class="comparison-cell plan1-cell">{{ plan1.equipmentUtilization }}%</div>
                    <div class="comparison-cell plan2-cell">{{ plan2.equipmentUtilization }}%</div>
                    <div class="comparison-cell diff-cell" :class="getUtilizationDiffClass()">
                      {{ getUtilizationDiff() }}
                    </div>
                    <div class="comparison-cell advantage-cell">
                      {{ getUtilizationAdvantage() }}
                    </div>
                  </div>
                  
                  <div class="comparison-row">
                    <div class="comparison-cell metric-cell">任务总数</div>
                    <div class="comparison-cell plan1-cell">{{ plan1.totalTasks }} 个</div>
                    <div class="comparison-cell plan2-cell">{{ plan2.totalTasks }} 个</div>
                    <div class="comparison-cell diff-cell">相同</div>
                    <div class="comparison-cell advantage-cell">两个方案处理任务数量一致</div>
                  </div>
                  
                  <div class="comparison-row">
                    <div class="comparison-cell metric-cell">算法类型</div>
                    <div class="comparison-cell plan1-cell">{{ getAlgorithmTypeName(plan1.algorithmType) }}</div>
                    <div class="comparison-cell plan2-cell">{{ getAlgorithmTypeName(plan2.algorithmType) }}</div>
                    <div class="comparison-cell diff-cell">不同策略</div>
                    <div class="comparison-cell advantage-cell">
                      {{ getAlgorithmAdvantage() }}
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 总结分析 -->
              <div class="summary-section">
                <h4 class="summary-title">综合评估</h4>
                <div class="summary-content">
                  <div class="summary-card">
                    <div class="summary-label">推荐方案</div>
                    <div class="summary-value" :class="getRecommendedPlanClass()">
                      {{ getRecommendedPlan() }}
                    </div>
                  </div>
                  <div class="summary-card">
                    <div class="summary-label">时间节约</div>
                    <div class="summary-value time-saving">
                      {{ getTimeSaving() }}
                    </div>
                  </div>
                  <div class="summary-card">
                    <div class="summary-label">利用率提升</div>
                    <div class="summary-value utilization-boost">
                      {{ getUtilizationBoost() }}
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 详细分析表格 -->
              <h4 class="detail-analysis-title">详细分析</h4>
              <div class="analysis-table">
                <div class="table-header">
                  <div class="table-cell">分析维度</div>
                  <div class="table-cell">具体数据</div>
                  <div class="table-cell">说明</div>
                </div>
                <div class="table-row">
                  <div class="table-cell">设备数量</div>
                  <div class="table-cell">{{ environmentData?.machines?.length || 0 }} 台加工设备</div>
                  <div class="table-cell">基于上传的设备环境配置</div>
                </div>
                <div class="table-row">
                  <div class="table-cell">上料设备</div>
                  <div class="table-cell">{{ environmentData?.feeders?.length || 0 }} 台</div>
                  <div class="table-cell">负责原材料供应</div>
                </div>
                <div class="table-row">
                  <div class="table-cell">机械手能力</div>
                  <div class="table-cell">容量 {{ environmentData?.robot?.capacity || 0 }}, 抓取 {{ environmentData?.robot?.pickTime || 0 }}s</div>
                  <div class="table-cell">物料搬运核心设备</div>
                </div>
                <div class="table-row">
                  <div class="table-cell">任务依赖关系</div>
                  <div class="table-cell">{{ parametersData?.dependencies?.length || 0 }} 条</div>
                  <div class="table-cell">任务间的先后约束关系</div>
                </div>
                <div class="table-row">
                  <div class="table-cell">平均加工时间</div>
                  <div class="table-cell">{{ getAvgProcessingTime() }} 秒</div>
                  <div class="table-cell">所有加工设备的平均加工周期</div>
                </div>
              </div>
            </div>
            <div v-else class="empty-section">
              <p>请先上传设备环境定义和任务参数定义文件</p>
            </div>
          </div>
        </div>
        
        <!-- 运行状态展示模块 -->
        <div v-if="activeModule === 'status'" class="module-content" style="padding: 0; margin: 0; height: calc(100vh - 140px);">
          <RuntimeVisualization :solverResponse="currentSolverResponse" />
        </div>
        
        <!-- 历史任务查询模块 -->
        <div v-if="activeModule === 'history'" class="module-content">
          <h2 class="content-title">历史任务查询</h2>
          
          <!-- 标签页切换 -->
          <div class="history-tabs">
            <button 
              class="tab-btn" 
              :class="{ active: activeHistoryTab === 'history' }" 
              @click="activeHistoryTab = 'history'; loadHistoryTasks()"
            >
              历史任务
            </button>
            </div>
          
          <!-- 历史任务列表 -->
          <div class="history-tasks">
            <h3>历史任务列表</h3>
            <div class="task-list">
              <div 
                v-for="task in historyTasks" 
                :key="task.id" 
                class="task-item"
              >
                <div class="task-header">
                  <span class="task-name" @click="viewHistoryTask(task)">{{ task.name }}</span>
                  <div class="task-actions">
                    <span class="task-time">{{ task.timestamp }}</span>
                    <button class="btn btn-danger" @click.stop="deleteHistoryTask(task.id)">删除</button>
                  </div>
                </div>
                <div class="task-info" @click="viewHistoryTask(task)">
                  <span>任务数: {{ task.parametersData.tasks.length }}</span>
                  <span>设备数: {{ task.environmentData.machines.length }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 选中的历史任务详情 -->
          <div v-if="selectedHistoryTask" class="history-task-detail">
            <h3>任务详情</h3>
            <div class="detail-section">
              <h4>基本信息</h4>
              <p>任务名称: {{ selectedHistoryTask.name }}</p>
              <p>时间: {{ selectedHistoryTask.timestamp }}</p>
            </div>
            <div class="detail-section">
              <h4>设备环境</h4>
              <p>机械手: 容量 {{ selectedHistoryTask.environmentData.robot.capacity }}, 抓取时间 {{ selectedHistoryTask.environmentData.robot.pickTime }}秒, 运输时间 {{ selectedHistoryTask.environmentData.robot.transportTime }}秒, 放下时间 {{ selectedHistoryTask.environmentData.robot.placeTime }}秒</p>
              <p>加工设备: {{ selectedHistoryTask.environmentData.machines.map(m => m.name).join(', ') }}</p>
              <p>上料设备: {{ selectedHistoryTask.environmentData.feeders.map(f => f.name).join(', ') }}</p>
            </div>
            <div class="detail-section">
              <h4>任务参数</h4>
              <p>任务数: {{ selectedHistoryTask.parametersData.tasks.length }}</p>
              <ul>
                <li v-for="task in selectedHistoryTask.parametersData.tasks" :key="task.id">
                  任务{{ task.id }}: 处理时间 {{ task.processingTime }}, 截止时间 {{ task.dueDate }}
                </li>
              </ul>
            </div>
            <div class="detail-section">
              <h4>调度方案</h4>
              <p>总完成时间: {{ selectedHistoryTask.solution.makespan }}</p>
              <h5>设备分配:</h5>
              <ul>
                <li v-for="(item, index) in selectedHistoryTask.solution.schedule" :key="index">
                  {{ item.machine }}: 任务 {{ item.tasks.join(', ') }}
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import RuntimeVisualization from './components/RuntimeVisualization.vue'
import { validateTaskGraph } from './composables/useTaskValidation'

export default {
  name: 'App',
  components: {
    RuntimeVisualization
  },
  data() {
    return {
      activeModule: 'status', // 默认显示运行状态展示模块
      // 设备环境定义相关数据
      environmentFileName: '',
      environmentData: null,
      // 任务参数定义相关数据
      parametersFileName: '',
      parametersData: null,
      // 执行规划模块相关数据
      solverType: 'exact',
      objectiveFunction: 'makespan',
      workpieceCount: 1,
      taskName: '',
      isRunning: false,
      progress: 0,
      solutionCount: 0,
      bestObjective: 0,
      statusText: '就绪',
      statusClass: 'status-ready',
      selectedTask: null,
      machines: [],
      // 存储最近使用的两个算法结果
      recentResults: [],
      // 规划方案比较数据
      plan1: {
        name: '方案1',
        completionTime: 120,
        equipmentUtilization: 85,
        totalTasks: 10,
        description: '基于精确算法的调度方案',
        algorithmType: 'exact',
        machines: [],
        bestObjective: 120
      },
      plan2: {
        name: '方案2',
        completionTime: 105,
        equipmentUtilization: 92,
        totalTasks: 10,
        description: '基于启发式算法的调度方案',
        algorithmType: 'heuristic',
        machines: [],
        bestObjective: 105
      },
      // 运行状态展示模块相关数据
      machineProgress: {
        t1: 60,
        t2: 30,
        hc1: 70,
        hc2: 40
      },
      // 历史任务查询模块相关数据
      historyTasks: [],
      selectedHistoryTask: null,
      // 当前求解结果，用于运行状态展示
      currentSolverResponse: null,
      // 请求取消相关
      cancelTokenSource: null,
      progressInterval: null,
      startTime: null
    };
  },
  computed: {
    allTasks() {
      let tasks = [];
      this.machines.forEach(machine => {
        machine.tasks.forEach(task => {
          tasks.push({
            ...task,
            machine: machine.name
          });
        });
      });
      return tasks.sort((a, b) => a.startTime - b.startTime);
    }
  },
  mounted() {
    // 启动进度更新
    this.updateProgress();
    
    // 初始化模拟环境数据
    this.environmentData = {
      robot: {
        capacity: 1,
        pickTime: 2,
        transportTime: 3,
        placeTime: 2
      },
      machines: [
        { name: '加工设备T1', processingTime: 10 },
        { name: '加工设备T2', processingTime: 15 },
        { name: '加工设备T3', processingTime: 12 },
        { name: '加工设备T4', processingTime: 18 }
      ],
      feeders: [
        { name: '上料P1', supplyRate: 30 },
        { name: '下料P2', supplyRate: 25 }
      ]
    };
    
    // 初始化模拟任务参数数据 - 工件依次经过4个加工设备
    this.parametersData = {
      tasks: [
        { name: '任务1', devices: ['上料P1', '机械手R1'], interaction: '机械手从P1取工件' },
        { name: '任务2', devices: ['机械手R1', '加工设备T1'], interaction: '机械手将工件放入T1加工' },
        { name: '任务3', devices: ['加工设备T1', '机械手R1'], interaction: '机械手从T1取出工件' },
        { name: '任务4', devices: ['机械手R1', '加工设备T2'], interaction: '机械手将工件放入T2加工' },
        { name: '任务5', devices: ['加工设备T2', '机械手R1'], interaction: '机械手从T2取出工件' },
        { name: '任务6', devices: ['机械手R1', '加工设备T3'], interaction: '机械手将工件放入T3加工' },
        { name: '任务7', devices: ['加工设备T3', '机械手R1'], interaction: '机械手从T3取出工件' },
        { name: '任务8', devices: ['机械手R1', '加工设备T4'], interaction: '机械手将工件放入T4加工' },
        { name: '任务9', devices: ['加工设备T4', '机械手R1'], interaction: '机械手从T4取出工件' },
        { name: '任务10', devices: ['机械手R1', '下料P2'], interaction: '机械手将工件放入P2下料' }
      ],
      dependencies: [
        { predecessor: '任务1', successor: '任务2', description: '必须先取工件才能放入T1' },
        { predecessor: '任务2', successor: '任务3', description: '必须先在T1加工完成才能取出' },
        { predecessor: '任务3', successor: '任务4', description: '必须先从T1取出才能放入T2' },
        { predecessor: '任务4', successor: '任务5', description: '必须先在T2加工完成才能取出' },
        { predecessor: '任务5', successor: '任务6', description: '必须先从T2取出才能放入T3' },
        { predecessor: '任务6', successor: '任务7', description: '必须先在T3加工完成才能取出' },
        { predecessor: '任务7', successor: '任务8', description: '必须先从T3取出才能放入T4' },
        { predecessor: '任务8', successor: '任务9', description: '必须先在T4加工完成才能取出' },
        { predecessor: '任务9', successor: '任务10', description: '必须先从T4取出才能下料' }
      ]
    };
    
    // 初始化模拟数据
    this.recentResults = [
      {
        name: '精确算法',
        completionTime: 120,
        equipmentUtilization: 85,
        totalTasks: 16,
        description: '基于精确算法的调度方案',
        algorithmType: 'exact',
        machines: [],
        bestObjective: 7200,
        timestamp: new Date().toLocaleString()
      },
      {
        name: '启发式算法',
        completionTime: 105,
        equipmentUtilization: 92,
        totalTasks: 16,
        description: '基于启发式算法的调度方案',
        algorithmType: 'heuristic',
        machines: [],
        bestObjective: 6300,
        timestamp: new Date(Date.now() - 3600000).toLocaleString() // 1小时前
      }
    ];
    
    // 更新 plan1 和 plan2
    this.updatePlanData();
  },
  methods: {
    handleFileUpload(type, event) {
      const file = event.target.files[0];
      if (!file) return;
      
      const reader = new FileReader();
      
      reader.onload = (e) => {
        try {
          const content = e.target.result;
          const data = JSON.parse(content);
          
          if (type === 'environment') {
            // 验证设备环境定义文件格式
            if (this.validateEnvironmentData(data)) {
              this.environmentFileName = file.name;
              this.environmentData = data;
            } else {
              alert('设备环境定义文件格式不符合规定，请重新上传！');
              this.resetEnvironment();
            }
          } else if (type === 'parameters') {
            // 验证任务参数定义文件格式
            if (this.validateParametersData(data)) {
              this.parametersFileName = file.name;
              // 为每个任务添加devicesText辅助字段
              data.tasks.forEach(task => {
                task.devicesText = task.devices ? task.devices.join(', ') : '';
              });
              this.parametersData = data;
            } else {
              alert('任务参数定义文件格式不符合规定，请重新上传！');
              this.resetParameters();
            }
          }
        } catch (error) {
          alert('文件解析失败，请确保上传的是有效的JSON文件！');
          if (type === 'environment') {
            this.resetEnvironment();
          } else if (type === 'parameters') {
            this.resetParameters();
          }
        }
      };
      
      reader.onerror = () => {
        alert('文件读取失败，请重新上传！');
        if (type === 'environment') {
          this.resetEnvironment();
        } else if (type === 'parameters') {
          this.resetParameters();
        }
      };
      
      reader.readAsText(file);
    },
    
    // 验证设备环境定义文件格式
    validateEnvironmentData(data) {
      if (!data || typeof data !== 'object') return false;
      
      // 验证机械手信息
      if (!data.robot || typeof data.robot !== 'object') return false;
      if (typeof data.robot.capacity !== 'number' || data.robot.capacity <= 0) return false;
      if (typeof data.robot.pickTime !== 'number' || data.robot.pickTime < 0) return false;
      if (typeof data.robot.transportTime !== 'number' || data.robot.transportTime < 0) return false;
      if (typeof data.robot.placeTime !== 'number' || data.robot.placeTime < 0) return false;
      
      // 验证加工设备信息
      if (!Array.isArray(data.machines)) return false;
      if (data.machines.length === 0) return false;
      for (const machine of data.machines) {
        if (!machine.name || typeof machine.name !== 'string') return false;
        if (typeof machine.processingTime !== 'number' || machine.processingTime <= 0) return false;
      }
      
      // 验证上料设备信息
      if (!Array.isArray(data.feeders)) return false;
      if (data.feeders.length === 0) return false;
      for (const feeder of data.feeders) {
        if (!feeder.name || typeof feeder.name !== 'string') return false;
        if (typeof feeder.supplyRate !== 'number' || feeder.supplyRate <= 0) return false;
      }
      
      return true;
    },
    
    // 验证任务参数定义文件格式
    validateParametersData(data) {
      if (!data || typeof data !== 'object') return false;
      
      // 验证任务信息
      if (!Array.isArray(data.tasks)) return false;
      if (data.tasks.length === 0) return false;
      for (const task of data.tasks) {
        if (!task.name || typeof task.name !== 'string') return false;
        if (!Array.isArray(task.devices) || task.devices.length === 0) return false;
        if (!task.interaction || typeof task.interaction !== 'string') return false;
      }
      
      // 验证依赖关系信息
      if (!Array.isArray(data.dependencies)) return false;
      for (const dependency of data.dependencies) {
        if (!dependency.predecessor || typeof dependency.predecessor !== 'string') return false;
        if (!dependency.successor || typeof dependency.successor !== 'string') return false;
        if (dependency.description && typeof dependency.description !== 'string') return false;
      }
      
      return true;
    },

    // 设备环境数据编辑方法
    addMachine() {
      this.environmentData.machines.push({
        name: '新加工设备',
        processingTime: 10
      });
    },
    addFeeder() {
      this.environmentData.feeders.push({
        name: '新上料设备',
        supplyRate: 30
      });
    },
    saveEnvironmentData() {
      alert('设备环境数据已保存到内存中，可以直接用于执行规划');
    },
    downloadEnvironmentData() {
      const dataStr = JSON.stringify(this.environmentData, null, 2);
      const blob = new Blob([dataStr], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'environment_data.json';
      link.click();
      URL.revokeObjectURL(url);
    },

    resetEnvironment() {
      this.environmentFileName = '';
      this.environmentData = null;
      // 重置文件输入
      const fileInput = document.querySelector('input[type="file"][accept=".json,.txt"]');
      if (fileInput) {
        fileInput.value = '';
      }
    },
    // 任务参数数据编辑方法
    addTask() {
      const newTaskId = this.parametersData.tasks.length + 1;
      this.parametersData.tasks.push({
        name: `任务${newTaskId}`,
        devices: [],
        devicesText: '',
        interaction: ''
      });
    },
    removeTask(index) {
      if (confirm('确定要删除这个任务吗？')) {
        const taskName = this.parametersData.tasks[index].name;
        this.parametersData.tasks.splice(index, 1);
        // 同时删除相关的依赖关系
        this.parametersData.dependencies = this.parametersData.dependencies.filter(
          d => d.predecessor !== taskName && d.successor !== taskName
        );
      }
    },
    updateTaskDevices(task) {
      // 将逗号分隔的文本转换为数组
      if (task.devicesText) {
        task.devices = task.devicesText.split(',').map(d => d.trim()).filter(d => d);
      } else {
        task.devices = [];
      }
    },
    addDependency() {
      this.parametersData.dependencies.push({
        predecessor: '',
        successor: '',
        description: ''
      });
    },
    removeDependency(index) {
      if (confirm('确定要删除这个依赖关系吗？')) {
        this.parametersData.dependencies.splice(index, 1);
      }
    },
    saveParametersData() {
      alert('任务参数数据已保存到内存中，可以直接用于执行规划');
    },
    downloadParametersData() {
      // 创建要下载的数据副本，移除辅助字段
      const dataToDownload = {
        tasks: this.parametersData.tasks.map(task => ({
          name: task.name,
          devices: task.devices,
          interaction: task.interaction
        })),
        dependencies: this.parametersData.dependencies
      };
      const dataStr = JSON.stringify(dataToDownload, null, 2);
      const blob = new Blob([dataStr], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'parameters_data.json';
      link.click();
      URL.revokeObjectURL(url);
    },

    resetParameters() {
      this.parametersFileName = '';
      this.parametersData = null;
      // 重置文件输入
      const fileInput = document.querySelectorAll('input[type="file"][accept=".json,.txt"]');
      if (fileInput.length > 1) {
        fileInput[1].value = '';
      }
    },
    // 执行规划模块方法
    startPlanning() {
      // 检查是否已上传设备环境和任务参数
      if (!this.environmentData) {
        alert('请先上传设备环境定义文件！');
        return;
      }
      if (!this.parametersData) {
        alert('请先上传任务参数定义文件！');
        return;
      }
      
      // 调用任务验证
      const validationResult = validateTaskGraph(this.parametersData, this.environmentData);
      if (!validationResult.valid) {
        alert('任务验证失败：' + validationResult.message);
        return;
      }
      
      // 取消之前的请求（如果存在）
      if (this.cancelTokenSource) {
        this.cancelTokenSource.cancel('新请求开始，取消之前的请求');
      }
      
      // 创建新的取消令牌
      this.cancelTokenSource = axios.CancelToken.source();
      
      this.isRunning = true;
      this.statusText = '运行中';
      this.statusClass = 'status-running';
      this.progress = 0;
      this.solutionCount = 0;
      this.bestObjective = 0;
      this.startTime = Date.now();
      
      // 准备求解请求数据
      const requestData = {
        solverType: this.solverType,
        objectiveFunction: this.objectiveFunction,
        environmentData: this.environmentData,
        parametersData: this.parametersData,
        workpieceCount: this.workpieceCount
      };
      
      // 显示进度条（基于实际时间计算，预估最多60秒）
      const maxDuration = 60000; // 60秒超时
      if (this.progressInterval) {
        clearInterval(this.progressInterval);
      }
      this.progressInterval = setInterval(() => {
        if (!this.isRunning) {
          clearInterval(this.progressInterval);
          this.progressInterval = null;
          return;
        }
        
        const elapsed = Date.now() - this.startTime;
        this.progress = Math.min(95, (elapsed / maxDuration) * 100);
      }, 100);
      
      // 调用后端求解器API（带超时和取消令牌）
      axios.post('/api/solver/solve', requestData, {
        cancelToken: this.cancelTokenSource.token,
        timeout: maxDuration
      })
        .then(response => {
          if (this.progressInterval) {
            clearInterval(this.progressInterval);
            this.progressInterval = null;
          }
          
          console.log('=== 收到后端响应 ===');
          console.log('完整 response:', response);
          console.log('response.data:', response?.data);
          
          const payload = response?.data || {};
          console.log('payload:', payload);
          
          const solverData = payload?.data || payload;
          console.log('solverData:', solverData);
          
          const isApiWrapped = Object.prototype.hasOwnProperty.call(payload, 'code');
          console.log('isApiWrapped:', isApiWrapped);
          
          const okByApiCode = !isApiWrapped || Number(payload.code) === 0;
          console.log('okByApiCode:', okByApiCode);
          
          const okBySolverFlag = solverData?.success !== false;
          console.log('okBySolverFlag:', okBySolverFlag);
          
          const solveOk = okByApiCode && okBySolverFlag && solverData?.result;
          console.log('solveOk:', solveOk);
          console.log('solverData?.result:', solverData?.result);

          if (solveOk) {
            this.statusText = '完成';
            this.statusClass = 'status-complete';
            this.solutionCount = solverData.result.solutionCount;
            this.bestObjective = solverData.result.bestObjective;
             
            // 转换求解结果为前端需要的格式
            this.machines = solverData.result.machines;
            console.log('this.machines:', this.machines);
            
            // 保存结果到 recentResults 数组
            const algorithmNames = {
              'exact': '精确算法',
              'heuristic': '启发式算法',
              'metaheuristic': '元启发式算法'
            };
            
            const newResult = {
              name: algorithmNames[this.solverType],
              completionTime: Math.round(this.bestObjective / 60), // 转换为分钟
              equipmentUtilization: this.calculateUtilization(),
              totalTasks: this.parametersData.tasks.length,
              description: `基于${algorithmNames[this.solverType]}的调度方案`,
              algorithmType: this.solverType,
              machines: [...this.machines],
              bestObjective: this.bestObjective,
              timestamp: new Date().toLocaleString()
            };
            
            // 添加到 recentResults 数组开头
            this.recentResults.unshift(newResult);
            
            // 最多保留2个最近的结果
            this.recentResults = this.recentResults.slice(0, 2);
            
            // 更新 plan1 和 plan2
            this.updatePlanData();
            
            // 保存求解结果用于运行状态展示
            this.currentSolverResponse = solverData;
            console.log('设置 currentSolverResponse:', this.currentSolverResponse);
            console.log('执行规划完成，请切换到\"运行状态展示\"模块查看');
            alert('执行规划完成！请切换到\"运行状态展示\"模块查看动态效果');
          } else {
            const msg = payload?.message || solverData?.message || '未知错误';
            alert('求解失败：' + msg);
            this.statusText = '失败';
            this.statusClass = 'status-error';
          }
          this.isRunning = false;
          this.progress = 100;
        })
        .catch(error => {
          if (this.progressInterval) {
            clearInterval(this.progressInterval);
            this.progressInterval = null;
          }
          
          if (axios.isCancel(error)) {
            console.log('请求已取消:', error.message);
            this.statusText = '已取消';
            this.statusClass = 'status-paused';
          } else {
            alert('求解过程中发生错误：' + (error.message || '未知错误'));
            this.statusText = '失败';
            this.statusClass = 'status-error';
          }
          this.isRunning = false;
          this.progress = 100;
        });
    },
    
    // 计算设备利用率（基于实际任务时间）
    calculateUtilization() {
      if (!this.machines || this.machines.length === 0) return 0;
      
      const makespan = this.bestObjective || 1;
      let totalUtilization = 0;
      
      this.machines.forEach(machine => {
        if (machine.tasks && machine.tasks.length > 0) {
          let machineBusyTime = 0;
          machine.tasks.forEach(task => {
            const duration = (task.endTime || 0) - (task.startTime || 0);
            machineBusyTime += Math.max(0, duration);
          });
          totalUtilization += (machineBusyTime / makespan) * 100;
        }
      });
      
      return Math.round(totalUtilization / this.machines.length);
    },
    
    // 计算总体效率
    calculateEfficiency() {
      if (!this.environmentData || !this.parametersData) return 0;
      
      const machineCount = this.environmentData.machines.length;
      const taskCount = this.parametersData.tasks.length;
      
      if (machineCount === 0 || taskCount === 0) return 0;
      
      // 简单计算：(任务数 * 100) / (设备数 * 任务数的平方根)
      return Math.round((taskCount * 100) / (machineCount * Math.sqrt(taskCount)));
    },
    
    // 计算任务完成时间
    calculateCompletionTime() {
      if (!this.environmentData || !this.parametersData) return 0;
      
      const tasks = this.parametersData.tasks;
      if (!tasks || tasks.length === 0) return 0;
      
      // 简单计算：任务数 * 平均处理时间
      const avgProcessingTime = this.environmentData.machines.reduce((sum, machine) => sum + machine.processingTime, 0) / this.environmentData.machines.length;
      return Math.round(tasks.length * avgProcessingTime / 10) * 10;
    },
    
    // 更新 plan1 和 plan2 数据
    updatePlanData() {
      if (this.recentResults.length > 0) {
        this.plan1 = { ...this.recentResults[0] };
      }
      if (this.recentResults.length > 1) {
        this.plan2 = { ...this.recentResults[1] };
      }
    },
    
    // 获取算法类型名称
    getAlgorithmTypeName(type) {
      const names = {
        'exact': '精确算法',
        'heuristic': '启发式算法',
        'metaheuristic': '元启发式算法'
      };
      return names[type] || type;
    },
    
    // 计算时间差异
    getTimeDiff() {
      const diff = this.plan1.completionTime - this.plan2.completionTime;
      if (diff === 0) return '相同';
      return diff > 0 ? `-${diff} 分钟` : `+${Math.abs(diff)} 分钟`;
    },
    
    // 获取时间差异的样式类
    getTimeDiffClass() {
      const diff = this.plan1.completionTime - this.plan2.completionTime;
      if (diff === 0) return '';
      return diff > 0 ? 'diff-positive' : 'diff-negative';
    },
    
    // 时间优势分析
    getTimeAdvantage() {
      const diff = this.plan1.completionTime - this.plan2.completionTime;
      if (diff === 0) return '两个方案耗时相同';
      if (diff > 0) {
        return `${this.plan2.name}更快，节约 ${diff} 分钟`;
      } else {
        return `${this.plan1.name}更快，节约 ${Math.abs(diff)} 分钟`;
      }
    },
    
    // 计算利用率差异
    getUtilizationDiff() {
      const diff = this.plan1.equipmentUtilization - this.plan2.equipmentUtilization;
      if (diff === 0) return '相同';
      return diff > 0 ? `+${diff}%` : `${diff}%`;
    },
    
    // 获取利用率差异的样式类
    getUtilizationDiffClass() {
      const diff = this.plan1.equipmentUtilization - this.plan2.equipmentUtilization;
      if (diff === 0) return '';
      return diff > 0 ? 'diff-positive' : 'diff-negative';
    },
    
    // 利用率优势分析
    getUtilizationAdvantage() {
      const diff = this.plan1.equipmentUtilization - this.plan2.equipmentUtilization;
      if (diff === 0) return '两个方案利用率相同';
      if (diff > 0) {
        return `${this.plan1.name}更高，高出 ${diff}%`;
      } else {
        return `${this.plan2.name}更高，高出 ${Math.abs(diff)}%`;
      }
    },
    
    // 算法优势分析
    getAlgorithmAdvantage() {
      const type1 = this.plan1.algorithmType;
      const type2 = this.plan2.algorithmType;
      
      if (type1 === 'exact' && type2 !== 'exact') {
        return '精确算法保证最优解，但耗时较长；启发式算法速度快，但可能不是最优';
      } else if (type2 === 'exact' && type1 !== 'exact') {
        return '启发式算法速度快，但可能不是最优；精确算法保证最优解，但耗时较长';
      } else if (type1 === 'heuristic' && type2 === 'metaheuristic') {
        return '启发式算法简单快速；元启发式算法搜索能力更强，可能找到更好解';
      } else if (type2 === 'heuristic' && type1 === 'metaheuristic') {
        return '元启发式算法搜索能力更强；启发式算法简单快速';
      } else {
        return '两种算法采用不同的求解策略';
      }
    },
    
    // 获取推荐方案
    getRecommendedPlan() {
      const timeScore1 = 100 - (this.plan1.completionTime / Math.max(this.plan1.completionTime, this.plan2.completionTime)) * 100;
      const timeScore2 = 100 - (this.plan2.completionTime / Math.max(this.plan1.completionTime, this.plan2.completionTime)) * 100;
      const utilScore1 = this.plan1.equipmentUtilization;
      const utilScore2 = this.plan2.equipmentUtilization;
      
      const total1 = timeScore1 * 0.6 + utilScore1 * 0.4;
      const total2 = timeScore2 * 0.6 + utilScore2 * 0.4;
      
      if (total1 > total2) {
        return this.plan1.name;
      } else if (total2 > total1) {
        return this.plan2.name;
      } else {
        return '两个方案相当';
      }
    },
    
    // 获取推荐方案的样式类
    getRecommendedPlanClass() {
      const plan = this.getRecommendedPlan();
      if (plan === this.plan1.name) return 'plan1-recommended';
      if (plan === this.plan2.name) return 'plan2-recommended';
      return '';
    },
    
    // 计算时间节约
    getTimeSaving() {
      const minTime = Math.min(this.plan1.completionTime, this.plan2.completionTime);
      const maxTime = Math.max(this.plan1.completionTime, this.plan2.completionTime);
      if (minTime === maxTime) return '无差异';
      const saving = maxTime - minTime;
      const percent = Math.round((saving / maxTime) * 100);
      return `${saving} 分钟 (${percent}%)`;
    },
    
    // 计算利用率提升
    getUtilizationBoost() {
      const minUtil = Math.min(this.plan1.equipmentUtilization, this.plan2.equipmentUtilization);
      const maxUtil = Math.max(this.plan1.equipmentUtilization, this.plan2.equipmentUtilization);
      if (minUtil === maxUtil) return '无差异';
      const boost = maxUtil - minUtil;
      return `${boost}%`;
    },
    
    // 计算平均加工时间
    getAvgProcessingTime() {
      if (!this.environmentData || !this.environmentData.machines || this.environmentData.machines.length === 0) {
        return 0;
      }
      const total = this.environmentData.machines.reduce((sum, m) => sum + m.processingTime, 0);
      return Math.round(total / this.environmentData.machines.length);
    },
    pausePlanning() {
      // 取消当前请求
      if (this.cancelTokenSource) {
        this.cancelTokenSource.cancel('用户暂停规划');
        this.cancelTokenSource = null;
      }
      
      // 清除进度条定时器
      if (this.progressInterval) {
        clearInterval(this.progressInterval);
        this.progressInterval = null;
      }
      
      this.isRunning = false;
      this.statusText = '已暂停';
      this.statusClass = 'status-paused';
    },
    resetPlanning() {
      this.isRunning = false;
      this.progress = 0;
      this.solutionCount = 0;
      this.bestObjective = 0;
      this.statusText = '就绪';
      this.statusClass = 'status-ready';
      this.selectedTask = null;
      this.workpieceCount = 1;
      this.taskName = '';
    },
    selectTask(taskId) {
      this.selectedTask = taskId;
    },
    updateTask(taskId) {
      // 查找任务并验证时间
      let taskToUpdate = null;
      for (const machine of this.machines) {
        taskToUpdate = machine.tasks.find(t => t.id === taskId);
        if (taskToUpdate) break;
      }
      
      if (!taskToUpdate) {
        alert('未找到要更新的任务');
        return;
      }
      
      // 验证开始时间 < 结束时间
      if (taskToUpdate.startTime >= taskToUpdate.endTime) {
        alert('任务时间无效：开始时间必须小于结束时间');
        return;
      }
      
      // 验证开始时间 >= 0
      if (taskToUpdate.startTime < 0) {
        alert('任务时间无效：开始时间不能为负数');
        return;
      }
      
      // 模拟局部重规划
      setTimeout(() => {
        this.statusText = '局部重规划中';
        this.statusClass = 'status-running';
        
        setTimeout(() => {
          this.statusText = '就绪';
          this.statusClass = 'status-ready';
        }, 1000);
      }, 500);
    },
    
    // 更新加工设备进度
    updateProgress() {
      setInterval(() => {
        // 随机更新每个设备的进度
        this.machineProgress.t1 = Math.min(100, this.machineProgress.t1 + Math.random() * 5);
        this.machineProgress.t2 = Math.min(100, this.machineProgress.t2 + Math.random() * 3);
        this.machineProgress.hc1 = Math.min(100, this.machineProgress.hc1 + Math.random() * 4);
        this.machineProgress.hc2 = Math.min(100, this.machineProgress.hc2 + Math.random() * 6);
        
        // 当进度达到100%时重置
        if (this.machineProgress.t1 >= 100) this.machineProgress.t1 = 0;
        if (this.machineProgress.t2 >= 100) this.machineProgress.t2 = 0;
        if (this.machineProgress.hc1 >= 100) this.machineProgress.hc1 = 0;
        if (this.machineProgress.hc2 >= 100) this.machineProgress.hc2 = 0;
      }, 1000);
    },
    
    // 历史任务查询模块方法
    // 1. 加载历史任务
    async loadHistoryTasks() {
      try {
        const response = await axios.get('/api/history');
        // 后端返回的是ApiResponse包装对象 { code, data, message }
        const apiResponse = response.data;
        if (apiResponse.code !== 0) {
          throw new Error(apiResponse.message || '加载历史任务失败');
        }
        const historyRows = Array.isArray(apiResponse.data) ? apiResponse.data : [];
        // 转换数据格式，将JSON字符串转换为对象
        this.historyTasks = historyRows.map(task => ({
          ...task,
          environmentData: typeof task.environmentData === 'string' ? JSON.parse(task.environmentData) : task.environmentData,
          parametersData: typeof task.parametersData === 'string' ? JSON.parse(task.parametersData) : task.parametersData,
          solution: typeof task.solution === 'string' ? JSON.parse(task.solution) : task.solution,
          timestamp: task.timestamp ? task.timestamp.replace('T', ' ').substring(0, 19) : ''
        }));
        alert('历史任务加载成功');
      } catch (error) {
        console.error('加载历史任务失败:', error);
        alert('加载历史任务失败，请检查后端服务是否运行');
      }
    },
    // 5. 保存当前任务到历史
    async saveCurrentTask() {
      if (!this.environmentData || !this.parametersData) {
        alert('请先上传设备环境定义和任务参数定义文件');
        return;
      }
      
      if (!this.taskName.trim()) {
        alert('请输入任务名');
        return;
      }
      
      const newTask = {
        name: this.taskName.trim(),
        timestamp: new Date(),
        environmentData: JSON.stringify(this.environmentData),
        parametersData: JSON.stringify(this.parametersData),
        solution: JSON.stringify({
          makespan: this.bestObjective || 0,
          schedule: this.machines.map(machine => ({
            machine: machine.name,
            tasks: machine.tasks.map(task => ({
              id: task.id,
              name: task.name,
              startTime: task.startTime,
              endTime: task.endTime
            }))
          }))
        })
      };
      
      try {
        const response = await axios.post('/api/history', newTask);
        const apiResponse = response.data;
        if (apiResponse.code !== 0) {
          throw new Error(apiResponse.message || '保存历史任务失败');
        }
        // 将保存的任务添加到本地列表
        this.historyTasks.push({
          ...apiResponse.data,
          environmentData: this.environmentData,
          parametersData: this.parametersData,
          solution: {
            makespan: this.bestObjective || 0,
            schedule: this.machines.map(machine => ({
              machine: machine.name,
              tasks: machine.tasks.map(task => ({
                id: task.id,
                name: task.name,
                startTime: task.startTime,
                endTime: task.endTime
              }))
            }))
          },
          timestamp: new Date().toLocaleString()
        });
        alert('任务已保存到历史记录');
      } catch (error) {
        console.error('保存历史任务失败:', error);
        alert('保存历史任务失败，请检查后端服务是否运行');
      }
    },
    // 6. 删除历史任务
    async deleteHistoryTask(taskId) {
      if (confirm('确定要删除该历史任务吗？')) {
        try {
          const response = await axios.delete(`/api/history/${taskId}`);
          const apiResponse = response.data;
          if (apiResponse.code !== 0) {
            throw new Error(apiResponse.message || '删除历史任务失败');
          }
          // 从本地列表中删除
          this.historyTasks = this.historyTasks.filter(task => task.id !== taskId);
          // 如果删除的是当前选中的任务，清空选中状态
          if (this.selectedHistoryTask && this.selectedHistoryTask.id === taskId) {
            this.selectedHistoryTask = null;
          }
          alert('任务已删除');
        } catch (error) {
          console.error('删除历史任务失败:', error);
          alert('删除历史任务失败，请检查后端服务是否运行');
        }
      }
    },
    
    // 查看历史任务并跳转到运行状态展示
    viewHistoryTask(task) {
      console.log('查看历史任务:', task);
      // 设置选中的历史任务
      this.selectedHistoryTask = task;
      
      // 构建求解器响应格式，与执行规划返回的数据格式一致
      if (task.solution && task.solution.schedule) {
        this.currentSolverResponse = {
          success: true,
          message: 'Solve succeeded',
          result: {
            solutionCount: 1,
            bestObjective: task.solution.makespan || 0,
            feasible: true,
            solveTimeMs: 0,
            constraintCount: 0,
            machines: task.solution.schedule.map(item => ({
              name: item.machine,
              tasks: item.tasks.map(t => ({
                id: t.id,
                name: t.name || `任务${t.id}`,
                startTime: t.startTime || 0,
                endTime: t.endTime || 0,
                processedWorkpiece: null,
                nextMachine: null
              }))
            }))
          }
        };
      } else {
        // 如果没有完整的调度方案，使用默认格式
        this.currentSolverResponse = {
          success: true,
          message: 'Solve succeeded',
          result: {
            solutionCount: 1,
            bestObjective: 0,
            feasible: true,
            solveTimeMs: 0,
            constraintCount: 0,
            machines: []
          }
        };
      }
      
      console.log('设置 currentSolverResponse 用于运行状态展示:', this.currentSolverResponse);
      
      // 切换到运行状态展示模块
      this.activeModule = 'status';
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  min-height: 100vh;
  padding: 20px;
  background-color: #f5f5f5;
}

.system-title {
  text-align: center;
  color: #1a73e8;
  margin-bottom: 30px;
  font-size: 28px;
  position: sticky;
  top: 0;
  background-color: #f5f5f5;
  z-index: 100;
  padding: 10px 0;
}

.main-container {
  display: flex;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 左侧导航栏 */
.sidebar {
  width: 200px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 10px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  position: sticky;
  top: 100px;
  height: fit-content;
}

.nav-item {
  padding: 15px;
  margin-bottom: 10px;
  background-color: #f0f0f0;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
}

.nav-item:hover {
  background-color: #e0e0e0;
}

.nav-item.active {
  background-color: #c5e1ff;
  border-left: 4px solid #1a73e8;
  font-weight: bold;
}

/* 右侧内容区 */
.content {
  flex: 1;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  position: relative;
  overflow-y: auto;
  max-height: calc(100vh - 120px);
}

.content-title {
  text-align: center;
  margin-bottom: 30px;
  font-size: 20px;
}

/* 系统 diagram */
.system-diagram {
  position: relative;
  width: 100%;
  height: 400px;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 40px;
  margin-bottom: 30px;
}

/* 工件 */
.workpiece {
  position: absolute;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-weight: bold;
}

.workpiece-p1 {
  top: 40px;
  left: 40px;
  background-color: #ff6b6b;
  color: white;
}

.workpiece-p2 {
  bottom: 40px;
  left: 40px;
  background-color: #95a5a6;
  color: white;
}

/* 机械手 */
.robot {
  position: absolute;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #3498db;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 18px;
}

.robot-r1 {
  top: 50%;
  left: 30%;
  transform: translate(-50%, -50%);
}

.robot-r2 {
  top: 50%;
  right: 30%;
  transform: translate(50%, -50%);
}

.robot-label {
  position: absolute;
  font-size: 14px;
  color: #333;
}

.robot-label-r1 {
  top: 70%;
  left: 30%;
  transform: translateX(-50%);
}

.robot-label-r2 {
  top: 70%;
  right: 30%;
  transform: translateX(50%);
}

.robot-job {
  position: absolute;
  top: 50%;
  left: 45%;
  transform: translate(-50%, -50%);
  font-size: 14px;
  font-weight: bold;
}

/* 设备 */
.device {
  position: absolute;
  width: 100px;
  height: 100px;
  background-color: #34495e;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 18px;
}

.device-b1 {
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.device-label {
  position: absolute;
  font-size: 14px;
  color: #333;
}

.device-label-b1 {
  top: 70%;
  left: 50%;
  transform: translateX(-50%);
}

/* 加工设备 */
.machine {
  position: absolute;
  width: 180px;
  height: 40px;
  display: flex;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.machine-t1 {
  top: 40px;
  left: 30%;
}

.machine-t2 {
  top: 40px;
  right: 20%;
}

.machine-hc1 {
  bottom: 40px;
  left: 30%;
}

.machine-hc2 {
  bottom: 40px;
  right: 20%;
}

.machine-label {
  position: absolute;
  font-size: 14px;
  color: #333;
}

.machine-label-t1 {
  top: 15px;
  left: 30%;
}

.machine-label-t2 {
  top: 15px;
  right: 20%;
}

.machine-label-hc1 {
  bottom: 15px;
  left: 30%;
}

.machine-label-hc2 {
  bottom: 15px;
  right: 20%;
}

.machine-progress {
  flex: 1;
  background-color: #27ae60;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 14px;
  transition: width 0.5s ease;
}

.machine-planning {
  flex: 1;
  background-color: #3498db;
}

.machine-empty {
  flex: 1;
  background-color: #ecf0f1;
}

/* 图例 */
.legend {
  position: absolute;
  top: 20px;
  right: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  background-color: white;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 2px;
}

.color-task {
  background-color: #e74c3c;
}

.color-progress {
  background-color: #27ae60;
}

.color-planning {
  background-color: #3498db;
}

.color-empty {
  background-color: #ecf0f1;
}

.color-completed {
  background-color: #ff6b6b;
}

/* 执行规划模块样式 */
.planning-container {
  width: 100%;
  margin-top: 20px;
}

.planning-diagrams {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
  justify-content: space-between;
}

.planning-diagram {
  flex: 1;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 25px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  height: 350px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.diagram-row {
  display: flex;
  gap: 10px;
}

.diagram-item {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.workpiece-green {
  background-color: #27ae60;
  color: white;
}

.workpiece-gray {
  background-color: #95a5a6;
  color: white;
}

.machine-green {
  background-color: #27ae60;
  color: white;
}

.machine-gray {
  background-color: #95a5a6;
  color: white;
}

.robot-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #3498db;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
}

.device-hexagon {
  background-color: #34495e;
  color: white;
  clip-path: polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%);
  width: 80px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
}

/* 规划方案比较样式 */
.plan-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ddd;
}

.plan-header h3 {
  color: #1a73e8;
  margin-bottom: 5px;
}

.plan-description {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.plan-details {
  margin-bottom: 20px;
}

.plan-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 8px 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.plan-label {
  font-weight: bold;
  color: #333;
}

.plan-value {
  color: #1a73e8;
  font-weight: bold;
}

.plan-comparison {
  margin-top: 20px;
}

.comparison-bar {
  margin-bottom: 15px;
}

.bar-label {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 5px;
  color: #333;
}

.bar-container {
  width: 100%;
  height: 25px;
  background-color: #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 8px;
}

.bar-fill {
  height: 100%;
  background-color: #1a73e8;
  border-radius: 10px;
  transition: width 0.5s ease;
}

.bar-value {
  font-size: 12px;
  color: #666;
  text-align: right;
}

/* 规划方案比较部分样式 */
.planning-comparison-section {
  margin-bottom: 30px;
}

.analysis-section {
  margin-top: 30px;
}

.section-title {
  color: #1a73e8;
  margin-bottom: 20px;
  font-size: 18px;
  border-bottom: 2px solid #1a73e8;
  padding-bottom: 10px;
}

/* 调整规划方案卡片样式 */
.planning-diagram {
  flex: 1;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
  position: relative;
  height: 320px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.plan-header h4 {
  color: #1a73e8;
  margin-bottom: 5px;
  font-size: 16px;
}

.plan-description {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.plan-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  padding: 6px 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.plan-label {
  font-weight: bold;
  color: #333;
  font-size: 14px;
}

.plan-value {
  color: #1a73e8;
  font-weight: bold;
  font-size: 14px;
}

.comparison-bar {
  margin-bottom: 12px;
}

.bar-label {
  font-size: 13px;
  font-weight: bold;
  margin-bottom: 4px;
  color: #333;
}

.bar-container {
  width: 100%;
  height: 20px;
  background-color: #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 4px;
}

.bar-fill {
  height: 100%;
  background-color: #1a73e8;
  border-radius: 10px;
  transition: width 0.5s ease;
}

.bar-value {
  font-size: 11px;
  color: #666;
  text-align: right;
}

/* 规划方案比较样式 */
.plan-comparison-wrapper {
  margin-bottom: 40px;
}

.analysis-wrapper {
  margin-top: 40px;
}

.section-title {
  color: #1a73e8;
  margin-bottom: 24px;
  font-size: 18px;
  border-bottom: 2px solid #1a73e8;
  padding-bottom: 12px;
}

.plan-cards {
  display: flex;
  gap: 30px;
  justify-content: space-between;
}

.plan-card {
  flex: 1;
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.plan-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.plan-card-header {
  background-color: #f8f9fa;
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.plan-card-header h4 {
  color: #1a73e8;
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: bold;
}

.plan-description {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.plan-card-body {
  padding: 20px;
}

.plan-metric {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.metric-label {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.metric-value {
  font-size: 16px;
  color: #1a73e8;
  font-weight: bold;
}

.plan-chart {
  margin-top: 20px;
}

.chart-item {
  margin-bottom: 16px;
}

.chart-label {
  font-size: 13px;
  color: #333;
  font-weight: 500;
  margin-bottom: 8px;
}

.chart-bar-container {
  width: 100%;
  height: 24px;
  background-color: #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 6px;
}

.chart-bar {
  height: 100%;
  background-color: #1a73e8;
  border-radius: 12px;
  transition: width 0.5s ease;
}

.chart-value {
  font-size: 12px;
  color: #666;
  text-align: right;
}

.analysis-table {
  width: 100%;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
}

/* 对比分析表格样式 */
.comparison-table-wrapper {
  margin-bottom: 30px;
  overflow-x: auto;
}

.comparison-table {
  width: 100%;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  overflow: hidden;
  background-color: white;
}

.comparison-header {
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: bold;
}

.comparison-row {
  display: flex;
  border-top: 1px solid #e0e0e0;
  transition: background-color 0.2s ease;
}

.comparison-row:hover {
  background-color: #f8f9fa;
}

.comparison-cell {
  padding: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.metric-cell {
  width: 120px;
  min-width: 120px;
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  justify-content: flex-start;
}

.plan1-cell {
  flex: 1;
  min-width: 140px;
  background-color: #e3f2fd;
}

.plan2-cell {
  flex: 1;
  min-width: 140px;
  background-color: #fff3e0;
}

.diff-cell {
  flex: 1;
  min-width: 120px;
  font-weight: 600;
}

.diff-positive {
  color: #2e7d32;
  background-color: #e8f5e8;
}

.diff-negative {
  color: #c62828;
  background-color: #ffebee;
}

.advantage-cell {
  flex: 2;
  min-width: 200px;
  font-size: 13px;
  color: #666;
  text-align: left;
  justify-content: flex-start;
  line-height: 1.5;
}

/* 总结分析样式 */
.summary-section {
  margin-bottom: 30px;
  padding: 25px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 12px;
}

.summary-title {
  color: #333;
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: bold;
}

.summary-content {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.summary-card {
  flex: 1;
  min-width: 200px;
  background-color: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  text-align: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.summary-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.summary-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  font-weight: 500;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #1a73e8;
}

.plan1-recommended {
  color: #1976d2;
}

.plan2-recommended {
  color: #f57c00;
}

.time-saving {
  color: #2e7d32;
}

.utilization-boost {
  color: #7b1fa2;
}

/* 详细分析标题样式 */
.detail-analysis-title {
  color: #333;
  margin-bottom: 15px;
  font-size: 16px;
  font-weight: bold;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 10px;
}

/* 历史任务查询模块样式 */
.history-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  border-bottom: 1px solid #ddd;
}

.tab-btn {
  padding: 10px 20px;
  border: none;
  background-color: white;
  border-bottom: 3px solid transparent;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  font-weight: bold;
  color: #666;
}

.tab-btn:hover {
  color: #1a73e8;
}

.tab-btn.active {
  color: #1a73e8;
  border-bottom-color: #1a73e8;
  background-color: #f0f7ff;
}

.history-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn:hover {
  background-color: #f0f0f0;
}

.btn-primary {
  background-color: #1a73e8;
  color: white;
  border-color: #1a73e8;
}

.btn-primary:hover {
  background-color: #1557b0;
}

.btn-danger {
  background-color: #e74c3c;
  color: white;
  border-color: #e74c3c;
}

.btn-danger:hover {
  background-color: #c0392b;
}

.history-task-detail {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background-color: white;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  margin-bottom: 10px;
  color: #333;
}

.detail-section p {
  margin-bottom: 5px;
}

.detail-section ul {
  margin-left: 20px;
}

.history-tasks {
  margin-top: 30px;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.task-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: white;
}

.task-item:hover {
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.task-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.task-name {
  font-weight: bold;
  font-size: 16px;
  cursor: pointer;
}

.task-time {
  font-size: 14px;
  color: #666;
}

.task-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #666;
}

.table-header {
  display: flex;
  background-color: #e3f2fd;
  font-weight: bold;
}

.table-row {
  display: flex;
  border-top: 1px solid #ddd;
}

.table-row:nth-child(even) {
  background-color: #f9f9f9;
}

.table-cell {
  flex: 1;
  padding: 15px;
  text-align: center;
  border-right: 1px solid #ddd;
}

.table-cell:last-child {
  border-right: none;
}

/* 占位内容样式 */
.placeholder-content {
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  margin-top: 20px;
}

/* 设备环境定义模块布局 */
.environment-container {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.environment-left {
  flex: 1;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.environment-right {
  width: 400px;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.environment-left h3,
.environment-right h3 {
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

/* 任务参数定义模块布局 */
.parameters-container {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.parameters-left {
  flex: 1;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.parameters-right {
  width: 400px;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.parameters-left h3,
.parameters-right h3 {
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

/* 执行规划模块样式 */
.control-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.control-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.control-group label {
  font-weight: bold;
  color: #333;
  min-width: 80px;
}

.form-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background-color: white;
}

.form-input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background-color: white;
  width: 120px;
}

.control-buttons {
  display: flex;
  gap: 10px;
  width: 100%;
  justify-content: flex-start;
  margin-top: 10px;
}

.control-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.start-btn {
  background-color: #4caf50;
  color: white;
}

.start-btn:hover:not(:disabled) {
  background-color: #45a049;
}

.pause-btn {
  background-color: #ff9800;
  color: white;
}

.pause-btn:hover:not(:disabled) {
  background-color: #f57c00;
}

.reset-btn {
  background-color: #f44336;
  color: white;
}

.reset-btn:hover {
  background-color: #d32f2f;
}

.save-btn {
  background-color: #2196f3;
  color: white;
}

.save-btn:hover {
  background-color: #1976d2;
}

.control-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.solution-panel {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.progress-section,
.status-section {
  flex: 1;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.progress-section h3,
.status-section h3 {
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.progress-container {
  width: 100%;
  height: 20px;
  background-color: #e0e0e0;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 15px;
}

.progress-bar {
  height: 100%;
  background-color: #4caf50;
  transition: width 0.3s ease;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #555;
}

.status-indicator {
  padding: 15px;
  border-radius: 4px;
  font-weight: bold;
  text-align: center;
}

.status-ready {
  background-color: #e3f2fd;
  color: #1976d2;
}

.status-running {
  background-color: #e8f5e8;
  color: #2e7d32;
}

.status-paused {
  background-color: #fff3e0;
  color: #ef6c00;
}

.status-complete {
  background-color: #f3e5f5;
  color: #6a1b9a;
}

.detail-panel {
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.detail-panel h3 {
  margin-bottom: 20px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.schedule-chart,
.task-list {
  margin-bottom: 30px;
}

.schedule-chart h4,
.task-list h4 {
  margin-bottom: 15px;
  color: #555;
}

.chart-wrapper {
  position: relative;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.chart-content {
  overflow-x: auto;
}

.chart-header {
  display: flex;
  border-bottom: 1px solid #ddd;
  background-color: #f9f9f9;
  position: sticky;
  top: 0;
  z-index: 10;
}

.chart-fixed {
  width: 120px;
  padding: 10px;
  font-weight: bold;
  color: #333;
  background-color: white;
  border-right: 1px solid #ddd;
  position: sticky;
  left: 0;
  z-index: 5;
}

.chart-scrollable {
  flex: 1;
  min-width: 0;
}

.time-markers {
  display: flex;
  width: 3000px;
}

.time-marker {
  width: 100px;
  text-align: center;
  font-size: 12px;
  color: #666;
  border-right: 1px solid #ddd;
  padding: 10px 0;
}

.machine-row {
  display: flex;
  border-bottom: 1px solid #eee;
}

.machine-row:last-child {
  border-bottom: none;
}

.machine-name {
  padding: 10px;
  font-weight: bold;
  color: #333;
  background-color: white;
  border-right: 1px solid #ddd;
  position: sticky;
  left: 0;
  z-index: 5;
}

.time-line {
  width: 3000px;
  height: 30px;
  background-color: #f0f0f0;
  position: relative;
  overflow: hidden;
}

.task-block {
  position: absolute;
  top: 2px;
  bottom: 2px;
  left: 0;
  background-color: #3498db;
  border-radius: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 11px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  padding: 0 5px;
}

.task-block:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.task-block.active {
  background-color: #e74c3c;
}

.list-container {
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.task-item:hover {
  background-color: #f5f5f5;
}

.task-item.active {
  background-color: #ffebee;
  border-left: 4px solid #e74c3c;
}

.task-info {
  display: flex;
  gap: 20px;
}

.task-id {
  font-weight: bold;
  color: #333;
  min-width: 40px;
}

.task-name {
  color: #555;
  min-width: 100px;
}

.task-machine {
  color: #757575;
  font-size: 14px;
}

.task-time {
  display: flex;
  align-items: center;
  gap: 10px;
}

.time-input {
  width: 60px;
  padding: 5px;
  border: 1px solid #ddd;
  border-radius: 3px;
  text-align: center;
}

.time-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
}


/* 文件上传区域样式 */
.upload-section {
  margin-bottom: 30px;
}

.upload-section h3 {
  margin-bottom: 15px;
  color: #333;
}

.upload-area {
  position: relative;
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  transition: all 0.3s ease;
  background-color: #f9f9f9;
}

.upload-area:hover {
  border-color: #1a73e8;
  background-color: #f0f7ff;
}

.file-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
  z-index: 2;
}

.file-label {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  z-index: 1;
}

.upload-icon {
  font-size: 48px;
}

.upload-text {
  font-size: 16px;
  color: #666;
}

/* 编辑相关样式 */
.edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-bottom: 15px;
}

.edit-input {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  width: 100px;
  transition: all 0.3s ease;
}

.edit-input:focus {
  outline: none;
  border-color: #1a73e8;
  box-shadow: 0 0 0 2px rgba(26, 115, 232, 0.2);
}

.edit-input.name-input {
  width: 150px;
}

.edit-input.task-name-input {
  width: 120px;
  font-weight: bold;
}

.edit-input.devices-input {
  width: 200px;
}

.edit-input.interaction-input {
  width: 250px;
}

.edit-input.desc-input {
  width: 150px;
}

.edit-select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  min-width: 120px;
}

.edit-select:focus {
  outline: none;
  border-color: #1a73e8;
}

.add-item-actions {
  margin-top: 15px;
  text-align: center;
}

.btn-small {
  padding: 6px 12px;
  font-size: 12px;
}

.dependency-edit {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

/* 加载状态 */
.loading-section {
  margin-top: 20px;
  padding: 20px;
  background-color: #e3f2fd;
  border-radius: 8px;
  text-align: center;
  color: #1976d2;
}

/* 空状态 */
.empty-section {
  margin-top: 20px;
  padding: 40px;
  background-color: #f5f5f5;
  border-radius: 8px;
  text-align: center;
  color: #757575;
  font-style: italic;
}

/* 文件信息 */
.file-info {
  margin-top: 20px;
  padding: 15px;
  background-color: #e8f5e8;
  border-radius: 8px;
  border: 1px solid #c8e6c9;
}

.file-info h4 {
  margin-bottom: 10px;
  color: #2e7d32;
}

.file-info p {
  margin-bottom: 15px;
  color: #333;
}

.reset-btn {
  padding: 8px 16px;
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s ease;
}

.reset-btn:hover {
  background-color: #d32f2f;
}

/* 文件格式说明 */
.file-format {
  margin-top: 20px;
  padding: 15px;
  background-color: #f3e5f5;
  border-radius: 8px;
  border: 1px solid #e1bee7;
}

.file-format h4 {
  margin-bottom: 10px;
  color: #6a1b9a;
}

.format-example {
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 10px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 12px;
  line-height: 1.4;
  white-space: pre-wrap;
  max-height: 200px;
  overflow-y: auto;
  color: #333;
}

/* 参数展示区域样式 */
.parameters-section {
  margin-top: 30px;
}

.parameters-section h3 {
  margin-bottom: 20px;
  color: #333;
}

.parameters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.parameter-card {
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.parameter-card h4 {
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.parameter-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.parameter-label {
  font-weight: bold;
  color: #555;
}

.parameter-value {
  color: #333;
}

.machine-item,
.feeder-item {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.machine-item:last-child,
.feeder-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.machine-name,
.feeder-name {
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

/* 任务参数定义样式 */
.tasks-section,
.dependencies-section {
  margin-bottom: 30px;
}

.tasks-section h4,
.dependencies-section h4 {
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.tasks-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.task-card {
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.task-header {
  background-color: #e3f2fd;
  padding: 15px;
  border-bottom: 1px solid #ddd;
}

.task-name {
  font-weight: bold;
  color: #1976d2;
}

.task-content {
  padding: 15px;
}

.dependencies-list {
  background-color: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
}

.dependency-item {
  display: flex;
  flex-direction: column;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.dependency-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.dependency-text {
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.dependency-note {
  font-size: 14px;
  color: #666;
  font-style: italic;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-container {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    display: flex;
    overflow-x: auto;
  }
  
  .nav-item {
    flex: 1;
    white-space: nowrap;
    margin-bottom: 0;
    margin-right: 10px;
  }
  
  .system-diagram {
    height: 500px;
  }
  
  .legend {
    position: relative;
    top: 0;
    right: 0;
    margin-top: 20px;
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .planning-diagrams {
    flex-direction: column;
  }
  
  .diagram-row {
    gap: 10px;
  }
  
  .diagram-item {
    font-size: 12px;
  }
  
  .parameters-grid {
    grid-template-columns: 1fr;
  }
  
  .tasks-list {
    grid-template-columns: 1fr;
  }
  
  .upload-area {
    padding: 30px;
  }
  
  .upload-icon {
    font-size: 36px;
  }
  
  .upload-text {
    font-size: 14px;
  }
  
  .environment-container {
    flex-direction: column;
  }
  
  .environment-right {
    width: 100%;
  }
  
  .parameters-container {
    flex-direction: column;
  }
  
  .parameters-right {
    width: 100%;
  }
  
  .control-panel {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .control-buttons {
    margin-left: 0;
    margin-top: 15px;
    width: 100%;
    justify-content: space-between;
  }
  
  .solution-panel {
    flex-direction: column;
  }
  
  .task-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .parameters-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .system-diagram {
    padding: 20px;
    height: 450px;
  }
  
  .machine {
    width: 140px;
  }
  
  .robot {
    width: 60px;
    height: 60px;
    font-size: 14px;
  }
  
  .device {
    width: 80px;
    height: 80px;
    font-size: 14px;
  }
}
</style>
