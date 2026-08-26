<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 租户中心</span>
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
            <el-menu-item index="/tenant">
              <i class="el-icon-s-home"></i>
              <span slot="title">返回首页</span>
            </el-menu-item>
            <el-menu-item index="/tenant/rent-vehicle">
              <i class="el-icon-truck"></i>
              <span slot="title">租赁车辆</span>
            </el-menu-item>
            <el-menu-item index="/tenant/orders">
              <i class="el-icon-document"></i>
              <span slot="title">订单管理</span>
            </el-menu-item>
            <el-menu-item index="/tenant/messages">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">交流服务</span>
            </el-menu-item>
            <el-menu-item index="/tenant/parkings">
  <i class="el-icon-place"></i>
  <span slot="title">停车场推荐</span>
</el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main>
          <!-- ✅ 统计卡片区域 -->
          <div class="overview-cards">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/tenant/orders')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #E6A23C;">
                      <i class="el-icon-s-order"></i>
                    </div>
                    <div class="stats-info">
                      <!-- ✅ 只显示待支付订单数 -->
                      <div class="stats-number">{{ stats.pendingOrders }}</div>
                      <div class="stats-label">待支付订单</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/tenant/messages')">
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

          <!-- 车辆搜索筛选区域 -->
          <div class="search-section">
            <el-card shadow="hover">
              <div slot="header" class="clearfix">
                <span style="font-size: 16px; font-weight: bold;">车辆搜索</span>
              </div>
              <el-form :inline="true" :model="searchForm" class="demo-form-inline">
                <el-form-item label="车型">
                  <el-select v-model="searchForm.vehicleType" placeholder="选择车型" clearable style="width: 120px">
                    <el-option label="房车" value="motorhome"></el-option>
                    <el-option label="拖挂房车" value="trailer"></el-option>
                    <el-option label="露营车" value="campervan"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item label="价格范围">
                  <el-input v-model="searchForm.minPrice" placeholder="最低价" style="width: 100px" type="number"></el-input>
                  -
                  <el-input v-model="searchForm.maxPrice" placeholder="最高价" style="width: 100px" type="number"></el-input>
                </el-form-item>
                <el-form-item label="品牌">
                  <el-input v-model="searchForm.brand" placeholder="品牌名称" style="width: 120px"></el-input>
                </el-form-item>
                <el-form-item label="燃料类型">
                  <el-select v-model="searchForm.fuelType" placeholder="燃料类型" clearable style="width: 120px">
                    <el-option label="汽油" value="gasoline"></el-option>
                    <el-option label="柴油" value="diesel"></el-option>
                    <el-option label="电动" value="electric"></el-option>
                    <el-option label="混合动力" value="hybrid"></el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
                  <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>

          <!-- 车辆展示区域 -->
          <div class="vehicle-list">
            <el-card shadow="hover">
              <div slot="header" class="clearfix">
                <span style="font-size: 16px; font-weight: bold;">
                  {{ searchPerformed ? '搜索结果' : '欢迎使用房车租赁平台' }}
                  <span v-if="vehicleList.length > 0" style="font-size: 14px; color: #666; margin-left: 10px;">
                    (共找到 {{ vehicleList.length }} 辆车)
                  </span>
                </span>
              </div>
              
              <!-- 搜索前提示 -->
              <div v-if="!searchPerformed" class="welcome-tips">
                <el-empty description="请使用上方搜索条件查找您心仪的房车">
                  <el-button type="primary" @click="showAllVehicles">显示所有可用车辆</el-button>
                </el-empty>
              </div>

              <!-- 搜索结果为空 -->
              <div v-else-if="vehicleList.length === 0" class="no-results">
                <el-empty description="未找到符合条件的车辆，请调整搜索条件">
                  <el-button type="primary" @click="showAllVehicles">显示所有可用车辆</el-button>
                </el-empty>
              </div>

              <!-- 搜索结果 -->
              <el-row :gutter="20" v-else>
                <el-col :span="8" v-for="vehicle in vehicleList" :key="vehicle.vehicle_id" style="margin-bottom: 20px;">
                  <el-card :body-style="{ padding: '0px' }" shadow="hover" class="vehicle-card">
                    <img :src="vehicle.primaryImage" class="vehicle-image" @error="handleImageError">
                    <div style="padding: 14px;">
                      <div class="vehicle-info">
                        <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
                        <p class="vehicle-type">{{ getVehicleTypeText(vehicle.vehicle_type) }}</p>
                        <p class="vehicle-details">
                          <span class="detail-item">{{ vehicle.year }}年</span>
                          <span class="detail-item">{{ getFuelTypeText(vehicle.fuel_type) }}</span>
                          <span class="detail-item">{{ getTransmissionText(vehicle.transmission) }}</span>
                        </p>
                        <p class="vehicle-price">¥{{ vehicle.daily_price }}/天</p>
                        <p class="vehicle-features">{{ getFeaturesText(vehicle.features) }}</p>
                      </div>
                      <div class="bottom clearfix">
                        <el-button type="primary" size="small" @click="viewVehicleDetail(vehicle.vehicle_id)">查看详情</el-button>
                        <el-button type="success" size="small" @click="bookVehicle(vehicle)">立即预订</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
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
  name: "tenant-index",
  data() {
    return {
      username: sessionStorage.getItem('username') || '游客',
      searchPerformed: false,
      searchForm: {
        vehicleType: '',
        minPrice: '',
        maxPrice: '',
        brand: '',
        fuelType: ''
      },
      vehicleList: [],
      // ✅ 统计数据
      stats: {
        pendingOrders: 0,  // 待支付订单数
        unreadMessages: 0  // 未读消息数
      }
    }
  },
  mounted() {
    this.loadDashboardData();
    console.log('首页加载完成，等待用户搜索操作...');
  },
  methods: {
    // ✅ 核心修复：只统计待支付状态的订单
    async loadDashboardData() {
      try {
        const tenantId = sessionStorage.getItem('userId');
        if (!tenantId) {
          console.error('用户ID不存在');
          this.stats = { pendingOrders: 0, unreadMessages: 0 };
          return;
        }
        
        // 1. 获取订单列表
        const orderResponse = await this.$axios.get(`/orders/list?tenantId=${tenantId}`);
        if (orderResponse.data && orderResponse.data.success && Array.isArray(orderResponse.data.data)) {
          const orders = orderResponse.data.data;
          console.log('📋 原始订单数据:', orders);
          
          // ✅ 只统计待支付(pending)状态的订单
          const pendingOrders = orders.filter(order => {
            // 兼容不同的字段命名（orderStatus 或 order_status）
            const status = order.orderStatus || order.order_status;
            console.log(`订单号: ${order.orderNumber}, 状态: ${status}`);
            return status === 'pending';
          });
          
          this.stats.pendingOrders = pendingOrders.length;
          console.log('🎯 待支付订单数量:', this.stats.pendingOrders);
        } else {
          console.warn('订单数据格式异常:', orderResponse.data);
          this.stats.pendingOrders = 0;
        }
        
        // 2. 获取未读消息数量
        try {
          const msgResponse = await this.$axios.get(`/messages/unread-count?userId=${tenantId}`);
          if (msgResponse.data && msgResponse.data.success) {
            this.stats.unreadMessages = msgResponse.data.data.count || 0;
          }
        } catch (msgError) {
          console.warn('未读消息接口未实现:', msgError.message);
          this.stats.unreadMessages = 0;
        }

        console.log('✅ 仪表盘数据加载完成:', this.stats);
      } catch (error) {
        console.error('加载仪表盘数据失败:', error);
        this.stats = { pendingOrders: 0, unreadMessages: 0 };
      }
    },
    
    // 其余方法保持不变...
    async handleSearch() {
      console.log('搜索条件:', this.searchForm);
      this.searchPerformed = true;
      
      try {
        const searchParams = new URLSearchParams();
        
        if (this.searchForm.vehicleType) {
          searchParams.append('vehicleType', this.searchForm.vehicleType);
        }
        if (this.searchForm.brand) {
          searchParams.append('brand', this.searchForm.brand);
        }
        if (this.searchForm.fuelType) {
          searchParams.append('fuelType', this.searchForm.fuelType);
        }
        if (this.searchForm.minPrice) {
          searchParams.append('minPrice', this.searchForm.minPrice);
        }
        if (this.searchForm.maxPrice) {
          searchParams.append('maxPrice', this.searchForm.maxPrice);
        }
        
        console.log('发送搜索请求，参数:', searchParams.toString());
        
        const response = await this.$axios.get(`/owner/vehicles/rentable/search?${searchParams.toString()}`);
        
        console.log('搜索响应:', response.data);
        
        this.vehicleList = response.data.map(vehicle => ({
          ...vehicle,
          vehicle_id: vehicle.vehicleId || vehicle.vehicle_id,
          daily_price: vehicle.dailyPrice || vehicle.daily_price,
          vehicle_type: vehicle.vehicleType || vehicle.vehicle_type,
          fuel_type: vehicle.fuelType || vehicle.fuel_type,
          transmission: vehicle.transmission || vehicle.transmission,
          year: vehicle.year || vehicle.year,
          address: vehicle.address || vehicle.address,
          primaryImage: DEFAULT_IMAGE
        }));
        
        await this.loadVehicleImages();
        
        this.$message({
          message: `找到 ${this.vehicleList.length} 辆符合条件的车辆`,
          type: 'success'
        });
        
      } catch (error) {
        console.error('搜索车辆失败:', error);
        this.$message.error('搜索车辆失败，请稍后重试');
        this.vehicleList = [];
      }
    },
    
    resetSearch() {
      this.searchForm = {
        vehicleType: '',
        minPrice: '',
        maxPrice: '',
        brand: '',
        fuelType: ''
      };
      this.searchPerformed = false;
      this.vehicleList = [];
      this.$message.info('搜索条件已重置');
    },
    
    async showAllVehicles() {
      this.searchForm = {
        vehicleType: '',
        minPrice: '',
        maxPrice: '',
        brand: '',
        fuelType: ''
      };
      
      try {
        const response = await this.$axios.get('/owner/vehicles/rentable');
        
        this.vehicleList = response.data.map(vehicle => ({
          ...vehicle,
          vehicle_id: vehicle.vehicleId || vehicle.vehicle_id,
          daily_price: vehicle.dailyPrice || vehicle.daily_price,
          vehicle_type: vehicle.vehicleType || vehicle.vehicle_type,
          fuel_type: vehicle.fuelType || vehicle.fuel_type,
          transmission: vehicle.transmission || vehicle.transmission,
          year: vehicle.year || vehicle.year,
          address: vehicle.address || vehicle.address,
          primaryImage: DEFAULT_IMAGE
        }));
        
        await this.loadVehicleImages();
        this.searchPerformed = true;
        
        this.$message({
          message: `显示所有 ${this.vehicleList.length} 辆可用车辆`,
          type: 'success'
        });
        
      } catch (error) {
        console.error('加载所有车辆失败:', error);
        this.$message.error('加载车辆失败');
      }
    },
    
    async loadVehicleImages() {
      for (const vehicle of this.vehicleList) {
        try {
          const vehicleId = vehicle.vehicleId || vehicle.vehicle_id;
          const response = await this.$axios.get(
            `/owner/vehicles/images/list?vehicleId=${vehicleId}`
          );
          
          if (response.data.success && response.data.data?.length > 0) {
            const primaryImage = response.data.data.find(img => img.isPrimary) || response.data.data[0];
            this.$set(vehicle, 'primaryImage', primaryImage.imageUrl);
          } else {
            this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
          }
        } catch (error) {
          console.error(`加载车辆 ${vehicle.vehicle_id} 图片失败:`, error);
          this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
        }
      }
    },
    
    viewVehicleDetail(vehicleId) {
      const id = vehicleId || this.vehicle_id;
      this.$router.push(`/vehicle/detail/${id}`);
    },
    
    bookVehicle(vehicle) {
      const vehicleId = vehicle.vehicleId || vehicle.vehicle_id;
      this.$router.push({
        path: '/booking',
        query: { vehicleId: vehicleId }
      });
    },
    
    getVehicleTypeText(type) {
      const typeMap = {
        'motorhome': '房车',
        'trailer': '拖挂房车',
        'campervan': '露营车'
      };
      return typeMap[type] || type;
    },
    
    getFuelTypeText(fuelType) {
      const fuelMap = {
        'gasoline': '汽油',
        'diesel': '柴油',
        'electric': '电动',
        'hybrid': '混合动力'
      };
      return fuelMap[fuelType] || fuelType || '未知';
    },
    
    getTransmissionText(transmission) {
      const transmissionMap = {
        'manual': '手动',
        'automatic': '自动'
      };
      return transmissionMap[transmission] || transmission || '未知';
    },
    
    getFeaturesText(features) {
      if (!features) return '暂无特色设施';
      try {
        const featureList = JSON.parse(features);
        return featureList.slice(0, 3).join(' · ') || '暂无特色设施';
      } catch (e) {
        return features || '暂无特色设施';
      }
    },
    
    truncateAddress(address) {
      if (!address) return '地址未提供';
      return address.length > 20 ? address.substring(0, 20) + '...' : address;
    },
    
    handleImageError(event) {
      event.target.src = DEFAULT_IMAGE;
      event.target.onerror = null;
    },
    
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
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

.vehicle-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.vehicle-info h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.vehicle-type {
  color: #409EFF;
  font-size: 12px;
  margin: 4px 0;
  font-weight: bold;
}

.vehicle-details {
  margin: 8px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-item {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 11px;
  color: #666;
}

.vehicle-price {
  color: #ff6b35;
  font-weight: bold;
  font-size: 18px;
  margin: 8px 0;
}

.vehicle-features {
  color: #888;
  font-size: 12px;
  margin: 4px 0;
  line-height: 1.4;
}

.search-section {
  margin-bottom: 20px;
}

.vehicle-list {
  margin-top: 20px;
}

.welcome-tips, .no-results {
  text-align: center;
  padding: 40px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vehicle-card {
  transition: transform 0.3s, box-shadow 0.3s;
}

.vehicle-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>