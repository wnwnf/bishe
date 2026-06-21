export function buildRuntimeTraceRows({ transportQueue, activeTransportStepIndex, activeProcessStepIndex, currentTransportIndex }) {
  return (transportQueue || []).map((step, index) => {
    let status = 'pending'
    if (index === activeTransportStepIndex) {
      status = 'transporting'
    } else if (index === activeProcessStepIndex) {
      status = 'processing'
    } else if (index < currentTransportIndex) {
      status = 'done'
    }
    return {
      index,
      ...step,
      transportTime: Math.max(1, Number(step.transportTime || 0)),
      processTime: Math.max(1, Number(step.processTime || 0)),
      status
    }
  })
}
