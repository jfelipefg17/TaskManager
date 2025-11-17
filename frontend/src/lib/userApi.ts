// frontend/src/lib/userApi.ts
export interface EmailPreferences {
  receiveReminders: boolean
  dailySummary: boolean
}

export interface TeamMembership {
  id: string
  teamId: string
  teamName: string
  teamDisplayName: string
  role: 'OWNER' | 'ADMIN' | 'MEMBER' | 'VIEWER'
  status: 'ACTIVE' | 'INVITED' | 'SUSPENDED' | 'INACTIVE'
  joinedAt: string
  canInvite: boolean
  canManageTeam: boolean
  canCreateTasks: boolean
  canAssignTasks: boolean
  canViewAllTasks: boolean
}

export interface TeamMember {
  id: string
  userId: string
  username: string
  email: string
  role: 'OWNER' | 'ADMIN' | 'MEMBER' | 'VIEWER'
  status: 'ACTIVE' | 'INVITED' | 'SUSPENDED' | 'INACTIVE'
  joinedAt: string
  lastActive?: string
  avatarUrl?: string
}

export interface User {
  id: string
  username: string
  email: string
  emailPreferences?: EmailPreferences
  teams?: TeamMembership[]
}

export interface ChangeUsernamePayload {
  newUsername: string
  currentPassword?: string
}

// Mock API - replace with actual API calls
const mockUser: User = {
  id: '1',
  username: 'johndoe',
  email: 'john.doe@example.com',
  emailPreferences: {
    receiveReminders: true,
    dailySummary: false
  },
  teams: [
    {
      id: '1',
      teamId: 'team-1',
      teamName: 'development-team',
      teamDisplayName: 'Development Team',
      role: 'ADMIN',
      status: 'ACTIVE',
      joinedAt: '2024-01-15T10:30:00Z',
      canInvite: true,
      canManageTeam: true,
      canCreateTasks: true,
      canAssignTasks: true,
      canViewAllTasks: true
    },
    {
      id: '2',
      teamId: 'team-2',
      teamName: 'design-team',
      teamDisplayName: 'UI/UX Design Team',
      role: 'MEMBER',
      status: 'ACTIVE',
      joinedAt: '2024-02-03T14:15:00Z',
      canInvite: false,
      canManageTeam: false,
      canCreateTasks: true,
      canAssignTasks: false,
      canViewAllTasks: true
    },
    {
      id: '3',
      teamId: 'team-3',
      teamName: 'project-alpha',
      teamDisplayName: 'Project Alpha',
      role: 'OWNER',
      status: 'ACTIVE',
      joinedAt: '2024-01-01T09:00:00Z',
      canInvite: true,
      canManageTeam: true,
      canCreateTasks: true,
      canAssignTasks: true,
      canViewAllTasks: true
    }
  ]
}

// Mock team members data - based on DataInitializer.java
const mockTeamMembers: { [teamId: string]: TeamMember[] } = {
  'team-1': [ // Development Team
    {
      id: 'tm-1',
      userId: 'user-admin',
      username: 'admin',
      email: 'admin@example.com',
      role: 'OWNER',
      status: 'ACTIVE',
      joinedAt: '2024-01-01T08:00:00Z',
      lastActive: '2024-11-06T15:30:00Z'
    },
    {
      id: 'tm-2',
      userId: 'user-alice',
      username: 'alice',
      email: 'alice@example.com',
      role: 'ADMIN',
      status: 'ACTIVE',
      joinedAt: '2024-01-15T10:30:00Z',
      lastActive: '2024-11-06T14:20:00Z'
    },
    {
      id: 'tm-3',
      userId: 'user-bob',
      username: 'bob',
      email: 'bob@example.com',
      role: 'MEMBER',
      status: 'ACTIVE',
      joinedAt: '2024-02-01T09:15:00Z',
      lastActive: '2024-11-06T16:45:00Z'
    },
    {
      id: 'tm-4',
      userId: 'user-charlie',
      username: 'charlie',
      email: 'charlie@example.com',
      role: 'MEMBER',
      status: 'ACTIVE',
      joinedAt: '2024-02-15T11:00:00Z',
      lastActive: '2024-11-05T18:30:00Z'
    },
    {
      id: 'tm-5',
      userId: 'user-eve',
      username: 'eve',
      email: 'eve@example.com',
      role: 'MEMBER',
      status: 'INVITED',
      joinedAt: '2024-11-01T12:00:00Z'
    }
  ],
  'team-2': [ // Design Team (UI/UX Design Team)
    {
      id: 'tm-6',
      userId: 'user-bob',
      username: 'bob',
      email: 'bob@example.com',
      role: 'OWNER',
      status: 'ACTIVE',
      joinedAt: '2024-01-20T09:00:00Z',
      lastActive: '2024-11-06T16:45:00Z'
    },
    {
      id: 'tm-7',
      userId: 'user-diana',
      username: 'diana',
      email: 'diana@example.com',
      role: 'ADMIN',
      status: 'ACTIVE',
      joinedAt: '2024-02-03T14:15:00Z',
      lastActive: '2024-11-06T13:20:00Z'
    },
    {
      id: 'tm-8',
      userId: 'user-eve',
      username: 'eve',
      email: 'eve@example.com',
      role: 'MEMBER',
      status: 'ACTIVE',
      joinedAt: '2024-02-10T10:30:00Z',
      lastActive: '2024-11-06T12:15:00Z'
    },
    {
      id: 'tm-9',
      userId: 'user-charlie',
      username: 'charlie',
      email: 'charlie@example.com',
      role: 'MEMBER',
      status: 'INVITED',
      joinedAt: '2024-11-02T14:00:00Z'
    }
  ],
  'team-3': [ // Project Alpha
    {
      id: 'tm-10',
      userId: 'user-johndoe',
      username: 'johndoe',
      email: 'john.doe@example.com',
      role: 'OWNER',
      status: 'ACTIVE',
      joinedAt: '2024-01-01T09:00:00Z',
      lastActive: '2024-11-06T17:00:00Z'
    }
  ]
}

export async function getCurrentUser(): Promise<User> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 500))
  
  // In a real app, this would be an HTTP request
  return mockUser
}

export async function changeUsername(payload: ChangeUsernamePayload): Promise<User> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 1000))
  
  // Simulate validation
  if (!payload.newUsername || payload.newUsername.trim().length < 3) {
    throw new Error('Username must be at least 3 characters long')
  }
  
  if (payload.newUsername === mockUser.username) {
    throw new Error('New username must be different from current username')
  }
  
  // Simulate username taken check
  if (payload.newUsername.toLowerCase() === 'admin' || payload.newUsername.toLowerCase() === 'test') {
    throw new Error('Username is already taken')
  }
  
  // Update mock user
  mockUser.username = payload.newUsername.trim()
  
  return { ...mockUser }
}

export interface UpdateEmailPreferencesPayload {
  email?: string
  emailPreferences?: EmailPreferences
}

export async function updateEmailPreferences(payload: UpdateEmailPreferencesPayload): Promise<User> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 800))

  if (payload.email && !payload.email.includes('@')) {
    throw new Error('Invalid email address')
  }

  if (payload.email) {
    mockUser.email = payload.email
  }

  if (payload.emailPreferences) {
    mockUser.emailPreferences = { ...mockUser.emailPreferences, ...payload.emailPreferences }
  }

  return { ...mockUser }
}

export async function checkUsernameAvailability(username: string): Promise<boolean> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 300))
  
  // Simulate unavailable usernames
  const unavailableUsernames = ['admin', 'test', 'user', 'root', 'administrator']
  return !unavailableUsernames.includes(username.toLowerCase())
}

export async function getUserTeams(): Promise<TeamMembership[]> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 400))
  
  return mockUser.teams || []
}

export async function getTeamMembers(teamId: string): Promise<TeamMember[]> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 500))
  
  return mockTeamMembers[teamId] || []
}

export async function removeMember(teamId: string, userId: string): Promise<void> {
  // Simulate API delay
  await new Promise(resolve => setTimeout(resolve, 800))
  
  // Remove member from mock data
  const members = mockTeamMembers[teamId]
  if (members) {
    const index = members.findIndex(member => member.userId === userId)
    if (index > -1) {
      members.splice(index, 1)
    }
  }
  
  // In a real app, this would be an HTTP DELETE request to the backend
  // Example: return fetch(`/api/memberships/teams/${teamId}/members/${userId}`, { method: 'DELETE' })
}