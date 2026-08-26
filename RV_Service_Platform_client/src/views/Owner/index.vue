<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车主中心</span>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 10px; font-size: 16px;">{{ username }}</span>
          <el-avatar icon="el-icon-user-solid" size="small" style="margin-right: 15px;"></el-avatar>
          <el-button type="danger" size="small" @click="logout">登出账户</el-button>
        </div>
      </el-header>
      
      <el-container>
        <!-- 侧边栏 -->
        <el-aside width="200px" style="background-color: #545c64; min-height: calc(100vh - 60px);">
          <el-menu
            background-color="#545c64"
            text-color="#fff"
            active-text-color="#ffd04b"
            :default-active="$route.path"
            router>
            <el-menu-item index="/owner">
              <i class="el-icon-s-home"></i>
              <span slot="title">返回首页</span>
            </el-menu-item>
            <el-menu-item index="/owner/vehicles">
              <i class="el-icon-truck"></i>
              <span slot="title">车辆管理</span>
            </el-menu-item>
            <el-menu-item index="/owner/orders">
              <i class="el-icon-document"></i>
              <span slot="title">订单管理</span>
            </el-menu-item>
            <el-menu-item index="/owner/messages">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">交流服务</span>
            </el-menu-item>
            <el-menu-item index="/owner/parkings">
  <i class="el-icon-place"></i>
  <span slot="title">停车场推荐</span>
</el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main>
          <!-- 数据概览 -->
          <div class="overview-cards">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/owner/vehicles')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #409EFF;">
                      <i class="el-icon-truck"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.totalVehicles }}</div>
                      <div class="stats-label">我的车辆</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/owner/orders')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #67C23A;">
                      <i class="el-icon-s-order"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.pendingOrders }}</div>
                      <div class="stats-label">待处理订单</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="stats-card">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #E6A23C;">
                      <i class="el-icon-money"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">¥{{ stats.monthlyIncome }}</div>
                      <div class="stats-label">本月收入</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/owner/messages')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #F56C6C;">
                      <i class="el-icon-chat-dot-round"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.unreadMessages }}</div>
                      <div class="stats-label">未读消息</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 最近订单 -->
          <!-- 最近订单 -->
<div class="recent-orders">
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span>最近订单</span>
        <el-button type="text" @click="viewAllOrders">查看全部</el-button>
      </div>
    </template>
    <el-table :data="recentOrders.slice(0, 3)" style="width: 100%">  <!-- ✅ 修改这里，添加 .slice(0, 3) -->
      <el-table-column prop="order_number" label="订单号" width="180"></el-table-column>
      <el-table-column prop="vehicle_info" label="车辆信息">
        <template #default="scope">
          {{ scope.row.brand }} {{ scope.row.model }}
        </template>
      </el-table-column>
      <el-table-column prop="tenant_name" label="租户"></el-table-column>
      <el-table-column prop="start_date" label="开始日期" width="120"></el-table-column>
      <el-table-column prop="end_date" label="结束日期" width="120"></el-table-column>
      <el-table-column prop="total_amount" label="金额" width="100">
        <template #default="scope">
          ¥{{ scope.row.total_amount }}
        </template>
      </el-table-column>
      <el-table-column prop="order_status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.order_status)">
            {{ getOrderStatusText(scope.row.order_status) }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</div>

          <!-- 我的车辆 -->
<!-- 我的车辆 -->
<div class="my-vehicles">
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <!-- ✅ 添加数量显示 -->
        <span class="vehicle-title">
          我的车辆 
          <el-tag type="success" size="small" class="vehicle-count">
            {{ stats.totalVehicles }}
          </el-tag>
        </span>
        <el-button type="primary" size="small" @click="addVehicle">添加车辆</el-button>
      </div>
    </template>
    <el-row :gutter="20" v-if="myVehicles && myVehicles.length > 0">
      <el-col 
        :span="8" 
        v-for="vehicle in myVehicles"
        :key="vehicle.vehicle_id || vehicle.vehicleId"
        style="margin-bottom: 20px;"
        :data-vehicle-id="vehicle.vehicle_id || vehicle.vehicleId">
        
        <el-card :body-style="{ padding: '0px' }" shadow="never">
          <img 
            :src="vehicle.primaryImage || '/default-vehicle.jpg'" 
            class="vehicle-image" 
            @error="handleImageError">
          <div style="padding: 14px;">
            <div class="vehicle-info">
              <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
              <p class="vehicle-price">¥{{ vehicle.daily_price || vehicle.dailyPrice }}/天</p>
              <p class="vehicle-status">
                <el-tag 
                  :type="(vehicle.status === 'active' || vehicle.status === '可租') ? 'success' : 'info'" 
                  size="small">
                  {{ (vehicle.status === 'active' || vehicle.status === '可租') ? '可租' : '不可租' }}
                </el-tag>
              </p>
            </div>
            <div class="bottom clearfix">
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-else description="暂无车辆"></el-empty>
  </el-card>
</div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
const DEFAULT_IMAGE = 'http://localhost:10086/uploads/default-vehicle.jpg';
export default {
  name: "owner-index",
  data() {
    return {
      username: sessionStorage.getItem('username') || '游客',
      newlyAddedVehicleId: null,
      stats: {
        totalVehicles: 0,
        pendingOrders: 0,
        monthlyIncome: 0,
        unreadMessages: 0
      },
      recentOrders: [],
      myVehicles: [],
      pollingInterval: null // 用于存储定时器ID
    }
  },
  mounted() {
    this.loadDashboardData();
    this.loadRecentOrders();
    this.loadMyVehicles();
    
    // 启动轮询
    this.pollingInterval = setInterval(() => {
      this.fetchUnreadCount();
    }, 3000);

    // 监听页面可见性变化
    document.addEventListener('visibilitychange', this.handleVisibilityChange);
  },
  beforeDestroy() {
    // 清除轮询
    if (this.pollingInterval) {
      clearInterval(this.pollingInterval);
    }
    
    // 移除事件监听
    document.removeEventListener('visibilitychange', this.handleVisibilityChange);
  },
  methods: {
    async loadDashboardData() {
      try {
        const ownerId = sessionStorage.getItem('userId');
        if (!ownerId) {
          console.error('用户ID不存在');
          return;
        }
        
        const response = await this.$axios.get(`/owner/dashboard?ownerId=${ownerId}`);
        this.stats = response.data;
        this.fetchUnreadCount();
        
        console.log('✅ 仪表盘数据加载成功:', this.stats);
      } catch (error) {
        console.error('加载仪表盘数据失败:', error);
        this.$message.error('加载数据失败');
      }
    },
    
    async loadRecentOrders() {
      try {
        const ownerId = sessionStorage.getItem('userId');
        if (!ownerId) {
          console.error('❌ 用户ID不存在');
          this.$message.error('用户未登录');
          return;
        }
        
        console.log('📡 加载最近订单，ownerId:', ownerId);
        
        const response = await this.$axios.get('/owner/orders/recent', {
          params: { ownerId: parseInt(ownerId) }
        });
        
        if (response.data && response.data.success) {
          this.recentOrders = response.data.data || [];
        } else {
          this.recentOrders = response.data || [];
        }
        
        console.log('✅ 最近订单加载成功:', this.recentOrders);
      } catch (error) {
        console.error('❌ 加载最近订单失败:', error);
        this.$message.error('加载最近订单失败');
      }
    },
    
    async loadMyVehicles() {
      try {
        const ownerId = sessionStorage.getItem('userId');
        if (!ownerId) {
          this.$message.error('用户未登录');
          this.$router.replace('/login');
          return;
        }
        
        const response = await this.$axios.get(`/owner/vehicles/list?ownerId=${ownerId}`);
        
        this.myVehicles = response.data.map(vehicle => ({
          ...vehicle,
          primaryImage: DEFAULT_IMAGE
        }));
        
        const imagePromises = this.myVehicles.map(async (vehicle) => {
          try {
            if (!vehicle.vehicle_id && !vehicle.vehicleId) {
              console.warn('车辆ID不存在:', vehicle);
              return;
            }
            
            const vehicleId = vehicle.vehicleId || vehicle.vehicle_id;
            
            const imageResponse = await this.$axios.get(
              `/owner/vehicles/images/list?vehicleId=${vehicleId}`
            );
            
            if (imageResponse.data.success && imageResponse.data.data?.length > 0) {
              const images = imageResponse.data.data;
              const primaryImg = images.find(img => img.isPrimary) || images[0];
              
              this.$set(vehicle, 'primaryImage', primaryImg.imageUrl);
            }
          } catch (imgError) {
            console.error(`加载车辆 ${vehicle.vehicle_id} 图片失败:`, imgError);
            this.$set(vehicle, 'primaryImage', '/default-vehicle.jpg');
          }
        });
        
        await Promise.allSettled(imagePromises);
        
        if (this.newlyAddedVehicleId) {
          this.$nextTick(() => {
            const newVehicleCard = document.querySelector(`[data-vehicle-id="${this.newlyAddedVehicleId}"]`);
            if (newVehicleCard) {
              newVehicleCard.scrollIntoView({ behavior: 'smooth', block: 'center' });
              newVehicleCard.classList.add('newly-added-highlight');
              setTimeout(() => {
                newVehicleCard.classList.remove('newly-added-highlight');
              }, 3000);
            }
          });
          this.newlyAddedVehicleId = null;
        }
        
      } catch (error) {
        console.error('加载我的车辆失败:', error);
        this.$message.error('加载车辆失败');
      }
    },
    
    viewAllOrders() {
      this.$router.push('/owner/orders');
    },
    
    addVehicle() {
      this.$router.push('/owner/vehicles');
    },
    
    editVehicle(vehicleId) {
      this.$router.push(`/owner/vehicle/edit/${vehicleId}`);
    },
    
    viewVehicleStats(vehicleId) {
      this.$router.push(`/owner/vehicle/stats/${vehicleId}`);
    },
    
    handleOrder(order) {
      this.$router.push(`/owner/order/detail/${order.order_id}`);
    },
    
    getOrderStatusText(status) {
      const statusMap = {
        'pending': '待确认',
        'confirmed': '已确认',
        'paid': '已支付',
        'active': '进行中',
        'completed': '已完成',
        'cancelled': '已取消',
        'refunded': '已退款'
      };
      return statusMap[status] || status;
    },
    
    getStatusTagType(status) {
      const typeMap = {
        'pending': 'warning',
        'confirmed': 'info',
        'paid': '',
        'active': 'success',
        'completed': 'success',
        'cancelled': 'danger',
        'refunded': 'info'
      };
      return typeMap[status] || 'info';
    },
    
    handleImageError(event) {
      event.target.src = DEFAULT_IMAGE;
      event.target.onerror = null;
    },
    
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    },
    
    getVehicleTypeText(type) {
      const typeMap = {
        'motorhome': '房车',
        'trailer': '拖挂房车',
        'campervan': '露营车'
      };
      return typeMap[type] || type;
    },
    
    getFuelTypeText(type) {
      const typeMap = {
        'gasoline': '汽油',
        'diesel': '柴油',
        'electric': '电动',
        'hybrid': '混动'
      };
      return typeMap[type] || type;
    },
    
    getTransmissionText(type) {
      const typeMap = {
        'manual': '手动',
        'automatic': '自动'
      };
      return typeMap[type] || type;
    },
    
    // 页面可见性变化处理函数
    handleVisibilityChange() {
      if (!document.hidden) {
        // 当页面变为可见时（从消息页面返回），立即刷新未读数
        this.fetchUnreadCount();
      }
    },
    
    // 获取未读消息数量
    async fetchUnreadCount() {
      try {
        const ownerId = sessionStorage.getItem('userId');
        if (!ownerId) {
          console.error('用户ID不存在');
          return;
        }
        const response = await this.$axios.get(`/messages/unread-count?userId=${ownerId}`);
        if (response.data.success) {
          this.stats.unreadMessages = response.data.data.count;
        }
      } catch (error) {
        console.error('获取未读消息数量失败:', error);
      }
    }
  }
}
</script>

<style scoped>
.overview-cards {
  margin-bottom: 20px;
}

.stats-card {
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-5px);
}

.stats-content {
  display: flex;
  align-items: center;
}

.stats-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  margin-right: 15px;
}

.stats-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.recent-orders, .my-vehicles {
  margin-bottom: 20px;
}

.vehicle-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
}

.vehicle-info h4 {
  margin: 0 0 8px 0;
  color: #333;
}

.vehicle-price {
  color: #ff6b35;
  font-weight: bold;
  margin: 8px 0;
}

.vehicle-status {
  margin: 8px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vehicle-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
}

.vehicle-info h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.vehicle-price {
  color: #ff6b35;
  font-weight: bold;
  margin: 8px 0;
  font-size: 14px;
}

.vehicle-status {
  margin: 8px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* ✅ 添加高亮动画（如果需要） */
.newly-added-highlight {
  animation: highlight 3s ease-in-out;
}

@keyframes highlight {
  0% {
    box-shadow: 0 0 0 3px #67C23A;
    transform: scale(1.02);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(103, 194, 58, 0.5);
    transform: scale(1.02);
  }
  100% {
    box-shadow: none;
    transform: scale(1);
  }
}

/* 车辆标题样式 */
.vehicle-title {
  display: flex;
  align-items: center;
  gap: 10px;  /* 文字和标签间距 */
  font-size: 16px;
  font-weight: bold;
}

/* 数量标签样式 */
.vehicle-count {
  font-weight: bold;
  border-radius: 12px;
  padding: 0 12px;
  transition: all 0.3s ease;  /* 添加过渡动画 */
}

/* 数字变化时的动画效果 */
.vehicle-count:hover {
  transform: scale(1.1);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.3);
}
</style>