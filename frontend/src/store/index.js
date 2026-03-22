import { createStore } from 'vuex'

export default createStore({
  state: {
    polls: [],
    currentPoll: null,
    results: null,
    token: localStorage.getItem('token') || null,
    admin: JSON.parse(localStorage.getItem('admin') || 'null')
  },
  mutations: {
    setPolls(state, polls) {
      state.polls = polls
    },
    setCurrentPoll(state, poll) {
      state.currentPoll = poll
    },
    setResults(state, results) {
      state.results = results
    },
    setToken(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
        localStorage.removeItem('admin')
        state.admin = null
      }
    },
    setAdmin(state, admin) {
      state.admin = admin
      if (admin) {
        localStorage.setItem('admin', JSON.stringify(admin))
      }
    },
    addPoll(state, poll) {
      state.polls.unshift(poll)
    },
    updatePoll(state, updatedPoll) {
      const index = state.polls.findIndex(p => p.id === updatedPoll.id)
      if (index !== -1) {
        state.polls[index] = updatedPoll
      }
    },
    removePoll(state, pollId) {
      state.polls = state.polls.filter(p => p.id !== pollId)
    }
  },
  actions: {
    async fetchPolls({ commit }) {
      const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/polls`)
      const data = await response.json()
      commit('setPolls', data)
    },
    async fetchPoll({ commit }, id) {
      const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/polls/${id}`)
      const data = await response.json()
      commit('setCurrentPoll', data)
      return data
    },
    async fetchResults({ commit }, id) {
      const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/polls/${id}/results`)
      const data = await response.json()
      commit('setResults', data)
      return data
    }
  },
  getters: {
    isAuthenticated: state => !!state.token
  }
})
