<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 管理中心</span>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 10px; font-size: 16px;">{{ username }}</span>
          <el-avatar icon="el-icon-user-solid" size="small" style="margin-right: 15px;"></el-avatar>
          <el-button type="danger" size="small" @click="logout">登出账户</el-button>
        </div>
      </el-header>
      
      <el-container>
        <!-- 侧边栏：保留返回首页，共5个功能标签 -->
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
          <!-- 数据概览 -->
          <div class="overview-cards">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/admin/vehicles')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #409EFF;">
                      <i class="el-icon-truck"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.totalVehicles }}</div>
                      <div class="stats-label">车辆总数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/admin/tenant-manage')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #E6A23C;">
                      <i class="el-icon-user"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.totalTenants }}</div>
                      <div class="stats-label">租户数量</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="stats-card" @click.native="$router.push('/admin/owner-manage')">
                  <div class="stats-content">
                    <div class="stats-icon" style="background-color: #F56C6C;">
                      <i class="el-icon-s-custom"></i>
                    </div>
                    <div class="stats-info">
                      <div class="stats-number">{{ stats.totalOwners }}</div>
                      <div class="stats-label">车主数量</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 待处理审核 -->
          <div class="pending-reviews">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>车辆待处理审核</span>
                </div>
              </template>
    
              <!-- ✅ 优化表格：均匀分布，移除操作列 -->
              <el-table 
                :data="pendingReviews" 
                style="width: 100%" 
                stripe
                :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
                :cell-style="{ padding: '12px 0' }"
                :row-style="{ cursor: 'pointer' }"
                @row-click="handleRowClick">
                
                <!-- 类型列：固定宽度 -->
                <el-table-column prop="type" label="审核类型" width="110" align="center">
                  <template #default="scope">
                    <el-tag 
                        :type="scope.row.type === 'vehicle' ? 'warning' : 'info'" 
                        size="small"
                        effect="dark">
                      车辆审核
                    </el-tag>
                  </template>
                </el-table-column>
                
                <!-- 申请人姓名列：弹性宽度 -->
                <el-table-column prop="applicant_name" label="申请人姓名" min-width="150" align="center">
                  <template #default="scope">
                    <span class="applicant-name">{{ scope.row.applicant_name }}</span>
                  </template>
                </el-table-column>
                
                <!-- 用户类型列：固定宽度 -->
                <el-table-column prop="applicant_type" label="用户身份" width="110" align="center">
                  <template #default="scope">
                    <el-tag size="small" type="success">
                      车主
                    </el-tag>
                  </template>
                </el-table-column>
                
                <!-- 提交时间列：固定宽度 -->
                <el-table-column prop="submit_time" label="提交时间" width="150" align="center">
                  <template #default="scope">
                            {{ scope.row.submit_time.substr(0, 20) }}
                  </template>
                </el-table-column>
                
                <!-- 审核内容列：自动占据剩余空间 -->
                <el-table-column prop="content" label="审核内容" min-width="250" show-overflow-tooltip>
                  <template #default="scope">
                    <span class="review-content">{{ scope.row.content }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
          
          <!-- 停车场待处理审核 -->
          <div class="pending-reviews">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>停车场待处理审核</span>
                </div>
              </template>
    
              <!-- ✅ 优化表格：均匀分布，移除操作列 -->
              <el-table 
                :data="pendingParkingReviews" 
                style="width: 100%" 
                stripe
                :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
                :cell-style="{ padding: '12px 0' }"
                :row-style="{ cursor: 'pointer' }"
                @row-click="handleRowClick">
                
                <!-- 类型列：固定宽度 -->
                <el-table-column prop="type" label="审核类型" width="110" align="center">
                  <template>
                    <el-tag 
                        :type="primary" 
                        size="small"
                        effect="dark">
                      停车场审核
                    </el-tag>
                  </template>
                </el-table-column>
                
                <!-- 申请人姓名列：弹性宽度 -->
                <el-table-column prop="applicant_name" label="申请人姓名" min-width="150" align="center">
                  <template #default="scope">
                    <span class="applicant-name">{{ scope.row.applicant_name }}</span>
                  </template>
                </el-table-column>
                
                <!-- 用户类型列：固定宽度 -->
                <el-table-column prop="applicant_type" label="用户身份" width="110" align="center">
                  <template #default="scope">
                    <el-tag 
                        size="small" 
                        :type="scope.row.applicant_type === 'tenant' ? 'primary' : 'success'">
                      {{ scope.row.applicant_type === 'tenant' ? '租户' : '车主' }}
                    </el-tag>
                  </template>
                </el-table-column>
                
                <!-- 提交时间列：固定宽度 -->
                <el-table-column prop="submit_time" label="提交时间" width="150" align="center">
                  <template #default="scope">
                            {{ scope.row.submit_time.substr(0, 20) }}
                  </template>
                </el-table-column>
                
                <!-- 审核内容列：自动占据剩余空间 -->
                <el-table-column prop="content" label="审核内容" min-width="250" show-overflow-tooltip>
                  <template #default="scope">
                    <span class="review-content">{{ scope.row.content }}</span>
                  </template>
                </el-table-column>
              </el-table>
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
  name: "admin-index",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      stats: {
        totalVehicles: 0,
        totalTenants: 0,
        totalOwners: 0
      },
      pendingReviews: [],
      pendingParkingReviews: []
    }
  },
  mounted() {
    this.loadAdminStats();
    this.loadPendingReviews();
    this.loadPendingParkingReviews();
  },
  methods: {
    async loadAdminStats() {
      try {
        const response = await this.$axios.get('/admin/stats');
        this.stats = response.data;
      } catch (error) {
        console.error('加载统计数据失败:', error);
        this.$message.error('加载统计数据失败');
      }
    },
    async loadPendingParkingReviews() {
      try {
        const res = await this.$axios.get('/admin/reviews/pending-parking');
        this.pendingParkingReviews = res.data;
      } catch (e) {
        console.error('加载停车场待审失败:', e);
      }
    },
    async loadPendingReviews() {
      try {
        const response = await this.$axios.get('/admin/reviews/pending');
        this.pendingReviews = response.data;
      } catch (error) {
        console.error('加载待处理审核失败:', error);
      }
    },
    viewAllReviews() {
      this.$router.push('/admin/vehicle-review');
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pending-reviews {
  margin-bottom: 20px;
}

.applicant-name {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  text-align: center;
}

.review-content {
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
}

/* 表格行悬停效果 */
::v-deep .el-table tbody tr:hover {
  background-color: #f5f7fa;
}

/* 确保内容垂直居中 */
::v-deep .el-table td {
  vertical-align: middle;
}
</style>