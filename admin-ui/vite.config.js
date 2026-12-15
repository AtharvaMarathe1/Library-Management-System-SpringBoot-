import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In development every call to /api/... is forwarded to the Spring Cloud
// API gateway on port 8088 (with /api removed). The browser then sees one
// origin, so there are no CORS problems and the login session cookie
// (JSESSIONID from user-service) is sent with every request.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8088',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
});
