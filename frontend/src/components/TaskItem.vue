<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { ref, onMounted } from 'vue'
import { getSubtasksByParentTask, getSubtaskCompletionStats } from '@/lib/subtasksApi'
import type { Subtask, SubtaskCompletionStats } from '@/lib/subtasksApi'

interface Props { 
  id: string
  title: string
  done?: boolean
}
const props = defineProps<Props>()
const emit = defineEmits<{ (e: 'toggle', id: string): void }>()

// Subtasks state
const subtasks = ref<Subtask[]>([])
const completionStats = ref<SubtaskCompletionStats | null>(null)
const isExpanded = ref(false)
const isLoadingSubtasks = ref(false)
const hasLoadedSubtasks = ref(false)

// Load subtasks when component mounts
onMounted(async () => {
  await loadSubtaskCount()
})

async function loadSubtaskCount() {
  try {
    const taskId = Number(props.id)
    const stats = await getSubtaskCompletionStats(taskId)
    completionStats.value = stats
  } catch (error) {
    console.error('Failed to load subtask stats:', error)
  }
}

async function loadSubtasks() {
  if (hasLoadedSubtasks.value) return
  
  isLoadingSubtasks.value = true
  try {
    const taskId = Number(props.id)
    const [subtasksData, statsData] = await Promise.all([
      getSubtasksByParentTask(taskId),
      getSubtaskCompletionStats(taskId)
    ])
    subtasks.value = subtasksData
    completionStats.value = statsData
    hasLoadedSubtasks.value = true
  } catch (error) {
    console.error('Failed to load subtasks:', error)
  } finally {
    isLoadingSubtasks.value = false
  }
}

async function toggleSubtasks() {
  if (!isExpanded.value && !hasLoadedSubtasks.value) {
    await loadSubtasks()
  }
  isExpanded.value = !isExpanded.value
}

function getStatusIcon(status: string): string {
  switch (status) {
    case 'TODO': return '⭕'
    case 'IN_PROGRESS': return '🔄'
    case 'DONE': return '✅'
    case 'CANCELED': return '❌'
    default: return '⭕'
  }
}

function getPriorityColor(priority: string): string {
  switch (priority) {
    case 'HIGH': return '#dc2626'
    case 'MEDIUM': return '#d97706'
    case 'LOW': return '#0284c7'
    default: return '#6b7280'
  }
}
</script>


<template>
<li class="task-item" :data-done="String(!!done)">
<div class="task-main">
<label class="left">
<input
type="checkbox"
:checked="!!done"
@change="emit('toggle', id)"
:aria-checked="!!done"
aria-label="Toggle completion"
/>
<span class="title">
<RouterLink :to="`/tasks/${id}`">{{ title }}</RouterLink>
</span>
</label>

<div class="right-actions">
<!-- Subtasks indicator and dropdown button -->
<div v-if="completionStats && completionStats.totalCount > 0" class="subtasks-indicator">
  <span class="subtask-count">
    {{ completionStats.completedCount }}/{{ completionStats.totalCount }}
  </span>
  <div class="subtask-progress">
    <div 
      class="subtask-progress-fill" 
      :style="{ width: `${completionStats.completionPercentage}%` }"
    ></div>
  </div>
  <button 
    type="button" 
    class="subtasks-toggle"
    @click="toggleSubtasks"
    :aria-expanded="isExpanded"
    :title="isExpanded ? 'Hide subtasks' : 'Show subtasks'"
  >
    {{ isExpanded ? '🔼' : '🔽' }}
  </button>
</div>

<button type="button" class="toggle-btn" @click="emit('toggle', id)">
{{ done ? 'Mark Open' : 'Mark Done' }}
</button>
</div>
</div>

<!-- Subtasks dropdown -->
<div v-if="isExpanded" class="subtasks-dropdown">
<div v-if="isLoadingSubtasks" class="subtasks-loading">
  <div class="loading-spinner"></div>
  Loading subtasks...
</div>

<div v-else-if="subtasks.length === 0" class="subtasks-empty">
  No subtasks found
</div>

<div v-else class="subtasks-list">
  <div 
    v-for="subtask in subtasks" 
    :key="subtask.id"
    class="subtask-item"
    :data-status="subtask.status?.toLowerCase()"
  >
    <div class="subtask-status">
      {{ getStatusIcon(subtask.status || 'TODO') }}
    </div>
    <div class="subtask-content">
      <div class="subtask-title">{{ subtask.title }}</div>
      <div v-if="subtask.description" class="subtask-description">
        {{ subtask.description }}
      </div>
    </div>
    <div class="subtask-meta">
      <span 
        class="subtask-priority"
        :style="{ color: getPriorityColor(subtask.priority || 'MEDIUM') }"
      >
        {{ subtask.priority || 'MEDIUM' }}
      </span>
      <span v-if="subtask.estimatedEffort" class="subtask-effort">
        {{ subtask.estimatedEffort }}min
      </span>
    </div>
  </div>
</div>
</div>
</li>
</template>


<style scoped>
.task-item { 
  display: flex; 
  flex-direction: column;
  border: 1px solid #e5e7eb; 
  border-radius: 0.6rem; 
  overflow: hidden;
  transition: all 0.2s ease;
}

.task-item:hover {
  border-color: #d1d5db;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.task-main {
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  gap: 0.75rem; 
  padding: 0.6rem 0.8rem;
}

.left { 
  display: flex; 
  align-items: center; 
  gap: 0.6rem; 
  flex: 1;
}

.title { 
  font-weight: 600; 
}

.title a {
  text-decoration: none;
  color: inherit;
}

.title a:hover {
  color: #3b82f6;
}

.right-actions {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.subtasks-indicator {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.25rem 0.5rem;
  background: #f8fafc;
  border-radius: 0.375rem;
  border: 1px solid #e2e8f0;
}

.subtask-count {
  font-size: 0.75rem;
  font-weight: 600;
  color: #64748b;
  min-width: 2rem;
}

.subtask-progress {
  width: 40px;
  height: 4px;
  background: #e2e8f0;
  border-radius: 2px;
  overflow: hidden;
}

.subtask-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #10b981, #059669);
  transition: width 0.3s ease;
}

.subtasks-toggle {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.75rem;
  padding: 0.125rem;
  border-radius: 0.25rem;
  transition: background-color 0.2s;
}

.subtasks-toggle:hover {
  background: #e2e8f0;
}

.toggle-btn { 
  cursor: pointer;
  background: #10b981;
  color: white;
  border: none;
  padding: 0.375rem 0.75rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  transition: background-color 0.2s;
}

.toggle-btn:hover {
  background: #059669;
}

.subtasks-dropdown {
  border-top: 1px solid #f1f5f9;
  background: #f8fafc;
  padding: 1rem;
}

.subtasks-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  color: #64748b;
  font-size: 0.875rem;
  padding: 1rem;
}

.loading-spinner {
  width: 1rem;
  height: 1rem;
  border: 2px solid #e2e8f0;
  border-top: 2px solid #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.subtasks-empty {
  text-align: center;
  color: #64748b;
  font-size: 0.875rem;
  padding: 1rem;
  font-style: italic;
}

.subtasks-list {
  display: grid;
  gap: 0.5rem;
}

.subtask-item {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 0.75rem;
  background: white;
  border-radius: 0.5rem;
  border: 1px solid #e2e8f0;
  transition: all 0.2s;
}

.subtask-item:hover {
  border-color: #cbd5e1;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.subtask-item[data-status="done"] {
  opacity: 0.7;
}

.subtask-item[data-status="done"] .subtask-title {
  text-decoration: line-through;
}

.subtask-status {
  font-size: 1rem;
  line-height: 1;
  margin-top: 0.125rem;
}

.subtask-content {
  flex: 1;
  min-width: 0;
}

.subtask-title {
  font-weight: 600;
  font-size: 0.875rem;
  color: #1e293b;
  line-height: 1.4;
  margin-bottom: 0.25rem;
}

.subtask-description {
  font-size: 0.75rem;
  color: #64748b;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.subtask-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
  font-size: 0.75rem;
}

.subtask-priority {
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.025em;
}

.subtask-effort {
  color: #64748b;
  font-weight: 500;
}

[data-done="true"] .title { 
  opacity: 0.6; 
  text-decoration: line-through; 
}

[data-done="true"] .task-main {
  opacity: 0.8;
}

/* Mobile responsiveness */
@media (max-width: 640px) {
  .task-main {
    padding: 0.5rem;
    gap: 0.5rem;
  }
  
  .right-actions {
    flex-direction: column;
    align-items: flex-end;
    gap: 0.5rem;
  }
  
  .subtasks-indicator {
    order: 2;
  }
  
  .toggle-btn {
    order: 1;
    font-size: 0.75rem;
    padding: 0.25rem 0.5rem;
  }
  
  .subtask-item {
    padding: 0.5rem;
    gap: 0.5rem;
  }
  
  .subtask-meta {
    align-items: flex-start;
  }
}
</style>