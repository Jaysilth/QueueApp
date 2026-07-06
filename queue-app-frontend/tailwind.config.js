/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        display: ['Inter', 'system-ui', 'sans-serif'],
        body: ['Inter', 'system-ui', 'sans-serif'],
      },
      colors: {
        uber: {
          black: '#000000',
          white: '#FFFFFF',
          canvas: '#efefef',
          gray: '#5e5e5e',
          'gray-light': '#afafaf',
          dark: '#1a1a1a',
        },
      },
      borderRadius: {
        pill: '999px',
        xl: '16px',
      },
      boxShadow: {
        level0: '0 0 0 1px rgba(0,0,0,0.04)',
        level1: '0 1px 3px rgba(0,0,0,0.08)',
        level2: '0 4px 12px rgba(0,0,0,0.12)',
        level3: '0 12px 40px rgba(0,0,0,0.16)',
      },
      fontSize: {
        'display-lg': ['3.5rem', { lineHeight: '1.1', letterSpacing: '-0.02em', fontWeight: '700' }],
        'display-md': ['2.5rem', { lineHeight: '1.15', letterSpacing: '-0.015em', fontWeight: '700' }],
        'display-sm': ['2rem', { lineHeight: '1.2', letterSpacing: '-0.01em', fontWeight: '700' }],
        'title-lg': ['1.5rem', { lineHeight: '1.3', letterSpacing: '-0.01em', fontWeight: '600' }],
        'title-md': ['1.25rem', { lineHeight: '1.4', fontWeight: '600' }],
        'title-sm': ['1rem', { lineHeight: '1.5', fontWeight: '600' }],
      },
      spacing: {
        'promo': '6rem',
      },
      keyframes: {
        'call-pulse': {
          '0%': { boxShadow: '0 0 0 0 rgba(0,0,0,0.4)' },
          '70%': { boxShadow: '0 0 0 20px rgba(0,0,0,0)' },
          '100%': { boxShadow: '0 0 0 0 rgba(0,0,0,0)' },
        },
        'status-enter': {
          '0%': { transform: 'scale(0.8)', opacity: '0' },
          '100%': { transform: 'scale(1)', opacity: '1' },
        },
        'flash-green': {
          '0%': { backgroundColor: '#000000' },
          '50%': { backgroundColor: '#2e7d32' },
          '100%': { backgroundColor: '#000000' },
        },
      },
      animation: {
        'call-pulse': 'call-pulse 1.5s ease-out',
        'status-enter': 'status-enter 0.4s ease-out',
        'flash-green': 'flash-green 0.8s ease-in-out',
      },
    },
  },
  plugins: [],
};
