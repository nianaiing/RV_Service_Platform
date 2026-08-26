import Vue from 'vue'
import './plugins/axios'
import App from './App.vue'
import router from './router'
import store from './store'
import './plugins/element.js'

Vue.config.productionTip = false

// ✅ 移除任何全局错误处理器
// Vue.config.errorHandler = function (err, vm, info) {
//   console.error('全局错误捕获:', err)
// }

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')