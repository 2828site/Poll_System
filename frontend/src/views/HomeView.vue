<template>
  <v-app>
    <v-main>
      <div class="home-page">
        <!-- Hero Section -->
        <section class="hero-section">
          <v-container>
            <v-row align="center" justify="center" class="py-16">
              <v-col cols="12" md="10" lg="8">
                <div class="text-center">
                  <v-icon size="80" color="white" class="mb-6">mdi-poll</v-icon>
                  <h1 class="text-h2 font-weight-bold text-white mb-4">線上投票系統</h1>
                  <p class="text-h5 mb-8" style="line-height: 1.6; color: rgba(255,255,255,0.9);">
                    簡單、快速、透明的投票解決方案
                  </p>
                </div>
              </v-col>
            </v-row>
          </v-container>
        </section>

        <!-- Introduction Section -->
        <section class="intro-section">
          <v-container>
            <v-row justify="center">
              <v-col cols="12" md="10" lg="8">
                <v-card class="intro-card pa-8" elevation="3">
                  <h2 class="text-h4 font-weight-bold text-primary mb-6">關於系統</h2>
                  
                  <div class="intro-text">
                    <p class="text-body-1 mb-4 text-grey-darken-3" style="line-height: 1.8;">
                      本系統提供一個便捷的線上投票平台，讓您能夠輕鬆創建、管理各類投票活動。
                      無論是公司內部決策、團體活動安排，或是任何需要收集意見的場景，都能完美勝任。
                    </p>
                    
                    <v-divider class="my-6" />
                    
                    <h3 class="text-h6 font-weight-bold text-primary mb-4">主要功能</h3>
                    
                    <v-list bg-color="transparent" class="feature-list">
                      <v-list-item class="px-0" v-for="(feature, i) in features" :key="i">
                        <template v-slot:prepend>
                          <v-icon color="primary" class="mr-4">{{ feature.icon }}</v-icon>
                        </template>
                        <v-list-item-title class="text-body-1">{{ feature.title }}</v-list-item-title>
                        <v-list-item-subtitle class="text-body-2">{{ feature.desc }}</v-list-item-subtitle>
                      </v-list-item>
                    </v-list>
                    
                    <v-divider class="my-6" />
                    
                    <h3 class="text-h6 font-weight-bold text-primary mb-4">使用流程</h3>
                    
                    <v-timeline align="start" side="end" class="custom-timeline">
                      <v-timeline-item
                        v-for="(step, i) in steps"
                        :key="i"
                        :dot-color="'primary'"
                        size="small"
                      >
                        <template v-slot:opposite>
                          <span class="text-h7 font-weight-bold text-primary">{{ step.label }}</span>
                        </template>
                        <div>
                          <h4 class="text-body-1 font-weight-medium mb-1">{{ step.title }}</h4>
                          <p class="text-body-2 text-grey-darken-1">{{ step.desc }}</p>
                        </div>
                      </v-timeline-item>
                    </v-timeline>
                  </div>
                </v-card>
              </v-col>
            </v-row>
          </v-container>
        </section>

        <!-- Footer -->
        <footer class="home-footer text-center py-6">
          <p class="text-body-2 text-grey">© 2026 線上投票系統. All rights reserved.</p>
        </footer>
      </div>
    </v-main>
  </v-app>
</template>

<script setup>
const features = [
  { icon: 'mdi-lock-open-variant', title: '密碼保護', desc: '可為投票設定密碼，確保只有特定人員能夠參與' },
  { icon: 'mdi-clock-outline', title: '時間控制', desc: '自由設定投票開始和結束時間，精準掌控投票進程' },
  { icon: 'mdi-chart-bar', title: '即時統計', desc: '投票結果即時更新，一目了然' },
  { icon: 'mdi-share-variant', title: '便捷分享', desc: '一鍵分享投票連結給參與者' },
  { icon: 'mdi shield-check', title: '防重複投票', desc: '指紋辨識技術，確保一人一票的公平性' },
]

const steps = [
  { label: '步驟 1', title: '創建投票', desc: '前往管理後台建立新的投票活動' },
  { label: '步驟 2', title: '分享連結', desc: '複製投票連結分享給參與者' },
  { label: '步驟 3', title: '收集意見', desc: '參與者進行投票' },
  { label: '步驟 4', title: '查看結果', desc: '即時掌握投票動態與最終結果' },
]
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8FAFC 0%, #E2E8F0 100%);
}

.hero-section {
  background: linear-gradient(135deg, #022C22 0%, #065F46 50%, #047857 100%);
  color: white;
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 30% 70%, rgba(52, 211, 153, 0.15) 0%, transparent 50%),
              radial-gradient(circle at 80% 20%, rgba(16, 185, 129, 0.2) 0%, transparent 40%);
  animation: shimmer 15s ease-in-out infinite;
}

@keyframes shimmer {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(2%, 2%) rotate(2deg); }
}

.hero-section .v-icon {
  filter: drop-shadow(0 4px 16px rgba(0,0,0,0.3));
}

.hero-section h1 {
  text-shadow: 0 4px 30px rgba(0,0,0,0.3);
  color: #FFFFFF;
  letter-spacing: 2px;
}

.hero-section p {
  color: rgba(255,255,255,0.95);
  text-shadow: 0 2px 15px rgba(0,0,0,0.2);
  font-weight: 500;
}

.intro-section {
  margin-top: -60px;
  position: relative;
  z-index: 1;
}

.intro-card {
  border-radius: 28px;
  background: #FFFFFF;
  border: 1px solid rgba(5, 150, 105, 0.15);
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.12),
              0 10px 30px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.intro-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #059669, #10B981, #34D399);
}

.intro-card h2,
.intro-card h3 {
  color: #059669 !important;
}

.intro-card p {
  color: #374151;
}

.intro-card .text-body-2 {
  color: #6B7280;
}

.intro-card .v-list-item-title {
  color: #1F2937 !important;
}

.intro-card .v-list-item-subtitle {
  color: #6B7280 !important;
}

.feature-list {
  padding: 0;
}

.feature-list .v-list-item {
  border-radius: 16px;
  margin-bottom: 8px;
  transition: all 0.3s ease;
}

.feature-list .v-list-item:hover {
  background: linear-gradient(135deg, rgba(5, 150, 105, 0.08), rgba(16, 185, 129, 0.05));
  transform: translateX(8px);
}

.custom-timeline {
  padding-top: 0;
}

.custom-timeline .v-timeline-item__dot {
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3);
}

.home-footer {
  background: linear-gradient(180deg, #1E293B 0%, #0F172A 100%);
  color: #94A3B8;
  border-top: 1px solid rgba(16, 185, 129, 0.2);
}

.home-footer p {
  letter-spacing: 0.5px;
}
</style>
