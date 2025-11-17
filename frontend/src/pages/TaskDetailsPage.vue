<script setup lang="ts">
import { onMounted, computed, ref } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { tasksStore } from '@/lib/tasksStore'
import SubtaskItem from '@/components/SubtaskItem.vue'
import SubtaskForm from '@/components/SubtaskForm.vue'
import { getSubtasksByParentTask, getSubtaskCompletionStats } from '@/lib/subtasksApi'
import type { Subtask, SubtaskCompletionStats } from '@/lib/subtasksApi'

const route = useRoute()
const id = computed(() => String(route.params.id))

const subtasks = ref<Subtask[]>([])
const completionStats = ref<SubtaskCompletionStats | null>(null)
const isLoadingSubtasks = ref(false)
const showSubtaskForm = ref(false)

onMounted(async () => {
  if (!tasksStore.state.items.length) {
    await tasksStore.fetchAll()
  }
  await loadSubtasks()
})

const task = computed(() => tasksStore.state.items.find(t => String(t.id) === id.value))

async function loadSubtasks() {
  if (!task.value) return
  
  isLoadingSubtasks.value = true
  try {
    const taskId = Number(task.value.id)
    const [subtasksData, statsData] = await Promise.all([
      getSubtasksByParentTask(taskId),
      getSubtaskCompletionStats(taskId)
    ])
    subtasks.value = subtasksData
    completionStats.value = statsData
  } catch (error) {
    console.error('Failed to load subtasks:', error)
  } finally {
    isLoadingSubtasks.value = false
  }
}

async function toggle() {
  if (task.value) {
    await tasksStore.toggle(task.value.id)
  }
}

function handleSubtaskCreated(newSubtask: Subtask) {
  subtasks.value.push(newSubtask)
  loadSubtasks() // Reload to get updated stats
}

function handleSubtaskUpdated(updatedSubtask: Subtask) {
  const index = subtasks.value.findIndex(s => s.id === updatedSubtask.id)
  if (index !== -1) {
    subtasks.value[index] = updatedSubtask
    loadSubtasks() // Reload to get updated stats
  }
}

function handleSubtaskDeleted(subtaskId: number) {
  subtasks.value = subtasks.value.filter(s => s.id !== subtaskId)
  loadSubtasks() // Reload to get updated stats
}

function formatDate(dateString: string): string {
  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', { 
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    })
  } catch {
    return dateString
  }
}

function formatTime(timeString: string): string {
  try {
    const [hours, minutes] = timeString.split(':')
    if (!hours || !minutes) return timeString
    const date = new Date()
    date.setHours(parseInt(hours), parseInt(minutes))
    return date.toLocaleTimeString('en-US', { 
      hour: 'numeric',
      minute: '2-digit',
      hour12: true
    })
  } catch {
    return timeString
  }
}

function getTimeRemaining(dueDate: string | null | undefined, dueTime: string | null | undefined): string {
  try {
    if (!dueDate) return 'No due date'
    
    const now = new Date()
    const due = new Date(dueDate)
    
    if (dueTime) {
      const [hours, minutes] = dueTime.split(':')
      if (hours && minutes) {
        due.setHours(parseInt(hours), parseInt(minutes))
      }
    }
    
    const diff = due.getTime() - now.getTime()
    
    if (diff < 0) {
      return 'Overdue'
    }
    
    const days = Math.floor(diff / (1000 * 60 * 60 * 24))
    const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
    const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
    
    if (days > 0) return `${days} day${days > 1 ? 's' : ''}`
    if (hours > 0) return `${hours} hour${hours > 1 ? 's' : ''}`
    if (minutes > 0) return `${minutes} minute${minutes > 1 ? 's' : ''}`
    
    return 'Due now'
  } catch {
    return 'Unknown'
  }
}

function getDifficultyClass(difficulty: number | null | undefined): string {
  if (!difficulty) return ''
  
  if (difficulty <= 3) return 'easy'
  if (difficulty <= 6) return 'medium'
  if (difficulty <= 8) return 'hard'
  return 'extreme'
}
</script>


<template>
<section class="page">
<header class="header">
<RouterLink to="/tasks/remaining">← Back to Remaining</RouterLink>
<div class="title-section">
  <h1>Task Details</h1>
  <RouterLink :to="`/tasks/${id}/edit`" class="edit-btn">Edit Task</RouterLink>
</div>
</header>


<div v-if="tasksStore.state.loading" class="state loading">
  <div class="loading-spinner"></div>
  Loading task details…
</div>
<div v-else-if="tasksStore.state.error" class="state error" role="alert">
  <strong>Error:</strong> {{ tasksStore.state.error }}
</div>


<div v-else-if="task" class="task-card">
<div class="task-header">
  <div class="task-status">
    <input
      type="checkbox"
      :checked="task.done"
      @change="toggle"
      :aria-checked="task.done"
      aria-label="Toggle completion"
      class="status-checkbox"
    />
    <h2 class="task-title" :class="{ completed: task.done }">{{ task.title }}</h2>
  </div>
  <button type="button" class="toggle-btn" @click="toggle">
    {{ task.done ? 'Mark Open' : 'Mark Done' }}
  </button>
</div>

<div class="task-content">
  <!-- Description Section -->
  <div v-if="task.description" class="description-section">
    <h3>Description</h3>
    <p class="description-text">{{ task.description }}</p>
  </div>

  <!-- Task Information Grid -->
  <div class="info-section">
    <h3>Task Information</h3>
    <div class="info-grid">
      <div class="info-item">
        <dt>Task ID</dt>
        <dd>#{{ task.id }}</dd>
      </div>
      
      <div class="info-item">
        <dt>Status</dt>
        <dd>
          <span class="status-badge" :class="{ completed: task.done, open: !task.done }">
            {{ task.done ? '✅ Completed' : '🔄 Open' }}
          </span>
        </dd>
      </div>
      
      <div class="info-item" v-if="task.dueDate">
        <dt>📅 Due Date</dt>
        <dd>{{ formatDate(task.dueDate) }}</dd>
      </div>
      
      <div class="info-item" v-if="task.dueTime">
        <dt>🕒 Due Time</dt>
        <dd>{{ formatTime(task.dueTime) }}</dd>
      </div>
      
      <div class="info-item" v-if="task.dueDate">
        <dt>⏰ Time Remaining</dt>
        <dd>
          <span class="time-remaining" :class="{ overdue: getTimeRemaining(task.dueDate, task.dueTime) === 'Overdue' }">
            {{ getTimeRemaining(task.dueDate, task.dueTime) }}
          </span>
        </dd>
      </div>
      
      <div class="info-item" v-if="task.difficulty">
        <dt>⭐ Difficulty</dt>
        <dd>
          <span class="difficulty-badge" :class="getDifficultyClass(task.difficulty)">
            {{ task.difficulty }}/10
          </span>
        </dd>
      </div>
      
      <div class="info-item" v-if="task.exp">
        <dt>🎯 Experience Points</dt>
        <dd>
          <span class="exp-badge">
            {{ task.exp }} XP
          </span>
        </dd>
      </div>
      
      <div class="info-item" v-if="task.entityyId">
        <dt>👤 Character ID</dt>
        <dd>{{ task.entityyId }}</dd>
      </div>
    </div>
  </div>

  <!-- Subtasks Section -->
  <div class="subtasks-section">
    <div class="subtasks-header">
      <div class="subtasks-title">
        <h3>Subtasks</h3>
        <div v-if="completionStats" class="completion-stats">
          <span class="completion-badge">
            {{ completionStats.completedCount }}/{{ completionStats.totalCount }} completed
          </span>
          <div class="progress-bar">
            <div 
              class="progress-fill" 
              :style="{ width: `${completionStats.completionPercentage}%` }"
            ></div>
          </div>
          <span class="completion-percentage">
            {{ Math.round(completionStats.completionPercentage) }}%
          </span>
        </div>
      </div>
      
      <button 
        class="create-subtask-btn"
        @click="showSubtaskForm = true"
        title="Create new subtask"
      >
        + Add Subtask
      </button>
    </div>

    <div v-if="isLoadingSubtasks" class="subtasks-loading">
      <div class="loading-spinner"></div>
      Loading subtasks...
    </div>
    
    <div v-else-if="subtasks.length === 0" class="subtasks-empty">
      <div class="empty-icon">📝</div>
      <p>No subtasks yet</p>
      <button 
        class="create-first-subtask-btn"
        @click="showSubtaskForm = true"
      >
        Create your first subtask
      </button>
    </div>
    
    <div v-else class="subtasks-list">
      <SubtaskItem
        v-for="subtask in subtasks"
        :key="subtask.id"
        :subtask="subtask"
        @updated="handleSubtaskUpdated"
        @deleted="handleSubtaskDeleted"
      />
    </div>
  </div>
</div>

<!-- Subtask Creation Form -->
<SubtaskForm
  v-if="task"
  :parent-task-id="Number(task.id)"
  :is-visible="showSubtaskForm"
  @close="showSubtaskForm = false"
  @created="handleSubtaskCreated"
/>

<div class="task-actions">
  <RouterLink :to="`/tasks/${id}/edit`" class="action-btn primary">
    Edit Task
  </RouterLink>
  <button type="button" class="action-btn secondary" @click="toggle">
    {{ task.done ? 'Reopen' : 'Complete' }}
  </button>
</div>
</div>


<div v-else class="state empty">
  <div class="empty-icon">📋</div>
  <h3>Task not found</h3>
  <p>The task you're looking for doesn't exist or may have been deleted.</p>
  <RouterLink to="/tasks/remaining" class="back-link">Back to Tasks</RouterLink>
</div>
</section>
</template>


<style scoped>
.page { 
  max-width: 800px; 
  margin: 2rem auto; 
  padding: 0 1rem; 
  display: grid; 
  gap: 2rem; 
}

.header { 
  display: grid; 
  gap: 1rem; 
}

.title-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.edit-btn {
  background: #3b82f6;
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 0.375rem;
  text-decoration: none;
  font-size: 0.875rem;
  transition: background-color 0.2s;
}

.edit-btn:hover {
  background: #2563eb;
}

.task-card { 
  border: 1px solid #e5e7eb; 
  border-radius: 0.75rem; 
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  background: white;
}

.task-header {
  padding: 1.5rem;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
}

.task-status {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  flex: 1;
}

.status-checkbox {
  width: 1.25rem;
  height: 1.25rem;
  margin-top: 0.125rem;
  cursor: pointer;
}

.task-title {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  line-height: 1.3;
  color: #1f2937;
  transition: all 0.2s;
}

.task-title.completed {
  text-decoration: line-through;
  color: #6b7280;
}

.toggle-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s;
}

.toggle-btn:hover {
  background: #059669;
}

.task-content {
  padding: 1.5rem;
  display: grid;
  gap: 2rem;
}

.description-section {
  padding: 1.5rem;
  background: #f8fafc;
  border-radius: 0.75rem;
  border: 1px solid #e2e8f0;
}

.description-section h3 {
  margin: 0 0 1rem 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.description-section h3::before {
  content: '📝';
}

.description-text {
  margin: 0;
  font-size: 1rem;
  line-height: 1.6;
  color: #475569;
  white-space: pre-wrap;
}

.info-section h3 {
  margin: 0 0 1.5rem 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.info-section h3::before {
  content: 'ℹ️';
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
}

.info-item {
  display: grid;
  gap: 0.25rem;
}

.info-item dt {
  font-size: 0.875rem;
  font-weight: 500;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.025em;
}

.info-item dd {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.status-badge.completed {
  background: #d1fae5;
  color: #065f46;
}

.status-badge.open {
  background: #fef3c7;
  color: #92400e;
}

.difficulty-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.difficulty-badge.easy {
  background: #dcfce7;
  color: #166534;
}

.difficulty-badge.medium {
  background: #fef3c7;
  color: #d97706;
}

.difficulty-badge.hard {
  background: #fed7d7;
  color: #c53030;
}

.difficulty-badge.extreme {
  background: #e2e8f0;
  color: #1a202c;
  font-weight: 700;
}

.exp-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
  background: #fef3c7;
  color: #f59e0b;
}

.time-remaining {
  font-weight: 600;
}

.time-remaining.overdue {
  color: #dc2626;
  font-weight: 700;
}

.task-actions {
  padding: 1.5rem;
  background: #f9fafb;
  border-top: 1px solid #e5e7eb;
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
}

.action-btn {
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  text-decoration: none;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.primary {
  background: #3b82f6;
  color: white;
}

.action-btn.primary:hover {
  background: #2563eb;
}

.action-btn.secondary {
  background: white;
  color: #374151;
  border: 1px solid #d1d5db;
}

.action-btn.secondary:hover {
  background: #f9fafb;
}

.state { 
  padding: 2rem; 
  border: 1px solid #e5e7eb; 
  border-radius: 0.75rem; 
  text-align: center;
  background: white;
}

.state.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  color: #6b7280;
}

.loading-spinner {
  width: 2rem;
  height: 2rem;
  border: 2px solid #e5e7eb;
  border-top: 2px solid #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.state.error { 
  border-color: #ef4444;
  background: #fef2f2;
  color: #dc2626;
}

.state.empty {
  color: #6b7280;
  display: grid;
  gap: 1rem;
  justify-items: center;
}

.empty-icon {
  font-size: 3rem;
  opacity: 0.5;
}

.empty h3 {
  margin: 0;
  color: #374151;
}

.empty p {
  margin: 0;
  color: #6b7280;
}

.back-link {
  background: #3b82f6;
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  text-decoration: none;
  font-weight: 500;
  transition: background-color 0.2s;
}

.back-link:hover {
  background: #2563eb;
}

/* Subtasks Section Styles */
.subtasks-section {
  border: 1px solid #e5e7eb;
  border-radius: 0.75rem;
  background: white;
  overflow: hidden;
}

.subtasks-header {
  padding: 1.5rem;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
}

.subtasks-title {
  display: grid;
  gap: 1rem;
  flex: 1;
}

.subtasks-title h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.subtasks-title h3::before {
  content: '📋';
}

.completion-stats {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.completion-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
  background: #e0e7ff;
  color: #3730a3;
}

.progress-bar {
  flex: 1;
  min-width: 120px;
  height: 8px;
  background: #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #10b981, #059669);
  transition: width 0.3s ease;
}

.completion-percentage {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
  min-width: 3rem;
  text-align: right;
}

.create-subtask-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  white-space: nowrap;
}

.create-subtask-btn:hover {
  background: #2563eb;
}

.subtasks-loading {
  padding: 2rem;
  text-align: center;
  color: #6b7280;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.subtasks-empty {
  padding: 2rem;
  text-align: center;
  color: #6b7280;
  display: grid;
  gap: 1rem;
  justify-items: center;
}

.subtasks-empty .empty-icon {
  font-size: 2rem;
  opacity: 0.5;
}

.subtasks-empty p {
  margin: 0;
  font-size: 1rem;
}

.create-first-subtask-btn {
  background: #10b981;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.create-first-subtask-btn:hover {
  background: #059669;
}

.subtasks-list {
  padding: 1.5rem;
  display: grid;
  gap: 1rem;
}

@media (max-width: 640px) {
  .page {
    margin: 1rem auto;
    gap: 1rem;
  }
  
  .title-section {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .task-header {
    flex-direction: column;
    gap: 1rem;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .task-actions {
    flex-direction: column;
  }
}
</style>