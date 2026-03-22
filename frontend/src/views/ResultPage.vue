<template>
  <v-app>
    <v-app-bar color="transparent" elevation="0" class="result-app-bar">
      <v-btn icon @click="goBack" variant="text" color="white">
        <v-icon>mdi-arrow-left</v-icon>
      </v-btn>
      <v-app-bar-title class="text-white font-weight-bold">投票結果</v-app-bar-title>
      <v-spacer />
      <v-btn icon @click="shareResults" variant="text" color="white">
        <v-icon>mdi-share-variant</v-icon>
      </v-btn>
    </v-app-bar>

    <v-container class="result-page" fluid>
      <v-row justify="center">
        <v-col cols="12" md="10" lg="8">
          <transition v-if="poll" name="scale-fade" mode="out-in">
            <v-card key="result" class="result-card">
              <div class="result-header">
                <div class="result-type-badge">
                  <v-icon size="small" class="mr-1">{{ poll.type === 'single' ? 'mdi-radiobox-marked' : 'mdi-checkbox-multiple-marked' }}</v-icon>
                  {{ poll.type === 'single' ? '單選投票' : '多選投票' }}
                </div>
                <v-card-title class="text-h4 font-weight-bold text-white pt-3">
                  {{ poll.question }}
                </v-card-title>
                <div class="total-votes-badge">
                  <v-icon color="white" class="mr-2">mdi-vote</v-icon>
                  <span class="text-h4 font-weight-bold text-white">{{ totalVotes }}</span>
                  <span class="text-white ml-2">總票數</span>
                </div>
              </div>
              
              <v-card-text class="pa-6">
                <v-row>
                  <v-col cols="12" md="8">
                    <div class="chart-wrapper mb-6">
                      <div class="chart-header">
                        <v-icon size="small" class="mr-2">mdi-chart-bar</v-icon>
                        <span class="font-weight-bold">投票分布</span>
                      </div>
                      <div class="chart-container">
                        <BarChart :data="barChartData" />
                      </div>
                    </div>
                  </v-col>
                  
                  <v-col cols="12" md="4">
                    <div class="result-table-wrapper">
                      <div class="table-header">
                        <span>選項</span>
                        <span>票數</span>
                        <span>佔比</span>
                      </div>
                      <div 
                        v-for="(option, index) in poll.options" 
                        :key="option.id"
                        class="table-row"
                      >
                        <div class="option-info">
                          <v-icon size="small" :color="optionColors[index % optionColors.length]" class="mr-2">mdi-circle</v-icon>
                          <span class="text-truncate">{{ option.text }}</span>
                        </div>
                        <span class="font-weight-bold text-center">{{ option.votes }}</span>
                        <v-chip 
                          size="small" 
                          :color="optionColors[index % optionColors.length]" 
                          variant="flat"
                          class="font-weight-bold result-chip"
                        >
                          {{ calculatePercentage(option.votes) }}%
                        </v-chip>
                      </div>
                    </div>
                  </v-col>
                </v-row>

                <v-divider class="my-6" />

                <v-row>
                  <v-col cols="12" sm="6">
                    <v-btn
                      color="primary"
                      size="large"
                      block
                      class="action-btn"
                      @click="exportPDF"
                    >
                      <v-icon start>mdi-file-pdf-box</v-icon>
                      匯出 PDF
                    </v-btn>
                  </v-col>
                  <v-col cols="12" sm="6">
                    <v-btn
                      color="success"
                      size="large"
                      block
                      class="action-btn"
                      @click="shareResults"
                    >
                      <v-icon start>mdi-share</v-icon>
                      分享結果
                    </v-btn>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>
          </transition>

          <transition v-else-if="loading" name="scale-fade" mode="out-in">
            <v-card key="loading" class="text-center pa-12 loading-card">
              <v-progress-circular indeterminate color="success" size="64" width="4" />
              <p class="mt-6 text-h6 text-grey">載入結果中...</p>
            </v-card>
          </transition>

          <transition v-else name="scale-fade" mode="out-in">
            <v-card key="empty" class="text-center pa-12 empty-card">
              <v-icon size="80" color="grey-lighten-1" class="mb-4">mdi-poll</v-icon>
              <p class="text-h6 mt-4">找不到這個投票</p>
              <v-btn color="success" class="mt-4" @click="goBack">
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { jsPDF } from 'jspdf'
import autoTable from 'jspdf-autotable'
import html2canvas from 'html2canvas'
import ShareModal from '@/components/common/ShareModal.vue'
import BarChart from '@/components/charts/BarChart.vue'
import api from '@/services/api'

const route = useRoute()
const router = useRouter()

const poll = ref(null)
const loading = ref(true)
const showShare = ref(false)
let refreshInterval = null

const optionColors = ['#059669', '#3B82F6', '#F59E0B', '#8B5CF6', '#EF4444', '#06B6D4', '#84CC16', '#F97316']

const totalVotes = computed(() => {
  if (!poll.value) return 0
  return poll.value.options.reduce((sum, opt) => sum + opt.votes, 0)
})

const barChartData = computed(() => {
  if (!poll.value) return { labels: [], datasets: [] }
  return {
    labels: poll.value.options.map(o => o.text),
    datasets: [{
      data: poll.value.options.map(o => o.votes),
      backgroundColor: optionColors,
      borderRadius: 8,
      borderSkipped: false
    }]
  }
})

function calculatePercentage(votes) {
  if (totalVotes.value === 0) return 0
  return Math.round((votes / totalVotes.value) * 100)
}

function goBack() {
  router.push(`/poll/${route.params.id}`)
}

async function fetchResults() {
  try {
    const response = await api.getResults(route.params.id)
    poll.value = response.data.poll
  } catch (err) {
    console.error('Failed to fetch results:', err)
  }
}

onMounted(async () => {
  try {
    await fetchResults()
    loading.value = false
    refreshInterval = setInterval(fetchResults, 5000)
  } catch (err) {
    console.error('Failed to load poll:', err)
    loading.value = false
  }
})

onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})

async function exportPDF() {
  const doc = new jsPDF()
  
  const cardEl = document.querySelector('.v-card')
  if (!cardEl) return
  
  const now = new Date()
  const pad = n => n.toString().padStart(2, '0')
  const exportTime = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  
  const buttons = cardEl.querySelectorAll('button')
  buttons.forEach(btn => btn.style.visibility = 'hidden')
  
  try {
    const canvas = await html2canvas(cardEl, { scale: 2, useCORS: true })
    const imgData = canvas.toDataURL('image/png')
    const imgWidth = 210
    const imgHeight = (canvas.height / canvas.width) * imgWidth
    doc.addImage(imgData, 'PNG', 0, 0, imgWidth, imgHeight)
    
    doc.setFontSize(10)
    doc.setTextColor(150)
    doc.text(`Export: ${exportTime}`, 14, imgHeight + 10)
  } catch (err) {
    console.error('Failed to capture content:', err)
  } finally {
    buttons.forEach(btn => btn.style.visibility = 'visible')
  }

  doc.save(`poll_${poll.value.id}_results.pdf`)
}

function shareResults() {
  showShare.value = true
}
</script>

<style scoped>
.result-app-bar {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%) !important;
}

.result-page {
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

.result-card {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.35);
}

.result-header {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  padding: 32px 24px;
  text-align: center;
}

.result-type-badge {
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

.result-header .v-card-title {
  line-height: 1.4;
}

.total-votes-badge {
  display: inline-flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.2);
  padding: 12px 24px;
  border-radius: 50px;
  margin-top: 20px;
  backdrop-filter: blur(10px);
}

.chart-wrapper {
  background: rgba(0, 0, 0, 0.02);
  border-radius: 20px;
  overflow: hidden;
}

.chart-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  color: white;
  font-weight: 500;
}

.chart-container {
  padding: 20px;
  height: 280px;
}

.result-table-wrapper {
  background: rgba(0, 0, 0, 0.02);
  border-radius: 20px;
  overflow: hidden;
}

.table-header {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  padding: 16px 20px;
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  color: white;
  font-weight: bold;
  text-align: center;
}

.table-row {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  padding: 14px 20px;
  align-items: center;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease;
}

.table-row:hover {
  background: rgba(5, 150, 105, 0.04);
}

.table-row:last-child {
  border-bottom: none;
}

.option-info {
  display: flex;
  align-items: center;
  overflow: hidden;
}

.result-chip {
  min-width: 55px;
  justify-content: center;
}

.action-btn {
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
