<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车主订单管理</span>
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
          <!-- 筛选条件 -->
          <el-card shadow="hover" style="margin-bottom: 20px;">
            <template #header>
              <div class="card-header">
                <span>订单筛选</span>
              </div>
            </template>
            <el-form :inline="true" :model="filterForm" class="demo-form-inline">
              <el-form-item label="订单状态">
                <el-select v-model="filterForm.status" placeholder="选择状态" clearable style="width: 150px">
                  <el-option label="待确认" value="pending"></el-option>
                  <el-option label="已确认" value="confirmed"></el-option>
                  <el-option label="已支付" value="paid"></el-option>
                  <el-option label="进行中" value="active"></el-option>
                  <el-option label="已完成" value="completed"></el-option>
                  <el-option label="已取消" value="cancelled"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="租客信息">
                <el-input v-model="filterForm.tenantInfo" placeholder="姓名/电话" style="width: 180px" clearable></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
                <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 数据统计卡片 -->
          <el-row :gutter="20" style="margin-bottom: 20px;">
            <el-col :span="6" v-for="(count, status) in statusStats" :key="status">
              <el-card shadow="hover" class="stats-card">
                <div class="stats-content">
                  <div class="stats-icon" :style="{ backgroundColor: getStatusColor(status) }">
                    <i :class="getStatusIcon(status)"></i>
                  </div>
                  <div class="stats-info">
                    <div class="stats-number">{{ count }}</div>
                    <div class="stats-label">{{ getStatusText(status) }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 订单列表 -->
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>订单列表（共 {{ filteredOrderList.length }} 单）</span>
                <el-button type="success" size="small" icon="el-icon-refresh" @click="loadOrders">刷新</el-button>
              </div>
            </template>
            
            <el-table 
              :data="filteredOrderList" 
              style="width: 100%" 
              v-loading="loading"
              stripe
              :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }">
              
              <el-table-column prop="orderNumber" label="订单号" width="180" fixed></el-table-column>
              
              <el-table-column label="车辆信息" min-width="150">
                <template #default="scope">
                  <div class="vehicle-info">
                    <div class="brand-model">{{ scope.row.brand }} {{ scope.row.model }}</div>
                    <div class="daily-price">日租: ¥{{ scope.row.dailyPrice }}</div>
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column label="租客信息" min-width="130">
                <template #default="scope">
                  <div class="tenant-info">
                    <div class="name">{{ scope.row.tenantName }}</div>
                    <div class="phone">{{ scope.row.tenantPhone }}</div>
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column prop="startDate" label="开始日期" width="120"></el-table-column>
              <el-table-column prop="endDate" label="结束日期" width="120"></el-table-column>
              
              <el-table-column label="租期" width="80">
                <template #default="scope">
                  {{ scope.row.totalDays }}天
                </template>
              </el-table-column>
              
              <el-table-column label="总金额" width="100">
                <template #default="scope">
                  <span class="total-amount">¥{{ scope.row.totalAmount }}</span>
                </template>
              </el-table-column>
              
              <el-table-column label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.orderStatus)" size="small" effect="dark">
                    {{ getOrderStatusText(scope.row.orderStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              
              <el-table-column prop="pickupLocation" label="取车地址" min-width="150" show-overflow-tooltip></el-table-column>
              
              <el-table-column label="操作" width="180" align="center" fixed="right">
                <template #default="scope">
                  <el-button-group>
                    <el-button size="mini" type="primary" @click="viewOrderDetail(scope.row)">详情</el-button>
                    <!-- 主按钮：根据状态显示不同操作 -->
                    <el-button 
                      size="mini" 
                      :type="getActionButtonType(scope.row.orderStatus)" 
                      @click="handlePrimaryAction(scope.row)"
                      v-if="scope.row.orderStatus !== 'completed' && scope.row.orderStatus !== 'cancelled' && scope.row.orderStatus !== 'refunded'">
                      {{ getPrimaryActionText(scope.row.orderStatus) }}
                    </el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 空状态 -->
            <el-empty v-if="!loading && filteredOrderList.length === 0" description="暂无订单"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="租客姓名">{{ currentOrder.tenantName }}</el-descriptions-item>
        <el-descriptions-item label="租客电话">{{ currentOrder.tenantPhone }}</el-descriptions-item>
        <el-descriptions-item label="车辆品牌">{{ currentOrder.brand }}</el-descriptions-item>
        <el-descriptions-item label="车辆型号">{{ currentOrder.model }}</el-descriptions-item>
        <el-descriptions-item label="租赁日期">{{ currentOrder.startDate }} 至 {{ currentOrder.endDate }}</el-descriptions-item>
        <el-descriptions-item label="租赁天数">{{ currentOrder.totalDays }}天</el-descriptions-item>
        <el-descriptions-item label="日租金">¥{{ currentOrder.dailyPrice }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(currentOrder.orderStatus)" size="small" effect="dark">
            {{ getOrderStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="取车地址">{{ currentOrder.pickupLocation }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "OwnerOrders",
  data() {
    return {
      username: sessionStorage.getItem('username') || '车主',
      orderList: [],
      loading: false,
      filterForm: {
        status: '',
        tenantInfo: ''
      },
      statusStats: {},
      detailDialogVisible: false,
      currentOrder: null
    }
  },
  computed: {
    // 新增：根据筛选条件过滤订单
    filteredOrderList() {
      if (!this.filterForm.status) {
        return this.orderList;
      }
      return this.orderList.filter(order => order.orderStatus === this.filterForm.status);
    }
  },
  mounted() {
    this.loadOrders();
    this.loadStatusStats();
  },
  methods: {
    async loadOrders() {
      this.loading = true;
      try {
        const ownerId = sessionStorage.getItem('userId');
        const response = await this.$axios.get(`/orders/owner/list?ownerId=${ownerId}`);
        
        if (response.data.success) {
          this.orderList = response.data.data;
        } else {
          this.$message.error('加载订单失败: ' + response.data.message);
        }
      } catch (error) {
        console.error('加载订单失败:', error);
        this.$message.error('加载订单失败');
      } finally {
        this.loading = false;
      }
    },
    
    async loadStatusStats() {
      try {
        const ownerId = sessionStorage.getItem('userId');
        const response = await this.$axios.get(`/orders/owner/stats?ownerId=${ownerId}`);
        
        if (response.data.success) {
          this.statusStats = response.data.data;
        }
      } catch (error) {
        console.error('加载统计失败:', error);
      }
    },
    
    // 新增：处理主按钮点击
    handlePrimaryAction(order) {
      const action = this.getPrimaryAction(order.orderStatus);
      if (action) {
        this.handleStatusChange(order, action);
      }
    },
    
    // 新增：获取主按钮类型
    getActionButtonType(status) {
      const typeMap = {
        'pending': 'success',
        'confirmed': 'primary',
        'paid': 'primary',
        'active': 'success'
      };
      return typeMap[status] || 'info';
    },
    
    // 新增：获取主按钮文本
    getPrimaryActionText(status) {
      const textMap = {
        'pending': '确认订单',
        'confirmed': '开始租赁',  // 已确认状态可以直接开始租赁
        'paid': '开始租赁',
        'active': '完成订单'
      };
      return textMap[status] || '操作';
    },
    
    // 获取下一步操作
    getPrimaryAction(status) {
      const actionMap = {
        'pending': 'confirmed',
        'confirmed': 'active',  // 关键修改：已确认状态主操作是开始租赁
        'paid': 'active',
        'active': 'completed'
      };
      return actionMap[status] || '';
    },
    
    async handleStatusChange(order, newStatus) {
      const statusText = this.getOrderStatusText(newStatus);
      let loading = null;

      // 优化：根据不同状态显示不同的提示信息
      let confirmMessage = '';
      switch (newStatus) {
        case 'confirmed':
          confirmMessage = `确认订单 "${order.orderNumber}" 为"已确认"状态？订单将进入待支付阶段。`;
          break;
        case 'active':
          confirmMessage = `开始执行订单 "${order.orderNumber}"？租赁状态将变更为"进行中"。`;
          break;
        case 'completed':
          confirmMessage = `完成订单 "${order.orderNumber}"？此操作表示租赁已结束。`;
          break;
        case 'cancelled':
          confirmMessage = `取消订单 "${order.orderNumber}"？此操作不可恢复，请谨慎操作！`;
          break;
        default:
          confirmMessage = `确定要将订单状态改为"${statusText}"吗？`;
      }
      
      try {
        await this.$confirm(confirmMessage, '确认操作', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        loading = this.$loading({
          lock: true,
          text: '正在更新状态...',
          spinner: 'el-icon-loading'
        });
        
        const response = await this.$axios.post(`/orders/${order.orderId}/status`, {
          status: newStatus
        });
        
        if (response.data.success) {
          this.$message.success('状态更新成功');
          await this.loadOrders();
          await this.loadStatusStats();
        } else {
          this.$message.error('状态更新失败: ' + response.data.message);
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('状态更新失败:', error);
          this.$message.error('操作失败');
        }
      } finally {
        // 关键修复：无论成功失败都会关闭loading
        if (loading) {
          loading.close();
        }
      }
    },
    
    viewOrderDetail(order) {
      this.currentOrder = order;
      this.detailDialogVisible = true;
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
        'paid': 'success',
        'active': 'primary',
        'completed': 'success',
        'cancelled': 'danger',
        'refunded': 'info'
      };
      return typeMap[status] || 'info';
    },
    
    getStatusColor(status) {
      const colorMap = {
        'pending': '#E6A23C',
        'confirmed': '#409EFF',
        'paid': '#67C23A',
        'active': '#409EFF',
        'completed': '#67C23A',
        'cancelled': '#F56C6C'
      };
      return colorMap[status] || '#909399';
    },
    
    getStatusIcon(status) {
      const iconMap = {
        'pending': 'el-icon-time',
        'confirmed': 'el-icon-check',
        'paid': 'el-icon-money',
        'active': 'el-icon-position',
        'completed': 'el-icon-circle-check'
      };
      return iconMap[status] || 'el-icon-info';
    },
    
    getStatusText(status) {
      const textMap = {
        'pending': '待确认',
        'confirmed': '已确认',
        'paid': '已支付',
        'active': '进行中',
        'completed': '已完成',
        'cancelled': '已取消'
      };
      return textMap[status] || '未知';
    },
    
    handleSearch() {
      // 筛选已在计算属性中实现
    },
    
    resetSearch() {
      this.filterForm = {
        status: '',
        tenantInfo: ''
      };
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

.stats-card {
  border-radius: 8px;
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

.vehicle-info .brand-model {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.vehicle-info .daily-price {
  color: #909399;
  font-size: 12px;
}

.tenant-info .name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.tenant-info .phone {
  color: #909399;
  font-size: 12px;
}

.total-amount {
  color: #ff6b35;
  font-weight: bold;
}

::v-deep .el-dropdown-menu__item {
  font-size: 12px;
}
</style>