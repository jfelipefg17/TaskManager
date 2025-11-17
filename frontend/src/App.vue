<script setup lang="ts">
import { RouterView } from 'vue-router'
import { ref, onMounted, onUnmounted } from 'vue'

const showProfileMenu = ref(false)

function toggleProfileMenu() {
  showProfileMenu.value = !showProfileMenu.value
}

function closeProfileMenu() {
  showProfileMenu.value = false
}

function handleClickOutside(event: Event) {
  const target = event.target as Element
  if (!target.closest('.profile-menu')) {
    showProfileMenu.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <div id="app">
    <header class="app-header">
      <h1>🎯 Infinite Task Leveling</h1>
      <nav class="app-nav">
        <div class="nav-links">
          <router-link to="/tasks/remaining" class="nav-link">All Tasks</router-link>
          <router-link to="/tasks/late" class="nav-link">Overdue Tasks</router-link>
          <router-link to="/tasks/completed" class="nav-link">Completed Tasks</router-link>
          <router-link to="/tasks/create" class="nav-link">Create Task</router-link>
        </div>
        
        <!-- Profile Menu -->
        <div class="profile-menu" @click.stop>
          <button 
            @click="toggleProfileMenu" 
            class="profile-btn"
            :class="{ active: showProfileMenu }"
          >
            <span class="profile-icon">👤</span>
            <span class="profile-text">Profile</span>
            <span class="dropdown-arrow" :class="{ open: showProfileMenu }">▼</span>
          </button>
          
          <div v-if="showProfileMenu" class="dropdown-menu">
            <router-link 
              to="/profile" 
              class="dropdown-item"
              @click="closeProfileMenu"
            >
              <span class="item-icon">👤</span>
              View Profile
            </router-link>
            <router-link 
              to="/profile/change-username" 
              class="dropdown-item"
              @click="closeProfileMenu"
            >
              <span class="item-icon">✏️</span>
              Change Username
            </router-link>
            <router-link 
              to="/profile/email-preferences" 
              class="dropdown-item"
              @click="closeProfileMenu"
            >
              <span class="item-icon">📧</span>
              Email Preferences
            </router-link>
            <div class="dropdown-divider"></div>
            <button class="dropdown-item logout-btn" @click="closeProfileMenu">
              <span class="item-icon">🚪</span>
              Logout
            </button>
          </div>
        </div>
      </nav>
    </header>
    
    <main class="app-main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
#app {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.app-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 1rem 2rem;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.app-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 600;
}

.app-nav {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.nav-links {
  display: flex;
  gap: 1rem;
}

.nav-link {
  padding: 0.5rem 1rem;
  text-decoration: none;
  color: #5a67d8;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.nav-link:hover {
  background: #5a67d8;
  color: white;
  transform: translateY(-2px);
}

.nav-link.router-link-active {
  background: #4c51bf;
  color: white;
}

/* Profile Menu Styles */
.profile-menu {
  position: relative;
}

.profile-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: transparent;
  border: 2px solid #5a67d8;
  border-radius: 8px;
  color: #5a67d8;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.profile-btn:hover,
.profile-btn.active {
  background: #5a67d8;
  color: white;
}

.profile-icon {
  font-size: 1.2rem;
}

.dropdown-arrow {
  font-size: 0.8rem;
  transition: transform 0.3s ease;
}

.dropdown-arrow.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 0.5rem;
  min-width: 200px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  border: 1px solid #e2e8f0;
  overflow: hidden;
  z-index: 1000;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  width: 100%;
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  color: #4a5568;
  font-weight: 500;
  text-decoration: none;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.dropdown-item:hover {
  background: #f7fafc;
}

.dropdown-item.logout-btn {
  color: #e53e3e;
}

.dropdown-item.logout-btn:hover {
  background: #fed7d7;
}

.item-icon {
  font-size: 1rem;
}

.dropdown-divider {
  height: 1px;
  background: #e2e8f0;
  margin: 0.25rem 0;
}

.app-main {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

/* Global styles for task components */
:global(.task-card) {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

:global(.task-card:hover) {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

:global(.btn) {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  display: inline-block;
  text-align: center;
}

:global(.btn-primary) {
  background: #5a67d8;
  color: white;
}

:global(.btn-primary:hover) {
  background: #4c51bf;
  transform: translateY(-2px);
}

:global(.btn-secondary) {
  background: #e2e8f0;
  color: #4a5568;
}

:global(.btn-secondary:hover) {
  background: #cbd5e0;
}

/* Responsive Design */
@media (max-width: 768px) {
  .app-header {
    padding: 1rem;
    flex-direction: column;
    gap: 1rem;
  }
  
  .app-nav {
    width: 100%;
    justify-content: space-between;
  }
  
  .nav-links {
    flex-wrap: wrap;
    gap: 0.5rem;
  }
  
  .nav-link {
    padding: 0.4rem 0.8rem;
    font-size: 0.9rem;
  }
  
  .profile-btn {
    padding: 0.4rem 0.8rem;
  }
  
  .profile-text {
    display: none;
  }
  
  .dropdown-menu {
    right: auto;
    left: 0;
    min-width: 180px;
  }
}
</style>
