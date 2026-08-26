<!-- TenantManage.vue -->
<template>
  <div>
    <el-container>
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 租户管理</span>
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
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>租户列表（{{ tenantList.length }}人）</span>
                <el-button type="success" size="small" icon="el-icon-refresh" @click="loadTenants">刷新列表</el-button>
              </div>
            </template>

            <el-table 
              :data="tenantList" 
              style="width: 100%" 
              v-loading="loading"
              stripe
              :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }">
              
              <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
              <el-table-column prop="realName" label="真实姓名" width="150"></el-table-column>
              <el-table-column prop="username" label="用户名" width="150" align="center"></el-table-column>
              <el-table-column prop="email" label="邮箱" min-width="200" align="center"></el-table-column>
              <el-table-column label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'" size="small">
                    {{ scope.row.status === 'active' ? '正常' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="注册时间" width="150">
  <template #default="scope">
    {{ formatDate(scope.row.createdAt) }}
  </template>
</el-table-column>
              
              <el-table-column label="操作" width="150" align="center" fixed="right">
                <template #default="scope">
                  <el-button size="mini" type="primary" @click="viewTenantDetail(scope.row)">详情</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-empty v-if="!loading && tenantList.length === 0" description="暂无租户"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "TenantManage",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      tenantList: [],
      loading: false
    }
  },
  mounted() {
    this.loadTenants();
  },
  methods: {
    async loadTenants() {
      this.loading = true;
      try {
        const response = await this.$axios.get('/admin/users/list?role=tenant');
        if (response.data.success) {
          this.tenantList = response.data.data || [];
        } else {
          this.$message.error('加载租户列表失败: ' + (response.data.message || '未知错误'));
        }
      } catch (error) {
        console.error('加载租户列表失败:', error);
        this.$message.error('加载租户列表失败: ' + (error.response?.data?.message || '网络错误'));
      } finally {
        this.loading = false;
      }
    },
    
    viewTenantDetail(tenant) {
      this.$message.info('租户详情功能开发中...');
    },
    
    handleDelete(tenant) {
      this.$confirm(`确定要删除租户 ${tenant.realName} (${tenant.username}) 吗？此操作不可恢复！`, '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        let loading = null;
        try {
          loading = this.$loading({
            lock: true,
            text: '正在删除租户...',
            spinner: 'el-icon-loading'
          });
          
          const response = await this.$axios.delete(`/admin/users/${tenant.userId}`);
          
          if (response.data.success) {
            this.$message.success('租户删除成功');
            await this.loadTenants();
          } else {
            throw new Error(response.data.message || '删除失败');
          }
        } catch (error) {
          console.error('删除租户失败:', error);
          this.$message.error('删除失败: ' + (error.message || '未知错误'));
        } finally {
          if (loading) loading.close();
        }
      }).catch(() => {
        this.$message.info('已取消删除');
      });
    },
    
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    },
    formatDate(dateStr) {
  if (!dateStr) return '';
  // 优先按 'T' 分割取日期部分
  return dateStr.split('T')[0] || dateStr.split(' ')[0];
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