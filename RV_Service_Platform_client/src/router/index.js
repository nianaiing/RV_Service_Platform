import Vue from 'vue';
import VueRouter from 'vue-router';

// ============== 基础组件 ==============
import login from '../views/login/index';
import register from '../views/register/register';

// ============== 房车平台组件 ==============
import tenantHome from '../views/Tenant/index';
import ownerHome from '../views/Owner/index';
import platformAdminHome from '../views/Admin/index';

import RentVehicle from '../views/Tenant/RentVehicle.vue';

Vue.use(VueRouter);

const routes = [
  // ============== 系统入口 ==============
  {
    path: '/',
    name: 'systemSelector',
    redirect: '/login',
    meta: { requireAuth: false }
  },
  
  // ============== 登录/注册 ==============
  {
    path: '/login',
    name: 'login',
    component: login,
    meta: { requireAuth: false, system: 'rv' }
  },
  {
    path: '/register',
    name: 'register',
    component: register,
    meta: { requireAuth: false, system: 'rv' }
  },
  
  // ============== 房车平台路由 ==============
  {
    path: '/tenant',
    name: 'TenantDashboard',
    component: tenantHome,
    meta: { requireAuth: true, system: 'rv', role: 'tenant' }
  },
  {
    path: '/owner',
    name: 'OwnerDashboard',
    component: ownerHome,
    meta: { requireAuth: true, system: 'rv', role: 'owner' }
  },
  {
    path: '/admin',
    name: 'PlatformAdmin',
    component: platformAdminHome,
    meta: { requireAuth: true, system: 'rv', role: 'admin' }
  },
  {
    path: '/owner/vehicles',
    name: 'VehicleManage',
    component: () => import('../views/Owner/VehicleManage.vue'),
    meta: { requireAuth: true, system: 'rv', role: 'owner' }
  },
  {
    path: '/admin/vehicle-review',
    name: 'VehicleReview',
    component: () => import('../views/Admin/VehicleReview.vue'),
    meta: { requireAuth: true, system: 'rv', role: 'admin' }
  },
  {
    path: '/tenant/rent-vehicle',
    name: 'RentVehicleRent',
    component: RentVehicle,
    meta: { requireAuth: true, system: 'rv', role: 'tenant' }
  },
  {
  path: '/tenant/orders',
  name: 'TenantOrders',
  component: () => import('../views/Tenant/Orders.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'tenant' }
},
{
  path: '/owner/orders',
  name: 'OwnerOrders',
  component: () => import('../views/Owner/Orders.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'owner' }
},

// 管理员订单管理
{
  path: '/admin/order-manage',
  name: 'AdminOrderManage',
  component: () => import('../views/Admin/Orders.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'admin' }
},
{
  path: '/admin/vehicles',
  name: 'AdminVehicleManage',
  component: () => import('../views/Admin/VehicleManage.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'admin' }
},
{
  path: '/admin/tenant-manage',
  name: 'TenantManage',
  component: () => import('../views/Admin/TenantManage.vue'),
  meta: { requiresAuth: true, role: 'admin' }
},
{
  path: '/admin/owner-manage',
  name: 'OwnerManage',
  component: () => import('../views/Admin/OwnerManage.vue'),
  meta: { requiresAuth: true, role: 'admin' }
},
// 租户端
{
  path: '/tenant/parkings',
  name: 'ParkingList',
  component: () => import('../views/Tenant/ParkingList.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'tenant' }
},

// 管理端
{
  path: '/admin/parking-manage',
  name: 'AdminParkingManage',
  component: () => import('../views/Admin/AdminParkingManage.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'admin' }
},
{
  path: '/owner/parkings',
  name: 'OwnerParkingList',
  component: () => import('../views/Owner/OwnerParkingList.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'owner' }
},
{
  path: '/tenant/messages',
  name: 'TenantMessages',
  component: () => import('../views/Tenant/Message.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'tenant' }
},
{
  path: '/owner/messages',
  name: 'OwnerMessages',
  component: () => import('../views/Owner/Message.vue'),
  meta: { requireAuth: true, system: 'rv', role: 'owner' }
},
// 在 routes 数组中添加（建议放在管理员路由区域）
{
  path: '/admin/message-manage',
  name: 'AdminMessageManage',
  component: () => import('../views/Admin/AdminMessage.vue'),
  meta: { 
    requireAuth: true, 
    system: 'rv', 
    role: 'admin',
    title: '聊天管理'
  }
},
  
  // ============== 404处理 ==============
  {
    path: '/:catchAll(.*)',
    redirect: '/login'
  },
];

// ✅ 1. 正确声明 router（不在任何条件或函数内）
const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
});

// ✅ 2. 处理重复导航警告（在 router 声明后）
const originalPush = VueRouter.prototype.push;
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') throw err;
  });
};

// ✅ 3. 导航守卫（在 router 声明后）
router.beforeEach((to, from, next) => {
  console.log('=== 导航守卫 ===', {
    from: from.path,
    to: to.path,
    token: sessionStorage.getItem("token"),
    userId: sessionStorage.getItem("userId"),
    userType: sessionStorage.getItem("type")
  });

  const token = sessionStorage.getItem("token");
  const userType = sessionStorage.getItem("type");
  const userId = sessionStorage.getItem("userId");

  // 防止重复导航
  if (to.path === from.path) {
    next(false);
    return;
  }

  // 严格认证检查
  const isAuthenticated = token === 'true' && 
                         userId !== null && 
                         userId !== 'null' && 
                         userId !== '' &&
                         userId !== undefined;

  if (to.meta.requireAuth) {
    if (!isAuthenticated) {
      // 如果已经在登录页，不再重定向
      if (to.path === '/login') {
        next();
        return;
      }
      next({ path: '/login', query: { redirect: to.fullPath } });
      return;
    }

    // 角色验证
    if (to.meta.role && userType !== to.meta.role) {
      const redirectMap = { admin: '/admin', owner: '/owner', tenant: '/tenant' };
      const targetPath = redirectMap[userType];
      if (targetPath && targetPath !== to.path) {
        next(targetPath);
        return;
      }
    }
  } else {
    // 已登录用户访问登录页，重定向到首页
    if (isAuthenticated && (to.path === '/login' || to.path === '/register')) {
      const redirectMap = { admin: '/admin', owner: '/owner', tenant: '/tenant' };
      const targetPath = redirectMap[userType];
      if (targetPath && targetPath !== to.path) {
        next(targetPath);
        return;
      }
    }
  }

  next();
});

// ✅ 4. 正确导出（在文件末尾）
export default router;