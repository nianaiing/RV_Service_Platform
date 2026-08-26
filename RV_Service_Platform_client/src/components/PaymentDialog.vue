<template>
  <el-dialog
    title="支付确认"
    :visible.sync="dialogVisible"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose">
    
    <!-- 二维码区域 -->
    <div class="qr-code-container">
      <!-- ✅ 二维码将生成在这个 div 中 -->
      <div id="qrcode" ref="qrcode"></div>
      <p style="margin-top: 10px; color: #666;">请扫描二维码支付</p>
      <p style="font-size: 18px; font-weight: bold; color: #ff6b35;">
        ¥{{ amount }}
      </p>
    </div>
    
    <!-- 订单信息 -->
    <div class="order-info" v-if="orderInfo">
      <p><strong>订单号：</strong>{{ orderInfo.orderNumber }}</p>
      <p><strong>车辆：</strong>{{ orderInfo.vehicleName }}</p>
      <p><strong>租期：</strong>{{ orderInfo.startDate }} 至 {{ orderInfo.endDate }}</p>
      <p><strong>天数：</strong>{{ orderInfo.totalDays }}天</p>
    </div>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleCancel" :disabled="loading">未支付</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading">已支付</el-button>
    </span>
  </el-dialog>
</template>

<script>
import QRCode from 'qrcodejs2'

export default {
  name: 'PaymentDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    amount: {
      type: Number,
      required: true
    },
    orderInfo: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      loading: false,
      qrcode: null // ✅ 保存二维码实例
    }
  },
  computed: {
    dialogVisible: {
      get() {
        return this.visible;
      },
      set(val) {
        this.$emit('update:visible', val);
      }
    }
  },
  watch: {
    // ✅ 监听 dialog 显示状态
    visible(newVal) {
      if (newVal) {
        this.$nextTick(() => {
          this.generateQRCode();
        });
      } else {
        this.clearQRCode();
      }
    }
  },
  methods: {
    // ✅ 生成二维码
    generateQRCode() {
      this.clearQRCode();
      
      if (!this.orderInfo) return;
      
      // 生成支付链接（根据实际需求修改）
      // 可以是订单号、支付URL等
      const payUrl = `http://localhost:8080/api/pay/${this.orderInfo.orderNumber}`;
      
      // 创建二维码
      this.qrcode = new QRCode(this.$refs.qrcode, {
        text: payUrl,
        width: 200,
        height: 200,
        colorDark: '#000000',
        colorLight: '#ffffff',
        correctLevel: QRCode.CorrectLevel.H // 高容错率
      });
    },
    
    // ✅ 清理二维码
    clearQRCode() {
      if (this.qrcode) {
        this.$refs.qrcode.innerHTML = '';
        this.qrcode = null;
      }
    },
    
    handleConfirm() {
  this.loading = true; // 显示加载状态
  
  // 发出确认事件
  this.$emit('confirm');
  
  // 延迟一点关闭，让父组件有时间处理
  setTimeout(() => {
    this.dialogVisible = false;
    this.clearQRCode();
    this.loading = false;
  }, 300);
},
    
    handleCancel() {
      this.$emit('cancel');
      this.clearQRCode();
    },
    
    handleClose() {
      this.$emit('close');
      this.clearQRCode();
    }
  },
  beforeDestroy() {
    // ✅ 组件销毁前清理
    this.clearQRCode();
  }
}
</script>

<style scoped>
.qr-code-container {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* ✅ 二维码容器样式 */
#qrcode {
  display: inline-block;
  padding: 10px;
  background: white;
  border-radius: 8px;
  border: 2px dashed #dcdfe6;
}

#qrcode img {
  margin: 0 auto;
}

.order-info {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.8;
}

.order-info p {
  margin: 0;
}
</style>