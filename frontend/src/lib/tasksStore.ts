// add/replace the fetchAll implementation to use tasksApi
import { reactive, computed } from 'vue'
import { listTasks, updateTask, createTask, type TaskPayload } from '@/lib/tasksApi'


export interface TaskDTO { 
  id: string; 
  title: string; 
  done: boolean; 
  dueDate?: string | null; 
  dueTime?: string | null;
  difficulty?: number | null;
  exp?: number | null;
  entityyId?: number | null;
  description?: string | null;
}


const state = reactive({ items: [] as TaskDTO[], loading: false, error: '' as string | '' })
const openItems = computed(() => state.items.filter(t => !t.done))
const openCount = computed(() => openItems.value.length)


async function fetchAll() {
state.loading = true; state.error = ''
try { 
  const tasks = await listTasks()
  // Ensure IDs are strings for consistency
  state.items = tasks.map((task: any) => ({ ...task, id: String(task.id) }))
} catch (e: any) { 
  state.error = e?.message ?? 'Failed to load tasks' 
} finally { 
  state.loading = false 
}
}


async function toggle(id: string) {
const i = state.items.findIndex(t => t.id === id)
if (i < 0) return
const prev = state.items[i]
if (!prev) return
state.items[i] = { ...prev, done: !prev.done }
try { await updateTask(id, { done: state.items[i]?.done ?? false }) } catch { state.items[i] = prev }
}


async function create(data: TaskPayload) {
const created = await createTask(data)
const createdWithStringId = { ...created, id: String(created.id) }
state.items.push(createdWithStringId)
return createdWithStringId
}


async function patch(id: string, data: TaskPayload) {
const updated = await updateTask(id, data)
const updatedWithStringId = { ...updated, id: String(updated.id) }
const i = state.items.findIndex(t => t.id === id)
if (i >= 0) state.items[i] = updatedWithStringId
return updatedWithStringId
}


export const tasksStore = { state, openItems, openCount, fetchAll, toggle, create, patch }