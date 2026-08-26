<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 订单管理</span>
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
          <!-- 高级筛选 -->
          <el-card shadow="hover" style="margin-bottom: 20px;">
            <template #header>
              <div class="card-header">
                <span>高级筛选</span>
              </div>
            </template>
            <el-form :inline="true" :model="filterForm" class="demo-form-inline">
              <el-form-item label="订单状态">
                <el-select v-model="filterForm.status" placeholder="选择状态" clearable style="width: 130px">
                  <el-option label="待确认" value="pending"></el-option>
                  <el-option label="已确认" value="confirmed"></el-option>
                  <el-option label="已支付" value="paid"></el-option>
                  <el-option label="进行中" value="active"></el-option>
                  <el-option label="已完成" value="completed"></el-option>
                  <el-option label="已取消" value="cancelled"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="租客信息">
                <el-input v-model="filterForm.tenantInfo" placeholder="请输入姓名" style="width: 180px" clearable></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
                <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 订单列表 -->
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>订单列表（共 {{ orderList.length }} 单）</span>
                <div>
                  <el-button type="success" size="small" icon="el-icon-refresh" @click="loadOrders" style="margin-right: 10px;">刷新</el-button>
                </div>
              </div>
            </template>
            
            <el-table 
              :data="orderList" 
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
              
              <el-table-column label="车主信息" min-width="130">
                <template #default="scope">
                  <div class="owner-info">
                    <div class="name">{{ scope.row.ownerName || '-' }}</div>
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column label="租客信息" min-width="130">
                <template #default="scope">
                  <div class="tenant-info">
                    <div class="name">{{ scope.row.tenantName }}</div>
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
              
              <el-table-column label="订单状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.orderStatus)" size="small" effect="dark">
                    {{ getOrderStatusText(scope.row.orderStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              
              <!-- 优化：改进操作按钮布局，支持已完成订单删除功能 -->
              <el-table-column label="操作" width="150" align="center" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="mini" type="primary" @click="viewOrderDetail(scope.row)" style="width: 100%; margin-bottom: 8px;">详情</el-button>
                    
                    <!-- 状态操作下拉菜单 -->
                    <el-dropdown 
                      size="mini" 
                      split-button 
                      type="success" 
                      @click="handlePrimaryAction(scope.row)" 
                      style="width: 100%;"
                      :disabled="scope.row.orderStatus === 'completed' || scope.row.orderStatus === 'cancelled' || scope.row.orderStatus === 'refunded'">
                      
                      <!-- 按钮文本根据状态变化 -->
                      <span>{{ getPrimaryActionText(scope.row.orderStatus) }}</span>
                      
                      <el-dropdown-menu slot="dropdown">
                        <!-- 根据不同状态显示不同的操作选项 -->                      
                        <el-dropdown-item 
                          @click.native="handleStatusChange(scope.row, 'paid')" 
                          v-if="scope.row.orderStatus === 'confirmed'">
                          标记已支付
                        </el-dropdown-item>
                        
                        <el-dropdown-item 
                          @click.native="handleStatusChange(scope.row, 'cancelled')" 
                          v-if="scope.row.orderStatus === 'active'">
                          取消订单
                        </el-dropdown-item>
                        
                        <el-dropdown-item 
                          @click.native="handleStatusChange(scope.row, 'cancelled')" 
                          v-if="scope.row.orderStatus === 'pending'">
                          取消订单
                        </el-dropdown-item>
                        
                        <el-dropdown-item 
                          @click.native="handleStatusChange(scope.row, 'refunded')" 
                          v-if="scope.row.orderStatus === 'paid'">
                          退款处理
                        </el-dropdown-item>
                        
                        <!-- 已完成状态下显示删除订单选项 -->
                        <el-dropdown-item 
                          @click.native="deleteOrder(scope.row)" 
                          v-if="scope.row.orderStatus === 'completed'"
                          divided>
                          <span style="color: #F56C6C;">删除订单</span>
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </el-dropdown>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <!-- 修改分页组件 -->
<el-pagination
  background
  layout="prev, pager, next, jumper, ->, total"
  :total="total"
  :page-size="pageSize"
  :current-page="currentPage"
  @current-change="handlePageChange"
  @size-change="handleSizeChange"
/>
            
            <!-- 空状态 -->
            <el-empty v-if="!loading && orderList.length === 0" description="暂无订单"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" :visible.sync="detailDialogVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createdAt }}</el-descriptions-item>
        
        <el-descriptions-item label="车辆信息" :span="2">
          {{ currentOrder.brand }} {{ currentOrder.model }} (日租: ¥{{ currentOrder.dailyPrice }})
        </el-descriptions-item>
        
        <el-descriptions-item label="车主姓名">{{ currentOrder.ownerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车主电话">{{ currentOrder.ownerPhone || '-' }}</el-descriptions-item>
        
        <el-descriptions-item label="租客姓名">{{ currentOrder.tenantName }}</el-descriptions-item>
        <el-descriptions-item label="租客电话">{{ currentOrder.tenantPhone }}</el-descriptions-item>
        
        <el-descriptions-item label="租赁日期">{{ currentOrder.startDate }} 至 {{ currentOrder.endDate }}</el-descriptions-item>
        <el-descriptions-item label="租赁天数">{{ currentOrder.totalDays }}天</el-descriptions-item>
        
        <el-descriptions-item label="总金额" :span="2">
          <span style="color: #ff6b35; font-size: 18px; font-weight: bold;">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        
        <el-descriptions-item label="取车地址" :span="2">{{ currentOrder.pickupLocation }}</el-descriptions-item>
        
        <el-descriptions-item label="当前状态" :span="2">
          <el-tag :type="getStatusTagType(currentOrder.orderStatus)" size="medium" effect="dark">
            {{ getOrderStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="danger" @click="deleteOrderFromDialog">删除订单</el-button>
      </div>
    </el-dialog>

    
  </div>
</template>

<script>
export default {
  name: "AdminOrderManage",
  data() {
  return {
    username: sessionStorage.getItem('username') || '管理员',
    orderList: [],
    loading: false,
    filterForm: {
      orderNumber: '',
      status: '',
      tenantInfo: '',
      vehicleInfo: ''
    },
    detailDialogVisible: false,
    currentOrder: null,
    // 分页相关字段
    currentPage: 1,
    pageSize: 5,
    total: 0  // 添加总数
  };
},
  computed: {
  // 当前页要展示的数据
  pagedList() {
    // 如果使用后端分页，这个可以去掉或者保留做本地缓存
    const start = (this.currentPage - 1) * this.pageSize;
    return this.orderList.slice(start, start + this.pageSize);
  }
},
  mounted() {
    this.loadOrders();
  },
  methods: {
    // 添加完整的 API 路径前缀，并增强错误处理
    // 修改 loadOrders 方法
async loadOrders() {
  this.loading = true;
  try {
    const { data } = await this.$axios.get('/orders/admin/list', {
      params: { 
        ...this.filterForm, 
        page: this.currentPage, 
        size: this.pageSize 
      }
    });
    
    // 修复：根据后端返回的数据结构调整
    this.orderList = data.rows || [];
    this.total = data.total || 0;  // 如果你需要显示总数
    
  } catch (error) {
    console.error('加载订单失败:', error);
    this.$message.error('加载订单失败');
    this.orderList = [];
  } finally {
    this.loading = false;
  }
},
    
    // 修复：添加 orderId 验证，修正 API 路径，确保 loading 关闭
    async handleStatusChange(order, newStatus) {
      // 验证 orderId 存在
      if (!order || !order.orderId) {
        this.$message.error('订单ID无效，无法更新状态');
        return;
      }

      const statusText = this.getOrderStatusText(newStatus);
      let loadingInstance = null;
      
      // 优化：根据不同状态显示不同的提示信息
      let confirmMessage = '';
      switch (newStatus) {
        case 'confirmed':
          confirmMessage = `确认订单 "${order.orderNumber}" 为"已确认"状态？订单将进入待支付阶段。`;
          break;
        case 'paid':
          confirmMessage = `标记订单 "${order.orderNumber}" 为"已支付"状态？确认租客已完成付款。`;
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
        case 'refunded':
          confirmMessage = `为订单 "${order.orderNumber}" 执行退款？确认已将款项退还给租客。`;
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
        
        loadingInstance = this.$loading({
          lock: true,
          text: '正在更新状态...',
          spinner: 'el-icon-loading'
        });
        
        // 关键修复：添加 /api 前缀
        const response = await this.$axios.post(`/orders/${order.orderId}/status`, {
          status: newStatus
        });
        
        if (response.data && response.data.success) {
          this.$message.success('状态更新成功');
          await this.loadOrders(); // 刷新列表
        } else {
          throw new Error(response.data?.message || '状态更新失败');
        }
      } catch (error) {
        // 用户取消操作
        if (error === 'cancel' || (error.message && error.message.includes('cancel'))) {
          this.$message.info('已取消操作');
          return;
        }
        
        // 其他错误
        console.error('状态更新失败:', error);
        this.$message.error('状态更新失败: ' + (error.message || '未知错误'));
      } finally {
        // 关键修复：确保 loading 总是关闭
        if (loadingInstance) {
          loadingInstance.close();
        }
      }
    },
    
    // 新增：处理主按钮点击（根据当前状态执行主要操作）
    handlePrimaryAction(order) {
      const action = this.getPrimaryAction(order.orderStatus);
      if (action) {
        this.handleStatusChange(order, action);
      }
    },

    handlePageChange(page) {
    this.currentPage = page;
    this.loadOrders();  // 重新加载数据
  },
  handleSizeChange(size) {
    this.pageSize = size;
    this.currentPage = 1;  // 重置到第一页
    this.loadOrders();  // 重新加载数据
  },
    
    // 新增：获取主按钮显示文本
    getPrimaryActionText(status) {
      const textMap = {
        'pending': '确认订单',
        'confirmed': '开始租赁',  // 关键修改：已确认状态直接显示开始租赁
        'paid': '开始租赁',
        'active': '完成订单',
        'completed': '已完成',
        'cancelled': '已取消',
        'refunded': '已完成'
      };
      return textMap[status] || '操作';
    },
    
    async deleteOrder(order) {
      let loading = null;
      
      try {
        await this.$confirm(`确定要删除订单 ${order.orderNumber} 吗？此操作不可恢复！`, '警告', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'error'
        });
        
        loading = this.$loading({
          lock: true,
          text: '正在删除订单...',
          spinner: 'el-icon-loading'
        });
        
        const response = await this.$axios.delete(`/orders/${order.orderId}`);
        
        if (response.data.success) {
          this.$message.success('订单删除成功');
          await this.loadOrders(); // 刷新列表
          return true;
        } else {
          throw new Error(response.data.message || '删除失败');
        }
      } catch (error) {
        if (error === 'cancel' || (error.message && error.message.includes('cancel'))) {
          this.$message.info('已取消删除');
          return false;
        }
        
        console.error('删除订单失败:', error);
        this.$message.error(error.message || '删除失败');
        return false;
      } finally {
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
    
    // 修改：根据状态返回主要操作（主按钮点击执行的操作）
    getPrimaryAction(status) {
      const actionMap = {
        'pending': 'confirmed',
        'confirmed': 'active',  // 关键修改：已确认状态主按钮直接开始租赁
        'paid': 'active',
        'active': 'completed'
      };
      return actionMap[status] || '';
    },
    
    handleSearch() {
      this.loadOrders();
    },
    
    resetSearch() {
      this.filterForm = {
        orderNumber: '',
        status: '',
        tenantInfo: '',
        vehicleInfo: ''
      };
      this.loadOrders();
    },
    
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    },
    
    async deleteOrderFromDialog() {
      if (this.currentOrder) {
        await this.deleteOrder(this.currentOrder);
        this.detailDialogVisible = false; // 关闭对话框
      }
    },
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: center;
  padding: 5px 0;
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

.owner-info .name, .tenant-info .name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.owner-info .phone, .tenant-info .phone {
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

::v-deep .el-dropdown {
  width: 100%;
}

::v-deep .el-dropdown > .el-button-group {
  width: 100%;
}

::v-deep .el-dropdown > .el-button-group > .el-button:first-child {
  width: 60%;
}

::v-deep .el-dropdown > .el-button-group > .el-button:last-child {
  width: 40%;
}
</style>