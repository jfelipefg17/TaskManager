<script setup lang="ts">
import { ref, reactive } from 'vue'
import type { SubtaskPayload } from '@/lib/subtasksApi'

interface Props {
  parentTaskId: number
  isVisible: boolean
}

interface Emits {
  (e: 'close'): void
  (e: 'created', subtask: any): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const isSubmitting = ref(false)

const form = reactive<SubtaskPayload & { operatorUserId: string }>({
  title: '',
  description: '',
  priority: 'MEDIUM',
  assigneeUserId: '',
  estimatedEffort: undefined,
  operatorUserId: 'system'
})

function resetForm() {
  form.title = ''
  form.description = ''
  form.priority = 'MEDIUM'
  form.assigneeUserId = ''
  form.estimatedEffort = undefined
  form.operatorUserId = 'system'
}

function handleClose() {
  resetForm()
  emit('close')
}

async function handleSubmit() {
  if (isSubmitting.value || !form.title.trim()) return
  
  isSubmitting.value = true
  try {
    const { createSubtask } = await import('@/lib/subtasksApi')
    
    const payload: SubtaskPayload = {
      title: form.title.trim(),
      description: form.description?.trim() || undefined,
      priority: form.priority,
      assigneeUserId: form.assigneeUserId?.trim() || undefined,
      estimatedEffort: form.estimatedEffort || undefined
    }
    
    const newSubtask = await createSubtask(props.parentTaskId, payload, form.operatorUserId)
    emit('created', newSubtask)
    handleClose()
  } catch (error) {
    console.error('Failed to create subtask:', error)
    alert('Failed to create subtask. Please try again.')
  } finally {
    isSubmitting.value = false
  }
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    handleClose()
  }
}
</script>

<template>
  <div v-if="isVisible" class="modal-overlay" @click="handleClose" @keydown="handleKeydown" tabindex="-1">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>Create New Subtask</h3>
        <button class="close-btn" @click="handleClose" title="Close">×</button>
      </div>
      
      <form @submit.prevent="handleSubmit" class="subtask-form">
        <div class="form-group">
          <label for="subtask-title" class="form-label">Title *</label>
          <input
            id="subtask-title"
            v-model="form.title"
            type="text"
            class="form-input"
            placeholder="Enter subtask title..."
            required
            maxlength="255"
            :disabled="isSubmitting"
            autofocus
          />
        </div>
        
        <div class="form-group">
          <label for="subtask-description" class="form-label">Description</label>
          <textarea
            id="subtask-description"
            v-model="form.description"
            class="form-textarea"
            placeholder="Enter subtask description..."
            rows="3"
            maxlength="1000"
            :disabled="isSubmitting"
          ></textarea>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <label for="subtask-priority" class="form-label">Priority</label>
            <select
              id="subtask-priority"
              v-model="form.priority"
              class="form-select"
              :disabled="isSubmitting"
            >
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
            </select>
          </div>
          
          <div class="form-group">
            <label for="subtask-effort" class="form-label">Estimated Hours</label>
            <input
              id="subtask-effort"
              v-model.number="form.estimatedEffort"
              type="number"
              class="form-input"
              placeholder="Hours"
              min="0"
              max="999"
              step="0.5"
              :disabled="isSubmitting"
            />
          </div>
        </div>
        
        <div class="form-group">
          <label for="subtask-assignee" class="form-label">Assignee</label>
          <input
            id="subtask-assignee"
            v-model="form.assigneeUserId"
            type="text"
            class="form-input"
            placeholder="User ID or email..."
            maxlength="255"
            :disabled="isSubmitting"
          />
        </div>
        
        <div class="form-actions">
          <button
            type="button"
            class="btn btn-secondary"
            @click="handleClose"
            :disabled="isSubmitting"
          >
            Cancel
          </button>
          <button
            type="submit"
            class="btn btn-primary"
            :disabled="isSubmitting || !form.title.trim()"
          >
            {{ isSubmitting ? 'Creating...' : 'Create Subtask' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  max-width: 500px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 1.5rem 0 1.5rem;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 1.5rem;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #6b7280;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 0.25rem;
  transition: all 0.2s;
}

.close-btn:hover {
  background: #f3f4f6;
  color: #374151;
}

.subtask-form {
  padding: 0 1.5rem 1.5rem 1.5rem;
  display: grid;
  gap: 1rem;
}

.form-group {
  display: grid;
  gap: 0.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.form-input,
.form-textarea,
.form-select {
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.form-input:focus,
.form-textarea:focus,
.form-select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.form-input:disabled,
.form-textarea:disabled,
.form-select:disabled {
  background: #f9fafb;
  color: #6b7280;
  cursor: not-allowed;
}

.form-textarea {
  resize: vertical;
  font-family: inherit;
}

.form-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 0.5rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: white;
  color: #374151;
  border: 1px solid #d1d5db;
}

.btn-secondary:hover:not(:disabled) {
  background: #f9fafb;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #2563eb;
}

@media (max-width: 640px) {
  .modal-overlay {
    padding: 0.5rem;
  }
  
  .modal-content {
    max-height: 95vh;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-direction: column;
  }
}
</style>