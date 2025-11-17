<template>
  <div class="profile-page">
    <div class="container mx-auto px-4 py-8">
      <!-- Profile Header -->
      <div class="bg-white rounded-lg shadow-md p-6 mb-6">
        <div class="flex items-center space-x-4">
          <div class="w-16 h-16 bg-blue-500 rounded-full flex items-center justify-center text-white text-xl font-semibold">
            {{ userInitials }}
          </div>
          <div>
            <h1 class="text-2xl font-bold text-gray-900">{{ userStore.state.user?.username }}</h1>
            <p class="text-gray-600">{{ userStore.state.user?.email }}</p>
          </div>
        </div>
      </div>

      <!-- Profile Actions -->
      <div class="bg-white rounded-lg shadow-md p-6 mb-6">
        <h2 class="text-xl font-semibold text-gray-900 mb-4">Profile Settings</h2>
        <div class="flex flex-wrap gap-4">
          <router-link 
            to="/profile/change-username"
            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
          >
            Change Username
          </router-link>
          <router-link 
            to="/profile/email-preferences"
            class="inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
          >
            Email Preferences
          </router-link>
        </div>
      </div>

      <!-- Teams Section -->
      <div class="bg-white rounded-lg shadow-md p-6">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-semibold text-gray-900">My Teams</h2>
          <button 
            @click="refreshTeams"
            :disabled="userStore.state.teamsLoading"
            class="inline-flex items-center px-3 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50"
          >
            <svg v-if="userStore.state.teamsLoading" class="animate-spin -ml-1 mr-2 h-4 w-4 text-gray-500" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ userStore.state.teamsLoading ? 'Loading...' : 'Refresh' }}
          </button>
        </div>

        <div v-if="userStore.state.error" class="mb-4 p-4 bg-red-50 border-l-4 border-red-400">
          <div class="flex">
            <div class="ml-3">
              <p class="text-sm text-red-700">{{ userStore.state.error }}</p>
            </div>
          </div>
        </div>

        <div v-if="userStore.state.teamsLoading && userStore.state.teams.length === 0" class="text-center py-8">
          <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          <p class="mt-2 text-gray-600">Loading teams...</p>
        </div>

        <div v-else-if="userStore.state.teams.length === 0" class="text-center py-8">
          <svg class="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
            <path d="M34 40h10v-4a6 6 0 00-10.712-3.714M34 40H14m20 0v-4a9.971 9.971 0 00-.712-3.714M14 40H4v-4a6 6 0 0110.713-3.714M14 40v-4c0-1.313.253-2.566.713-3.714m0 0A10.003 10.003 0 0124 26c4.21 0 7.813 2.602 9.288 6.286M30 14a6 6 0 11-12 0 6 6 0 0112 0zm12 6a4 4 0 11-8 0 4 4 0 018 0zm-28 0a4 4 0 11-8 0 4 4 0 018 0z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <h3 class="mt-2 text-sm font-medium text-gray-900">No teams</h3>
          <p class="mt-1 text-sm text-gray-500">You're not a member of any teams yet.</p>
        </div>

        <div v-else class="space-y-4">
          <div 
            v-for="team in userStore.state.teams" 
            :key="team.id"
            class="border border-gray-200 rounded-lg p-4 hover:bg-gray-50 transition-colors"
          >
            <div class="flex items-start justify-between">
              <div class="flex-1">
                <div class="flex items-center space-x-3">
                  <h3 class="text-lg font-medium text-gray-900">{{ team.teamDisplayName }}</h3>
                  <span :class="getRoleBadgeClass(team.role)" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium">
                    {{ team.role }}
                  </span>
                  <span :class="getStatusBadgeClass(team.status)" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium">
                    {{ team.status }}
                  </span>
                </div>
                <p class="text-sm text-gray-600 mt-1">@{{ team.teamName }}</p>
                <p class="text-sm text-gray-500 mt-1">Joined {{ formatJoinDate(team.joinedAt) }}</p>
                
                <!-- Permissions -->
                <div class="mt-3">
                  <h4 class="text-sm font-medium text-gray-700 mb-2">Permissions:</h4>
                  <div class="flex flex-wrap gap-2">
                    <span v-if="team.canManageTeam" class="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-green-100 text-green-800">
                      Manage Team
                    </span>
                    <span v-if="team.canInvite" class="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-blue-100 text-blue-800">
                      Invite Members
                    </span>
                    <span v-if="team.canCreateTasks" class="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-purple-100 text-purple-800">
                      Create Tasks
                    </span>
                    <span v-if="team.canAssignTasks" class="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-yellow-100 text-yellow-800">
                      Assign Tasks
                    </span>
                    <span v-if="team.canViewAllTasks" class="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-gray-100 text-gray-800">
                      View All Tasks
                    </span>
                  </div>
                </div>
              </div>
              
              <div class="flex space-x-2">
                <button
                  @click="viewTeam(team.teamId)"
                  class="inline-flex items-center px-3 py-1 border border-gray-300 text-xs font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                >
                  View Team
                </button>
                <button
                  v-if="team.role !== 'OWNER'"
                  @click="leaveTeam(team)"
                  class="inline-flex items-center px-3 py-1 border border-red-300 text-xs font-medium rounded-md text-red-700 bg-white hover:bg-red-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500"
                >
                  Leave
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { userStore } from '@/lib/userStore'
import type { TeamMembership } from '@/lib/userApi'

const router = useRouter()

const userInitials = computed(() => {
  const username = userStore.state.user?.username
  if (!username) return '?'
  return username.substring(0, 2).toUpperCase()
})

function getRoleBadgeClass(role: string) {
  switch (role) {
    case 'OWNER':
      return 'bg-red-100 text-red-800'
    case 'ADMIN':
      return 'bg-orange-100 text-orange-800'
    case 'MEMBER':
      return 'bg-green-100 text-green-800'
    case 'VIEWER':
      return 'bg-gray-100 text-gray-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

function getStatusBadgeClass(status: string) {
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

function formatJoinDate(dateString: string) {
  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    })
  } catch {
    return 'Unknown'
  }
}

function viewTeam(teamId: string) {
  router.push(`/teams/${teamId}`)
}

function leaveTeam(team: TeamMembership) {
  if (confirm(`Are you sure you want to leave "${team.teamDisplayName}"?`)) {
    // TODO: Implement leave team functionality
    console.log('Leaving team:', team.teamName)
  }
}

async function refreshTeams() {
  await userStore.fetchUserTeams()
}

onMounted(async () => {
  // Load user data if not already loaded
  if (!userStore.state.user) {
    await userStore.fetchCurrentUser()
  }
  
  // Load teams
  await userStore.fetchUserTeams()
})
</script>

<style scoped>
.container {
  max-width: 1024px;
}
</style>