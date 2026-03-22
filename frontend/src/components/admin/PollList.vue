<template>
  <v-card
    class="poll-list-card h-100"
    :class="{ 'poll-locked': poll.hasVoted }"
    rounded="xl"
    elevation="0"
  >
    <div class="poll-card-content">
      <div class="poll-info">
        <div class="poll-header">
          <div class="text-h6 font-weight-bold pb-1 poll-title">
            {{ poll.question }}
          </div>
          <div class="poll-meta mb-2">
            <v-icon size="x-small" class="mr-1">mdi-account</v-icon>
            <span class="text-caption text-grey">{{ poll.createdBy || '未知' }}</span>
          </div>
          <div class="poll-status">
            <v-chip size="x-small" :color="poll.type === 'single' ? 'primary' : 'secondary'" variant="flat" class="mr-2">
              <v-icon start size="x-small">{{ poll.type === 'single' ? 'mdi-radiobox-marked' : 'mdi-checkbox-multiple-marked' }}</v-icon>
              {{ poll.type === 'single' ? '單選' : '多選' }}
            </v-chip>
            <v-chip v-if="!poll.timeLimitEnd" size="x-small" color="success" variant="flat">
              <v-icon start size="x-small">mdi-infinity</v-icon>
              無期限
            </v-chip>
            <v-chip v-else-if="isNotStarted" size="x-small" color="info" variant="flat">
              <v-icon start size="x-small">mdi-clock-plus</v-icon>
              未開始
            </v-chip>
            <v-chip v-else-if="isActive" size="x-small" color="warning" variant="flat">
              <v-icon start size="x-small">mdi-clock-check</v-icon>
              進行中
            </v-chip>
            <v-chip v-else size="x-small" color="error" variant="flat">
              <v-icon start size="x-small">mdi-clock-alert</v-icon>
              已結束
            </v-chip>
          </div>
        </div>
        
        <v-card-text class="pt-2 pb-0">
          <div class="vote-stats">
            <div class="stat-item">
              <v-icon size="small" color="primary" class="mr-1">mdi-vote</v-icon>
              <span class="font-weight-bold text-primary">{{ totalVotes }}</span>
              <span class="text-grey ml-1">票</span>
            </div>
            <div class="stat-item">
              <v-icon size="small" color="secondary" class="mr-1">mdi-format-list-bulleted</v-icon>
              <span class="font-weight-bold text-secondary">{{ poll.options.length }}</span>
              <span class="text-grey ml-1">選項</span>
            </div>
          </div>
        </v-card-text>

        <v-card-text class="pt-2 pb-2">
          <div class="time-info">
            <div class="time-item">
              <v-icon size="x-small" class="mr-1">mdi-clock-plus-outline</v-icon>
              <span class="text-caption text-grey">{{ formatTime(poll.createdAt) }}</span>
            </div>
            <div class="time-item" v-if="poll.updatedAt && poll.updatedAt !== poll.createdAt">
              <v-icon size="x-small" class="mr-1">mdi-clock-edit-outline</v-icon>
              <span class="text-caption text-grey">{{ formatTime(poll.updatedAt) }}</span>
            </div>
          </div>
        </v-card-text>
      </div>
      
      <v-divider vertical class="mx-2" />
      
      <div class="poll-actions">
        <v-btn
          color="info"
          variant="tonal"
          size="small"
          @click="$emit('view-results', poll)"
          class="action-btn mb-2"
          rounded="lg"
        >
          <v-icon start size="small">mdi-chart-bar</v-icon>
          結果
        </v-btn>
        <v-btn
          v-if="canEdit"
          color="primary"
          variant="tonal"
          size="small"
          @click="$emit('edit', poll)"
          class="action-btn mb-2"
          rounded="lg"
        >
          <v-icon start size="small">mdi-pencil</v-icon>
          編輯
        </v-btn>
        <v-btn
          v-if="canDelete"
          color="error"
          variant="tonal"
          size="small"
          @click="$emit('delete', poll.id)"
          class="action-btn mb-2"
          rounded="lg"
        >
          <v-icon start size="small">mdi-delete</v-icon>
          刪除
        </v-btn>
        <v-btn
          color="success"
          variant="tonal"
          size="small"
          @click="$emit('share', poll)"
          class="action-btn"
          rounded="lg"
        >
          <v-icon start size="small">mdi-share</v-icon>
          分享
        </v-btn>
      </div>
    </div>
  </v-card>
</template>

<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'

const props = defineProps({
  poll: {
    type: Object,
    required: true
  }
})

defineEmits(['edit', 'delete', 'share', 'view-results'])

const store = useStore()

const totalVotes = computed(() => {
  return props.poll.options.reduce((sum, opt) => sum + opt.votes, 0)
})

const isActive = computed(() => {
  const now = Date.now()
  const start = props.poll.timeLimitStart
  const end = props.poll.timeLimitEnd
  return (!start || now >= start) && (!end || now <= end)
})

const isNotStarted = computed(() => {
  const now = Date.now()
  const start = props.poll.timeLimitStart
  return start && now < start
})

const isSuperAdmin = computed(() => {
  return store.state.admin?.role === 'SUPER_ADMIN'
})

const isCreator = computed(() => {
  return store.state.admin?.username === props.poll.createdBy
})

const canEdit = computed(() => {
  if (props.poll.hasVoted) return false
  return isSuperAdmin.value || isCreator.value
})

const canDelete = computed(() => {
  return isSuperAdmin.value || isCreator.value
})

function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const pad = n => n.toString().padStart(2, '0')
  return `${date.getFullYear()}/${pad(date.getMonth() + 1)}/${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}
</script>

<style scoped>
.poll-list-card {
  border-radius: 20px;
  transition: all 0.3s ease;
  overflow: hidden;
  background: white;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.poll-list-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.1) !important;
}

.poll-locked {
  opacity: 0.8;
  background: rgba(0, 0, 0, 0.08);
}

.poll-card-content {
  display: flex;
  align-items: stretch;
  padding: 14px;
  height: 100%;
}

.poll-info {
  flex-grow: 1;
}

.poll-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.poll-title {
  word-wrap: break-word;
  word-break: break-word;
  white-space: normal;
  line-height: 1.4;
}

.poll-meta {
  display: flex;
  align-items: center;
}

.poll-status {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.vote-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  font-size: 0.9rem;
}

.time-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.time-item {
  display: flex;
  align-items: center;
}

.poll-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6px;
  min-width: 90px;
}

.action-btn {
  font-weight: 500;
}
</style>
