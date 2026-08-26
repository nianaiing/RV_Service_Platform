<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 停车场管理</span>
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
            router
          >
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
        
        <!-- 主内容区域 -->
        <el-main>
          <el-card shadow="hover" v-loading="tableLoading">
            <div slot="header" class="card-header">
              <span style="font-size: 16px; font-weight: bold;">停车场审核管理</span>
              <el-button type="success" size="small" icon="el-icon-refresh" @click="loadData">刷新</el-button>
            </div>
            
            <!-- ✅ 移除 @tab-click="handleTabClick" -->
            <el-tabs v-model="activeTab" type="card">
              <el-tab-pane label="待审核" name="pending">
                <el-table :data="pendingList" stripe style="width: 100%" 
                          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
                          empty-text="暂无待审核停车场">
                  <el-table-column prop="parkingId" label="ID" width="80"></el-table-column>
                  <el-table-column prop="name" label="名称" min-width="150"></el-table-column>
                  <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip></el-table-column>
                  <el-table-column prop="uploadUserName" label="上传者" width="120"></el-table-column>
                  <el-table-column prop="createdAt" label="提交时间" width="180"></el-table-column>
                  <el-table-column label="操作" width="280" fixed="right">
                    <template #default="scope">
                      <el-button size="mini" type="success" @click="approve(scope.row.parkingId)" icon="el-icon-check">通过</el-button>
                      <el-button size="mini" type="danger" @click="reject(scope.row.parkingId)" icon="el-icon-close">拒绝</el-button>
                      <el-button size="mini" type="primary" @click="viewDetail(scope.row.parkingId)" icon="el-icon-view">详情</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
              
              <el-tab-pane label="已审核" name="approved">
                <el-table :data="approvedList" stripe style="width: 100%"
                          :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
                          empty-text="暂无已审核停车场">
                  <el-table-column prop="parkingId" label="ID" width="80"></el-table-column>
                  <el-table-column prop="name" label="名称" min-width="150"></el-table-column>
                  <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip></el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'approved' ? 'success' : 'danger'" size="small">
                        {{ scope.row.status === 'approved' ? '已通过' : '已拒绝' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="uploadUserName" label="上传者" width="120"></el-table-column>
                  <el-table-column prop="createdAt" label="提交时间" width="180"></el-table-column>
                  <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                      <el-button size="mini" type="primary" @click="viewDetail(scope.row.parkingId)" icon="el-icon-view">详情</el-button>
                      <el-button size="mini" type="danger" @click="deleteParking(scope.row.parkingId)" icon="el-icon-delete">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-main>
      </el-container>
      
      <!-- 停车场详情对话框 -->
      <el-dialog
        title="停车场详情"
        :visible.sync="detailDialogVisible"
        width="60%"
        :close-on-click-modal="false"
        class="detail-dialog">
        
        <div v-loading="detailLoading">
          <!-- 基本信息 -->
          <el-descriptions :column="2" border>
            <el-descriptions-item label="ID">{{ currentParking.parkingId }}</el-descriptions-item>
            <el-descriptions-item label="名称">{{ currentParking.name }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ currentParking.address }}</el-descriptions-item>
            <el-descriptions-item label="上传者">{{ currentParking.uploadUserName }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentParking.status === 'approved' ? 'success' : 'danger'" size="small">
                {{ formatStatus(currentParking.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="提交时间">{{ formatDate(currentParking.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="开放时间">{{ currentParking.openingHours }}</el-descriptions-item>
            <el-descriptions-item label="收费信息">{{ currentParking.feeInfo }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDate(currentParking.updatedAt) }}</el-descriptions-item>
          </el-descriptions>
          
          <!-- 设施标签 -->
          <div style="margin: 20px 0;">
            <span style="font-weight: bold;">设施标签：</span>
            <el-tag v-for="facility in parseFacilities(currentParking.facilities)" :key="facility" 
                    type="success" size="mini" style="margin-right: 5px; margin-bottom: 5px;">
              {{ facility }}
            </el-tag>
          </div>
          
          <!-- 描述 -->
          <div style="margin: 20px 0;">
            <span style="font-weight: bold;">描述：</span>
            <p style="color: #666; margin-top: 10px;">{{ currentParking.description }}</p>
          </div>
          
          <!-- 图片展示 -->
          <div style="margin: 20px 0;" v-if="parkingImages.length > 0">
            <span style="font-weight: bold;">图片：</span>
            <el-row :gutter="10" style="margin-top: 10px;">
              <el-col :span="6" v-for="(img, index) in parkingImages" :key="index">
                <el-image
                  :src="img.imageUrl"
                  :preview-src-list="parkingImages.map(i => i.imageUrl)"
                  style="width: 100%; height: 150px; border-radius: 4px; cursor: pointer;"
                  fit="cover"
                  @error="handleImageError">
                  <div slot="error" style="height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f7fa; color: #999;">
                    图片加载失败
                  </div>
                </el-image>
              </el-col>
            </el-row>
          </div>
          
          <!-- 评价区域 -->
          <el-divider content-position="left">用户评价</el-divider>
          <div v-if="parkingReviews.length > 0">
            <div v-for="review in parkingReviews" :key="review.reviewId" style="border-bottom: 1px solid #eee; padding: 15px 0;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 10px;">
                <span style="font-weight: bold;">{{ review.reviewerName || '匿名用户' }}</span>
                <span style="color: #999; font-size: 12px;">{{ formatDate(review.createdAt) }}</span>
              </div>
              <el-rate v-model="review.rating" disabled show-score text-color="#ff9900"></el-rate>
              <p style="color: #333; margin: 5px 0;">{{ review.comment }}</p>
              <p v-if="review.experience" style="color: #666; font-size: 14px;">体验：{{ review.experience }}</p>
              <p v-if="review.visitDate" style="color: #999; font-size: 12px;">访问日期：{{ review.visitDate }}</p>
            </div>
          </div>
          <el-empty v-else description="暂无评价"></el-empty>
        </div>
        
        <div slot="footer" class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </el-dialog>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "AdminParkingManage",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      activeTab: 'pending',
      tableLoading: false,
      pendingList: [],
      approvedList: [],
      
      detailDialogVisible: false,
      detailLoading: false,
      currentParking: {},
      parkingImages: [],
      parkingReviews: []
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    /**
     * ✅ 加载数据（修正路径）
     */
    loadData() {
      this.tableLoading = true;
      Promise.all([
        this.$axios.get('/admin/parkings/pending'),  // 正确的路径
        this.$axios.get('/admin/parkings/list')      // 正确的路径
      ])
      .then(([pendingRes, approvedRes]) => {
        if (pendingRes.data.success) {
          this.pendingList = pendingRes.data.data;
        }
        if (approvedRes.data.success) {
          this.approvedList = approvedRes.data.data;
        }
      })
      .catch(err => {
        console.error('加载数据失败:', err);
        this.$message.error('加载数据失败: ' + (err.response?.data?.message || '未知错误'));
      })
      .finally(() => {
        this.tableLoading = false;
      });
    },

    /**
     * ✅ 审核通过
     */
    approve(parkingId) {
      this.$confirm('确认通过该停车场的审核吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        this.$axios.post(`/admin/parkings/review/${parkingId}`, { status: 'approved' })
          .then(res => {
            if (res.data.success) {
              this.$message.success('审核通过');
              this.loadData(); // 刷新列表
            } else {
              this.$message.error(res.data.message || '操作失败');
            }
          })
          .catch(err => {
            console.error('审核失败:', err);
            this.$message.error('操作失败: ' + (err.response?.data?.message || '未知错误'));
          });
      });
    },

    /**
     * ✅ 审核拒绝
     */
    reject(parkingId) {
      this.$prompt('请输入拒绝原因', '拒绝审核', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea'
      }).then(({ value }) => {
        this.$axios.post(`/admin/parkings/review/${parkingId}`, { 
          status: 'rejected',
          reason: value 
        })
        .then(res => {
          if (res.data.success) {
            this.$message.success('已拒绝');
            this.loadData(); // 刷新列表
          } else {
            this.$message.error(res.data.message || '操作失败');
          }
        })
        .catch(err => {
          console.error('拒绝失败:', err);
          this.$message.error('操作失败: ' + (err.response?.data?.message || '未知错误'));
        });
      });
    },

    /**
     * ✅ 查看详情（弹窗）
     */
    viewDetail(parkingId) {
      this.detailDialogVisible = true;
      this.detailLoading = true;
      this.currentParking = {};
      this.parkingImages = [];
      this.parkingReviews = [];
      
      // 并行加载详情、图片和评价
      Promise.all([
        this.$axios.get(`/parkings/detail/${parkingId}`),
        this.$axios.get(`/parkings/reviews/list/${parkingId}`)
      ])
      .then(([detailRes, reviewRes]) => {
        if (detailRes.data.success) {
          this.currentParking = detailRes.data.parking || {};
          this.parkingImages = detailRes.data.images || [];
        }
        if (reviewRes.data.success) {
          this.parkingReviews = reviewRes.data.data || [];
        }
      })
      .catch(err => {
        console.error('加载详情失败:', err);
        this.$message.error('加载详情失败: ' + (err.response?.data?.message || '未知错误'));
      })
      .finally(() => {
        this.detailLoading = false;
      });
    },

    /**
     * 删除停车场
     */
    deleteParking(parkingId) {
      this.$confirm('确定删除该停车场？相关图片和评价也将被删除', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.delete(`/admin/parkings/${parkingId}`)
          .then(res => {
            if (res.data.success) {
              this.$message.success('删除成功');
              this.loadData();
            } else {
              this.$message.error(res.data.message || '删除失败');
            }
          })
          .catch(err => {
            console.error('删除失败:', err);
            this.$message.error('删除失败: ' + (err.response?.data?.message || '未知错误'));
          });
      });
    },

    // 退出登录
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    },

    // 辅助方法
    parseFacilities(facilities) {
      if (!facilities) return [];
      try {
        return JSON.parse(facilities);
      } catch {
        return facilities.split(',');
      }
    },
    
    formatStatus(status) {
      const statusMap = {
        'pending': '待审核',
        'approved': '已通过',
        'rejected': '已拒绝'
      };
      return statusMap[status] || status;
    },
    
    formatDate(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return date.toLocaleString('zh-CN');
    },
    
    handleImageError(event) {
      event.target.src = 'http://localhost:10086/uploads/default-parking.jpg';
    }
  }
};
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-dialog ::v-deep .el-dialog__body {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px;
}

.detail-dialog ::v-deep .el-descriptions-item__label {
  font-weight: bold;
  text-align: right;
  width: 100px;
}
</style>