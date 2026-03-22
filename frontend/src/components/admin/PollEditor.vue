<template>
  <v-dialog v-model="show" max-width="600" persistent>
    <v-card class="poll-editor-card" rounded="xl">
      <v-card-title class="editor-title">
        <v-icon start>{{ isEditing ? 'mdi-pencil' : 'mdi-plus-circle' }}</v-icon>
        {{ isEditing ? '編輯投票' : '新建投票' }}
      </v-card-title>
      <v-card-text class="px-6 py-5">
        <v-form ref="form" @submit.prevent="save">
          <v-text-field
            v-model="formData.question"
            label="投票問題"
            :rules="[v => !!v || '必填']"
            counter="200"
            maxlength="200"
            variant="outlined"
            color="success"
            bg-color="grey-lighten-4"
            class="mb-4"
            rounded="lg"
          />

          <div class="d-flex align-center mb-3">
            <v-icon size="small" class="mr-2">mdi-format-list-bulleted</v-icon>
            <span class="text-subtitle-1 font-weight-medium mr-4">選項設定</span>
            <v-btn
              size="small"
              color="success"
              variant="tonal"
              @click="addOption"
              :disabled="formData.options.length >= 20"
              rounded="lg"
            >
              <v-icon start size="small">mdi-plus</v-icon>
              新增
            </v-btn>
          </div>

          <div
            v-for="(option, index) in formData.options"
            :key="index"
            class="option-row mb-3"
          >
            <v-text-field
              v-model="option.text"
              :label="`選項 ${index + 1}`"
              :rules="[v => !!v || '必填']"
              variant="outlined"
              color="success"
              bg-color="grey-lighten-4"
              class="option-input"
              rounded="lg"
            />
            <v-btn
              icon="mdi-delete"
              color="error"
              variant="text"
              @click="removeOption(index)"
              :disabled="formData.options.length <= 2"
              class="delete-btn"
            />
          </div>

          <v-divider class="my-5" />

          <v-select
            v-model="formData.type"
            :items="[{ title: '單選', value: 'single' }, { title: '多選', value: 'multiple' }]"
            label="投票類型"
            variant="outlined"
            color="success"
            bg-color="grey-lighten-4"
            class="mb-4"
            rounded="lg"
          />

          <v-text-field
            v-model="formData.password"
            label="投票密碼（可選）"
            type="password"
            variant="outlined"
            color="success"
            bg-color="grey-lighten-4"
            prepend-inner-icon="mdi-lock"
            class="mb-4"
            rounded="lg"
          />

          <v-expand-transition>
            <div v-if="hasTimeLimit">
              <v-divider class="mb-4" />
              <div class="d-flex align-center mb-3">
                <v-icon size="small" class="mr-2">mdi-clock</v-icon>
                <span class="text-subtitle-1 font-weight-medium">時間限制</span>
              </div>
              <v-row>
                <v-col cols="12" sm="6">
                  <v-text-field
                    v-model="formData.timeLimitStart"
                    label="開始時間"
                    type="datetime-local"
                    variant="outlined"
                    color="success"
                    bg-color="grey-lighten-4"
                    rounded="lg"
                  />
                </v-col>
                <v-col cols="12" sm="6">
                  <v-text-field
                    v-model="formData.timeLimitEnd"
                    label="結束時間"
                    type="datetime-local"
                    variant="outlined"
                    color="success"
                    bg-color="grey-lighten-4"
                    rounded="lg"
                  />
                </v-col>
              </v-row>
            </div>
          </v-expand-transition>

          <v-switch
            v-model="hasTimeLimit"
            label="設定時間限制"
            color="success"
            class="mt-4"
          />

          <v-alert v-if="error" type="error" class="mt-4" variant="tonal" rounded="lg">{{ error }}</v-alert>
        </v-form>
      </v-card-text>
      <v-card-actions class="px-6 pb-6">
        <v-spacer />
        <v-btn @click="close" variant="outlined" size="large" class="px-6 mr-2" rounded="lg">取消</v-btn>
        <v-btn color="success" variant="outlined" @click="save" size="large" class="px-6" rounded="lg">
          <v-icon start>mdi-content-save</v-icon>
          儲存
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  poll: Object
})

const emit = defineEmits(['update:modelValue', 'save', 'close'])

const form = ref(null)
const error = ref('')

const show = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isEditing = computed(() => !!props.poll?.id)

const formData = ref({
  question: '',
  options: [
    { text: '' },
    { text: '' }
  ],
  type: 'single',
  password: '',
  timeLimitStart: null,
  timeLimitEnd: null
})

const hasTimeLimit = ref(false)

watch(() => props.poll, (poll) => {
  if (poll) {
    formData.value = {
      question: poll.question,
      options: poll.options.map(o => ({ text: o.text })),
      type: poll.type,
      password: poll.password || '',
      timeLimitStart: poll.timeLimitStart ? new Date(poll.timeLimitStart).toISOString().slice(0, 16) : null,
      timeLimitEnd: poll.timeLimitEnd ? new Date(poll.timeLimitEnd).toISOString().slice(0, 16) : null
    }
    hasTimeLimit.value = !!poll.timeLimitEnd
  } else {
    formData.value = {
      question: '',
      options: [{ text: '' }, { text: '' }],
      type: 'single',
      password: '',
      timeLimitStart: null,
      timeLimitEnd: null
    }
    hasTimeLimit.value = false
  }
}, { immediate: true })

function addOption() {
  if (formData.value.options.length < 20) {
    formData.value.options.push({ text: '' })
  }
}

function removeOption(index) {
  if (formData.value.options.length > 2) {
    formData.value.options.splice(index, 1)
  }
}

async function save() {
  const { valid } = await form.value.validate()
  if (!valid) return

  const emptyOptions = formData.value.options.filter(o => !o.text.trim())
  if (emptyOptions.length > 0) {
    error.value = '所有選項文字為必填項'
    return
  }

  error.value = ''

  const data = {
    question: formData.value.question,
    options: formData.value.options.map(o => ({ text: o.text.trim() })),
    type: formData.value.type,
    password: formData.value.password || null,
    timeLimitStart: formData.value.timeLimitStart ? new Date(formData.value.timeLimitStart).getTime() : null,
    timeLimitEnd: formData.value.timeLimitEnd ? new Date(formData.value.timeLimitEnd).getTime() : null
  }

  emit('save', data)
}

function close() {
  show.value = false
  emit('close')
}
</script>

<style scoped>
.poll-editor-card {
  overflow: hidden;
}

.editor-title {
  background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
  color: white;
  font-size: 1.25rem;
  padding: 20px 24px;
}

.option-row {
  display: flex;
  align-items: center;
}

.option-input {
  flex-grow: 1;
}

.delete-btn {
  margin-left: 8px;
}
</style>
