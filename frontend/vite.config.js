import {defineConfig} from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: {
            '@': '/src'
        }
    },
    server: {
        port: 5173,
        proxy: {
            '/api': {
                target: 'http://localhost:8080/backend',
                changeOrigin: true,
                secure: false,
                rewrite: (path) => path.replace(/^\/api/, '/api'),
                configure: (proxy, options) => {
                    proxy.on('proxyReq', (proxyReq, req, res) => {
                        // 确保Cookie头被正确传递
                        if (req.headers.cookie) {
                            proxyReq.setHeader('Cookie', req.headers.cookie);
                        }
                    });

                    proxy.on('proxyRes', (proxyRes, req, res) => {
                            // 允许前端访问Set-Cookie头
                            const exposeHeaders = proxyRes.headers['access-control-expose-headers'] || '';
                            if (!exposeHeaders.includes('Set-Cookie')) {
                                proxyRes.headers['access-control-expose-headers'] =
                                    exposeHeaders + (exposeHeaders ? ', ' : '') + 'Set-Cookie';
                            }
                        }
                    )
                }
            }
        }
    }
})
