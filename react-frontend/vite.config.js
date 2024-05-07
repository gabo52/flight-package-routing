// vite.config.js
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: [
      { find: '@', replacement: '/src' },
      { find: '@components', replacement: '/src/components' }, 
      { find: '@assets', replacement: '/src/Assets' },
      { find: '@pages', replacement: '/src/pages' }, 
      { find: '@hooks', replacement: '/src/Hooks' }, 
      { find: '@api', replacement: '/src/Api' }, 
    ],
  },
});