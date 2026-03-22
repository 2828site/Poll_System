# AGENTS.md — Poll System Frontend

## Project Overview
Vue 3 + Vuetify 3 online voting system frontend. Manages polls, voting, and admin dashboard.

---

## Build Commands

```bash
# Frontend (working directory: frontend/)
npm run dev          # Start dev server at http://localhost:5173
npm run build        # Production build to dist/
npm run preview      # Preview production build
```

**Dev Server Proxy**: `/api` proxied to `http://localhost:8080`

---

## Tech Stack

| Category | Library | Version |
|----------|---------|---------|
| Framework | Vue | 3.4 |
| Router | Vue Router | 4.3 |
| State | Vuex | 4.1 |
| UI | Vuetify | 3.5 |
| HTTP | Axios | 1.6 |
| Charts | Chart.js + vue-chartjs | 4.4 / 5.3 |
| QR | qrcode | 1.5 |
| PDF | jspdf + jspdf-autotable | 2.5 |
| Fingerprint | @fingerprintjs/fingerprintjs | 4.2 |
| Icons | @mdi/font | 7.4 |

---

## File Structure

```
src/
├── App.vue                  # Root component with router-view
├── main.js                  # App entry, registers plugins
├── plugins/
│   └── vuetify.js           # Vuetify theme config (green primary #059669)
├── router/
│   └── index.js             # Routes with lazy loading
├── store/
│   └── index.js             # Vuex store (polls, token, admin)
├── services/
│   └── api.js               # Axios instance with interceptors
├── utils/
│   ├── validators.js
│   └── fingerprint.js       # Browser fingerprinting for vote deduplication
├── views/
│   ├── HomeView.vue         # Landing page with system intro
│   ├── VotePage.vue         # Voting interface
│   ├── ResultPage.vue       # Poll results display
│   ├── AdminLogin.vue       # Admin authentication
│   └── AdminDashboard.vue   # Poll management interface
└── components/
    ├── common/
    │   ├── PasswordModal.vue    # Password-protected poll entry
    │   ├── ShareModal.vue       # QR code + link sharing
    │   ├── PollCard.vue         # Poll preview card
    │   └── PasswordModal.vue
    ├── admin/
    │   ├── PollList.vue     # Poll list item with actions
    │   ├── PollEditor.vue   # Create/edit poll form
    │   └── AdminSettings.vue
    ├── charts/
    │   ├── PieChart.vue
    │   └── BarChart.vue
    └── voter/
        └── VoteResult.vue
```

---

## Code Style Guidelines

### Vue 3 Composition API
- Use `<script setup>` syntax for all new components
- Prefer `ref()` and `computed()` from Vue
- Use `onMounted`, `onUnmounted` lifecycle hooks

```vue
<script setup>
import { ref, computed, onMounted } from 'vue'

const count = ref(0)
const doubled = computed(() => count.value * 2)

onMounted(() => {
  console.log('mounted')
})
</script>
```

### Template Conventions
- Vuetify components: use `v-` prefix (v-btn, v-card, v-dialog)
- Use `color="success"` for primary actions (green #059669)
- Use `color="primary"` for secondary elements
- Use `color="error"` for destructive actions
- Input fields: `variant="outlined"`, `color="success"`, `bg-color="grey-lighten-4"`
- Rounded corners: `rounded="xl"` for cards, `rounded="lg"` for buttons/inputs

### State Management
- Vuex store for global state (polls, auth token, admin info)
- Local `ref()` for component-specific state
- Mutations commit synchronously, actions handle async API calls

```javascript
// Store mutation
setPolls(state, polls) {
  state.polls = polls
}

// Component usage
store.commit('setPolls', data)
```

### API Service Pattern
- Single axios instance in `services/api.js`
- Token auto-injected via request interceptor
- 401 responses redirect to login

```javascript
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      window.location.href = '/admin/login'
    }
    return Promise.reject(error)
  }
)
```

### Routing
- Lazy load all views: `component: () => import('@/views/SomeView.vue')`
- Auth guard via `meta: { requiresAuth: true }`

### CSS/Styling
- Scoped styles only: `<style scoped>`
- Use Vuetify utility classes where possible
- Gradients match theme: `linear-gradient(135deg, #059669 0%, #10B981 100%)`
- Animations: `transition`, `scale-fade`, `fade-slide` classes defined in App.vue

### Error Handling
- Always wrap async operations in try/catch
- Set error messages in local state for display
- Log errors with `console.error()`
- Never leave empty catch blocks

```javascript
try {
  const response = await api.getPoll(id)
  poll.value = response.data
} catch (err) {
  console.error('Failed to load poll:', err)
  error.value = '載入失敗'
}
```

### Imports
- Use `@` alias for `src/` directory
- External libs: vue, vue-router, vuex, vuetify components
- Local: `@/services/api`, `@/store`, `@/utils/fingerprint`

---

## Theme Colors (defined in vuetify.js)

| Key | Hex | Usage |
|-----|-----|-------|
| primary | #059669 | Main actions, headers |
| secondary | #10B981 | Accents |
| accent | #34D399 | Highlights |
| background | #F8FAFC | Page backgrounds |
| surface | #FFFFFF | Cards |
| error | #EF4444 | Errors |
| warning | #F59E0B | Warnings |
| info | #3B82F6 | Info |
| success | #10B981 | Success states |

**Note**: `voteGradient` in theme still uses purple (#6366F1 → #8B5CF6). Update to green for consistency if modifying VotePage.

---

## Important Notes

1. **No ESLint/Prettier**: Project has no linting configured. Write clean code manually.
2. **No TypeScript**: Plain JavaScript only.
3. **Vote Deduplication**: Uses browser fingerprinting via `@fingerprintjs/fingerprintjs` stored in localStorage as `voted_{pollId}`.
4. **API Base URL**: From `import.meta.env.VITE_API_BASE_URL` (set in backend).
5. **QR Code Colors**: Hardcoded in ShareModal as `dark: '#059669', light: '#ffffff'`.

---

## Common Tasks

### Add a new view
1. Create `.vue` file in `src/views/`
2. Add lazy-loaded route to `src/router/index.js`

### Add a component
1. Place in appropriate `src/components/` subdirectory
2. Import with `@/components/...` path

### Modify theme
1. Edit `src/plugins/vuetify.js` themes.pollTheme.colors
2. Run `npm run build` to verify

### Add API endpoint
1. Add method to `src/services/api.js` following existing pattern
