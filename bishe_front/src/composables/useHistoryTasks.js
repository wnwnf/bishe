function toTaskFeature(taskLike) {
  if (!taskLike) {
    return {
      tasks: [],
      machines: [],
      feeders: [],
      robot: {}
    }
  }

  if (taskLike.environmentData || taskLike.parametersData) {
    const env = taskLike.environmentData || {}
    const params = taskLike.parametersData || {}
    return {
      tasks: Array.isArray(params.tasks) ? params.tasks : [],
      machines: Array.isArray(env.machines) ? env.machines : [],
      feeders: Array.isArray(env.feeders) ? env.feeders : [],
      robot: env.robot || {}
    }
  }

  return {
    tasks: Array.isArray(taskLike.tasks) ? taskLike.tasks : [],
    machines: Array.isArray(taskLike.machines) ? taskLike.machines : [],
    feeders: Array.isArray(taskLike.feeders) ? taskLike.feeders : [],
    robot: taskLike.robot || {}
  }
}

export function vectorizeTask(taskLike) {
  const data = toTaskFeature(taskLike)
  const vector = []

  vector.push(data.tasks.length)
  vector.push(data.machines.length)
  vector.push(data.feeders.length)
  vector.push(Number(data.robot.capacity || 1))
  vector.push(Number(data.robot.pickTime || 0))
  vector.push(Number(data.robot.transportTime || 0))
  vector.push(Number(data.robot.placeTime || 0))

  const avgProcessingTime = data.machines.length
    ? data.machines.reduce((sum, machine) => sum + Number(machine.processingTime || 0), 0) / data.machines.length
    : 0
  vector.push(avgProcessingTime)

  const avgSupplyRate = data.feeders.length
    ? data.feeders.reduce((sum, feeder) => sum + Number(feeder.supplyRate || 0), 0) / data.feeders.length
    : 0
  vector.push(avgSupplyRate)

  return vector
}

export function calculateSimilarity(vector1, vector2) {
  if (vector1.length !== vector2.length) return 0
  let sumSquaredDiff = 0
  for (let i = 0; i < vector1.length; i += 1) {
    sumSquaredDiff += Math.pow(vector1[i] - vector2[i], 2)
  }
  const distance = Math.sqrt(sumSquaredDiff)
  return 1 / (1 + distance)
}

export function findMostSimilarTasks(currentTask, historyTasks, limit = 5) {
  const currentVector = vectorizeTask(currentTask)
  return (historyTasks || [])
    .map((task) => ({
      ...task,
      similarity: calculateSimilarity(currentVector, vectorizeTask(task))
    }))
    .sort((a, b) => b.similarity - a.similarity)
    .slice(0, limit)
}

export function parseHistoryRows(historyRows) {
  const validRows = []
  const skipped = []

  for (const row of historyRows || []) {
    try {
      validRows.push({
        ...row,
        environmentData: typeof row.environmentData === 'string' ? JSON.parse(row.environmentData) : row.environmentData,
        parametersData: typeof row.parametersData === 'string' ? JSON.parse(row.parametersData) : row.parametersData,
        solution: typeof row.solution === 'string' ? JSON.parse(row.solution) : row.solution,
        timestamp: String(row.timestamp || '').replace('T', ' ').substring(0, 19)
      })
    } catch (error) {
      skipped.push({ id: row?.id, name: row?.name, reason: error.message })
    }
  }

  return { validRows, skipped }
}
