<template>
  <div>
    <el-container>
      <el-header>
        <div style="text-align: center; font-size: 25px; font-weight: bolder">
          <i class="el-icon-s-home" style="margin-right: 25px"></i>
          房车服务平台 - 用户注册
        </div>
      </el-header>
      <el-main>
        <el-card class="register-module">
          <div slot="header" class="clearfix">
            <span style="text-align: center; font-size: 20px; font-family: 'Microsoft YaHei'">
              <p><i class="el-icon-user-solid" style="margin-right: 18px"></i>用户注册</p>
            </span>
          </div>
          <div>
            <el-form :model="registerForm" :rules="registerRules" ref="registerForm" label-width="120px" class="demo-registerForm">
              <el-form-item label="用户类型" prop="role">
                <el-radio-group v-model="registerForm.role">
                  <el-radio label="tenant">租户</el-radio>
                  <el-radio label="owner">车主</el-radio>
                </el-radio-group>
              </el-form-item>
              
              <el-form-item label="用户名" prop="username">
                <el-input v-model="registerForm.username" placeholder="请输入用户名（至少3位）" prefix-icon="el-icon-user"></el-input>
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="el-icon-message"></el-input>
              </el-form-item>
              
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" prefix-icon="el-icon-user"></el-input>
              </el-form-item>
              
              <el-form-item label="密码" prop="password">
                <el-input v-model="registerForm.password" type="password" placeholder="至少6位" show-password prefix-icon="el-icon-lock"></el-input>
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password prefix-icon="el-icon-lock"></el-input>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="submitRegister('registerForm')">注册</el-button>
                <el-button @click="resetForm('registerForm')">重置</el-button>
                <el-button @click="goBack">返回登录</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script>
export default {
  data() {
    var validateConfirmPass = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入密码不一致!'));
      } else {
        callback();
      }
    };
    
    return {
      registerForm: {
        role: 'tenant',
        username: '',
        email: '',
        realName: '',
        password: '',
        confirmPassword: ''
      },
      registerRules: {
        role: [
          { required: true, message: '请选择用户类型', trigger: 'change' }
        ],
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码至少6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          { validator: validateConfirmPass, trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    submitRegister(formName) {
      const that = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          let formData = {
            username: that.registerForm.username,
            password: that.registerForm.password,
            email: that.registerForm.email,
            realName: that.registerForm.realName,
            role: that.registerForm.role,
            status: 'active'
          };
          
          console.log('正在提交注册：', formData);
          
          axios.post("/user/register", formData).then(function (resp) {
            console.log('注册返回：', resp.data);
            if (resp.data.success === true) {
              that.$message({
                showClose: true,
                message: resp.data.message,
                type: 'success'
              });
              setTimeout(() => {
                that.$router.push('/');
              }, 1500);
            } else {
              that.$message({
                showClose: true,
                message: resp.data.message,
                type: 'error'
              });
            }
          }).catch(function (error) {
            console.error('注册请求失败：', error);
            that.$message({
              showClose: true,
              message: '网络异常，请稍后重试',
              type: 'error'
            });
          });
        } else {
          console.log('表单验证失败!');
          return false;
        }
      });
    },
    
    resetForm(formName) {
      this.$refs[formName].resetFields();
    },
    
    goBack() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.register-module {
  margin-top: 60px;
  position: absolute;
  right: 500px;
  text-align: center;
  width: 35%;
  min-width: 400px;
}
.el-header {
  background-color: #B3C0D1;
  color: #333;
  line-height: 60px;
}
</style>