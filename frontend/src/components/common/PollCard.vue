<template>
  <v-card class="mb-4" :class="{ 'poll-locked': poll.hasVoted }">
    <v-card-title class="text-h6">{{ poll.question }}</v-card-title>
    <v-card-text>
      <v-chip class="mr-2" size="small" :color="poll.type === 'single' ? 'primary' : 'secondary'">
        {{ poll.type === 'single' ? '單選' : '多選' }}
      </v-chip>
      <v-chip class="mr-2" size="small" color="info">
        投票數：{{ totalVotes }}
      </v-chip>
      <v-chip v-if="!poll.hasPassword" size="small" color="success">
        無密碼
      </v-chip>
      <v-chip v-else size="small" color="warning">
        有密碼
      </v-chip>
    </v-card-text>
    <v-card-actions>
      <v-btn color="primary" variant="text" @click="$emit('edit', poll)">
        編輯
      </v-btn>
      <v-btn color="error" variant="text" @click="$emit('delete', poll.id)">
        刪除
      </v-btn>
      <v-spacer />
      <v-btn color="secondary" variant="text" @click="$emit('share', poll)">
        分享
      </v-btn>
      <v-btn color="info" variant="text" @click="$emit('view', poll)">
        查看
      </v-btn>
    </v-card-actions>
  </v-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  poll: {
    type: Object,
    required: true
  }
})

defineEmits(['edit', 'delete', 'share', 'view'])

const totalVotes = computed(() => {
  return props.poll.options.reduce((sum, opt) => sum + opt.votes, 0)
})
</script>

<style scoped>
.poll-locked {
  opacity: 0.7;
}
</style>
