<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 租赁车辆</span>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 10px; font-size: 16px;">{{ username }}</span>
          <el-avatar icon="el-icon-user-solid" size="small" style="margin-right: 15px;"></el-avatar>
          <el-button type="danger" size="small" @click="logout">登出账户</el-button>
        </div>
      </el-header>

      <el-container>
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
          <div class="vehicle-list-section">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>可租赁车辆（{{ rentableVehicles.length }}辆）</span>
                  <el-button type="success" size="small" icon="el-icon-refresh" @click="loadRentableVehicles">刷新列表</el-button>
                </div>
              </template>

              <el-row :gutter="20" v-if="rentableVehicles && rentableVehicles.length > 0">
                <el-col :span="8" v-for="vehicle in rentableVehicles" :key="vehicle.vehicleId" style="margin-bottom: 20px;">
                  <el-card :body-style="{ padding: '0px' }" shadow="hover">
                    <img :src="vehicle.primaryImage" class="vehicle-image" @error="handleImageError">
                    <div style="padding: 14px;">
                      <div class="vehicle-info">
                        <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
                        <p class="vehicle-type">{{ getVehicleTypeText(vehicle.vehicleType) }}</p>
                        <p class="vehicle-price">¥{{ vehicle.dailyPrice }}/天</p>
                        <p class="vehicle-features">{{ getFeaturesText(vehicle.features) }}</p>
                      </div>
                      <div class="bottom clearfix">
                        <el-button 
  type="primary" 
  size="small" 
  @click="viewVehicleDetail(vehicle)">  <!-- 传递整个vehicle对象 -->
  查看详情
</el-button>
<el-button 
    type="warning" 
    size="small" 
    icon="el-icon-chat-dot-round"
    @click="initChat(vehicle)">
    发起聊天
  </el-button>
                        <el-button type="success" size="small" @click="bookVehicle(vehicle)">立即预订</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>

              <el-empty v-else-if="rentableVehicles && rentableVehicles.length === 0" description="暂无可租赁车辆" :image-size="100"></el-empty>
              <el-skeleton v-else :rows="3" animated></el-skeleton>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- ✅ 新增日期选择对话框 -->
    <date-picker-dialog
      :visible.sync="dateDialogVisible"
      :vehicle="bookingVehicle"
      @confirm="handleDateSelected"
      @cancel="handleDateCancel">
    </date-picker-dialog>

    <!-- 支付对话框 -->
    <payment-dialog
      :visible.sync="paymentDialogVisible"
      :amount="paymentAmount"
      :order-info="currentOrderInfo"
      @confirm="handlePaymentSuccess"
      @cancel="handlePaymentPending"
      @close="resetPayment">
    </payment-dialog>
<el-dialog 
  title="车辆详情" 
  :visible.sync="detailDialogVisible" 
  width="700px"
  :close-on-click-modal="false"
  top="5vh">
  
  <el-form 
    :model="currentVehicle" 
    label-width="120px" 
    v-if="currentVehicle" 
    class="detail-form">
    
    <!-- 车辆图片展示 -->
    <el-form-item label="车辆照片">
      <img 
        :src="currentVehicle.primaryImage || DEFAULT_IMAGE" 
        class="dialog-vehicle-image" 
        @error="handleImageError">
    </el-form-item>
    
    <!-- 基本信息 -->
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
      <el-input 
        :value="'¥' + currentVehicle.dailyPrice + '/天'" 
        readonly
        style="color: #ff6b35; font-weight: bold;">
      </el-input>
    </el-form-item>
    
    <el-form-item label="车辆地址">
      <el-input 
        v-model="currentVehicle.address" 
        type="textarea" 
        :rows="2" 
        readonly>
      </el-input>
    </el-form-item>
    
    <el-form-item label="车辆描述">
      <el-input 
        v-model="currentVehicle.description" 
        type="textarea" 
        :rows="3" 
        readonly>
      </el-input>
    </el-form-item>
    
    <el-form-item label="特色设施">
      <el-tag 
        v-for="feature in parseFeatures(currentVehicle.features)" 
        :key="feature" 
        size="small" 
        type="success"
        style="margin-right: 5px; margin-bottom: 5px;">
        {{ feature }}
      </el-tag>
      <span v-if="!parseFeatures(currentVehicle.features).length">
        <el-tag size="small" type="info">暂无特色设施</el-tag>
      </span>
    </el-form-item>
    
    <el-form-item label="车辆状态">
      <el-tag 
        :type="getStatusTagType(currentVehicle.status)" 
        size="medium" 
        effect="dark">
        {{ getStatusText(currentVehicle.status) }}
      </el-tag>
      <el-alert 
        v-if="currentVehicle.status === 'pending'"
        title="该车辆正在等待管理员审核" 
        type="warning" 
        :closable="false" 
        show-icon 
        style="margin-top: 8px;">
      </el-alert>
    </el-form-item>
  </el-form>
  
  <div slot="footer" class="dialog-footer">
    <el-button @click="detailDialogVisible = false" icon="el-icon-close">关闭</el-button>
    <el-button 
      v-if="currentVehicle"
      type="primary" 
      @click="bookVehicle(currentVehicle)" 
      icon="el-icon-check"
      :disabled="currentVehicle.status !== 'active'">
      立即预订
    </el-button>
  </div>
</el-dialog>
  </div>
</template>

<script>
import PaymentDialog from '@/components/PaymentDialog.vue';
import DatePickerDialog from '@/components/DatePickerDialog.vue';
const DEFAULT_IMAGE = 'http://localhost:10086/uploads/default-vehicle.jpg';

export default {
  name: "RentVehicle",
  components: {
    PaymentDialog,
    DatePickerDialog
  },
  data() {
    return {
      username: sessionStorage.getItem('username') || '租户',
      rentableVehicles: [],
      paymentDialogVisible: false,
      paymentAmount: 0,
      currentOrderInfo: null,
      bookingVehicle: null,
      bookingDates: {
        startDate: '',
        endDate: ''
      },
      dateDialogVisible: false,
      detailDialogVisible: false,  // ✅ 修复：顶级属性
      currentVehicle: null          // ✅ 修复：顶级属性
    }
  },
  mounted() {
    this.loadRentableVehicles();
  },
  methods: {
    async loadRentableVehicles() {
      try {
        const response = await this.$axios.get('/owner/vehicles/rentable');
        this.rentableVehicles = response.data;
        await this.loadVehicleImages();
      } catch (error) {
        console.error('加载可租赁车辆失败:', error);
        this.$message.error('加载车辆信息失败');
      }
    },
    
    async loadVehicleImages() {
      for (const vehicle of this.rentableVehicles) {
        try {
          const response = await this.$axios.get(
            `/owner/vehicles/images/list?vehicleId=${vehicle.vehicleId}`
          );
          if (response.data.success && response.data.data?.length > 0) {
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

    viewVehicleDetail(vehicle) {
      this.currentVehicle = vehicle;
      this.detailDialogVisible = true;
    },

    bookVehicle(vehicle) {
      this.bookingVehicle = vehicle;
      this.dateDialogVisible = true;
    },
    
    handleDateSelected(dateData) {
      this.bookingDates.startDate = dateData.startDate;
      this.bookingDates.endDate = dateData.endDate;
      
      const start = new Date(this.bookingDates.startDate);
      const end = new Date(this.bookingDates.endDate);
      const days = Math.ceil((end - start) / (1000 * 60 * 60 * 24)) + 1;
      this.paymentAmount = this.bookingVehicle.dailyPrice * days;
      
      this.currentOrderInfo = {
        vehicleName: `${this.bookingVehicle.brand} ${this.bookingVehicle.model}`,
        startDate: this.bookingDates.startDate,
        endDate: this.bookingDates.endDate,
        totalDays: days,
        orderNumber: 'RV' + Date.now() + Math.floor(Math.random() * 1000)
      };
      
      this.paymentDialogVisible = true;
    },
    
    handleDateCancel() {
      this.$message.info('已取消预订');
      this.bookingVehicle = null;
      this.dateDialogVisible = false;
    },

    async handlePaymentSuccess() {
      try {
        const tenantId = parseInt(sessionStorage.getItem('userId'));
        const response = await this.$axios.post('/orders/create', {
          tenantId: tenantId,
          vehicleId: this.bookingVehicle.vehicleId,
          startDate: this.bookingDates.startDate,
          endDate: this.bookingDates.endDate
        });
        
        if (response.data.success) {
          await this.$axios.post(`/orders/pay/${response.data.orderId}`, {
            status: 'paid'
          });
          
          this.$message.success('预订成功！订单已生成并支付');
          this.paymentDialogVisible = false;
          this.resetPayment();
        } else {
          this.$message.error('创建订单失败: ' + response.data.message);
        }
      } catch (error) {
        console.error('支付处理失败:', error);
        this.$message.error('支付处理失败: ' + (error.response?.data?.message || '未知错误'));
      }
    },
    
    async handlePaymentPending() {
      try {
        const tenantId = parseInt(sessionStorage.getItem('userId'));
        const response = await this.$axios.post('/orders/create', {
          tenantId: tenantId,
          vehicleId: this.bookingVehicle.vehicleId,
          startDate: this.bookingDates.startDate,
          endDate: this.bookingDates.endDate
        });
        
        if (response.data.success) {
          this.$message.warning('订单已生成，请尽快完成支付');
          this.paymentDialogVisible = false;
          this.resetPayment();
        } else {
          this.$message.error('创建订单失败: ' + response.data.message);
        }
      } catch (error) {
        console.error('订单创建失败:', error);
        this.$message.error('订单创建失败: ' + (error.response?.data?.message || '未知错误'));
      }
    },
    async initChat(vehicle) {
  const tenantId = parseInt(sessionStorage.getItem('userId'));
  if (!tenantId) {
    this.$message.error('请先登录');
    this.$router.push('/login');
    return;
  }
  
  const loading = this.$loading({
    lock: true,
    text: '正在创建聊天会话...',
    spinner: 'el-icon-loading'
  });
  
  try {
    // 创建或获取聊天会话
    const response = await this.$axios.post('/chat/pre-order/init', null, {
      params: {
        vehicleId: vehicle.vehicleId,
        tenantId: tenantId
      }
    });
    
    if (response.data.success) {
      const session = response.data.data;
      this.$message.success('聊天会话已创建');
      
      // 跳转到交流服务页面，带上会话ID
      this.$router.push({
        path: '/tenant/messages',
        query: { sessionId: session.sessionId }
      });
    } else {
      this.$message.error(response.data.message || '创建聊天会话失败');
    }
  } catch (error) {
    console.error('创建聊天会话失败:', error);
    this.$message.error('创建聊天会话失败');
  } finally {
    loading.close();
  }
},
    
    resetPayment() {
      this.paymentAmount = 0;
      this.currentOrderInfo = null;
      this.bookingVehicle = null;
      this.bookingDates = {
        startDate: '',
        endDate: ''
      };
      this.dateDialogVisible = false;
    },
    
    getVehicleTypeText(type) {
      const typeMap = {
        'motorhome': '房车',
        'trailer': '拖挂房车',
        'campervan': '露营车'
      };
      return typeMap[type] || type;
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
    
    getFuelTypeText(fuelType) {
      const fuelMap = {
        'gasoline': '汽油',
        'diesel': '柴油',
        'electric': '电动',
        'hybrid': '混合动力'
      };
      return fuelMap[fuelType] || fuelType;
    },
    
    getTransmissionText(transmission) {
      const transMap = {
        'manual': '手动',
        'automatic': '自动'
      };
      return transMap[transmission] || transmission;
    },
    
    getStatusText(status) {
      const statusMap = {
        'pending': '待审核',
        'active': '可租',
        'inactive': '不可租',
        'suspended': '已下架'
      };
      return statusMap[status] || '未知';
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
    
    parseFeatures(featuresStr) {
      if (!featuresStr) return [];
      try {
        const features = JSON.parse(featuresStr);
        return Array.isArray(features) ? features : [];
      } catch (e) {
        return [];
      }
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
.vehicle-list-section {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
}

.vehicle-type {
  color: #666;
  font-size: 12px;
  margin: 4px 0;
}

.vehicle-price {
  color: #ff6b35;
  font-weight: bold;
  font-size: 16px;
  margin: 8px 0;
}

.vehicle-features {
  color: #888;
  font-size: 12px;
  margin: 4px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-form .el-form-item {
  margin-bottom: 15px;
}

.detail-form .el-input.is-disabled .el-input__inner,
.detail-form .el-textarea.is-disabled .el-textarea__inner {
  color: #606266;
  background-color: #F5F7FA;
  cursor: text;
}

.dialog-vehicle-image {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #DCDFE6;
}
</style>