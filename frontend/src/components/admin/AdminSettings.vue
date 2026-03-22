<template>
  <v-dialog v-model="show" max-width="600">
    <v-card rounded="xl">
      <v-card-title class="settings-title">
        <v-icon start>mdi-cog</v-icon>
        管理員設定
      </v-card-title>
      <v-card-text class="pa-5">
        <v-tabs v-model="tab" color="success" align-tabs="start">
          <v-tab value="password" rounded="lg">
            <v-icon start size="small">mdi-lock</v-icon>
            修改密碼
          </v-tab>
          <v-tab v-if="isSuperAdmin" value="admins" rounded="lg">
            <v-icon start size="small">mdi-account-group</v-icon>
            管理員管理
          </v-tab>
        </v-tabs>

        <v-window v-model="tab" class="mt-5">
          <v-window-item value="password">
            <v-form ref="passwordForm" @submit.prevent="changePassword">
              <div v-if="isSuperAdmin" class="mb-4">
                <v-select
                  v-model="selectedAdmin"
                  :items="admins"
                  item-title="username"
                  item-value="id"
                  label="選擇管理員"
                  :rules="[v => !!v || '必填']"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-4"
                  rounded="lg"
                />
              </div>
              <div v-else class="mb-4">
                <v-alert type="info" variant="tonal" rounded="lg" class="mb-4">
                  您只能修改自己的密碼
                </v-alert>
              </div>
              
              <v-text-field
                v-model="oldPassword"
                label="舊密碼"
                type="password"
                :rules="isSuperAdmin && selectedAdmin !== currentAdmin?.id ? [] : [v => !!v || '必填']"
                :disabled="isSuperAdmin && selectedAdmin !== currentAdmin?.id"
                variant="outlined"
                color="success"
                bg-color="grey-lighten-4"
                class="mb-3"
                rounded="lg"
              />
              <v-text-field
                v-model="newPassword"
                label="新密碼"
                type="password"
                :rules="[v => !!v || '必填']"
                variant="outlined"
                color="success"
                bg-color="grey-lighten-4"
                class="mb-3"
                rounded="lg"
              />
              <v-text-field
                v-model="confirmPassword"
                label="確認新密碼"
                type="password"
                :rules="[v => v === newPassword || '密碼不一致']"
                variant="outlined"
                color="success"
                bg-color="grey-lighten-4"
                class="mb-3"
                rounded="lg"
              />
              <v-alert v-if="passwordError" type="error" class="mt-3" variant="tonal" rounded="lg">{{ passwordError }}</v-alert>
              <v-alert v-if="passwordSuccess" type="success" class="mt-3" variant="tonal" rounded="lg">
                <v-icon start size="small">mdi-check</v-icon>
                密碼修改成功
              </v-alert>
              <v-btn type="submit" color="success" block class="mt-4" :loading="passwordLoading" rounded="lg" size="large">
                確認修改
              </v-btn>
            </v-form>
          </v-window-item>

          <v-window-item value="admins">
            <!-- 管理員列表 -->
            <div class="admin-list-wrapper mb-4">
              <div class="d-flex align-center mb-3 flex-wrap gap-2">
                <span class="text-subtitle-1 font-weight-medium">管理員列表 ({{ filteredAdmins.length }}/{{ admins.length }})</span>
                <v-spacer />
                <v-select
                  v-model="adminRoleFilter"
                  :items="[{text: '全部', value: 'all'}, {text: '超級管理員', value: 'SUPER_ADMIN'}, {text: '一般管理員', value: 'REGULAR_ADMIN'}]"
                  item-title="text"
                  item-value="value"
                  variant="outlined"
                  density="compact"
                  hide-details
                  color="success"
                  bg-color="grey-lighten-4"
                  rounded="lg"
                  style="max-width: 140px;"
                  class="ml-2"
                />
                <v-text-field
                  v-model="adminSearch"
                  placeholder="搜尋帳號..."
                  prepend-inner-icon="mdi-magnify"
                  variant="outlined"
                  density="compact"
                  hide-details
                  color="success"
                  bg-color="grey-lighten-4"
                  rounded="lg"
                  style="max-width: 160px;"
                  class="ml-2"
                />
              </div>

              <v-list v-if="filteredAdmins.length > 0" class="admin-list" density="compact" style="max-height: 200px; overflow-y: auto;">
                <v-list-item
                  v-for="admin in filteredAdmins"
                  :key="admin.id"
                  class="admin-list-item px-3 py-2"
                >
                  <div class="d-flex align-center w-100">
                    <v-avatar color="success" size="36" class="mr-3">
                      <v-icon color="white" size="small">mdi-account</v-icon>
                    </v-avatar>
                    <div class="flex-grow-1">
                      <div class="font-weight-medium">{{ admin.username }}</div>
                    </div>
                    <v-chip
                      size="small"
                      :color="admin.role === 'SUPER_ADMIN' ? 'error' : 'info'"
                      variant="flat"
                      rounded="lg"
                      class="mr-3"
                    >
                      {{ admin.role === 'SUPER_ADMIN' ? '超級管理員' : (admin.role === 'REGULAR_ADMIN' ? '一般管理員' : admin.role) }}
                    </v-chip>
                    <v-btn
                      v-if="isSuperAdmin"
                      icon="mdi-delete"
                      color="error"
                      variant="text"
                      size="small"
                      @click="confirmDelete(admin)"
                      :disabled="admins.length <= 1 || (admin.role === 'SUPER_ADMIN' && admin.id === currentAdmin?.id)"
                    />
                  </div>
                </v-list-item>
              </v-list>

              <v-alert v-else type="info" variant="tonal" rounded="lg" class="text-center">
                沒有符合搜尋條件的管理員
              </v-alert>
            </div>

            <!-- 新增管理員 - 僅限超級管理員 -->
            <template v-if="isSuperAdmin">
              <v-divider class="my-5" />

              <v-form ref="addAdminForm" @submit.prevent="addAdmin">
                <div class="text-subtitle-1 font-weight-medium mb-3">新增管理員</div>

                <v-select
                  v-model="newAdminRole"
                  :items="adminRoleOptions"
                  item-title="text"
                  item-value="value"
                  label="角色"
                  :rules="[v => !!v || '必填']"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-4"
                  class="mb-3"
                  rounded="lg"
                />

                <v-text-field
                  v-model="newUsername"
                  label="新管理員帳號"
                  :rules="[v => !!v || '必填']"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-4"
                  class="mb-3"
                  rounded="lg"
                />
                <v-text-field
                  v-model="newAdminPassword"
                  label="新管理員密碼"
                  type="password"
                  :rules="[v => !!v || '必填']"
                  variant="outlined"
                  color="success"
                  bg-color="grey-lighten-4"
                  class="mb-3"
                  rounded="lg"
                />
                <v-alert v-if="adminError" type="error" class="mt-3" variant="tonal" rounded="lg">{{ adminError }}</v-alert>
                <v-alert v-if="adminSuccess" type="success" class="mt-3" variant="tonal" rounded="lg">
                  管理員「{{ addedAdminName }}」新增成功
                </v-alert>
                <v-btn type="submit" color="success" block class="mt-4" :loading="addLoading" rounded="lg" size="large">
                  <v-icon start>mdi-account-plus</v-icon>
                  新增管理員
                </v-btn>
              </v-form>
            </template>

            <!-- 一般管理員提示 -->
            <template v-else>
              <v-alert type="info" variant="tonal" rounded="lg" class="mt-4">
                只有超級管理員可以新增管理員帳號
              </v-alert>
            </template>
          </v-window-item>
        </v-window>
      </v-card-text>
      <v-card-actions class="px-5 pb-5">
        <v-spacer />
        <v-btn @click="close" variant="outlined" rounded="lg" size="large">關閉</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useStore } from 'vuex'
import api from '@/services/api'

const props = defineProps({
  modelValue: Boolean
})

const emit = defineEmits(['update:modelValue'])

const store = useStore()

const show = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const currentAdmin = computed(() => store.state.admin)

const isSuperAdmin = computed(() => {
  return currentAdmin.value?.role === 'SUPER_ADMIN'
})

const tab = ref('password')
const admins = ref([])
const selectedAdmin = ref(null)
const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const passwordError = ref('')
const passwordSuccess = ref(false)
const passwordLoading = ref(false)

const newUsername = ref('')
const newAdminPassword = ref('')
const newAdminRole = ref('REGULAR_ADMIN')
const adminError = ref('')
const adminSuccess = ref(false)
const addedAdminName = ref('')
const addLoading = ref(false)
const adminSearch = ref('')
const adminRoleFilter = ref('all')

const adminRoleOptions = [
  { text: '一般管理員', value: 'REGULAR_ADMIN' },
  { text: '超級管理員', value: 'SUPER_ADMIN' }
]

const passwordForm = ref(null)
const addAdminForm = ref(null)

const filteredAdmins = computed(() => {
  let result = admins.value

  // 角色筛选
  if (adminRoleFilter.value !== 'all') {
    result = result.filter(admin => admin.role === adminRoleFilter.value)
  }

  // 搜索筛选
  if (adminSearch.value) {
    const search = adminSearch.value.toLowerCase()
    result = result.filter(admin =>
      admin.username.toLowerCase().includes(search)
    )
  }

  return result
})

watch(show, async (val) => {
  if (val) {
    await loadAdmins()
  }
})

async function loadAdmins() {
  try {
    const response = await api.getAdmins()
    admins.value = response.data
    if (currentAdmin.value && admins.value.length > 0) {
      const current = admins.value.find(a => a.username === currentAdmin.value.username)
      selectedAdmin.value = current?.id || admins.value[0]?.id
    } else if (admins.value.length > 0) {
      selectedAdmin.value = admins.value[0]?.id
    }
  } catch (err) {
    console.error('Failed to load admins:', err)
  }
}

async function changePassword() {
  const { valid } = await passwordForm.value.validate()
  if (!valid) return

  if (newPassword.value !== confirmPassword.value) {
    passwordError.value = '新密碼不一致'
    return
  }

  passwordLoading.value = true
  passwordError.value = ''
  passwordSuccess.value = false

  try {
    const adminId = isSuperAdmin.value ? selectedAdmin.value : currentAdmin.value.id
    await api.changePassword(adminId, oldPassword.value, newPassword.value)
    passwordSuccess.value = true
    oldPassword.value = ''
    newPassword.value = ''
    confirmPassword.value = ''
  } catch (err) {
    passwordError.value = err.response?.data?.message || '修改失敗'
  } finally {
    passwordLoading.value = false
  }
}

async function addAdmin() {
  const { valid } = await addAdminForm.value.validate()
  if (!valid) return

  addLoading.value = true
  adminError.value = ''
  adminSuccess.value = false

  try {
    await api.createAdmin(newUsername.value, newAdminPassword.value, newAdminRole.value)
    await loadAdmins()
    addedAdminName.value = newUsername.value
    adminSuccess.value = true
    newUsername.value = ''
    newAdminPassword.value = ''
  newAdminRole.value = 'REGULAR_ADMIN'
  } catch (err) {
    adminError.value = err.response?.data?.message || '新增失敗'
  } finally {
    addLoading.value = false
  }
}

async function confirmDelete(admin) {
  if (!confirm(`確定要刪除管理員「${admin.username}」嗎？`)) return

  try {
    await api.deleteAdmin(admin.id)
    await loadAdmins()
  } catch (err) {
    alert(err.response?.data?.message || '刪除失敗')
  }
}

function close() {
  show.value = false
  tab.value = 'password'
  passwordError.value = ''
  passwordSuccess.value = false
  adminError.value = ''
  adminSuccess.value = false
  addedAdminName.value = ''
  adminSearch.value = ''
  adminRoleFilter.value = 'all'
  newUsername.value = ''
  newAdminPassword.value = ''
  newAdminRole.value = 'ADMIN'
}

function onShow() {
  loadAdmins()
}

defineExpose({ onShow })
</script>

<style scoped>
.settings-title {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  color: white;
  padding: 20px 24px;
}

.admin-list-wrapper {
  background: rgba(0, 0, 0, 0.02);
  border-radius: 16px;
  padding: 12px;
}

.admin-list-item {
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  transition: background-color 0.2s;
}

.admin-list-item:hover {
  background-color: rgba(0, 0, 0, 0.02);
}

.admin-list-item:last-child {
  border-bottom: none;
}

.admin-list {
  background: transparent !important;
  padding: 0;
}
</style>
