<template>
  <el-dialog
    title="选择租赁日期"
    :visible.sync="dialogVisible"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose">
    
    <el-form :model="dateForm" :rules="dateRules" ref="dateForm" label-width="100px">
      <el-form-item label="开始日期" prop="startDate">
        <el-date-picker
          v-model="dateForm.startDate"
          type="date"
          placeholder="选择开始日期"
          value-format="yyyy-MM-dd"
          :picker-options="startPickerOptions"
          style="width: 100%">
        </el-date-picker>
      </el-form-item>
      
      <el-form-item label="结束日期" prop="endDate">
        <el-date-picker
          v-model="dateForm.endDate"
          type="date"
          placeholder="选择结束日期"
          value-format="yyyy-MM-dd"
          :picker-options="endPickerOptions"
          style="width: 100%">
        </el-date-picker>
      </el-form-item>
      
      <el-alert 
        title="租期至少为1天，结束日期必须晚于开始日期" 
        type="info" 
        :closable="false"
        show-icon>
      </el-alert>
    </el-form>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
export default {
  name: 'DatePickerDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    vehicle: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      loading: false,
      dateForm: {
        startDate: '',
        endDate: ''
      },
      dateRules: {
        startDate: [
          { required: true, message: '请选择开始日期', trigger: 'change' }
        ],
        endDate: [
          { required: true, message: '请选择结束日期', trigger: 'change' }
        ]
      }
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
    },
    startPickerOptions() {
        return {
            disabledDate: (time) => {
                // 禁止选择今天之前的日期
                return time.getTime() < Date.now() - 8.64e7;
            }
        }
    },
    endPickerOptions() {
        return {
        disabledDate: (time) => {
            // 如果没有选择开始日期，禁止选择今天之前的日期
            if (!this.dateForm.startDate) {
                return time.getTime() < Date.now() - 8.64e7;
            }
            
            // 获取开始日期的时间戳（设置为当天的开始时间）
            const startDate = new Date(this.dateForm.startDate);
            startDate.setHours(0, 0, 0, 0);
            const startTime = startDate.getTime();
            
            // 获取结束日期的时间戳
            const timeStamp = time.getTime();
            
            // 允许选择开始日期当天及之后的日期
            // 所以禁用的条件是：结束日期早于开始日期
            return timeStamp < startTime;  // 只禁用早于开始日期的
            }
        }
    }
},
methods: {
    handleConfirm() {
        this.$refs.dateForm.validate((valid) => {
            if (!valid) return;
            
            // 验证结束日期是否晚于或等于开始日期
            if (new Date(this.dateForm.endDate).getTime() < new Date(this.dateForm.startDate).getTime()) {
                this.$message.error('结束日期必须晚于或等于开始日期');
                return;
            }
            
            this.$emit('confirm', {
                startDate: this.dateForm.startDate,
                endDate: this.dateForm.endDate
            });
            this.resetForm();
        });
    },
    
    handleCancel() {
        this.$emit('cancel');
        this.resetForm();
    },
    
    handleClose() {
        this.$emit('close');
        this.resetForm();
    },
    
    resetForm() {
        this.dateForm = {
            startDate: '',
            endDate: ''
        };
        if (this.$refs.dateForm) {
            this.$refs.dateForm.resetFields();
        }
    }
}
}
</script>

<style scoped>

</style>