<template>
  <v-card class="vote-result-card">
    <div class="result-header">
      <v-icon size="80" color="white" class="check-icon">mdi-check-circle</v-icon>
    </div>
    <v-card-text class="text-center pa-8">
      <h2 class="text-h4 font-weight-bold mb-2">投票成功！</h2>
      <p class="text-h6 text-grey mb-6">{{ poll?.question }}</p>
      <p class="text-body-1 text-grey-darken-1 mb-6">
        <v-icon color="success" class="mr-1">mdi-heart</v-icon>
        感謝您的參與，您的投票已成功記錄
      </p>
      <v-btn color="primary" size="large" @click="viewResults" class="view-result-btn px-8">
        <v-icon start>mdi-chart-pie</v-icon>
        查看結果
      </v-btn>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  poll: Object
})

const router = useRouter()

function viewResults() {
  router.push(`/poll/${props.poll.id}/result`)
}
</script>

<style scoped>
.vote-result-card {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.result-header {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  padding: 48px;
  text-align: center;
}

.check-icon {
  animation: bounce 1s ease-out;
}

@keyframes bounce {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
}

.view-result-btn {
  border-radius: 12px;
  font-weight: bold;
  letter-spacing: 1px;
}
</style>
