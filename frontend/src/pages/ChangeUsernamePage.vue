<!-- frontend/src/pages/ChangeUsernamePage.vue -->
<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { userStore } from '@/lib/userStore'

const router = useRouter()

// Form state
const newUsername = ref('')
const currentPassword = ref('')
const confirmPassword = ref('')
const showPasswordFields = ref(false)

// Component state
const isSubmitting = ref(false)
const successMessage = ref('')

onMounted(async () => {
  await userStore.fetchCurrentUser()
  if (userStore.state.user) {
    // Initialize with current username as placeholder
    newUsername.value = ''
  }
})

// Computed properties
const currentUsername = computed(() => userStore.state.user?.username ?? '')

const isUsernameValid = computed(() => {
  const username = newUsername.value.trim()
  return username.length >= 3 && username !== currentUsername.value
})

const isFormValid = computed(() => {
  return isUsernameValid.value && 
         (!showPasswordFields.value || 
          (currentPassword.value.length >= 6 && 
           confirmPassword.value === currentPassword.value))
})

const usernameStatusMessage = computed(() => {
  if (!newUsername.value.trim()) return ''
  
  if (newUsername.value.trim().length < 3) {
    return 'Username must be at least 3 characters long'
  }
  
  if (newUsername.value.trim() === currentUsername.value) {
    return 'New username must be different from current username'
  }
  
  if (userStore.state.usernameCheckLoading) {
    return 'Checking availability...'
  }
  
  if (userStore.state.usernameAvailable === true) {
    return 'Username is available ✓'
  }
  
  if (userStore.state.usernameAvailable === false) {
    return 'Username is already taken'
  }
  
  return ''
})

const usernameStatusClass = computed(() => {
  if (!newUsername.value.trim()) return ''
  
  if (newUsername.value.trim().length < 3 || 
      newUsername.value.trim() === currentUsername.value ||
      userStore.state.usernameAvailable === false) {
    return 'error'
  }
  
  if (userStore.state.usernameAvailable === true) {
    return 'success'
  }
  
  return 'pending'
})

// Watch username changes for availability check
watch(newUsername, (newValue) => {
  userStore.clearUsernameCheck()
  successMessage.value = ''
  
  if (newValue.trim().length >= 3 && newValue.trim() !== currentUsername.value) {
    // Debounce the check
    setTimeout(() => {
      if (newUsername.value === newValue) {
        userStore.checkUsername(newValue.trim())
      }
    }, 500)
  }
})

// Methods
async function handleSubmit() {
  if (!isFormValid.value || isSubmitting.value) return
  
  isSubmitting.value = true
  userStore.clearError()
  
  try {
    await userStore.updateUsername({
      newUsername: newUsername.value.trim(),
      currentPassword: showPasswordFields.value ? currentPassword.value : undefined
    })
    
    successMessage.value = `Username successfully changed to "${newUsername.value.trim()}"`
    
    // Reset form
    newUsername.value = ''
    currentPassword.value = ''
    confirmPassword.value = ''
    showPasswordFields.value = false
    
    // Redirect after a delay
    setTimeout(() => {
      router.push('/tasks/remaining')
    }, 2000)
    
  } catch (error) {
    // Error is handled by the store
  } finally {
    isSubmitting.value = false
  }
}

function togglePasswordFields() {
  showPasswordFields.value = !showPasswordFields.value
  if (!showPasswordFields.value) {
    currentPassword.value = ''
    confirmPassword.value = ''
  }
}

function handleCancel() {
  router.back()
}
</script>

<template>
  <section class="change-username-page">
    <header class="page-header">
      <div class="header-content">
        <RouterLink to="/tasks/remaining" class="back-link">← Back to Tasks</RouterLink>
        <h1>🔧 Change Username</h1>
        <p class="subtitle">Update your username for your account</p>
      </div>
    </header>

    <main class="page-main">
      <!-- Loading State -->
      <div v-if="userStore.state.loading && !userStore.state.user" class="loading-state">
        <div class="loading-spinner"></div>
        <p>Loading user information...</p>
      </div>

      <!-- Error State -->
      <div v-else-if="userStore.state.error && !userStore.state.user" class="error-state">
        <p>❌ {{ userStore.state.error }}</p>
        <button @click="userStore.fetchCurrentUser()" class="retry-btn">Try Again</button>
      </div>

      <!-- Main Form -->
      <div v-else class="form-container">
        <!-- Success Message -->
        <div v-if="successMessage" class="success-message">
          <span class="success-icon">✅</span>
          <p>{{ successMessage }}</p>
          <small>Redirecting to tasks...</small>
        </div>

        <!-- Current User Info -->
        <div v-if="userStore.state.user" class="current-info">
          <h3>Current Information</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>Current Username</label>
              <span class="current-value">{{ currentUsername }}</span>
            </div>
            <div class="info-item">
              <label>Email</label>
              <span class="current-value">{{ userStore.state.user.email }}</span>
            </div>
          </div>
        </div>

        <!-- Change Username Form -->
        <form @submit.prevent="handleSubmit" class="username-form">
          <h3>Change Username</h3>
          
          <!-- New Username Field -->
          <div class="field">
            <label for="newUsername">New Username <span class="required">*</span></label>
            <input
              id="newUsername"
              v-model="newUsername"
              type="text"
              placeholder="Enter new username"
              :disabled="isSubmitting"
              class="username-input"
              autocomplete="username"
            />
            <div v-if="usernameStatusMessage" class="field-message" :class="usernameStatusClass">
              {{ usernameStatusMessage }}
            </div>
          </div>

          <!-- Password Security Toggle -->
          <div class="security-section">
            <label class="checkbox-label">
              <input
                type="checkbox"
                v-model="showPasswordFields"
                :disabled="isSubmitting"
              />
              <span>Require password confirmation for additional security</span>
            </label>
          </div>

          <!-- Password Fields (conditional) -->
          <div v-if="showPasswordFields" class="password-fields">
            <div class="field">
              <label for="currentPassword">Current Password <span class="required">*</span></label>
              <input
                id="currentPassword"
                v-model="currentPassword"
                type="password"
                placeholder="Enter current password"
                :disabled="isSubmitting"
                autocomplete="current-password"
              />
            </div>

            <div class="field">
              <label for="confirmPassword">Confirm Password <span class="required">*</span></label>
              <input
                id="confirmPassword"
                v-model="confirmPassword"
                type="password"
                placeholder="Re-enter current password"
                :disabled="isSubmitting"
                autocomplete="current-password"
              />
              <div v-if="confirmPassword && confirmPassword !== currentPassword" class="field-message error">
                Passwords do not match
              </div>
            </div>
          </div>

          <!-- Global Error -->
          <div v-if="userStore.state.error" class="error-message">
            <span class="error-icon">❌</span>
            <p>{{ userStore.state.error }}</p>
          </div>

          <!-- Form Actions -->
          <div class="form-actions">
            <button
              type="submit"
              :disabled="!isFormValid || isSubmitting"
              class="submit-btn"
            >
              <span v-if="isSubmitting" class="loading-spinner-small"></span>
              {{ isSubmitting ? 'Changing Username...' : 'Change Username' }}
            </button>
            
            <button
              type="button"
              @click="handleCancel"
              :disabled="isSubmitting"
              class="cancel-btn"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </main>
  </section>
</template>

<style scoped>
.change-username-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  margin: 0.5rem 0;
  color: #2c3e50;
  font-size: 2.5rem;
  font-weight: 700;
}

.subtitle {
  color: #636e72;
  font-size: 1.1rem;
  margin: 0;
}

.back-link {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.back-link:hover {
  color: #5a6fd8;
}

.page-main {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 600px;
  margin: 0 auto;
}

.loading-state, .error-state {
  text-align: center;
  padding: 3rem;
  color: #636e72;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f4f6;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

.loading-spinner-small {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  display: inline-block;
  margin-right: 0.5rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.retry-btn {
  padding: 0.5rem 1rem;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  margin-top: 1rem;
}

.form-container {
  display: grid;
  gap: 2rem;
}

.success-message {
  background: linear-gradient(135deg, #00b894, #00a085);
  color: white;
  padding: 1.5rem;
  border-radius: 12px;
  text-align: center;
}

.success-icon {
  font-size: 2rem;
  display: block;
  margin-bottom: 0.5rem;
}

.current-info {
  background: #f8f9fa;
  padding: 1.5rem;
  border-radius: 12px;
  border: 1px solid #e9ecef;
}

.current-info h3 {
  margin: 0 0 1rem 0;
  color: #2c3e50;
}

.info-grid {
  display: grid;
  gap: 1rem;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-item label {
  font-weight: 500;
  color: #636e72;
}

.current-value {
  font-weight: 600;
  color: #2c3e50;
  background: white;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  border: 1px solid #ddd;
}

.username-form {
  display: grid;
  gap: 1.5rem;
}

.username-form h3 {
  margin: 0;
  color: #2c3e50;
}

.field {
  display: grid;
  gap: 0.5rem;
}

.field label {
  font-weight: 500;
  color: #2c3e50;
}

.required {
  color: #e74c3c;
}

.username-input,
input[type="password"] {
  padding: 0.75rem;
  border: 2px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
}

.username-input:focus,
input[type="password"]:focus {
  outline: none;
  border-color: #667eea;
}

.field-message {
  font-size: 0.875rem;
  padding: 0.25rem 0;
}

.field-message.error {
  color: #e74c3c;
}

.field-message.success {
  color: #00b894;
}

.field-message.pending {
  color: #fdcb6e;
}

.security-section {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  font-size: 0.9rem;
  color: #636e72;
}

.password-fields {
  display: grid;
  gap: 1rem;
  padding: 1rem;
  background: #fff3cd;
  border-radius: 8px;
  border: 1px solid #ffeaa7;
}

.error-message {
  background: #ffe6e6;
  color: #d63031;
  padding: 1rem;
  border-radius: 8px;
  border: 1px solid #ff7675;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.submit-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: transform 0.2s ease;
  display: flex;
  align-items: center;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.cancel-btn {
  background: #636e72;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.cancel-btn:hover:not(:disabled) {
  background: #2d3436;
}

.cancel-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .change-username-page {
    padding: 1rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.25rem;
  }
}
</style>