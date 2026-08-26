<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车辆管理</span>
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
          <!-- 筛选条件 -->
          <el-card shadow="hover" style="margin-bottom: 20px;">
            <template #header>
              <div class="card-header">
                <span>筛选条件</span>
              </div>
            </template>
            <el-form :inline="true" :model="filterForm" class="demo-form-inline">
              <el-form-item label="状态">
                <el-select v-model="filterForm.status" placeholder="选择状态" clearable style="width: 120px">
                  <el-option label="待审核" value="pending"></el-option>
                  <el-option label="可租" value="active"></el-option>
                  <el-option label="不可租" value="inactive"></el-option>
                  <el-option label="已下架" value="suspended"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="车主信息">
                <el-input v-model="filterForm.ownerInfo" placeholder="车主姓名" style="width: 150px" clearable></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
                <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 车辆列表 -->
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>车辆列表（共 {{ vehicleList.length }} 辆）</span>
                <el-button type="success" size="small" icon="el-icon-refresh" @click="loadVehicles">刷新</el-button>
              </div>
            </template>
            
            <el-table 
              :data="vehicleList" 
              style="width: 100%" 
              v-loading="loading"
              stripe
              :header-cell-style="tableHeaderStyle">
              
              <el-table-column prop="vehicleId" label="车辆ID" width="80"></el-table-column>
              
              <el-table-column label="图片" width="120">
                <template #default="scope">
                  <img :src="scope.row.primaryImage" class="table-image" @error="handleImageError">
                </template>
              </el-table-column>
              
              <el-table-column label="车辆信息" min-width="150">
                <template #default="scope">
                  <div class="vehicle-info">
                    <div class="brand-model">{{ scope.row.brand }} {{ scope.row.model }}</div>
                    <div class="license-plate">车牌：{{ scope.row.licensePlate }}</div>
                    <div class="year">{{ scope.row.year }}年</div>
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column prop="vehicleType" label="车型" width="80">
                <template #default="scope">
                  {{ getVehicleTypeText(scope.row.vehicleType) }}
                </template>
              </el-table-column>
              
              <el-table-column label="燃料/变速箱" width="100">
                <template #default="scope">
                  <el-tag size="mini">{{ getFuelTypeText(scope.row.fuelType) }}</el-tag>
                  <br>
                  <el-tag size="mini">{{ getTransmissionText(scope.row.transmission) }}</el-tag>
                </template>
              </el-table-column>
              
              <el-table-column prop="dailyPrice" label="日租金" width="90">
                <template #default="scope">
                  ¥{{ scope.row.dailyPrice }}
                </template>
              </el-table-column>
              
              <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip></el-table-column>
              
              <!-- 车主信息列 -->
              <el-table-column label="车主信息" min-width="120">
                <template #default="scope">
                  <div class="owner-info">
                    <div class="name">{{ scope.row.ownerName || '-' }}</div>
                  </div>
                </template>
              </el-table-column>
              
              <!-- 租客信息列 -->
              <el-table-column label="租客信息" min-width="120">
                <template #default="scope">
                  <div v-if="scope.row.tenantName === '未出租'">
                    <el-tag type="info" size="small">未出租</el-tag>
                  </div>
                  <div v-else class="tenant-info">
                    <div class="name">{{ scope.row.tenantName }}</div>
                    <div class="phone">{{ scope.row.tenantPhone }}</div>
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column prop="status" label="状态" width="80" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              
              <el-table-column label="操作" width="150" align="center" fixed="right">
                <template #default="scope">
                  <el-button size="mini" type="primary" @click="viewVehicleDetails(scope.row)">详情</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 空状态 -->
            <el-empty v-if="!loading && vehicleList.length === 0" description="暂无车辆"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>

    <!-- 车辆详情对话框 -->
    <el-dialog 
      title="车辆详情" 
      :visible.sync="detailDialogVisible" 
      width="700px"
      :close-on-click-modal="false">
      <el-descriptions :column="2" border v-if="currentVehicle">
        <!-- 车辆基本信息 -->
        <el-descriptions-item label="车辆ID">{{ currentVehicle.vehicleId }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ currentVehicle.licensePlate }}</el-descriptions-item>
        
        <el-descriptions-item label="车辆品牌" :span="2">
          <span style="font-weight: bold; color: #409EFF;">
            {{ currentVehicle.brand }} {{ currentVehicle.model }}
          </span>
        </el-descriptions-item>
        
        <el-descriptions-item label="车辆类型">{{ getVehicleTypeText(currentVehicle.vehicleType) }}</el-descriptions-item>
        <el-descriptions-item label="年份">{{ currentVehicle.year }} 年</el-descriptions-item>
        
        <el-descriptions-item label="车辆大小">{{ currentVehicle.vehicleSize || '-' }}</el-descriptions-item>
        <el-descriptions-item label="日租金">
          <span style="color: #ff6b35; font-weight: bold;">¥{{ currentVehicle.dailyPrice }}</span>
        </el-descriptions-item>
        
        <el-descriptions-item label="燃料类型">
          <el-tag size="mini">{{ getFuelTypeText(currentVehicle.fuelType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="变速箱">
          <el-tag size="mini">{{ getTransmissionText(currentVehicle.transmission) }}</el-tag>
        </el-descriptions-item>
        
        <el-descriptions-item label="车辆地址" :span="2">
          <i class="el-icon-location-outline"></i> {{ currentVehicle.address }}
        </el-descriptions-item>
        
        <el-descriptions-item label="车辆描述" :span="2">
          <el-input 
            type="textarea" 
            :rows="3" 
            :value="currentVehicle.description" 
            readonly 
            style="color: #606266;">
          </el-input>
        </el-descriptions-item>
        
        <el-descriptions-item label="特色设施" :span="2">
          <el-tag 
            v-for="feature in parseFeatures(currentVehicle.features)" 
            :key="feature" 
            size="mini" 
            type="success"
            style="margin-right: 5px; margin-bottom: 5px;">
            {{ feature }}
          </el-tag>
          <span v-if="!parseFeatures(currentVehicle.features).length">暂无特色设施</span>
        </el-descriptions-item>
        
        <!-- 车主信息 -->
        <el-descriptions-item label="车主姓名" :span="2">
          <i class="el-icon-user"></i> {{ currentVehicle.ownerName || '-' }}
        </el-descriptions-item>
        
        <!-- 租客信息 -->
        <el-descriptions-item label="当前状态" :span="2">
          <el-tag 
            :type="getStatusTagType(currentVehicle.status)" 
            size="medium" 
            effect="dark">
            {{ getStatusText(currentVehicle.status) }}
          </el-tag>
          <el-tag 
            v-if="currentVehicle.tenantName && currentVehicle.tenantName !== '未出租'"
            type="info" 
            size="medium" 
            effect="plain"
            style="margin-left: 10px;">
            已出租给 {{ currentVehicle.tenantName }}
          </el-tag>
        </el-descriptions-item>
        
        <el-descriptions-item 
          label="租客信息" 
          :span="2" 
          v-if="currentVehicle.tenantName && currentVehicle.tenantName !== '未出租'">
          <i class="el-icon-user-solid"></i> {{ currentVehicle.tenantName }}
          <br>
        </el-descriptions-item>
      </el-descriptions>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
const DEFAULT_IMAGE = 'http://localhost:10086/uploads/default-vehicle.jpg';

export default {
  name: "AdminVehicleManage",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      vehicleList: [],
      loading: false,
      filterForm: {
        status: '',
        ownerInfo: ''
      },
      detailDialogVisible: false,
      currentVehicle: null
    }
  },
  computed: {
    tableHeaderStyle() {
      return { background: '#f5f7fa', color: '#606266', fontWeight: '600' };
    }
  },
  mounted() {
    this.loadVehicles();
  },
  methods: {
    async loadVehicles() {
      this.loading = true;
      try {
        const params = {
          status: this.filterForm.status || '',
          ownerInfo: this.filterForm.ownerInfo || ''
        };
        
        console.log('发送的筛选参数:', params);
        
        const response = await this.$axios.get('/admin/vehicles/list', { 
          params: params 
        });
        
        console.log('返回的车辆数据:', response.data);
        
        this.vehicleList = response.data.map(vehicle => ({
          ...vehicle,
          primaryImage: DEFAULT_IMAGE
        }));
        
        await this.loadVehicleImages();
      } catch (error) {
        console.error('加载车辆列表失败:', error);
        this.$message.error('加载车辆列表失败: ' + (error.response?.data?.message || '未知错误'));
      } finally {
        this.loading = false;
      }
    },
    
    async loadVehicleImages() {
      for (const vehicle of this.vehicleList) {
        try {
          const response = await this.$axios.get(
            `/owner/vehicles/images/list?vehicleId=${vehicle.vehicleId}`
          );
          if (response.data.success && response.data.data?.length > 0) {
            const primaryImage = response.data.data.find(img => img.isPrimary) || response.data.data[0];
            this.$set(vehicle, 'primaryImage', primaryImage.imageUrl);
          }
        } catch (error) {
          console.error(`加载车辆 ${vehicle.vehicleId} 图片失败:`, error);
          this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
        }
      }
    },
    
    handleSearch() {
      this.loadVehicles();
    },
    
    resetSearch() {
      this.filterForm = {
        status: '',
        ownerInfo: ''
      };
      this.loadVehicles();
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
    
    getStatusText(status) {
      const statusMap = {
        'pending': '待审核',
        'active': '可租',
        'inactive': '不可租',
        'suspended': '已下架'
      };
      return statusMap[status] || status;
    },
    
    getStatusTagType(status) {
      const typeMap = {
        'pending': 'warning',
        'active': 'success',
        'inactive': 'info',
        'suspended': 'danger'
      };
      return typeMap[status] || 'info';
    },
    
    viewVehicleDetails(vehicle) {
      this.currentVehicle = vehicle;
      this.detailDialogVisible = true;
    },
    
    parseFeatures(featuresStr) {
      if (!featuresStr) return [];
      try {
        const features = JSON.parse(featuresStr);
        return Array.isArray(features) ? features : [];
      } catch (e) {
        return [];
      }
    },
    
    editVehicle(vehicle) {
      this.$message.info('编辑功能开发中...');
    },
    
    handleDelete(vehicle) {
      this.$confirm(`确定要删除车辆 ${vehicle.brand} ${vehicle.model} 吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$axios.delete(`/admin/vehicles/${vehicle.vehicleId}`);
          if (response.data.success) {
            this.$message.success('删除成功');
            this.loadVehicles();
          } else {
            this.$message.error(response.data.message || '删除失败');
          }
        } catch (error) {
          console.error('删除车辆失败:', error);
          this.$message.error('删除失败: ' + (error.response?.data?.message || '未知错误'));
        }
      }).catch(() => {});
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-image { 
  width: 60px; 
  height: 60px; 
  object-fit: cover; 
  border-radius: 4px; 
}

.vehicle-info .brand-model {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.vehicle-info .license-plate {
  color: #909399;
  font-size: 12px;
  margin-bottom: 2px;
}

.vehicle-info .year {
  color: #909399;
  font-size: 12px;
}

.owner-info, .tenant-info {
  font-size: 12px;
  line-height: 1.4;
}

.owner-info .name, .tenant-info .name {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.owner-info .phone, .tenant-info .phone {
  color: #909399;
  font-size: 11px;
}

/* 详情对话框样式 */
::v-deep .el-descriptions-item__label {
  font-weight: bold;
  width: 120px;
  text-align: right;
}

::v-deep .el-descriptions-item__content {
  color: #606266;
}
</style>