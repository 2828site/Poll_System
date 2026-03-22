<template>
  <v-app>
    <v-container class="fill-height login-page" fluid>
      <v-row align="center" justify="center">
        <v-col cols="12" sm="8" md="5" lg="4">
          <div class="text-center mb-10">
            <div class="logo-wrapper mb-6">
              <v-icon size="72" color="white" class="logo-icon">mdi-poll</v-icon>
            </div>
            <h1 class="text-h3 font-weight-bold text-white mb-2">投票管理系統</h1>
            <p class="text-white text-opacity-60">請登入以管理您的投票</p>
          </div>
          
          <v-card class="login-card" rounded="xl" elevation="8">
            <div class="login-header">
              <v-icon size="28" color="success" class="mb-2">mdi-shield-account</v-icon>
              <h2 class="text-h5 font-weight-bold">管理員登入</h2>
            </div>
            <v-card-text class="px-7 py-6">
              <v-form @submit.prevent="handleLogin">
                <v-text-field
                  v-model="username"
                  label="帳號"
                  prepend-inner-icon="mdi-account"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-5"
                  class="mb-3"
                  rounded="lg"
                  required
                />
                <v-text-field
                  v-model="password"
                  label="密碼"
                  prepend-inner-icon="mdi-lock"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-5"
                  :type="showPassword ? 'text' : 'password'"
                  :append-inner-icon="showPassword ? 'mdi-eye-off' : 'mdi-eye'"
                  @click:append-inner="showPassword = !showPassword"
                  rounded="lg"
                  required
                />
                <v-alert v-if="error" type="error" variant="tonal" class="mt-4 rounded-lg">{{ error }}</v-alert>
                <v-btn
                  type="submit"
                  color="success"
                  size="large"
                  block
                  class="mt-6 login-btn"
                  :loading="loading"
                  rounded="lg"
                >
                  <v-icon start>mdi-login</v-icon>
                  登入
                </v-btn>
              </v-form>
            </v-card-text>
          </v-card>

          <div class="text-center mt-8">
            <p class="text-white text-opacity-40 text-caption">
              匿名的投票管理系統
            </p>
          </div>
        </v-col>
      </v-row>
    </v-container>
  </v-app>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import api from '@/services/api'

const router = useRouter()
const store = useStore()

const username = ref('')
const password = ref('')
const showPassword = ref(false)
const loading = ref(false)
const error = ref('')

async function handleLogin() {
  if (!username.value || !password.value) {
    error.value = '請輸入帳號和密碼'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const response = await api.login(username.value, password.value)
    store.commit('setToken', response.data.token)
    
    const adminResponse = await api.getCurrentAdmin()
    store.commit('setAdmin', { 
      id: adminResponse.data.id,
      username: adminResponse.data.username,
      role: adminResponse.data.role
    })
    
    router.push('/admin')
  } catch (err) {
    error.value = '帳號或密碼錯誤'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  background: linear-gradient(135deg, #1E293B 0%, #0F172A 50%, #1E293B 100%);
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.login-page::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(16, 185, 129, 0.1) 0%, transparent 50%);
  animation: pulse 8s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 120px;
  background: rgba(16, 185, 129, 0.2);
  border-radius: 50%;
  backdrop-filter: blur(10px);
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.login-card {
  border-radius: 24px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.5);
  overflow: hidden;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%);
  padding: 24px;
  text-align: center;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.login-btn {
  height: 52px !important;
  font-weight: bold;
  letter-spacing: 1px;
  font-size: 1rem;
}
</style>
