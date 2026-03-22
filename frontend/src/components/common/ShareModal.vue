<template>
  <v-card class="share-modal" rounded="xl">
    <v-card-title class="modal-title">
      <v-icon start>mdi-share-variant</v-icon>
      分享投票
    </v-card-title>
    <v-card-text class="text-center px-6 py-6">
      <v-text-field
        :model-value="pollUrl"
        label="投票連結"
        readonly
        variant="outlined"
        color="success"
        bg-color="grey-lighten-4"
        append-inner-icon="mdi-content-copy"
        @click:append-inner="copyLink"
        class="mb-6"
        rounded="lg"
      />
      <div class="qr-container">
        <canvas ref="qrCode" />
      </div>
      <v-alert v-if="copied" type="success" variant="tonal" class="mt-4" rounded="lg">
        <v-icon start size="small">mdi-check</v-icon>
        已複製連結
      </v-alert>
    </v-card-text>
    <v-card-actions class="px-6 pb-6">
      <v-spacer />
      <v-btn 
        @click="$emit('update:modelValue', false)" 
        variant="outlined" 
        size="large" 
        class="px-6"
        rounded="lg"
      >
        關閉
      </v-btn>
    </v-card-actions>
  </v-card>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import QRCode from 'qrcode'

const props = defineProps({
  modelValue: Boolean,
  poll: Object
})

defineEmits(['update:modelValue'])

const qrCode = ref(null)
const copied = ref(false)

const pollUrl = computed(() => {
  if (!props.poll) return ''
  return `${window.location.origin}/poll/${props.poll.id}`
})

async function generateQR() {
  if (qrCode.value && props.poll) {
    await QRCode.toCanvas(qrCode.value, pollUrl.value, {
      width: 200,
      margin: 2,
      color: {
        dark: '#059669',
        light: '#ffffff'
      }
    })
  }
}

function copyLink() {
  navigator.clipboard.writeText(pollUrl.value)
  copied.value = true
  setTimeout(() => { copied.value = false }, 2000)
}

watch(() => props.modelValue, (val) => {
  if (val) {
    setTimeout(generateQR, 100)
  }
})

onMounted(() => {
  if (props.modelValue) {
    generateQR()
  }
})
</script>

<style scoped>
.share-modal {
  overflow: hidden;
}

.modal-title {
  background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
  color: white;
  padding: 20px 24px;
}

.qr-container {
  background: white;
  padding: 20px;
  border-radius: 20px;
  display: inline-block;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}
</style>
