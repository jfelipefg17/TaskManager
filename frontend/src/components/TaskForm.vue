<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { TaskDTO } from '@/lib/tasksStore'

interface Props {
  modelValue?: TaskDTO | null
}

interface Emits {
  (e: 'submit', payload: { 
    title: string; 
    done: boolean; 
    dueDate: string | null; 
    dueTime: string | null;
    difficulty?: number | null;
    exp?: number | null;
    entityyId?: number | null;
  }): void
  (e: 'cancel'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const title = ref<string>(props.modelValue?.title ?? '')
const done = ref<boolean>(props.modelValue?.done ?? false)
const dueDate = ref<string | null>(props.modelValue?.dueDate ?? null)
const dueTime = ref<string | null>(props.modelValue?.dueTime ?? null)
const difficulty = ref<number | null>(null)
const exp = ref<number | null>(null)
const entityyId = ref<number | null>(null)


watch(() => props.modelValue, (m) => {
if (!m) return
title.value = m.title ?? ''
done.value = !!m.done
dueDate.value = m.dueDate ?? null
dueTime.value = m.dueTime ?? null
})


const canSubmit = computed(() => title.value.trim().length > 0)


function onSubmit() {
if (!canSubmit.value) return
const payload = { 
  title: title.value.trim(), 
  done: done.value, 
  dueDate: dueDate.value || null, 
  dueTime: dueTime.value || null,
  difficulty: difficulty.value,
  exp: exp.value,
  entityyId: entityyId.value
}
console.log('TaskForm onSubmit payload:', payload)
emit('submit', payload)
}
</script>


<template>
<form class="task-form" @submit.prevent="onSubmit">
<div class="field">
<label>Title <span class="req">*</span></label>
<input v-model="title" type="text" required placeholder="Task title" />
</div>

<div class="field grid">
<div>
<label>Due date</label>
<input v-model="dueDate" type="date" />
</div>
<div>
<label>Due time (optional)</label>
<input v-model="dueTime" type="time" />
</div>
</div>

<div class="field grid">
<div>
<label>Difficulty (1-10)</label>
<input 
  v-model.number="difficulty" 
  type="number" 
  min="1" 
  max="10" 
  placeholder="Enter difficulty level"
/>
</div>
<div>
<label>Experience Points</label>
<input 
  v-model.number="exp" 
  type="number" 
  min="0" 
  placeholder="XP to award"
/>
</div>
</div>

<div class="field">
<label>Character/Entity ID (optional)</label>
<input 
  v-model.number="entityyId" 
  type="number" 
  min="1" 
  placeholder="Associated character ID"
/>
</div>

<div class="field">
<label class="checkbox">
<input type="checkbox" v-model="done" />
<span>Mark as completed</span>
</label>
</div>

<div class="actions">
<button type="submit" :disabled="!canSubmit" class="primary">Save Task</button>
<button type="button" class="secondary" @click="emit('cancel')">Cancel</button>
</div>
</form>
</template>


<style scoped>
.task-form { 
  display: grid; 
  gap: 1.5rem; 
  background: white;
  padding: 2rem;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.field { 
  display: grid; 
  gap: 0.5rem; 
}

.field.grid { 
  grid-template-columns: 1fr 1fr; 
  gap: 1rem; 
}

.field label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.field input[type="text"], 
.field input[type="date"], 
.field input[type="time"],
.field input[type="number"] {
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  font-size: 1rem;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.field input[type="text"]:focus, 
.field input[type="date"]:focus, 
.field input[type="time"]:focus,
.field input[type="number"]:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.field input::placeholder {
  color: #9ca3af;
}

.req { 
  color: #ef4444; 
  font-weight: 600;
}

.checkbox { 
  display: flex; 
  align-items: center; 
  gap: 0.75rem;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 0.375rem;
  transition: background-color 0.2s;
}

.checkbox:hover {
  background: #f9fafb;
}

.checkbox input[type="checkbox"] {
  width: 1.125rem;
  height: 1.125rem;
  cursor: pointer;
}

.checkbox span {
  font-weight: 500;
  color: #374151;
}

.actions { 
  display: flex; 
  gap: 0.75rem; 
  justify-content: flex-end;
  padding-top: 1rem;
  border-top: 1px solid #e5e7eb;
}

button { 
  cursor: pointer; 
  padding: 0.75rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all 0.2s;
  border: none;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

button.primary {
  background: #3b82f6;
  color: white;
}

button.primary:hover:not(:disabled) {
  background: #2563eb;
}

button.secondary { 
  background: white; 
  border: 1px solid #d1d5db;
  color: #374151;
}

button.secondary:hover {
  background: #f9fafb;
}

@media (max-width: 640px) {
  .task-form {
    padding: 1.5rem;
    gap: 1rem;
  }
  
  .field.grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .actions {
    flex-direction: column;
  }
}
</style>