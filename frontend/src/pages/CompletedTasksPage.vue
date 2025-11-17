<!-- frontend/src/pages/CompletedTasksPage.vue -->
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { tasksStore } from '@/lib/tasksStore'
import TaskItem from '@/components/TaskItem.vue'

const q = ref('')

onMounted(async () => {
  if (!tasksStore.state.items.length) await tasksStore.fetchAll()
})

const completedTasks = computed(() => {
  return tasksStore.state.items.filter(t => t.done)
})

const filtered = computed(() => {
  const s = q.value.trim().toLowerCase()
  return s ? completedTasks.value.filter(t => t.title.toLowerCase().includes(s)) : completedTasks.value
})

// Calculate total XP earned from completed tasks
const totalExpEarned = computed(() => {
  return completedTasks.value.reduce((total, task) => {
    return total + (task.exp || 0)
  }, 0)
})

// Group completed tasks by completion date (mock - would need actual completion dates)
const tasksByMonth = computed(() => {
  const grouped: { [key: string]: typeof completedTasks.value } = {}
  
  completedTasks.value.forEach(task => {
    // For demo purposes, group by due date month
    const monthKey = task.dueDate ? 
      new Date(task.dueDate).toLocaleDateString('en-US', { year: 'numeric', month: 'long' }) :
      'No Date Set'
    
    if (!grouped[monthKey]) {
      grouped[monthKey] = []
    }
    grouped[monthKey].push(task)
  })
  
  return grouped
})
</script>

<template>
  <section class="completed-page">
    <header class="page-header">
      <div class="header-content">
        <h1>✅ Completed Tasks</h1>
        <div class="stats">
          <div class="stat-card">
            <span class="stat-number">{{ completedTasks.length }}</span>
            <span class="stat-label">Completed</span>
          </div>
          <div class="stat-card xp-card">
            <span class="stat-number">{{ totalExpEarned }}</span>
            <span class="stat-label">Total XP</span>
          </div>
        </div>
      </div>
      
      <div class="search-section">
        <input 
          v-model="q" 
          type="search" 
          placeholder="Search completed tasks..." 
          aria-label="Search completed tasks"
          class="search-input"
        />
      </div>
    </header>

    <div v-if="tasksStore.state.loading" class="state">
      <div class="loading-spinner"></div>
      Loading...
    </div>
    
    <div v-else-if="tasksStore.state.error" class="state error" role="alert">
      ❌ {{ tasksStore.state.error }}
    </div>

    <div v-else-if="filtered.length === 0 && completedTasks.length === 0" class="state empty">
      <div class="empty-illustration">🎯</div>
      <h3>No completed tasks yet</h3>
      <p>Complete some tasks to see your achievements!</p>
      <router-link to="/tasks/remaining" class="btn btn-primary">
        View Pending Tasks
      </router-link>
    </div>

    <div v-else-if="filtered.length === 0" class="state empty">
      <div class="empty-illustration">🔍</div>
      <h3>No matching tasks found</h3>
      <p>Try using different search terms</p>
    </div>

    <div v-else class="tasks-content">
      <!-- Grouped view when not searching -->
      <div v-if="!q.trim()" class="grouped-tasks">
        <div 
          v-for="(tasks, month) in tasksByMonth" 
          :key="month"
          class="month-group"
        >
          <h2 class="month-header">{{ month }}</h2>
          <div class="month-stats">
            <span class="task-count">{{ tasks.length }} tasks</span>
            <span class="month-xp">{{ tasks.reduce((sum, t) => sum + (t.exp || 0), 0) }} XP</span>
          </div>
          
          <ul class="tasks-list">
            <TaskItem
              v-for="task in tasks"
              :key="task.id"
              :id="task.id"
              :title="task.title"
              :done="task.done"
              @toggle="tasksStore.toggle"
              class="completed-task-item"
            />
          </ul>
        </div>
      </div>

      <!-- Simple list view when searching -->
      <div v-else class="search-results">
        <p class="search-info">Found {{ filtered.length }} matching completed tasks</p>
        <ul class="tasks-list">
          <TaskItem
            v-for="task in filtered"
            :key="task.id"
            :id="task.id"
            :title="task.title"
            :done="task.done"
            @toggle="tasksStore.toggle"
            class="completed-task-item"
          />
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.completed-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.header-content h1 {
  margin: 0;
  color: #2d3748;
  font-size: 2rem;
  font-weight: 700;
}

.stats {
  display: flex;
  gap: 1rem;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 1rem 1.5rem;
  border-radius: 12px;
  text-align: center;
  min-width: 120px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.xp-card {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  box-shadow: 0 4px 12px rgba(240, 147, 251, 0.3);
}

.stat-number {
  display: block;
  font-size: 1.8rem;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  display: block;
  font-size: 0.875rem;
  opacity: 0.9;
  margin-top: 0.25rem;
}

.search-section {
  display: flex;
  justify-content: center;
}

.search-input {
  width: 100%;
  max-width: 400px;
  padding: 0.75rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: white;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.state {
  background: white;
  border-radius: 12px;
  padding: 3rem 2rem;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.state.error {
  background: #fed7d7;
  color: #c53030;
  border: 1px solid #feb2b2;
}

.empty-illustration {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.state h3 {
  margin: 0 0 0.5rem 0;
  color: #2d3748;
}

.state p {
  margin: 0 0 1.5rem 0;
  color: #718096;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e2e8f0;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem auto;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.tasks-content {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.month-group {
  margin-bottom: 2rem;
}

.month-group:last-child {
  margin-bottom: 0;
}

.month-header {
  color: #2d3748;
  font-size: 1.25rem;
  font-weight: 600;
  margin: 0 0 0.5rem 0;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #e2e8f0;
}

.month-stats {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.875rem;
  color: #718096;
}

.task-count {
  background: #e2e8f0;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
}

.month-xp {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
}

.search-results {
  margin-top: 1rem;
}

.search-info {
  margin: 0 0 1rem 0;
  color: #718096;
  font-size: 0.875rem;
}

.tasks-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 0.75rem;
}

.completed-task-item {
  opacity: 0.9;
  transition: all 0.3s ease;
}

.completed-task-item:hover {
  opacity: 1;
  transform: translateY(-2px);
}

/* Responsive design */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .stats {
    justify-content: center;
  }

  .stat-card {
    min-width: 100px;
    padding: 0.75rem 1rem;
  }

  .stat-number {
    font-size: 1.5rem;
  }
}
</style>