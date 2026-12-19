import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In development the React app runs on :5173 and the Spring Boot API on
// :8080. The proxy forwards /api calls to the backend, so the frontend
// code can always use relative URLs like /api/products/search.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
