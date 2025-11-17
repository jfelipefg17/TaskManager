// frontend/src/lib/userStore.ts
import { reactive } from 'vue'
import { getCurrentUser, changeUsername, checkUsernameAvailability, updateEmailPreferences as apiUpdateEmailPreferences, getUserTeams, type User, type ChangeUsernamePayload, type UpdateEmailPreferencesPayload, type TeamMembership } from './userApi'

interface UserState {
  user: User | null
  loading: boolean
  error: string
  usernameCheckLoading: boolean
  usernameAvailable: boolean | null
  teams: TeamMembership[]
  teamsLoading: boolean
}

const state = reactive<UserState>({
  user: null,
  loading: false,
  error: '',
  usernameCheckLoading: false,
  usernameAvailable: null,
  teams: [],
  teamsLoading: false
})

async function fetchCurrentUser() {
  state.loading = true
  state.error = ''
  
  try {
    state.user = await getCurrentUser()
  } catch (error: any) {
    state.error = error?.message ?? 'Failed to load user information'
  } finally {
    state.loading = false
  }
}

async function updateUsername(payload: ChangeUsernamePayload) {
  state.loading = true
  state.error = ''
  
  try {
    state.user = await changeUsername(payload)
    return state.user
  } catch (error: any) {
    state.error = error?.message ?? 'Failed to change username'
    throw error
  } finally {
    state.loading = false
  }
}

async function updateEmailPreferences(payload: UpdateEmailPreferencesPayload): Promise<User | null> {
  state.loading = true
  state.error = ''

  try {
    state.user = await apiUpdateEmailPreferences(payload)
    return state.user
  } catch (error: any) {
    state.error = error?.message ?? 'Failed to update email preferences'
    throw error
  } finally {
    state.loading = false
  }
}

async function checkUsername(username: string) {
  if (!username || username.trim().length < 3) {
    state.usernameAvailable = null
    return
  }
  
  state.usernameCheckLoading = true
  
  try {
    state.usernameAvailable = await checkUsernameAvailability(username.trim())
  } catch (error) {
    state.usernameAvailable = null
  } finally {
    state.usernameCheckLoading = false
  }
}

function clearUsernameCheck() {
  state.usernameAvailable = null
  state.usernameCheckLoading = false
}

function clearError() {
  state.error = ''
}

async function fetchUserTeams() {
  state.teamsLoading = true
  state.error = ''
  
  try {
    state.teams = await getUserTeams()
  } catch (error: any) {
    state.error = error?.message ?? 'Failed to load teams'
  } finally {
    state.teamsLoading = false
  }
}

export const userStore = {
  state,
  fetchCurrentUser,
  updateUsername,
  checkUsername,
  clearUsernameCheck,
  clearError,
  updateEmailPreferences,
  fetchUserTeams
}