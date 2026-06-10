import type { Config } from 'tailwindcss'
import plugin from 'tailwindcss/plugin'

export default <Partial<Config>>{
  theme: {
    extend: {}
  },
  plugins: [
    plugin(function({ addUtilities }) {
      addUtilities({
        '.outline-primary': {
          'outline': '2px solid #3b82f6',
          'outline-offset': '2px'
        },
        '.bg-primary\\/40': {
          'background-color': 'rgba(59, 130, 246, 0.4)'
        }
      })
    })
  ]
}
