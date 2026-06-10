/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      fontFamily: {
        display: ['"Clash Display"', '"DM Sans"', 'sans-serif'],
        body: ['"DM Sans"', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'monospace'],
      },
      colors: {
        sf: {
          blue: '#00A1E0',
          navy: '#032D60',
          cloud: '#1B96FF',
          slate: '#F3F2F2',
          dark: '#0B1628',
          mid: '#1A2E4A',
          accent: '#00D4AA',
          warn: '#FF6B35',
          danger: '#FE3E3E',
          success: '#2EC866',
        },
      },
      animation: {
        'fade-in': 'fadeIn 0.3s ease-out',
        'slide-up': 'slideUp 0.4s ease-out',
        'pulse-glow': 'pulseGlow 2s ease-in-out infinite',
        'spin-slow': 'spin 2s linear infinite',
      },
      keyframes: {
        fadeIn: {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
        slideUp: {
          '0%': { opacity: '0', transform: 'translateY(16px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        pulseGlow: {
          '0%, 100%': { boxShadow: '0 0 0 0 rgba(0, 161, 224, 0.4)' },
          '50%': { boxShadow: '0 0 0 8px rgba(0, 161, 224, 0)' },
        },
      },
    },
  },
  plugins: [],
}
