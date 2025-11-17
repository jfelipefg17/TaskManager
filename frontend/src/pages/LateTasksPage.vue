<!-- frontend/src/pages/LateTasksPage.vue -->
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { tasksStore } from '@/lib/tasksStore'
import TaskItem from '@/components/TaskItem.vue'

const q = ref('')

onMounted(async () => {
  if (!tasksStore.state.items.length) await tasksStore.fetchAll()
})

// Get current date for comparison
const today = new Date()
today.setHours(0, 0, 0, 0) // Reset time to start of day

const lateTasks = computed(() => {
  return tasksStore.state.items.filter(task => {
    // Task must not be completed
    if (task.done) return false
    
    // Task must have a due date
    if (!task.dueDate) return false
    
    // Check if due date is in the past
    const dueDate = new Date(task.dueDate)
    if (task.dueTime) {
      const [hours = 0, minutes = 0] = task.dueTime.split(':').map(Number)
      dueDate.setHours(hours, minutes, 0, 0)
    } else {
      dueDate.setHours(23, 59, 59, 999) // End of day if no time specified
    }
    
    return dueDate < new Date() // Compare with current time
  })
})

const filtered = computed(() => {
  const s = q.value.trim().toLowerCase()
  return s ? lateTasks.value.filter(t => 
    t.title.toLowerCase().includes(s)
  ) : lateTasks.value
})

// Calculate how late each task is
const getLateDays = (task: any) => {
  if (!task.dueDate) return 0
  
  const dueDate = new Date(task.dueDate)
  if (task.dueTime) {
    const [hours = 0, minutes = 0] = task.dueTime.split(':').map(Number)
    dueDate.setHours(hours, minutes, 0, 0)
  } else {
    dueDate.setHours(23, 59, 59, 999)
  }
  
  const diffTime = new Date().getTime() - dueDate.getTime()
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays
}

// Group late tasks by how overdue they are
const tasksByUrgency = computed(() => {
  const critical = lateTasks.value.filter(task => getLateDays(task) > 7) // More than 1 week late
  const urgent = lateTasks.value.filter(task => getLateDays(task) > 3 && getLateDays(task) <= 7) // 3-7 days late
  const recent = lateTasks.value.filter(task => getLateDays(task) <= 3) // 1-3 days late
  
  return { critical, urgent, recent }
})

// Calculate total penalty (lost XP or other consequences)
const totalPenalty = computed(() => {
  return lateTasks.value.reduce((total, task) => {
    const days = getLateDays(task)
    const penalty = Math.min(days * 5, (task.exp || 10) * 0.5) // Max 50% of task XP as penalty
    return total + penalty
  }, 0)
})

const getSeverityClass = (days: number) => {
  if (days > 7) return 'critical'
  if (days > 3) return 'urgent'
  return 'recent'
}

const getSeverityLabel = (days: number) => {
  if (days > 7) return 'Critical'
  if (days > 3) return 'Urgent'
  return 'Recently Late'
}
</script>

<template>
  <section class="late-page">
    <header class="page-header">
      <div class="header-content">
        <h1>⚠️ Overdue Tasks</h1>
        <p class="subtitle">Tasks that require immediate attention</p>
        
        <!-- Summary Stats -->
        <div class="stats-grid">
          <div class="stat-card critical" v-if="tasksByUrgency.critical.length">
            <div class="stat-number">{{ tasksByUrgency.critical.length }}</div>
            <div class="stat-label">Critical</div>
            <div class="stat-detail">&gt; 7 days</div>
          </div>
          
          <div class="stat-card urgent" v-if="tasksByUrgency.urgent.length">
            <div class="stat-number">{{ tasksByUrgency.urgent.length }}</div>
            <div class="stat-label">Urgent</div>
            <div class="stat-detail">3-7 days</div>
          </div>
          
          <div class="stat-card recent" v-if="tasksByUrgency.recent.length">
            <div class="stat-number">{{ tasksByUrgency.recent.length }}</div>
            <div class="stat-label">Recently Late</div>
            <div class="stat-detail">1-3 days</div>
          </div>
          
          <div class="stat-card penalty">
            <div class="stat-number">{{ Math.round(totalPenalty) }}</div>
            <div class="stat-label">Total Penalty</div>
            <div class="stat-detail">XP Lost</div>
          </div>
        </div>
      </div>
    </header>

    <main class="page-main">
      <!-- Search -->
      <div class="search-section">
        <div class="search-box">
          <input 
            v-model="q" 
            type="text" 
            placeholder="Search overdue tasks..." 
            class="search-input"
          />
          <span class="search-icon">🔍</span>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="tasksStore.state.loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>Loading overdue tasks...</p>
      </div>

      <!-- Error State -->
      <div v-else-if="tasksStore.state.error" class="error-state">
        <p>❌ {{ tasksStore.state.error }}</p>
      </div>

      <!-- Empty State -->
      <div v-else-if="!lateTasks.length" class="empty-state">
        <div class="empty-icon">🎉</div>
        <h3>Great! No overdue tasks</h3>
        <p>All tasks are completed on time, keep it up!</p>
      </div>

      <!-- Late Tasks List -->
      <div v-else class="tasks-container">
        <div v-if="!filtered.length && q" class="no-results">
          <p>No overdue tasks found matching "{{ q }}"</p>
        </div>
        
        <div v-else>
          <!-- Critical Tasks (>7 days) -->
          <section v-if="tasksByUrgency.critical.length" class="urgency-section critical">
            <h2 class="urgency-title">
              <span class="urgency-icon">🔥</span>
              Critical Overdue Tasks ({{ tasksByUrgency.critical.length }})
            </h2>
            <div class="tasks-grid">
              <div 
                v-for="task in tasksByUrgency.critical.filter(t => !q || t.title.toLowerCase().includes(q.toLowerCase()))" 
                :key="task.id" 
                class="task-card critical"
              >
                <TaskItem :id="task.id" :title="task.title" :done="task.done" />
                <div class="late-info critical">
                  <span class="late-badge">{{ getLateDays(task) }} days overdue</span>
                  <span class="penalty-info">Penalty: -{{ Math.round(Math.min(getLateDays(task) * 5, (task.exp || 10) * 0.5)) }} XP</span>
                </div>
              </div>
            </div>
          </section>

          <!-- Urgent Tasks (3-7 days) -->
          <section v-if="tasksByUrgency.urgent.length" class="urgency-section urgent">
            <h2 class="urgency-title">
              <span class="urgency-icon">⚡</span>
              Urgent Tasks ({{ tasksByUrgency.urgent.length }})
            </h2>
            <div class="tasks-grid">
              <div 
                v-for="task in tasksByUrgency.urgent.filter(t => !q || t.title.toLowerCase().includes(q.toLowerCase()))" 
                :key="task.id" 
                class="task-card urgent"
              >
                <TaskItem :id="task.id" :title="task.title" :done="task.done" />
                <div class="late-info urgent">
                  <span class="late-badge">{{ getLateDays(task) }} days overdue</span>
                  <span class="penalty-info">Penalty: -{{ Math.round(Math.min(getLateDays(task) * 5, (task.exp || 10) * 0.5)) }} XP</span>
                </div>
              </div>
            </div>
          </section>

          <!-- Recent Late Tasks (1-3 days) -->
          <section v-if="tasksByUrgency.recent.length" class="urgency-section recent">
            <h2 class="urgency-title">
              <span class="urgency-icon">⏰</span>
              Recently Overdue Tasks ({{ tasksByUrgency.recent.length }})
            </h2>
            <div class="tasks-grid">
              <div 
                v-for="task in tasksByUrgency.recent.filter(t => !q || t.title.toLowerCase().includes(q.toLowerCase()))" 
                :key="task.id" 
                class="task-card recent"
              >
                <TaskItem :id="task.id" :title="task.title" :done="task.done" />
                <div class="late-info recent">
                  <span class="late-badge">{{ getLateDays(task) }} days overdue</span>
                  <span class="penalty-info">Penalty: -{{ Math.round(Math.min(getLateDays(task) * 5, (task.exp || 10) * 0.5)) }} XP</span>
                </div>
              </div>
            </div>
          </section>
        </div>
      </div>
    </main>
  </section>
</template>

<style scoped>
.late-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  padding: 2rem;
}

.page-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.header-content h1 {
  margin: 0 0 0.5rem 0;
  color: #d63031;
  font-size: 2.5rem;
  font-weight: 700;
}

.subtitle {
  color: #636e72;
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

.stat-card {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  padding: 1rem;
  text-align: center;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.stat-card.critical {
  border-color: #d63031;
  background: linear-gradient(135deg, #ff7675, #d63031);
  color: white;
}

.stat-card.urgent {
  border-color: #e17055;
  background: linear-gradient(135deg, #fd79a8, #e84393);
  color: white;
}

.stat-card.recent {
  border-color: #fdcb6e;
  background: linear-gradient(135deg, #fdcb6e, #e17055);
  color: white;
}

.stat-card.penalty {
  border-color: #636e72;
  background: linear-gradient(135deg, #636e72, #2d3436);
  color: white;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 0.25rem;
}

.stat-label {
  font-size: 0.9rem;
  font-weight: 600;
  margin-bottom: 0.25rem;
}

.stat-detail {
  font-size: 0.75rem;
  opacity: 0.8;
}

.page-main {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.search-section {
  margin-bottom: 2rem;
}

.search-box {
  position: relative;
  max-width: 400px;
}

.search-input {
  width: 100%;
  padding: 0.75rem 1rem 0.75rem 2.5rem;
  border: 2px solid #ddd;
  border-radius: 12px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #d63031;
}

.search-icon {
  position: absolute;
  left: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
}

.loading-state, .error-state, .empty-state, .no-results {
  text-align: center;
  padding: 3rem;
  color: #636e72;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f4f6;
  border-top: 4px solid #d63031;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state .empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.urgency-section {
  margin-bottom: 2rem;
}

.urgency-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  font-size: 1.3rem;
  font-weight: 600;
}

.urgency-section.critical .urgency-title {
  color: #d63031;
}

.urgency-section.urgent .urgency-title {
  color: #e84393;
}

.urgency-section.recent .urgency-title {
  color: #e17055;
}

.urgency-icon {
  font-size: 1.5rem;
}

.tasks-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1rem;
}

.task-card {
  border-radius: 12px;
  padding: 1rem;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
}

.task-card.critical {
  border-color: #d63031;
  background: linear-gradient(135deg, rgba(255, 118, 117, 0.1), rgba(214, 48, 49, 0.1));
}

.task-card.urgent {
  border-color: #e84393;
  background: linear-gradient(135deg, rgba(253, 121, 168, 0.1), rgba(232, 67, 147, 0.1));
}

.task-card.recent {
  border-color: #e17055;
  background: linear-gradient(135deg, rgba(253, 203, 110, 0.1), rgba(225, 112, 85, 0.1));
}

.task-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.late-info {
  margin-top: 0.75rem;
  padding-top: 0.75rem;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.85rem;
}

.late-badge {
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-weight: 600;
  color: white;
}

.late-info.critical .late-badge {
  background: #d63031;
}

.late-info.urgent .late-badge {
  background: #e84393;
}

.late-info.recent .late-badge {
  background: #e17055;
}

.penalty-info {
  color: #636e72;
  font-weight: 500;
}

@media (max-width: 768px) {
  .late-page {
    padding: 1rem;
  }
  
  .tasks-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .late-info {
    flex-direction: column;
    gap: 0.5rem;
    align-items: flex-start;
  }
}
</style>