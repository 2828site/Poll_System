import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'

export default createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'pollTheme',
    themes: {
      pollTheme: {
        dark: false,
        colors: {
          primary: '#059669',
          secondary: '#10B981',
          accent: '#34D399',
          background: '#F8FAFC',
          surface: '#FFFFFF',
          error: '#EF4444',
          warning: '#F59E0B',
          info: '#3B82F6',
          success: '#10B981',
          headerGradient: 'linear-gradient(135deg, #059669 0%, #10B981 100%)',
          loginGradient: 'linear-gradient(135deg, #1E293B 0%, #0F172A 100%)',
          voteGradient: 'linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%)',
          resultGradient: 'linear-gradient(135deg, #059669 0%, #10B981 100%)'
        }
      }
    }
  }
})
