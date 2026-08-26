<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车辆审核</span>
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
            <!-- ✅ 返回首页保留 -->
            <el-menu-item index="/admin">
              <i class="el-icon-s-home"></i>
              <span slot="title">返回首页</span>
            </el-menu-item>
              <el-menu-item index="/admin/vehicles">
  <i class="el-icon-truck"></i>
  <span slot="title">车辆管理</span>
</el-menu-item>
              <el-menu-item index="/admin/vehicle-review">
              <i class="el-icon-truck"></i>
              <span slot="title">车辆审核</span>
            </el-menu-item>
            <el-menu-item index="/admin/tenant-manage">
              <i class="el-icon-user"></i>
              <span slot="title">租户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/owner-manage">
              <i class="el-icon-s-custom"></i>
              <span slot="title">车主管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/order-manage">
              <i class="el-icon-s-order"></i>
              <span slot="title">订单管理</span>
            </el-menu-item>
                          <el-menu-item index="/admin/parking-manage">
              <i class="el-icon-place"></i>
              <span slot="title">停车场管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/message-manage">
                <i class="el-icon-chat-dot-round"></i>
              <span slot="title">聊天管理</span>
</el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main>
          <!-- 待审核车辆列表 -->
          <div class="vehicle-review-section">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>待审核车辆（{{ pendingVehicles.length }}辆）</span>
                  <el-button type="success" size="small" icon="el-icon-refresh" @click="loadPendingVehicles">刷新列表</el-button>
                </div>
              </template>
              
              <el-row :gutter="20" v-if="pendingVehicles && pendingVehicles.length > 0">
                <el-col :span="8" v-for="vehicle in pendingVehicles" :key="vehicle.vehicleId" style="margin-bottom: 20px;">
                  <el-card :body-style="{ padding: '0px' }" shadow="never" class="vehicle-card">
                    <img :src="vehicle.primaryImage || '/default-vehicle.jpg'" class="vehicle-image" @error="handleImageError">
                    <div style="padding: 14px;">
                      <div class="vehicle-info">
                        <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
                        <p class="vehicle-type">{{ getVehicleTypeText(vehicle.vehicleType) }}</p>
                        <p class="vehicle-price">¥{{ vehicle.dailyPrice }}/天</p>
                        <p class="vehicle-specs">
                          <el-tag size="mini">{{ getFuelTypeText(vehicle.fuelType) }}</el-tag>
                          <el-tag size="mini">{{ getTransmissionText(vehicle.transmission) }}</el-tag>
                          <el-tag size="mini" v-if="vehicle.vehicleSize">{{ vehicle.vehicleSize }}</el-tag>
                        </p>
                        <p class="vehicle-status">
                          <el-tag type="warning" size="small" effect="dark">
                            {{ getStatusText(vehicle.status) }}
                          </el-tag>
                        </p>
                      </div>
                      <div class="bottom clearfix">
                        <el-button size="small" type="primary" icon="el-icon-edit-outline" @click="openReviewDialog(vehicle)">审核详情</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
              
              <el-empty v-else-if="pendingVehicles && pendingVehicles.length === 0" 
                        description="暂无待审核车辆" 
                        :image-size="100"></el-empty>
              
              <el-skeleton v-else :rows="3" animated></el-skeleton>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 车辆审核对话框 -->
    <el-dialog 
      title="车辆审核" 
      :visible.sync="reviewDialogVisible" 
      width="700px"
      :close-on-click-modal="false"
      top="5vh">
      
      <el-form :model="currentVehicle" label-width="120px" v-if="currentVehicle" class="review-form">
        <!-- 车辆图片展示 -->
        <el-form-item label="车辆照片">
          <img :src="currentVehicle.primaryImage || '/default-vehicle.jpg'" 
               class="dialog-vehicle-image" 
               @error="handleDialogImageError">
        </el-form-item>
        
        <!-- 只读信息 -->
        <el-form-item label="车辆品牌">
          <el-input v-model="currentVehicle.brand" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车辆型号">
          <el-input v-model="currentVehicle.model" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车牌号">
          <el-input v-model="currentVehicle.licensePlate" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车辆年份">
          <el-input :value="currentVehicle.year + '年'" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车辆大小">
          <el-input v-model="currentVehicle.vehicleSize" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="燃料类型">
          <el-input :value="getFuelTypeText(currentVehicle.fuelType)" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="变速箱">
          <el-input :value="getTransmissionText(currentVehicle.transmission)" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="日租金">
          <el-input :value="'¥' + currentVehicle.dailyPrice + '/天'" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车辆地址">
          <el-input v-model="currentVehicle.address" type="textarea" :rows="2" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="车辆描述">
          <el-input v-model="currentVehicle.description" type="textarea" :rows="3" readonly></el-input>
        </el-form-item>
        
        <el-form-item label="特色设施">
          <el-tag v-for="feature in currentVehicle.features" 
                  :key="feature" 
                  size="small" 
                  style="margin-right: 5px; margin-bottom: 5px;">
            {{ feature }}
          </el-tag>
        </el-form-item>
        
        <!-- ✅ 可修改状态 -->
        <el-form-item label="审核状态" required>
          <el-select v-model="reviewStatus" placeholder="请选择审核结果" style="width: 100%">
            <el-option label="通过-可租" value="active"></el-option>
            <el-option label="通过-不可租" value="inactive"></el-option>
            <el-option label="拒绝-已下架" value="suspended"></el-option>
            <el-option label="暂不处理-未审核" value="pending"></el-option>
          </el-select>
          <el-alert title="只有管理员可以修改车辆状态" type="warning" :closable="false" show-icon style="margin-top: 8px;"></el-alert>
        </el-form-item>
      </el-form>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="reviewDialogVisible = false" icon="el-icon-close">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewing" icon="el-icon-check">确认审核</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
const DEFAULT_IMAGE = 'http://localhost:10086/uploads/default-vehicle.jpg';
export default {
  name: "VehicleReview",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      pendingVehicles: [],
      // 审核对话框数据
      reviewDialogVisible: false,
      currentVehicle: null,
      reviewStatus: 'pending',
      reviewing: false
    }
  },
  mounted() {
    this.loadPendingVehicles();
  },
  methods: {
    // 加载待审核车辆列表
    async loadPendingVehicles() {
      try {
        const response = await this.$axios.get('/owner/vehicles/pending');
        this.pendingVehicles = response.data;
        // 为每辆车加载图片
        await this.loadVehicleImages();
      } catch (error) {
        console.error('加载待审核车辆失败:', error);
        this.$message.error('加载待审核车辆失败');
      }
    },
    
    // 加载车辆图片
    async loadVehicleImages() {
      for (const vehicle of this.pendingVehicles) {
        try {
          const response = await this.$axios.get(
            `/owner/vehicles/images/list?vehicleId=${vehicle.vehicleId}`
          );
          if (response.data.success && response.data.data.length > 0) {
            const primaryImage = response.data.data.find(img => img.isPrimary) || response.data.data[0];
            this.$set(vehicle, 'primaryImage', primaryImage.imageUrl);
          } else {
            this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
          }
        } catch (error) {
          console.error(`加载车辆 ${vehicle.vehicleId} 图片失败:`, error);
          this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
        }
      }
    },
    
    // 打开审核对话框
    openReviewDialog(vehicle) {
      this.currentVehicle = {
        ...vehicle,
        // 解析JSON格式的features
        features: vehicle.features ? JSON.parse(vehicle.features) : []
      };
      this.reviewStatus = vehicle.status; // 保持当前状态
      this.reviewDialogVisible = true;
    },
    
    // 提交审核
    async submitReview() {
      if (!this.currentVehicle) return;
      
      this.reviewing = true;
      try {
        const response = await this.$axios.post(
          `/owner/vehicles/review/${this.currentVehicle.vehicleId}`,
          { status: this.reviewStatus }
        );
        
        if (response.data.success) {
          this.$message.success('审核成功！车辆状态已更新');
          this.reviewDialogVisible = false;
          // 刷新列表
          await this.loadPendingVehicles();
        } else {
          this.$message.error(response.data.message || '审核失败');
        }
      } catch (error) {
        console.error('审核失败:', error);
        this.$message.error('审核失败：' + (error.response?.data?.message || '未知错误'));
      } finally {
        this.reviewing = false;
      }
    },
    
    // 获取车辆类型文本
    getVehicleTypeText(type) {
      const typeMap = {
        'motorhome': '房车',
        'trailer': '拖挂房车',
        'campervan': '露营车'
      };
      return typeMap[type] || type;
    },
    
    // 获取燃料类型文本
    getFuelTypeText(type) {
      const typeMap = {
        'gasoline': '汽油',
        'diesel': '柴油',
        'electric': '电动',
        'hybrid': '混动'
      };
      return typeMap[type] || type;
    },
    
    // 获取变速箱类型文本
    getTransmissionText(type) {
      const typeMap = {
        'manual': '手动',
        'automatic': '自动'
      };
      return typeMap[type] || type;
    },
    
    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'pending': '未审核',
        'active': '可租',
        'inactive': '不可租',
        'suspended': '已下架'
      };
      return statusMap[status] || '未知';
    },
    
    // 图片错误处理
    handleImageError(event) {
      event.target.src = DEFAULT_IMAGE;
      event.target.onerror = null;
    },
    
    // 对话框图片错误处理
    handleDialogImageError(event) {
      event.target.src = DEFAULT_IMAGE;
      event.target.onerror = null;
    },
    
    // 登出
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    }
  }
}
</script>

<style scoped>
.vehicle-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
}

.dialog-vehicle-image {
  width: 100%;
  max-height: 200px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #DCDFE6;
}

.vehicle-info h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.vehicle-type {
  color: #666;
  font-size: 12px;
  margin: 4px 0;
}

.vehicle-price {
  color: #ff6b35;
  font-weight: bold;
  margin: 8px 0;
  font-size: 14px;
}

.vehicle-specs .el-tag {
  margin-right: 8px;
  margin-bottom: 5px;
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vehicle-review-section {
  margin-bottom: 20px;
}

.vehicle-card {
  transition: transform 0.3s ease;
}

.vehicle-card:hover {
  transform: translateY(-5px);
}

/* 审核对话框样式 */
.review-form .el-form-item {
  margin-bottom: 15px;
}

.review-form .el-input.is-disabled .el-input__inner {
  color: #606266;
  background-color: #F5F7FA;
}
</style>