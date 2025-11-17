<template>
  <div class="team-details-page">
    <div class="container mx-auto px-4 py-8">
      <!-- Team Header -->
      <div class="bg-white rounded-lg shadow-md p-6 mb-6">
        <div class="flex items-center justify-between">
          <div>
            <div class="flex items-center space-x-3">
              <div class="w-12 h-12 bg-blue-500 rounded-lg flex items-center justify-center text-white text-lg font-semibold">
                {{ teamInitials }}
              </div>
              <div>
                <h1 class="text-2xl font-bold text-gray-900">{{ teamDisplayName }}</h1>
                <p class="text-gray-600">@{{ teamName }}</p>
              </div>
            </div>
          </div>
          <div class="flex items-center space-x-3">
            <span :class="getStatusBadgeClass(teamStatus)" class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium">
              {{ teamStatus }}
            </span>
            <span :class="getVisibilityBadgeClass(teamVisibility)" class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium">
              {{ teamVisibility }}
            </span>
          </div>
        </div>
        
        <div v-if="teamDescription" class="mt-4">
          <p class="text-gray-700">{{ teamDescription }}</p>
        </div>
      </div>

      <!-- Navigation Tabs -->
      <div class="bg-white rounded-lg shadow-md mb-6">
        <nav class="flex space-x-8 px-6" aria-label="Tabs">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            @click="activeTab = tab.id"
            :class="[
              'py-4 px-1 border-b-2 font-medium text-sm',
              activeTab === tab.id
                ? 'border-blue-500 text-blue-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            ]"
          >
            {{ tab.name }}
          </button>
        </nav>
      </div>

      <!-- Tab Content -->
      <div class="bg-white rounded-lg shadow-md p-6">
        <!-- Overview Tab -->
        <div v-if="activeTab === 'overview'">
          <h2 class="text-xl font-semibold text-gray-900 mb-4">Team Overview</h2>
          
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div class="text-center">
              <div class="text-2xl font-bold text-blue-600">{{ memberCount }}</div>
              <div class="text-sm text-gray-500">Total Members</div>
            </div>
            <div class="text-center">
              <div class="text-2xl font-bold text-green-600">{{ completedTasks }}</div>
              <div class="text-sm text-gray-500">Completed Tasks</div>
            </div>
            <div class="text-center">
              <div class="text-2xl font-bold text-orange-600">{{ totalTasks }}</div>
              <div class="text-sm text-gray-500">Total Tasks</div>
            </div>
          </div>

          <div v-if="teamCreatedAt" class="text-sm text-gray-500">
            Created {{ formatDate(teamCreatedAt) }}
          </div>
        </div>

        <!-- Members Tab -->
        <div v-else-if="activeTab === 'members'">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-xl font-semibold text-gray-900">Team Members</h2>
            <button
              v-if="canManageTeam"
              class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              <svg class="mr-2 h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"/>
              </svg>
              Invite Member
            </button>
          </div>

          <!-- Loading state -->
          <div v-if="loadingMembers" class="flex justify-center py-8">
            <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          </div>

          <!-- Members list -->
          <div v-else-if="teamMembers.length > 0" class="space-y-4">
            <div
              v-for="member in teamMembers"
              :key="member.id"
              class="bg-gray-50 rounded-lg p-4 hover:bg-gray-100 transition-colors"
            >
              <div class="flex items-center justify-between">
                <div class="flex items-center space-x-3">
                  <!-- Avatar -->
                  <div class="w-10 h-10 bg-gray-400 rounded-full flex items-center justify-center text-white text-sm font-medium">
                    {{ getUserInitials(member.username) }}
                  </div>
                  
                  <!-- Member info -->
                  <div>
                    <div class="flex items-center space-x-2">
                      <h3 class="text-sm font-medium text-gray-900">{{ member.username }}</h3>
                      <span :class="['inline-flex items-center px-2 py-0.5 rounded text-xs font-medium', getRoleBadgeClass(member.role)]">
                        {{ member.role }}
                      </span>
                      <span :class="['inline-flex items-center px-2 py-0.5 rounded text-xs font-medium', getMemberStatusBadgeClass(member.status)]">
                        {{ member.status }}
                      </span>
                    </div>
                    <p class="text-sm text-gray-500">{{ member.email }}</p>
                    <div class="text-xs text-gray-400 mt-1">
                      <span v-if="member.status === 'ACTIVE' && member.lastActive">
                        Last active {{ getRelativeTime(member.lastActive) }}
                      </span>
                      <span v-else-if="member.status === 'INVITED'">
                        Invited {{ getRelativeTime(member.joinedAt) }}
                      </span>
                      <span v-else>
                        Joined {{ getRelativeTime(member.joinedAt) }}
                      </span>
                    </div>
                  </div>
                </div>

                <!-- Actions -->
                <div v-if="canManageTeam && member.role !== 'OWNER'" class="flex items-center space-x-2">
                  <button
                    class="inline-flex items-center px-3 py-1 border border-gray-300 text-xs font-medium rounded text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                  >
                    Edit
                  </button>
                  <button
                    @click="confirmRemoveMember(member)"
                    :disabled="removingMember === member.userId"
                    class="inline-flex items-center px-3 py-1 border border-red-300 text-xs font-medium rounded text-red-700 bg-white hover:bg-red-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    <svg v-if="removingMember === member.userId" class="animate-spin -ml-1 mr-1 h-3 w-3 text-red-700" fill="none" viewBox="0 0 24 24">
                      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    {{ removingMember === member.userId ? 'Removing...' : 'Remove' }}
                  </button>
                </div>
              </div>
            </div>

            <!-- Member stats -->
            <div class="mt-6 grid grid-cols-1 md:grid-cols-4 gap-4 pt-4 border-t border-gray-200">
              <div class="text-center">
                <div class="text-lg font-semibold text-green-600">{{ teamMembers.filter(m => m.status === 'ACTIVE').length }}</div>
                <div class="text-xs text-gray-500">Active Members</div>
              </div>
              <div class="text-center">
                <div class="text-lg font-semibold text-yellow-600">{{ teamMembers.filter(m => m.status === 'INVITED').length }}</div>
                <div class="text-xs text-gray-500">Pending Invites</div>
              </div>
              <div class="text-center">
                <div class="text-lg font-semibold text-purple-600">{{ teamMembers.filter(m => m.role === 'OWNER' || m.role === 'ADMIN').length }}</div>
                <div class="text-xs text-gray-500">Admins</div>
              </div>
              <div class="text-center">
                <div class="text-lg font-semibold text-blue-600">{{ teamMembers.filter(m => m.role === 'MEMBER').length }}</div>
                <div class="text-xs text-gray-500">Members</div>
              </div>
            </div>
          </div>

          <!-- Empty state -->
          <div v-else class="text-center py-8 text-gray-500">
            <svg class="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
              <path d="M34 40h10v-4a6 6 0 00-10.712-3.714M34 40H14m20 0v-4a9.971 9.971 0 00-.712-3.714M14 40H4v-4a6 6 0 0110.713-3.714M14 40v-4c0-1.313.253-2.566.713-3.714m0 0A10.003 10.003 0 0124 26c4.21 0 7.813 2.602 9.288 6.286M30 14a6 6 0 11-12 0 6 6 0 0112 0zm12 6a4 4 0 11-8 0 4 4 0 018 0zm-28 0a4 4 0 11-8 0 4 4 0 018 0z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
            <p class="mt-2">No team members found.</p>
          </div>
        </div>

        <!-- Tasks Tab -->
        <div v-else-if="activeTab === 'tasks'">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-xl font-semibold text-gray-900">Team Tasks</h2>
            <button
              v-if="canCreateTasks"
              class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              Create Task
            </button>
          </div>

          <div class="text-center py-8 text-gray-500">
            <svg class="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
              <path d="M9 12h6m6 0h6m-6 4h6m-6 4h6M9 24h6m6 0h6m-6 4h6m-6 4h6M9 36h6" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <p class="mt-2">Team tasks will be displayed here.</p>
            <p class="text-sm">This feature is coming soon!</p>
          </div>
        </div>

        <!-- Settings Tab -->
        <div v-else-if="activeTab === 'settings'">
          <h2 class="text-xl font-semibold text-gray-900 mb-4">Team Settings</h2>
          
          <div v-if="!canManageTeam" class="text-center py-8 text-gray-500">
            <svg class="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
              <path d="M12 15v10a3 3 0 003 3h18a3 3 0 003-3V15M8 21l4-4m28 4l-4-4" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <p class="mt-2">You don't have permission to manage team settings.</p>
          </div>

          <div v-else class="text-center py-8 text-gray-500">
            <svg class="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
              <path d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <p class="mt-2">Team settings will be displayed here.</p>
            <p class="text-sm">This feature is coming soon!</p>
          </div>
        </div>
      </div>

      <!-- Back to Profile Button -->
      <div class="mt-6">
        <router-link
          to="/profile"
          class="inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
        >
          <svg class="mr-2 h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18"/>
          </svg>
          Back to Profile
        </router-link>
      </div>
    </div>

    <!-- Remove Member Confirmation Modal -->
    <div v-if="showRemoveConfirmation" class="fixed inset-0 z-50 overflow-y-auto">
      <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <!-- Background overlay -->
        <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" @click="cancelRemoveMember"></div>

        <!-- Modal panel -->
        <div class="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
          <div class="sm:flex sm:items-start">
            <div class="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100 sm:mx-0 sm:h-10 sm:w-10">
              <svg class="h-6 w-6 text-red-600" stroke="currentColor" fill="none" viewBox="0 0 48 48">
                <path d="M12 9v3m0 0v12a2 2 0 002 2h8a2 2 0 002-2V12m0 0V9a2 2 0 00-2-2H14a2 2 0 00-2 2m0 0h12m-6 0v-2a2 2 0 00-2-2h-2a2 2 0 00-2 2v2" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
            <div class="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left">
              <h3 class="text-lg leading-6 font-medium text-gray-900">
                Remove Team Member
              </h3>
              <div class="mt-2">
                <p class="text-sm text-gray-500">
                  Are you sure you want to remove <strong>{{ memberToRemove?.username }}</strong> from the team? 
                  This action cannot be undone. The member will lose access to all team resources immediately.
                </p>
              </div>
            </div>
          </div>
          <div class="mt-5 sm:mt-4 sm:flex sm:flex-row-reverse">
            <button
              @click="removeMemberFromTeam"
              :disabled="removingMember !== null"
              class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:ml-3 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <svg v-if="removingMember" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
              {{ removingMember ? 'Removing...' : 'Remove Member' }}
            </button>
            <button
              @click="cancelRemoveMember"
              :disabled="removingMember !== null"
              class="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:mt-0 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { userStore } from '@/lib/userStore'
import { getTeamMembers, removeMember, type TeamMember } from '@/lib/userApi'

const route = useRoute()
const activeTab = ref('overview')

// Team members state
const teamMembers = ref<TeamMember[]>([])
const loadingMembers = ref(false)
const removingMember = ref<string | null>(null)
const showRemoveConfirmation = ref(false)
const memberToRemove = ref<TeamMember | null>(null)

const tabs = [
  { id: 'overview', name: 'Overview' },
  { id: 'members', name: 'Members' },
  { id: 'tasks', name: 'Tasks' },
  { id: 'settings', name: 'Settings' }
]

// Get team data from route params or find in user's teams
const teamId = computed(() => route.params.id as string)
const currentTeam = computed(() => {
  return userStore.state.teams.find(team => team.teamId === teamId.value)
})

// Team properties with fallbacks
const teamName = computed(() => currentTeam.value?.teamName || `team-${teamId.value}`)
const teamDisplayName = computed(() => currentTeam.value?.teamDisplayName || `Team ${teamId.value}`)
const teamDescription = computed(() => 'This is a placeholder description. Team details will be loaded from the backend in a future update.')
const teamStatus = computed(() => 'ACTIVE') // Default since we don't have this info yet
const teamVisibility = computed(() => 'PUBLIC') // Default since we don't have this info yet
const teamCreatedAt = computed(() => currentTeam.value?.joinedAt) // Use joinedAt as a placeholder
const memberCount = computed(() => teamMembers.value.filter(m => m.status === 'ACTIVE').length)
const completedTasks = computed(() => Math.floor(Math.random() * 50) + 10) // Mock data for now
const totalTasks = computed(() => completedTasks.value + Math.floor(Math.random() * 20) + 5) // Mock data for now

// User permissions for this team
const canManageTeam = computed(() => currentTeam.value?.canManageTeam || false)
const canCreateTasks = computed(() => currentTeam.value?.canCreateTasks || false)

const teamInitials = computed(() => {
  const name = teamDisplayName.value
  return name.split(' ')
    .map(word => word.charAt(0))
    .join('')
    .substring(0, 2)
    .toUpperCase()
})

function getStatusBadgeClass(status: string) {
  switch (status) {
    case 'ACTIVE':
      return 'bg-green-100 text-green-800'
    case 'INACTIVE':
      return 'bg-gray-100 text-gray-800'
    case 'ARCHIVED':
      return 'bg-yellow-100 text-yellow-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

function getVisibilityBadgeClass(visibility: string) {
  switch (visibility) {
    case 'PUBLIC':
      return 'bg-blue-100 text-blue-800'
    case 'PRIVATE':
      return 'bg-purple-100 text-purple-800'
    case 'HIDDEN':
      return 'bg-gray-100 text-gray-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

function getRoleBadgeClass(role: string) {
  switch (role) {
    case 'OWNER':
      return 'bg-purple-100 text-purple-800'
    case 'ADMIN':
      return 'bg-blue-100 text-blue-800'
    case 'MEMBER':
      return 'bg-green-100 text-green-800'
    case 'VIEWER':
      return 'bg-gray-100 text-gray-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

function getMemberStatusBadgeClass(status: string) {
  switch (status) {
    case 'ACTIVE':
      return 'bg-green-100 text-green-800'
    case 'INVITED':
      return 'bg-yellow-100 text-yellow-800'
    case 'SUSPENDED':
      return 'bg-red-100 text-red-800'
    case 'INACTIVE':
      return 'bg-gray-100 text-gray-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

function getUserInitials(username: string) {
  return username.substring(0, 2).toUpperCase()
}

function getRelativeTime(dateString: string) {
  try {
    const date = new Date(dateString)
    const now = new Date()
    const diffMs = now.getTime() - date.getTime()
    const diffMins = Math.floor(diffMs / (1000 * 60))
    const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))

    if (diffMins < 60) {
      return `${diffMins}m ago`
    } else if (diffHours < 24) {
      return `${diffHours}h ago`
    } else if (diffDays < 7) {
      return `${diffDays}d ago`
    } else {
      return date.toLocaleDateString()
    }
  } catch {
    return 'Unknown'
  }
}

function formatDate(dateString: string) {
  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    })
  } catch {
    return 'Unknown'
  }
}

async function loadTeamMembers() {
  if (!teamId.value) return
  
  loadingMembers.value = true
  try {
    teamMembers.value = await getTeamMembers(teamId.value)
  } catch (error) {
    console.error('Failed to load team members:', error)
  } finally {
    loadingMembers.value = false
  }
}

function confirmRemoveMember(member: TeamMember) {
  memberToRemove.value = member
  showRemoveConfirmation.value = true
}

async function removeMemberFromTeam() {
  if (!memberToRemove.value || !teamId.value) return
  
  removingMember.value = memberToRemove.value.userId
  try {
    await removeMember(teamId.value, memberToRemove.value.userId)
    
    // Remove member from local state
    teamMembers.value = teamMembers.value.filter(
      member => member.userId !== memberToRemove.value?.userId
    )
    
    // Close confirmation dialog
    showRemoveConfirmation.value = false
    memberToRemove.value = null
  } catch (error) {
    console.error('Failed to remove member:', error)
    alert('Failed to remove member. Please try again.')
  } finally {
    removingMember.value = null
  }
}

function cancelRemoveMember() {
  showRemoveConfirmation.value = false
  memberToRemove.value = null
}

onMounted(async () => {
  // Load user teams if not already loaded
  if (userStore.state.teams.length === 0) {
    await userStore.fetchUserTeams()
  }
  
  // Load team members
  await loadTeamMembers()
})
</script>

<style scoped>
.container {
  max-width: 1024px;
}
</style>