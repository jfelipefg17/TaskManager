<!-- frontend/src/pages/RemainingTasksPage.vue -->
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { tasksStore } from '@/lib/tasksStore'
import TaskItem from '@/components/TaskItem.vue'

const q = ref('')

onMounted(async () => {
  if (!tasksStore.state.items.length) await tasksStore.fetchAll()
})

const filtered = computed(() => {
  const s = q.value.trim().toLowerCase()
  let base = tasksStore.openItems.value
  
  // Filter by search query if provided
  if (s) {
    base = base.filter(t => t.title.toLowerCase().includes(s))
  }
  
  // Sort by due date and time
  return base.sort((a, b) => {
    // Tasks without due dates go to the end
    if (!a.dueDate && !b.dueDate) return 0
    if (!a.dueDate) return 1
    if (!b.dueDate) return -1
    
    // Compare dates
    const dateA = new Date(a.dueDate)
    const dateB = new Date(b.dueDate)
    
    // If dates are different, sort by date
    if (dateA.getTime() !== dateB.getTime()) {
      return dateA.getTime() - dateB.getTime()
    }
    
    // If dates are the same, sort by time
    if (a.dueTime && b.dueTime) {
      const timeA = a.dueTime.split(':').map(Number)
      const timeB = b.dueTime.split(':').map(Number)
      const minutesA = (timeA[0] || 0) * 60 + (timeA[1] || 0)
      const minutesB = (timeB[0] || 0) * 60 + (timeB[1] || 0)
      return minutesA - minutesB
    }
    
    // Tasks with time come before tasks without time on the same date
    if (a.dueTime && !b.dueTime) return -1
    if (!a.dueTime && b.dueTime) return 1
    
    return 0
  })
})

const totalTasks = computed(() => tasksStore.state.items.length)
const remainingTasks = computed(() => tasksStore.openItems.value.length)
const completedTasks = computed(() => tasksStore.state.items.filter(t => t.done).length)
</script>

<template>
  <section class="page">
    <header class="header">
      <h1>My Remaining Tasks</h1>
      <div class="task-stats">
        <p class="stats-line">
          <span class="stat-item">
            <strong>{{ remainingTasks }}</strong> remaining
          </span>
          <span class="stat-divider">•</span>
          <span class="stat-item">
            <strong>{{ totalTasks }}</strong> total tasks
          </span>
          <span class="stat-divider">•</span>
          <span class="stat-item">
            <strong>{{ completedTasks }}</strong> completed
          </span>
        </p>
        <p class="filtered-count" v-if="q.trim()">
          Showing {{ filtered.length }} of {{ remainingTasks }} remaining tasks
        </p>
        <p class="sort-info" v-if="!q.trim() && remainingTasks > 1">
          📅 Sorted by due date and time
        </p>
      </div>
      <input v-model="q" type="search" placeholder="Search tasks..." aria-label="Search remaining tasks" />
    </header>

    <div v-if="tasksStore.state.loading" class="state">Loading…</div>
    <div v-else-if="tasksStore.state.error" class="state error" role="alert">
      {{ tasksStore.state.error }}
    </div>

    <ul v-else-if="filtered.length" class="list">
      <TaskItem
        v-for="t in filtered"
        :key="t.id"
        :id="t.id"
        :title="t.title"
        :done="t.done"
        @toggle="tasksStore.toggle"
      />
    </ul>
    <div v-else class="state empty">No remaining tasks 🎉</div>
  </section>
</template>

<style scoped>
.page { max-width:720px; margin:2rem auto; padding:0 1rem; display:grid; gap:1rem; }
.header { display:grid; gap:.75rem; }

.task-stats {
  display: grid;
  gap: 0.5rem;
}

.stats-line {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
  font-size: 1rem;
  color: #4a5568;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.stat-item strong {
  color: #2d3748;
  font-weight: 600;
}

.stat-divider {
  color: #a0aec0;
  font-weight: bold;
}

.filtered-count {
  margin: 0;
  font-size: 0.875rem;
  color: #718096;
  font-style: italic;
}

.sort-info {
  margin: 0;
  font-size: 0.875rem;
  color: #4a5568;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.list { display:grid; gap:.5rem; list-style:none; padding:0; margin:0; }
.state { padding:1rem; border:1px solid #ddd; border-radius:.5rem; }
.state.error { border-color:#f33; }
.state.empty { text-align:center; }
input[type="search"] { padding:.5rem .75rem; border:1px solid #ddd; border-radius:.5rem; }

/* Mobile responsiveness */
@media (max-width: 600px) {
  .stats-line {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .stat-divider {
    display: none;
  }
}
</style>
