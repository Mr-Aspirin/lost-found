import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { fetchCurrentUser, loginUser } from '@/api/user'

const TOKEN_KEY = 'lost-found-token'
const USER_KEY = 'lost-found-user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const currentUser = ref(readUser())
  const loading = ref(false)

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => (currentUser.value?.roles || []).includes('ADMIN'))

  function setSession(authPayload) {
    token.value = authPayload.token
    currentUser.value = authPayload.user
    localStorage.setItem(TOKEN_KEY, authPayload.token)
    localStorage.setItem(USER_KEY, JSON.stringify(authPayload.user))
  }

  function updateSession(authPayload) {
    if (!authPayload) {
      return
    }
    setSession(authPayload)
  }

  async function login(credentials) {
    const data = await loginUser(credentials)
    setSession(data)
    return data
  }

  async function refreshProfile() {
    if (!token.value) {
      return null
    }

    loading.value = true
    try {
      const user = await fetchCurrentUser()
      currentUser.value = user
      localStorage.setItem(USER_KEY, JSON.stringify(user))
      return user
    } finally {
      loading.value = false
    }
  }

  function logout() {
    token.value = ''
    currentUser.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return {
    token,
    currentUser,
    loading,
    isLoggedIn,
    isAdmin,
    login,
    logout,
    refreshProfile,
    updateSession
  }
})

function readUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}
