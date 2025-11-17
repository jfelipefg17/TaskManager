<script setup lang="ts">
import { ref, computed } from 'vue'
import type { Subtask } from '@/lib/subtasksApi'
import { updateSubtaskStatus, deleteSubtask } from '@/lib/subtasksApi'

interface Props {
  subtask: Subtask
}

interface Emits {
  (e: 'updated', subtask: Subtask): void
  (e: 'deleted', subtaskId: number): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const isUpdating = ref(false)

const statusIcon = computed(() => {
  switch (props.subtask.status) {
    case 'TODO': return '⚪'
    case 'IN_PROGRESS': return '🔄'
    case 'DONE': return '✅'
    case 'CANCELED': return '❌'
    default: return '⚪'
  }
})

const priorityClass = computed(() => {
  switch (props.subtask.priority) {
    case 'HIGH': return 'high'
    case 'MEDIUM': return 'medium'
    case 'LOW': return 'low'
    default: return 'medium'
  }
})

const statusClass = computed(() => {
  switch (props.subtask.status) {
    case 'DONE': return 'completed'
    case 'IN_PROGRESS': return 'in-progress'
    case 'CANCELED': return 'canceled'
    default: return 'todo'
  }
})

async function toggleStatus() {
  if (isUpdating.value) return
  
  isUpdating.value = true
  try {
    let newStatus: Subtask['status']
    if (props.subtask.status === 'TODO') {
      newStatus = 'IN_PROGRESS'
    } else if (props.subtask.status === 'IN_PROGRESS') {
      newStatus = 'DONE'
    } else if (props.subtask.status === 'DONE') {
      newStatus = 'TODO'
    } else {
      newStatus = 'TODO'
    }
    
    const updatedSubtask = await updateSubtaskStatus(props.subtask.id, newStatus)
    emit('updated', updatedSubtask)
  } catch (error) {
    console.error('Failed to update subtask status:', error)
  } finally {
    isUpdating.value = false
  }
}

async function handleDelete() {
  if (isUpdating.value) return
  if (!confirm('Are you sure you want to delete this subtask?')) return
  
  isUpdating.value = true
  try {
    await deleteSubtask(props.subtask.id)
    emit('deleted', props.subtask.id)
  } catch (error) {
    console.error('Failed to delete subtask:', error)
  } finally {
    isUpdating.value = false
  }
}

function formatDate(dateString: string) {
  try {
    return new Date(dateString).toLocaleDateString()
  } catch {
    return dateString
  }
}
</script>

<template>
  <div class="subtask-item" :class="statusClass">
    <div class="subtask-content">
      <div class="subtask-header">
        <button 
          class="status-toggle" 
          @click="toggleStatus"
          :disabled="isUpdating"
          :title="`Status: ${subtask.status}`"
        >
          {{ statusIcon }}
        </button>
        
        <div class="subtask-info">
          <h4 class="subtask-title" :class="{ completed: subtask.status === 'DONE' }">
            {{ subtask.title }}
          </h4>
          
          <div class="subtask-meta">
            <span class="priority-badge" :class="priorityClass">
              {{ subtask.priority }}
            </span>
            
            <span v-if="subtask.estimatedEffort" class="effort-badge">
              {{ subtask.estimatedEffort }}h
            </span>
            
            <span v-if="subtask.assigneeUserId" class="assignee-badge">
              👤 {{ subtask.assigneeUserId }}
            </span>
            
            <span class="created-date">
              {{ formatDate(subtask.createdAt) }}
            </span>
          </div>
        </div>
      </div>
      
      <div v-if="subtask.description" class="subtask-description">
        {{ subtask.description }}
      </div>
    </div>
    
    <div class="subtask-actions">
      <button 
        class="action-btn edit-btn"
        title="Edit subtask"
        :disabled="isUpdating"
      >
        ✏️
      </button>
      
      <button 
        class="action-btn delete-btn"
        @click="handleDelete"
        title="Delete subtask"
        :disabled="isUpdating"
      >
        🗑️
      </button>
    </div>
  </div>
</template>

<style scoped>
.subtask-item {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 1rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  background: white;
  transition: all 0.2s;
}

.subtask-item:hover {
  border-color: #d1d5db;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.subtask-item.completed {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.subtask-item.in-progress {
  background: #fefce8;
  border-color: #fde047;
}

.subtask-item.canceled {
  background: #fef2f2;
  border-color: #fecaca;
  opacity: 0.7;
}

.subtask-content {
  flex: 1;
  display: grid;
  gap: 0.5rem;
}

.subtask-header {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
}

.status-toggle {
  background: none;
  border: none;
  font-size: 1.25rem;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 0.25rem;
  transition: background-color 0.2s;
  flex-shrink: 0;
}

.status-toggle:hover:not(:disabled) {
  background: #f3f4f6;
}

.status-toggle:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.subtask-info {
  flex: 1;
  display: grid;
  gap: 0.5rem;
}

.subtask-title {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  transition: all 0.2s;
}

.subtask-title.completed {
  text-decoration: line-through;
  color: #6b7280;
}

.subtask-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.priority-badge,
.effort-badge,
.assignee-badge,
.created-date {
  display: inline-block;
  padding: 0.125rem 0.5rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
}

.priority-badge.high {
  background: #fee2e2;
  color: #dc2626;
}

.priority-badge.medium {
  background: #fef3c7;
  color: #d97706;
}

.priority-badge.low {
  background: #dcfce7;
  color: #16a34a;
}

.effort-badge {
  background: #e0e7ff;
  color: #3730a3;
}

.assignee-badge {
  background: #f3e8ff;
  color: #7c3aed;
}

.created-date {
  background: #f1f5f9;
  color: #475569;
}

.subtask-description {
  font-size: 0.875rem;
  color: #6b7280;
  line-height: 1.5;
  margin-left: 2rem;
}

.subtask-actions {
  display: flex;
  gap: 0.25rem;
  flex-shrink: 0;
}

.action-btn {
  background: none;
  border: none;
  padding: 0.25rem;
  border-radius: 0.25rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s;
  opacity: 0.6;
}

.action-btn:hover:not(:disabled) {
  opacity: 1;
  background: #f3f4f6;
}

.action-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.delete-btn:hover:not(:disabled) {
  background: #fee2e2;
}

@media (max-width: 640px) {
  .subtask-item {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .subtask-actions {
    align-self: flex-end;
  }
  
  .subtask-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.25rem;
  }
}
</style>