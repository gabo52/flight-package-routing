// vite.config.js
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: [
      { find: '@', replacement: '/src' },
      { find: '@components', replacement: '/src/Components' }, 
      { find: '@assets', replacement: '/src/Assets' },
      { find: '@pages', replacement: '/src/Pages' }, 
      { find: '@hooks', replacement: '/src/Hooks' }, 
      { find: '@api', replacement: '/src/Api' }, 
      { find: '@context', replacement: '/src/Context' }, 
      { find: '@modals', replacement: '/src/Modals' }, 
      { find: '@utils', replacement: '/src/Utils' }, 
    ],
  },
});