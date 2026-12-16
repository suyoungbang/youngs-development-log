import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  build: {
    // 폰트 조각은 CSS 안에 글자로 넣지 않고 파일로 둔다. 넣으면 브라우저가 쓰지도 않는 조각까지 CSS와 함께 받는다.
    assetsInlineLimit: (file) => (/\.woff2?$/.test(file) ? false : undefined),
  },
  server: {
    // 개발할 때 /api 요청은 Spring Boot(8080)로 넘긴다. 그래서 CORS 설정이 필요 없다.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  test: {
    environment: 'node',
  },
})
