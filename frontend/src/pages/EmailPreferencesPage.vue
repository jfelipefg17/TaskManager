<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { userStore } from '@/lib/userStore'

const router = useRouter()

const email = ref('')
const receiveReminders = ref(true)
const dailySummary = ref(false)

const isSubmitting = ref(false)
const successMessage = ref('')

onMounted(async () => {
  await userStore.fetchCurrentUser()
  if (userStore.state.user) {
    email.value = userStore.state.user.email ?? ''
    receiveReminders.value = !!userStore.state.user.emailPreferences?.receiveReminders
    dailySummary.value = !!userStore.state.user.emailPreferences?.dailySummary
  }
})

const isFormValid = computed(() => {
  return email.value.trim().length > 3 && email.value.includes('@')
})

async function handleSubmit() {
  if (!isFormValid.value || isSubmitting.value) return

  isSubmitting.value = true
  userStore.clearError()

  try {
    await userStore.updateEmailPreferences({
      email: email.value.trim(),
      emailPreferences: {
        receiveReminders: receiveReminders.value,
        dailySummary: dailySummary.value
      }
    })

    successMessage.value = 'Email preferences saved successfully'
  } catch (error) {
    // handled by store
  } finally {
    isSubmitting.value = false
  }
}

function handleCancel() {
  router.back()
}
</script>

<template>
  <section class="email-preferences-page">
    <header class="page-header">
      <div class="header-content">
        <RouterLink to="/tasks/remaining" class="back-link">← Back to Tasks</RouterLink>
        <h1>📧 Email Preferences</h1>
        <p class="subtitle">Configure your email address and notification preferences</p>
      </div>
    </header>

    <main class="page-main">
      <div v-if="userStore.state.loading && !userStore.state.user" class="loading-state">
        <div class="loading-spinner"></div>
        <p>Loading user information...</p>
      </div>

      <div v-else-if="userStore.state.error && !userStore.state.user" class="error-state">
        <p>❌ {{ userStore.state.error }}</p>
        <button @click="userStore.fetchCurrentUser()" class="retry-btn">Try Again</button>
      </div>

      <div v-else class="form-container">
        <div v-if="successMessage" class="success-message">
          <span class="success-icon">✅</span>
          <p>{{ successMessage }}</p>
        </div>

        <form @submit.prevent="handleSubmit" class="prefs-form">
          <h3>Contact</h3>

          <div class="field">
            <label for="email">Email Address <span class="required">*</span></label>
            <input id="email" v-model="email" type="email" placeholder="you@company.com" :disabled="isSubmitting" />
            <div v-if="email && !email.includes('@')" class="field-message error">Please enter a valid email address</div>
          </div>

          <h3>Notifications</h3>

          <div class="field checkbox-field">
            <label class="checkbox-label">
              <input type="checkbox" v-model="receiveReminders" :disabled="isSubmitting" />
              <span>Receive task reminders</span>
            </label>
          </div>

          <div class="field checkbox-field">
            <label class="checkbox-label">
              <input type="checkbox" v-model="dailySummary" :disabled="isSubmitting" />
              <span>Receive daily summary</span>
            </label>
          </div>

          <div v-if="userStore.state.error" class="error-message">
            <span class="error-icon">❌</span>
            <p>{{ userStore.state.error }}</p>
          </div>

          <div class="form-actions">
            <button type="submit" :disabled="!isFormValid || isSubmitting" class="submit-btn">
              <span v-if="isSubmitting" class="loading-spinner-small"></span>
              {{ isSubmitting ? 'Saving...' : 'Save Preferences' }}
            </button>
            <button type="button" @click="handleCancel" :disabled="isSubmitting" class="cancel-btn">Cancel</button>
          </div>
        </form>
      </div>
    </main>
  </section>
</template>

<style scoped>
/* Reuse styles similar to ChangeUsernamePage for a consistent look */
.email-preferences-page { min-height: 100vh; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 2rem; }
.page-header { background: rgba(255,255,255,0.95); backdrop-filter: blur(10px); border-radius: 20px; padding: 2rem; margin-bottom: 2rem; }
.header-content h1 { margin: 0.5rem 0; color: #2c3e50; font-size: 2.5rem; }
.subtitle { color: #636e72; }
.page-main { background: rgba(255,255,255,0.95); border-radius: 20px; padding: 2rem; max-width: 640px; margin: 0 auto; }
.field { display: grid; gap: 0.5rem; margin-bottom: 1rem; }
.field input[type="email"] { padding: 0.75rem; border-radius: 8px; border: 2px solid #ddd; }
.checkbox-field { background: #f8f9fa; padding: 0.75rem; border-radius: 8px; }
.checkbox-label { display: flex; align-items: center; gap: 0.5rem; }
.form-actions { display:flex; gap:1rem; justify-content:flex-end; margin-top:1rem; }
.submit-btn { background: linear-gradient(135deg,#667eea,#764ba2); color:white; border:none; padding:0.75rem 1.2rem; border-radius:8px; }
.cancel-btn { background:#636e72; color:white; border:none; padding:0.75rem 1.2rem; border-radius:8px; }
.success-message { background: linear-gradient(135deg,#00b894,#00a085); color:white; padding:1rem; border-radius:8px; text-align:center; }
.error-message { background:#ffe6e6; color:#d63031; padding:1rem; border-radius:8px; }
.loading-spinner { width:40px; height:40px; border:4px solid #f3f4f6; border-top:4px solid #667eea; border-radius:50%; animation:spin 1s linear infinite; margin:0 auto 1rem; }
@keyframes spin{0%{transform:rotate(0deg);}100%{transform:rotate(360deg);}}
</style>
