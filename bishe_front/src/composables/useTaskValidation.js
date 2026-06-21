function normalizeTaskName(name) {
  return String(name || '').trim()
}

export function validateTaskGraph(parametersData, environmentData = null) {
  if (!parametersData || typeof parametersData !== 'object') {
    return { valid: false, message: '任务参数为空' }
  }

  const tasks = Array.isArray(parametersData.tasks) ? parametersData.tasks : []
  const dependencies = Array.isArray(parametersData.dependencies) ? parametersData.dependencies : []
  
  if (!tasks.length) {
    return { valid: false, message: '至少需要一个任务' }
  }

  const nameSet = new Set()
  for (const task of tasks) {
    const name = normalizeTaskName(task?.name)
    if (!name) {
      return { valid: false, message: '任务名称不能为空' }
    }
    if (nameSet.has(name)) {
      return { valid: false, message: `存在重名任务: ${name}` }
    }
    nameSet.add(name)
  }

  const graph = new Map()
  const indegree = new Map()
  for (const name of nameSet) {
    graph.set(name, [])
    indegree.set(name, 0)
  }

  for (const dep of dependencies) {
    const predecessor = normalizeTaskName(dep?.predecessor)
    const successor = normalizeTaskName(dep?.successor)
    if (!predecessor || !successor) {
      return { valid: false, message: '依赖中的前驱/后继不能为空' }
    }
    if (!nameSet.has(predecessor) || !nameSet.has(successor)) {
      return { valid: false, message: `依赖引用非法: ${predecessor} -> ${successor}` }
    }
    if (predecessor === successor) {
      return { valid: false, message: `任务不能依赖自身: ${predecessor}` }
    }

    graph.get(predecessor).push(successor)
    indegree.set(successor, indegree.get(successor) + 1)
  }

  const queue = []
  for (const [name, deg] of indegree.entries()) {
    if (deg === 0) queue.push(name)
  }

  let visited = 0
  while (queue.length) {
    const node = queue.shift()
    visited += 1
    for (const next of graph.get(node)) {
      indegree.set(next, indegree.get(next) - 1)
      if (indegree.get(next) === 0) {
        queue.push(next)
      }
    }
  }

  if (visited !== nameSet.size) {
    const cyclePath = findCyclePath(graph)
    return {
      valid: false,
      message: cyclePath.length
        ? `检测到依赖环: ${cyclePath.join(' -> ')}`
        : '检测到依赖环，请检查任务依赖关系'
    }
  }

  if (environmentData) {
    const deviceNames = new Set()
    if (Array.isArray(environmentData.machines)) {
      environmentData.machines.forEach(m => deviceNames.add(String(m.name || '').trim()))
    }
    if (Array.isArray(environmentData.feeders)) {
      environmentData.feeders.forEach(f => deviceNames.add(String(f.name || '').trim()))
    }
    if (Array.isArray(environmentData.buffers)) {
      environmentData.buffers.forEach(b => deviceNames.add(String(b.name || '').trim()))
    }

    for (const task of tasks) {
      const device = normalizeTaskName(task?.device)
      if (device && !deviceNames.has(device)) {
        return { valid: false, message: `任务引用的设备不存在: ${device}` }
      }
    }
  }

  return { valid: true, message: '' }
}

function findCyclePath(graph) {
  const visiting = new Set()
  const visited = new Set()
  const stack = []

  const dfs = (node) => {
    visiting.add(node)
    stack.push(node)
    for (const next of graph.get(node) || []) {
      if (visited.has(next)) continue
      if (visiting.has(next)) {
        const idx = stack.indexOf(next)
        return [...stack.slice(idx), next]
      }
      const cycle = dfs(next)
      if (cycle.length) return cycle
    }
    visiting.delete(node)
    visited.add(node)
    stack.pop()
    return []
  }

  for (const node of graph.keys()) {
    if (!visited.has(node)) {
      const cycle = dfs(node)
      if (cycle.length) return cycle
    }
  }
  return []
}
