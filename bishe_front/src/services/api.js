import axios from 'axios'

const client = axios.create({
  baseURL: '/api'
})

export function solveSchedule(payload) {
  return client.post('/solver/solve', payload)
}

export function getHistoryTasks() {
  return client.get('/history')
}

export function saveHistoryTask(payload) {
  return client.post('/history', payload)
}

export function removeHistoryTask(id) {
  return client.delete(`/history/${id}`)
}
