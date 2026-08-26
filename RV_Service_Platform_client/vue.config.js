module.exports = {
  devServer: {
    port: 8080,
    proxy: {
      '/api': {
        target: 'http://localhost:10086',
        changeOrigin: true,
        pathRewrite: {
          '^/api': '/api'
        }
      },
      // ✅ 只添加这5行
      '/uploads': {
        target: 'http://localhost:10086',
        changeOrigin: true
      }
    }
  }
}