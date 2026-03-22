<template>
  <v-app class="admin-dashboard">
    <v-app-bar class="app-bar" elevation="0">
      <v-app-bar-title class="font-weight-bold text-white">
        <v-icon start class="mr-1" color="white">mdi-poll</v-icon>
        投票管理系統
      </v-app-bar-title>
      <v-spacer />
      <span class="text-white font-weight-medium mr-4">
        <v-icon size="small" class="mr-1">mdi-account-circle</v-icon>
        {{ store.state.admin?.username }}
      </span>
      <v-btn @click="showSettings = true" variant="text" color="white" class="mr-2">
        <v-icon start>mdi-cog</v-icon>
        設定
      </v-btn>
      <v-btn @click="handleLogout" variant="text" color="white">
        <v-icon start>mdi-logout</v-icon>
        登出
      </v-btn>
    </v-app-bar>

    <v-main class="main-content">
      <v-container>
        <v-row class="mb-6 stats-row">
          <v-col cols="12" sm="4">
            <v-card class="stat-card stat-polls h-100" rounded="xl" elevation="0">
              <v-card-text class="d-flex align-center pa-5">
                <div class="stat-icon-wrapper polls-icon">
                  <v-icon size="32" color="white">mdi-poll</v-icon>
                </div>
                <div class="ml-4">
                  <div class="text-h3 font-weight-bold stat-number">{{ polls.length }}</div>
                  <div class="text-body-2 text-grey">總投票數</div>
                </div>
              </v-card-text>
            </v-card>
          </v-col>
          <v-col cols="12" sm="4">
            <v-card class="stat-card stat-votes h-100" rounded="xl" elevation="0">
              <v-card-text class="d-flex align-center pa-5">
                <div class="stat-icon-wrapper votes-icon">
                  <v-icon size="32" color="white">mdi-vote</v-icon>
                </div>
                <div class="ml-4">
                  <div class="text-h3 font-weight-bold stat-number">{{ totalVotes }}</div>
                  <div class="text-body-2 text-grey">總投票次數</div>
                </div>
              </v-card-text>
            </v-card>
          </v-col>
          <v-col cols="12" sm="4">
            <v-card class="stat-card stat-active h-100" rounded="xl" elevation="0">
              <v-card-text class="d-flex align-center pa-5">
                <div class="stat-icon-wrapper active-icon">
                  <v-icon size="32" color="white">mdi-clock-check</v-icon>
                </div>
                <div class="ml-4">
                  <div class="text-h3 font-weight-bold stat-number">{{ activePolls }}</div>
                  <div class="text-body-2 text-grey">進行中</div>
                </div>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>

        <v-row class="mb-4 align-center">
          <v-col>
            <span class="text-h5 font-weight-bold">投票列表</span>
          </v-col>
          <v-col class="text-right">
            <v-btn color="success" size="large" @click="showEditor = true" rounded="xl" class="px-6 create-btn">
              <v-icon start>mdi-plus</v-icon>
              新建投票
            </v-btn>
          </v-col>
        </v-row>

        <v-tabs v-model="tab" color="success" class="mb-6" rounded="lg">
          <v-tab value="all" rounded="lg">
            <v-icon start size="small">mdi-format-list-bulleted</v-icon>
            所有投票
          </v-tab>
          <v-tab value="mine" rounded="lg">
            <v-icon start size="small">mdi-account</v-icon>
            本人建立
          </v-tab>
          <v-tab value="unlimited" rounded="lg">
            <v-icon start size="small">mdi-infinity</v-icon>
            無期限
          </v-tab>
          <v-tab value="notstarted" rounded="lg">
            <v-icon start size="small">mdi-clock-plus</v-icon>
            有限期(未開始)
          </v-tab>
          <v-tab value="active" rounded="lg">
            <v-icon start size="small">mdi-clock-check</v-icon>
            有限期(進行中)
          </v-tab>
          <v-tab value="expired" rounded="lg">
            <v-icon start size="small">mdi-clock-alert</v-icon>
            有限期(已到期)
          </v-tab>
        </v-tabs>

        <template v-if="filteredPolls.length > 0">
          <v-row>
            <v-col v-for="poll in filteredPolls" :key="poll.id" cols="12" md="6" lg="4">
              <PollList 
                :poll="poll" 
                @edit="editPoll" 
                @delete="deletePoll"
                @share="sharePoll"
                @view-results="viewResults"
              />
            </v-col>
          </v-row>
        </template>
        <v-card v-else class="text-center pa-12 empty-state" rounded="xl" elevation="0">
          <div class="empty-icon-wrapper mb-4">
            <v-icon size="80" color="grey-lighten-1">mdi-poll-outline</v-icon>
          </div>
          <h3 class="text-h5 text-grey mb-2">尚無投票</h3>
          <p class="text-grey mb-6">點擊上方「新建投票」建立第一個投票</p>
          <v-btn color="success" size="large" @click="showEditor = true" rounded="xl">
            <v-icon start>mdi-plus</v-icon>
            新建投票
          </v-btn>
        </v-card>

        <PollEditor 
          v-model="showEditor" 
          :poll="editingPoll"
          @save="savePoll"
          @close="closeEditor"
        />

        <v-dialog v-model="showShare" max-width="400">
          <ShareModal 
            v-if="sharingPoll"
            v-model="showShare" 
            :poll="sharingPoll"
          />
        </v-dialog>

        <AdminSettings 
          v-model="showSettings"
        />
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import PollList from '@/components/admin/PollList.vue'
import PollEditor from '@/components/admin/PollEditor.vue'
import ShareModal from '@/components/common/ShareModal.vue'
import AdminSettings from '@/components/admin/AdminSettings.vue'
import api from '@/services/api'

const store = useStore()
const router = useRouter()

const tab = ref('all')
const showEditor = ref(false)
const showShare = ref(false)
const showSettings = ref(false)
const editingPoll = ref(null)
const sharingPoll = ref(null)

const polls = computed(() => store.state.polls)

const totalVotes = computed(() => {
  return polls.value.reduce((sum, poll) => {
    return sum + poll.options.reduce((optSum, opt) => optSum + (opt.votes || 0), 0)
  }, 0)
})

const activePolls = computed(() => {
  const now = Date.now()
  return polls.value.filter(poll => {
    const start = poll.timeLimitStart
    const end = poll.timeLimitEnd
    return (!start || now >= start) && (!end || now <= end)
  }).length
})

const filteredPolls = computed(() => {
  const now = Date.now()

  let filtered = []
  switch (tab.value) {
    case 'mine':
      filtered = polls.value.filter(poll => poll.createdBy === store.state.admin?.username)
      break
    case 'unlimited':
      filtered = polls.value.filter(poll => !poll.timeLimitEnd)
      break
    case 'notstarted':
      filtered = polls.value.filter(poll => {
        const start = poll.timeLimitStart
        return start && now < start
      })
      break
    case 'active':
      filtered = polls.value.filter(poll => {
        const start = poll.timeLimitStart
        const end = poll.timeLimitEnd
        return end && ((!start || now >= start) && now <= end)
      })
      break
    case 'expired':
      filtered = polls.value.filter(poll => {
        const end = poll.timeLimitEnd
        return end && now > end
      })
      break
    default:
      filtered = polls.value
  }

  // 依修改時間排序（最新在前）
  return filtered.sort((a, b) => (b.updatedAt || b.createdAt) - (a.updatedAt || a.createdAt))
})

onMounted(async () => {
  try {
    const response = await api.getPolls()
    store.commit('setPolls', response.data)
  } catch (err) {
    console.error('Failed to fetch polls:', err)
  }
})

function editPoll(poll) {
  editingPoll.value = { ...poll }
  showEditor.value = true
}

function closeEditor() {
  showEditor.value = false
  editingPoll.value = null
}

async function savePoll(pollData) {
  try {
    if (editingPoll.value?.id) {
      const response = await api.updatePoll(editingPoll.value.id, pollData)
      store.commit('updatePoll', response.data)
    } else {
      const response = await api.createPoll(pollData)
      store.commit('addPoll', response.data)
    }
    closeEditor()
  } catch (err) {
    console.error('Failed to save poll:', err)
  }
}

async function deletePoll(pollId) {
  if (!confirm('確定要刪除這個投票嗎？')) return
  
  try {
    await api.deletePoll(pollId)
    store.commit('removePoll', pollId)
  } catch (err) {
    console.error('Failed to delete poll:', err)
  }
}

function sharePoll(poll) {
  sharingPoll.value = poll
  showShare.value = true
}

function viewResults(poll) {
  router.push(`/poll/${poll.id}/result`)
}

async function handleLogout() {
  try {
    await api.logout()
  } catch (err) {
    console.error('Logout error:', err)
  }
  store.commit('setToken', null)
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-dashboard {
  background: linear-gradient(180deg, #F8FAFC 0%, #E2E8F0 100%);
  min-height: 100vh;
}

.app-bar {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%) !important;
}

.main-content {
  padding-top: 64px;
}

.stats-row .stat-card {
  border-radius: 20px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.stats-row .stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.12) !important;
}

.stat-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.polls-icon {
  background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
}

.votes-icon {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
}

.active-icon {
  background: linear-gradient(135deg, #F59E0B 0%, #EF4444 100%);
}

.stat-number {
  line-height: 1.2;
}

.create-btn {
  font-weight: 600;
  letter-spacing: 0.5px;
}

.empty-state {
  border: 2px dashed rgba(0, 0, 0, 0.08);
  background: rgba(255, 255, 255, 0.6) !important;
}

.empty-icon-wrapper {
  opacity: 0.5;
}
</style>
