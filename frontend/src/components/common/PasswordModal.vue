<template>
  <v-card class="password-modal" rounded="xl" elevation="4">
    <!-- Lock Icon Header -->
    <div class="modal-header text-center pa-6 pb-5">
      <div class="icon-circle mx-auto mb-4">
        <v-icon size="36" color="white">mdi-lock</v-icon>
      </div>
      <h3 class="text-h6 font-weight-bold text-grey-darken-3">此投票需要密碼</h3>
      <p class="text-body-2 text-grey mt-1">請輸入密碼以繼續參與投票</p>
    </div>

    <!-- Input Section -->
    <v-card-text class="px-6 pb-2">
      <v-text-field
        v-model="password"
        placeholder="請輸入投票密碼"
        :type="showPassword ? 'text' : 'password'"
        :append-inner-icon="showPassword ? 'mdi-eye-off' : 'mdi-eye'"
        :error="!!errorMessage"
        variant="outlined"
        color="success"
        bg-color="grey-lighten-4"
        @click:append-inner="showPassword = !showPassword"
        @keyup.enter="verify"
        rounded="lg"
        hide-details
        class="password-input"
      />
      
      <v-alert 
        v-if="errorMessage" 
        type="error" 
        variant="tonal" 
        class="mt-4 rounded-lg" 
        density="compact"
        color="error"
      >
        {{ errorMessage }}
      </v-alert>
    </v-card-text>

    <!-- Actions -->
    <v-card-actions class="px-6 pb-6 pt-4">
      <v-btn 
        color="success" 
        :loading="loading" 
        @click="verify" 
        size="large"
        block
        rounded="lg"
        class="verify-btn"
      >
        確認驗證
      </v-btn>
    </v-card-actions>
  </v-card>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  errorMessage: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['verify'])

const password = ref('')
const showPassword = ref(false)

function verify() {
  if (!password.value) {
    return
  }
  emit('verify', password.value)
}
</script>

<style scoped>
.password-modal {
  overflow: hidden;
  background: #FFFFFF;
  border: 1px solid rgba(5, 150, 105, 0.1);
}

.modal-header {
  background: linear-gradient(180deg, #F0FDF4 0%, #FFFFFF 100%);
  border-bottom: 1px solid rgba(5, 150, 105, 0.1);
}

.icon-circle {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(5, 150, 105, 0.35);
}

.password-input :deep(.v-field) {
  font-size: 16px;
}

.password-input :deep(.v-field__input) {
  padding-top: 16px;
  padding-bottom: 16px;
}

.verify-btn {
  font-weight: 600;
  letter-spacing: 0.5px;
  height: 52px !important;
}
</style>
