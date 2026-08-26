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
          <!-- 订单列表 -->
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>我的订单</span>
                <el-button type="success" size="small" icon="el-icon-refresh" @click="loadOrders">刷新列表</el-button>
              </div>
            </template>

            <el-table 
              :data="orderList" 
              style="width: 100%" 
              v-loading="loading"
              stripe
              :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }">
              
              <el-table-column prop="orderNumber" label="订单号" width="180"></el-table-column>
              
              <el-table-column label="车辆信息">
                <template #default="scope">
                  {{ scope.row.brand }} {{ scope.row.model }}
                </template>
              </el-table-column>
              
              <el-table-column prop="startDate" label="开始日期" width="120"></el-table-column>
              <el-table-column prop="endDate" label="结束日期" width="120"></el-table-column>
              
              <el-table-column label="租期" width="80">
                <template #default="scope">
                  {{ scope.row.totalDays }}天
                </template>
              </el-table-column>
              
              <el-table-column label="金额" width="100">
                <template #default="scope">
                  ¥{{ scope.row.totalAmount }}
                </template>
              </el-table-column>
              
              <el-table-column label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.orderStatus)" size="small" effect="dark">
                    {{ getStatusText(scope.row.orderStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              
              <el-table-column label="操作" width="180" align="center" fixed="right">
  <template #default="scope">
    <el-button-group>
      <el-button 
        size="mini" 
        type="primary" 
        @click="viewOrderDetail(scope.row)">
        详情
      </el-button>
      <el-button 
        v-if="scope.row.orderStatus === 'pending'"
        size="mini" 
        type="success" 
        @click="continuePayment(scope.row)">
        支付
      </el-button>
    </el-button-group>
  </template>
</el-table-column>
            </el-table>

            <!-- 空状态 -->
            <el-empty 
              v-if="!loading && orderList.length === 0" 
              description="暂无订单">
            </el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>

    <!-- 支付对话框 -->
    <payment-dialog
      :visible.sync="paymentDialogVisible"
      :amount="paymentAmount"
      :order-info="currentOrderInfo"
      @confirm="handlePaymentSuccess"
      @cancel="handlePaymentPending">
    </payment-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" :visible.sync="detailDialogVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createdAt }}</el-descriptions-item>
        
        <el-descriptions-item label="车辆信息" :span="2">
          {{ currentOrder.brand }} {{ currentOrder.model }} (日租: ¥{{ currentOrder.dailyPrice }})
        </el-descriptions-item>
        
        <el-descriptions-item label="车主姓名">{{ currentOrder.ownerName || '-' }}</el-descriptions-item>
        
        <el-descriptions-item label="租赁日期">{{ currentOrder.startDate }} 至 {{ currentOrder.endDate }}</el-descriptions-item>
        <el-descriptions-item label="租赁天数">{{ currentOrder.totalDays }}天</el-descriptions-item>
        
        <el-descriptions-item label="总金额" :span="2">
          <span style="color: #ff6b35; font-size: 18px; font-weight: bold;">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        
        <el-descriptions-item label="取车地址" :span="2">{{ currentOrder.pickupLocation }}</el-descriptions-item>
        
        <el-descriptions-item label="当前状态" :span="2">
          <el-tag :type="getStatusType(currentOrder.orderStatus)" size="medium" effect="dark">
            {{ getStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import PaymentDialog from '@/components/PaymentDialog.vue';

export default {
  name: "TenantOrders",
  components: {
    PaymentDialog
  },
  data() {
    return {
      username: sessionStorage.getItem('username') || '租户',
      orderList: [],
      loading: false,
      paymentDialogVisible: false,
      paymentAmount: 0,
      currentOrderInfo: null,
      currentOrderId: null,
      detailDialogVisible: false,
      currentOrder: null
    }
  },
  mounted() {
    this.loadOrders();
  },
  methods: {
    async loadOrders() {
      this.loading = true;
      try {
        const tenantId = sessionStorage.getItem('userId');
        const response = await this.$axios.get(`/orders/list?tenantId=${tenantId}`);
        
        if (response.data.success) {
          this.orderList = response.data.data;
        } else {
          this.$message.error('加载订单失败');
        }
      } catch (error) {
        console.error('加载订单失败:', error);
        this.$message.error('加载订单失败');
      } finally {
        this.loading = false;
      }
    },
    
    // 继续支付
    continuePayment(order) {
      this.currentOrderId = order.orderId;
      this.paymentAmount = order.totalAmount;
      this.currentOrderInfo = {
        orderNumber: order.orderNumber,
        vehicleName: `${order.brand} ${order.model}`,
        startDate: order.startDate,
        endDate: order.endDate,
        totalDays: order.totalDays
      };
      this.paymentDialogVisible = true;
    },
    
    // 支付成功
    async handlePaymentSuccess() {
      try {
        const response = await this.$axios.post(`/orders/pay/${this.currentOrderId}`, {
          status: 'paid'
        });
        
        if (response.data.success) {
          this.$message.success('支付成功！');
          this.paymentDialogVisible = false;
          this.loadOrders(); // 刷新列表
        } else {
          this.$message.error('支付失败');
        }
      } catch (error) {
        console.error('支付失败:', error);
        this.$message.error('支付失败');
      }
    },
    
    // 支付取消
    handlePaymentPending() {
      this.$message.info('支付已取消，请在订单页面继续支付');
      this.paymentDialogVisible = false;
    },
    
    viewOrderDetail(order) {
      this.currentOrder = order;
      this.detailDialogVisible = true;
    },
    
    getStatusText(status) {
      const statusMap = {
        'pending': '待支付',
        'confirmed': '已确认',
        'paid': '已支付',
        'active': '进行中',
        'completed': '已完成',
        'cancelled': '已取消',
        'refunded': '已退款'  // ✅ 修复退款状态显示
      };
      return statusMap[status] || status;
    },
    
    getStatusType(status) {
      const typeMap = {
        'pending': 'warning',
        'confirmed': 'info',
        'paid': 'success',
        'active': 'primary',
        'completed': 'success',
        'cancelled': 'danger',
        'refunded': 'info'  // ✅ 修复退款状态样式
      };
      return typeMap[status] || 'info';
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
</style>