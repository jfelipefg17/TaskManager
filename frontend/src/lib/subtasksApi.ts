// frontend/src/lib/subtasksApi.ts

export interface SubtaskPayload {
  title: string
  description?: string
  priority?: 'LOW' | 'MEDIUM' | 'HIGH'
  assigneeUserId?: string
  estimatedEffort?: number
}

export interface Subtask {
  id: number
  title: string
  description?: string
  status: 'TODO' | 'IN_PROGRESS' | 'DONE' | 'CANCELED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH'
  assigneeUserId?: string
  creatorUserId?: string
  estimatedEffort?: number
  actualTimeSpent?: number
  sortOrder: number
  createdAt: string
  updatedAt: string
  completedAt?: string
  parentTaskId: number
}

export interface SubtaskCompletionStats {
  completedCount: number
  totalCount: number
  completionPercentage: number
  remainingCount: number
}

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

export async function createSubtask(parentTaskId: number, payload: SubtaskPayload, operatorUserId = 'system'): Promise<Subtask> {
  const res = await fetch(`${API_BASE_URL}/api/tasks/${parentTaskId}/subtasks?operatorUserId=${operatorUserId}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}

export async function getSubtasksByParentTask(parentTaskId: number): Promise<Subtask[]> {
  const res = await fetch(`${API_BASE_URL}/api/tasks/${parentTaskId}/subtasks`)
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}

export async function updateSubtask(subtaskId: number, payload: Partial<SubtaskPayload>, operatorUserId = 'system'): Promise<Subtask> {
  const res = await fetch(`${API_BASE_URL}/api/subtasks/${subtaskId}?operatorUserId=${operatorUserId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}

export async function updateSubtaskStatus(subtaskId: number, status: Subtask['status'], operatorUserId = 'system'): Promise<Subtask> {
  const res = await fetch(`${API_BASE_URL}/api/subtasks/${subtaskId}/status?status=${status}&operatorUserId=${operatorUserId}`, {
    method: 'PATCH'
  })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}

export async function deleteSubtask(subtaskId: number, operatorUserId = 'system'): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/subtasks/${subtaskId}?operatorUserId=${operatorUserId}`, {
    method: 'DELETE'
  })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
}

export async function getSubtaskCompletionStats(parentTaskId: number): Promise<SubtaskCompletionStats> {
  const res = await fetch(`${API_BASE_URL}/api/tasks/${parentTaskId}/subtasks/completion-stats`)
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}

export async function getTaskWithSubtasks(taskId: number) {
  const res = await fetch(`${API_BASE_URL}/api/tasks/${taskId}/with-subtasks`)
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return await res.json()
}