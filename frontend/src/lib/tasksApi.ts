// frontend/src/lib/tasksApi.ts
export interface TaskPayload {
title?: string
done?: boolean
dueDate?: string | null // 'YYYY-MM-DD'
dueTime?: string | null // 'HH:mm' or 'HH:mm:ss'
difficulty?: number | null // 1-10 scale
exp?: number | null // experience points
entityyId?: number | null // associated character/entity ID
}


export async function listTasks() {
const url = import.meta.env.VITE_USE_MOCK === '1' ? '/tasks.mock.json' : `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/tasks`
const res = await fetch(url)
if (!res.ok) throw new Error(`HTTP ${res.status}`)
return await res.json()
}


export async function getTask(id: string | number) {
if (import.meta.env.VITE_USE_MOCK === '1') {
const tasks = await listTasks()
const task = tasks.find((t: any) => t.id.toString() === id.toString())
if (!task) throw new Error('Task not found')
return task
}
const res = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/tasks/${id}`)
if (!res.ok) throw new Error(`HTTP ${res.status}`)
return await res.json()
}


export async function createTask(body: TaskPayload) {
if (import.meta.env.VITE_USE_MOCK === '1') {
// Simulate creating a task in mock mode
console.log('Creating task (mock mode):', body)
return { id: Date.now(), ...body, done: false }
}
const res = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/tasks`, {
method: 'POST',
headers: { 'Content-Type': 'application/json' },
body: JSON.stringify(body)
})
if (!res.ok) throw new Error(`HTTP ${res.status}`)
return await res.json()
}


export async function updateTask(id: string | number, body: TaskPayload) {
if (import.meta.env.VITE_USE_MOCK === '1') {
// Simulate updating a task in mock mode
console.log('Updating task (mock mode):', id, body)
return { id, ...body }
}
const res = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/tasks/${id}`, {
method: 'PUT',
headers: { 'Content-Type': 'application/json' },
body: JSON.stringify(body)
})
if (!res.ok) throw new Error(`HTTP ${res.status}`)
return await res.json()
}