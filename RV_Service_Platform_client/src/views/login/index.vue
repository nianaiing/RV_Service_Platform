<template>
  <div>
    <el-container>
      <el-header >
        <div style="text-align: center; font-size: 25px; font-weight: bolder">
          <i class="el-icon-s-home" style="margin-right: 25px"></i>
          房车服务平台
        </div>
      </el-header>
      <el-main>
        <el-card class="login-module">
          <div slot="header" class="clearfix">
            <span style="text-align: center; font-size: 20px; font-family: 'Microsoft YaHei'">
              <p><i class="el-icon-office-building" style="margin-right: 18px"></i>用户登录</p>
            </span>
          </div>
          <div>
            <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="100px" class="demo-ruleForm">
              <el-form-item label="账号" prop="username">
                <el-input 
                  v-model="ruleForm.username" 
                  prefix-icon="el-icon-user" 
                  placeholder="请输入账号"
                  :disabled="loading">
                </el-input>
              </el-form-item>
              
              <el-form-item label="密码" prop="password">
                <el-input 
                  v-model="ruleForm.password" 
                  placeholder="请输入密码" 
                  show-password 
                  prefix-icon="el-icon-lock"
                  :disabled="loading">
                </el-input>
              </el-form-item>
              
              <el-form-item label="用户类型" prop="type">
                <el-radio-group v-model="ruleForm.type" :disabled="loading">
                  <el-radio label="tenant">租户</el-radio>
                  <el-radio label="owner">车主</el-radio>
                  <el-radio label="admin">管理员</el-radio>
                </el-radio-group>
              </el-form-item>
              
              <el-form-item>
                <el-button 
                  type="primary" 
                  @click="submitForm('ruleForm')"
                  :loading="loading"
                  :disabled="loading">
                  登录
                </el-button>
                <el-button @click="resetForm('ruleForm')" :disabled="loading">重置</el-button>
                <el-button type="success" @click="goToRegister" :disabled="loading">注册</el-button>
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
    return {
      loading: false,
      ruleForm: {
        username: '',
        password: '',
        type: 'tenant',
      },
      rules: {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码至少6位', trigger: 'blur' }
        ],
        type: [
          { required: true, message: '请选择用户类型', trigger: 'change' }
        ],
      }
    };
  },
  methods: {
    submitForm(formName) {
      const that = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          that.loading = true;
          
          const loginData = {
            username: that.ruleForm.username,
            password: that.ruleForm.password,
            role: that.ruleForm.type
          };
          
          console.log('登录请求数据:', loginData);
          
          // ✅ 修复：删除 /api 前缀，使用相对路径
          axios.post("/user/login", loginData).then(function (resp) {
            console.log('登录返回:', resp.data);
            if (resp.data.success === true) {
              const user = resp.data.user;
              
              // ✅ 严格验证 userId 存在且有效
              if (!user || user.userId === null || user.userId === undefined) {
                that.$message({ 
                  showClose: true, 
                  message: '登录返回数据异常：userId为空', 
                  type: 'error' 
                });
                console.error('❌ userId 为 null，user对象:', user);
                that.loading = false;
                return;
              }
              
              const name = user.realName || user.username;
              const userIdStr = String(user.userId);
              console.log('✅ 存储的userId:', userIdStr);

              sessionStorage.setItem("token", 'true');
              sessionStorage.setItem("type", that.ruleForm.type);
              sessionStorage.setItem("name", name);
              sessionStorage.setItem("userId", userIdStr);
              sessionStorage.setItem("username", user.username);

              that.$message({ 
                showClose: true, 
                message: '登陆成功，欢迎 ' + name + '!', 
                type: 'success' 
              });
              
              setTimeout(() => {
                const pathMap = {
                  'admin': '/admin',
                  'owner': '/owner',
                  'tenant': '/tenant'
                };
                
                const targetPath = pathMap[that.ruleForm.type];
                console.log('准备跳转至:', targetPath);
                
                if (targetPath) {
                  that.$router.replace(targetPath);
                } else {
                  that.$message.error('用户类型错误，无法跳转');
                }
              }, 800);

            } else {
              that.$message({ 
                showClose: true, 
                message: resp.data.message || '登陆失败', 
                type: 'error' 
              });
            }
          }).catch(function (error) {
            console.error('登录请求失败:', error);
            that.$message({ 
              showClose: true, 
              message: '网络异常，请稍后重试', 
              type: 'error' 
            });
          }).finally(() => {
            that.loading = false;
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
    goToRegister() {
      if (this.$route.path !== '/register') {
        this.$router.push('/register').catch(() => {});
      }
    }
  }
}
</script>

<style>
.login-module {
  margin-top: 60px;
  position: absolute;
  right: 500px;
  text-align: center;
  width: 30%;
}
.el-header {
  background-color: #B3C0D1;
  color: #333;
  line-height: 60px;
}
</style>