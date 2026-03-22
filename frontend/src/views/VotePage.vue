<template>
  <v-app>
    <v-app-bar color="transparent" elevation="0" class="vote-app-bar">
      <v-btn icon @click="goBack" variant="text" color="white">
        <v-icon>mdi-arrow-left</v-icon>
      </v-btn>
      <v-spacer />
      <v-btn icon @click="sharePoll" variant="text" color="white">
        <v-icon>mdi-share-variant</v-icon>
      </v-btn>
    </v-app-bar>

    <v-container class="fill-height vote-page" fluid>
      <v-row align="center" justify="center">
        <v-col cols="12" md="8" lg="6">
          <transition v-if="poll" name="scale-fade" mode="out-in">
            <v-card key="poll" class="poll-card">
              <div class="poll-header">
                <div class="poll-type-badge">
                  <v-icon size="small" class="mr-1">{{ poll.type === 'single' ? 'mdi-radiobox-marked' : 'mdi-checkbox-multiple-marked' }}</v-icon>
                  {{ poll.type === 'single' ? '單選' : '多選' }}
                </div>
                <v-card-title class="text-h4 font-weight-bold text-white pt-2">
                  {{ poll.question }}
                </v-card-title>
              </div>

              <v-alert v-if="timeStatus.isNotStarted || timeStatus.isEnded" type="warning" class="ma-4" variant="elevated">
                <v-icon start>mdi-clock-alert</v-icon>
                {{ timeStatus.isNotStarted ? '投票尚未開始' : '投票已結束' }}
                <span v-if="timeStatus.isNotStarted && poll.timeLimitStart" class="text-body-2 ml-2">
                  （將於 {{ formatTime(poll.timeLimitStart) }} 開始）
                </span>
              </v-alert>

              <PasswordModal 
                v-if="poll.hasPassword && !passwordVerified" 
                :error-message="passwordError"
                :loading="passwordLoading"
                @verify="verifyPassword"
              />

              <v-card-text v-else class="pt-6 px-5 pb-5">
                <div class="live-results mb-6">
                  <div class="d-flex align-center mb-3">
                    <v-icon size="small" class="mr-2">mdi-chart-bar</v-icon>
                    <span class="text-subtitle-1 font-weight-medium">即時票數</span>
                    <v-progress-linear
                      v-if="refreshing"
                      indeterminate
                      color="success"
                      class="ml-2"
                      style="max-width: 60px"
                      height="2"
                    />
                  </div>
                  <v-sheet color="grey-lighten-4" rounded="xl" class="pa-4 result-sheet">
                    <div v-for="(option, index) in poll.options" :key="option.id" class="result-item">
                      <div class="d-flex align-center justify-between mb-1">
                        <div class="text-body-1 font-weight-medium text-truncate flex-grow-1 d-flex align-center">
                          <v-icon size="x-small" :color="optionColors[index % optionColors.length]" class="mr-2">mdi-circle</v-icon>
                          {{ option.text }}
                        </div>
                        <v-chip size="small" :color="optionColors[index % optionColors.length]" variant="flat" class="ml-2 font-weight-bold vote-chip">
                          {{ option.votes }} 票
                        </v-chip>
                      </div>
                      <v-progress-linear
                        :model-value="getPercentage(option.votes)"
                        :color="optionColors[index % optionColors.length]"
                        height="10"
                        rounded
                        class="mb-2 progress-bar"
                      >
                        <template v-slot:default>
                          <span class="progress-text">{{ getPercentage(option.votes) }}%</span>
                        </template>
                      </v-progress-linear>
                    </div>
                    <div class="text-center text-caption text-grey mt-4 pt-4" style="border-top: 1px dashed rgba(0,0,0,0.1)">
                      <v-icon size="x-small" class="mr-1">mdi-vote</v-icon>
                      總投票數：<strong>{{ totalVotes }}</strong>
                    </div>
                  </v-sheet>
                </div>

                <v-divider class="my-5" />

                <div class="vote-options">
                  <div class="text-subtitle-1 font-weight-medium mb-3 d-flex align-center">
                    <v-icon size="small" class="mr-2">mdi-ballot</v-icon>
                    請選擇選項
                  </div>
                  <v-card
                    v-for="(option, index) in poll.options"
                    :key="option.id"
                    :class="['vote-option-card mb-3', { 'selected': selectedOptions.includes(option.id) }]"
                    @click="toggleOption(option.id)"
                    :disabled="hasVoted"
                  >
                    <v-card-text class="d-flex align-center pa-4">
                      <v-checkbox
                        v-model="selectedOptions"
                        :value="option.id"
                        :color="optionColors[index % optionColors.length]"
                        hide-details
                        :disabled="hasVoted"
                        @click.stop
                      />
                      <span class="text-body-1 font-weight-medium">{{ option.text }}</span>
                      <v-spacer />
                      <v-icon :color="optionColors[index % optionColors.length]">
                        {{ selectedOptions.includes(option.id) ? 'mdi-check-circle' : 'mdi-circle-outline' }}
                      </v-icon>
                    </v-card-text>
                  </v-card>
                </div>

                <v-alert v-if="error" type="error" class="mt-4" variant="tonal">{{ error }}</v-alert>

                <v-btn
                  color="success"
                  size="large"
                  block
                  class="mt-6 submit-btn"
                  :disabled="selectedOptions.length === 0 || hasVoted || timeStatus.isNotStarted || timeStatus.isEnded"
                  :loading="submitting"
                  @click="submitVote"
                >
                  <v-icon start>{{ hasVoted ? 'mdi-check-circle' : 'mdi-send' }}</v-icon>
                  {{ hasVoted ? '已投票' : '提交投票' }}
                </v-btn>

                <v-btn
                  v-if="hasVoted"
                  color="primary"
                  size="large"
                  block
                  class="mt-3"
                  @click="viewResults"
                >
                  <v-icon start>mdi-chart-pie</v-icon>
                  查看結果
                </v-btn>
              </v-card-text>
            </v-card>
          </transition>

          <transition v-else-if="loading" name="scale-fade" mode="out-in">
            <v-card key="loading" class="text-center pa-12 loading-card">
              <v-progress-circular indeterminate color="primary" size="64" width="4" />
              <p class="mt-6 text-h6 text-grey">載入投票資料中...</p>
            </v-card>
          </transition>

          <transition v-else name="scale-fade" mode="out-in">
            <v-card key="empty" class="text-center pa-12 empty-card">
              <v-icon size="80" color="grey-lighten-1" class="mb-4">mdi-poll</v-icon>
              <p class="text-h6 mt-4">找不到這個投票</p>
              <v-btn color="primary" class="mt-4" @click="goBack">
                <v-icon start>mdi-arrow-left</v-icon>
                返回
              </v-btn>
            </v-card>
          </transition>
        </v-col>
      </v-row>
    </v-container>

    <v-dialog v-model="showShare" max-width="400">
      <ShareModal v-if="poll" v-model="showShare" :poll="poll" />
    </v-dialog>
  </v-app>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getFingerprint } from '@/utils/fingerprint'
import PasswordModal from '@/components/common/PasswordModal.vue'
import ShareModal from '@/components/common/ShareModal.vue'
import api from '@/services/api'

const route = useRoute()
const router = useRouter()

const poll = ref(null)
const loading = ref(true)
const selectedOptions = ref([])
const submitting = ref(false)
const error = ref('')
const hasVoted = ref(false)
const passwordVerified = ref(false)
const passwordError = ref('')
const passwordLoading = ref(false)
const refreshing = ref(false)
const showShare = ref(false)
let refreshInterval = null

const totalVotes = computed(() => {
  if (!poll.value) return 0
  return poll.value.options.reduce((sum, opt) => sum + (opt.votes || 0), 0)
})

const optionColors = ['#059669', '#3B82F6', '#F59E0B', '#8B5CF6', '#EF4444', '#06B6D4', '#84CC16', '#F97316']

function getPercentage(votes) {
  if (totalVotes.value === 0) return 0
  return Math.round((votes / totalVotes.value) * 100)
}

function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const pad = n => n.toString().padStart(2, '0')
  return `${date.getFullYear()}/${pad(date.getMonth() + 1)}/${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

async function fetchLiveResults() {
  if (!poll.value || hasVoted.value) return
  refreshing.value = true
  try {
    const response = await api.getResults(poll.value.id)
    poll.value.options = response.data.poll.options
  } catch (err) {
    console.error('Failed to fetch live results:', err)
  } finally {
    refreshing.value = false
  }
}

const timeStatus = computed(() => {
  const now = Date.now()
  const startTime = poll.value?.timeLimitStart
  const endTime = poll.value?.timeLimitEnd
  const notStarted = startTime != null && now < startTime
  const ended = endTime != null && now > endTime
  return { isNotStarted: notStarted, isEnded: ended }
})

function toggleOption(optionId) {
  if (hasVoted.value) return
  const index = selectedOptions.value.indexOf(optionId)
  if (index > -1) {
    selectedOptions.value.splice(index, 1)
  } else {
    if (poll.value.type === 'single') {
      selectedOptions.value = [optionId]
    } else {
      selectedOptions.value.push(optionId)
    }
  }
}

function goBack() {
  router.push('/')
}

function sharePoll() {
  showShare.value = true
}

onMounted(async () => {
  try {
    const response = await api.getPoll(route.params.id)
    poll.value = response.data
    
    const fingerprint = await getFingerprint()
    const storedVote = localStorage.getItem(`voted_${poll.value.id}`)
    
    if (storedVote === fingerprint || poll.value.hasVoted) {
      hasVoted.value = true
    }

    if (!poll.value.hasPassword) {
      passwordVerified.value = true
    }

    if (!hasVoted.value) {
      refreshInterval = setInterval(fetchLiveResults, 5000)
    }
  } catch (err) {
    console.error('Failed to load poll:', err)
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})

async function verifyPassword(password) {
  passwordLoading.value = true
  passwordError.value = ''
  try {
    const response = await api.verifyPassword(poll.value.id, password)
    if (response.data.valid) {
      passwordVerified.value = true
    } else {
      passwordError.value = '密碼錯誤'
    }
  } catch (err) {
    passwordError.value = '密碼驗證失敗'
  } finally {
    passwordLoading.value = false
  }
}

async function submitVote() {
  if (selectedOptions.value.length === 0) {
    error.value = '請選擇至少一個選項'
    return
  }

  submitting.value = true
  error.value = ''

  try {
    const fingerprint = await getFingerprint()
    await api.vote(poll.value.id, {
      optionIds: selectedOptions.value,
      fingerprint
    })
    
    localStorage.setItem(`voted_${poll.value.id}`, fingerprint)
    hasVoted.value = true
    
    if (refreshInterval) {
      clearInterval(refreshInterval)
    }
    
    setTimeout(() => {
      router.push(`/poll/${poll.value.id}/result`)
    }, 1000)
  } catch (err) {
    error.value = err.response?.data?.message || '投票失敗'
  } finally {
    submitting.value = false
  }
}

function viewResults() {
  router.push(`/poll/${poll.value.id}/result`)
}
</script>

<style scoped>
.vote-app-bar {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%) !important;
}

.vote-page {
  background: linear-gradient(180deg, #F8FAFC 0%, #E2E8F0 100%);
  min-height: 100vh;
  padding: 88px 24px 24px 24px;
}

.scale-fade-enter-active,
.scale-fade-leave-active {
  transition: all 0.4s ease;
}

.scale-fade-enter-from {
  opacity: 0;
  transform: scale(0.95);
}

.scale-fade-leave-to {
  opacity: 0;
  transform: scale(1.02);
}

.poll-card {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.35);
}

.poll-header {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  padding: 40px 32px;
  text-align: center;
  min-height: 120px;
}

.poll-header .v-card-title {
  font-size: 1.75rem !important;
}

.poll-type-badge {
  display: inline-flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  padding: 6px 16px;
  border-radius: 50px;
  font-size: 0.85rem;
  font-weight: 500;
  backdrop-filter: blur(10px);
}

.poll-header .v-card-title {
  line-height: 1.4;
  word-wrap: break-word;
  overflow-wrap: break-word;
  white-space: normal;
  text-overflow: clip;
}

.result-sheet {
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.result-item {
  transition: transform 0.2s ease;
}

.result-item:hover {
  transform: translateX(4px);
}

.vote-chip {
  min-width: 60px;
  justify-content: center;
}

.progress-bar {
  border-radius: 10px;
}

.progress-text {
  font-size: 0.7rem;
  font-weight: 600;
  color: white;
}

.vote-option-card {
  border-radius: 16px;
  border: 2px solid transparent;
  transition: all 0.25s ease;
  cursor: pointer;
}

.vote-option-card:hover:not(.v-card--disabled) {
  border-color: #059669;
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.vote-option-card.selected {
  border-color: #059669;
  background: rgba(5, 150, 105, 0.05);
}

.submit-btn {
  border-radius: 16px;
  font-weight: bold;
  letter-spacing: 1px;
  height: 56px !important;
}

.loading-card,
.empty-card {
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
</style>
