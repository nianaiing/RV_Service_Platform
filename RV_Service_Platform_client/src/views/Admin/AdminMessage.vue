<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 聊天管理</span>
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
            <!-- ✅ 新增聊天管理菜单 -->
            <el-menu-item index="/admin/message-manage">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">聊天管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <el-main>
          <el-card shadow="hover" style="margin-bottom: 20px;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <el-select v-model="selectedSession" placeholder="请选择要查看的聊天会话" style="flex: 1; margin-right: 15px;" @change="loadSessionMessages" clearable>
                <el-option
                  v-for="session in chatSessions"
                  :key="session.sessionId"
                  :label="`${session.vehicleInfo} | 租客: ${session.tenantName} | 车主: ${session.ownerName}`"
                  :value="session.sessionId">
                  <span style="float: left">{{ session.vehicleInfo }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">
                    租客: {{ session.tenantName }} | 车主: {{ session.ownerName }}
                  </span>
                </el-option>
              </el-select>
              <el-button 
                type="danger" 
                icon="el-icon-delete" 
                @click="handleDeleteSession"
                :disabled="!selectedSession"
                v-if="selectedSession">
                删除对话
              </el-button>
            </div>
          </el-card>

          <!-- 消息列表区域（只读） -->
          <el-card shadow="hover" v-if="showMessageArea" class="message-container">
            <!-- 会话信息摘要 -->
            <el-alert 
              :title="`当前对话：${currentSessionInfo}`" 
              type="info" 
              :closable="false" 
              style="margin-bottom: 15px;">
            </el-alert>

            <div class="message-list" ref="messageList">
              <div
                v-for="msg in messages"
                :key="msg.messageId"
                :class="['message-item', msg.senderId == userId ? 'sent' : 'received']">
                <div class="message-bubble">
                  <div class="message-header">
                    <span class="sender-name">{{ msg.senderName }}</span>
                    <span class="message-time">{{ formatTime(msg.createdAt) }}</span>
                  </div>
                  <div class="message-content">{{ msg.content }}</div>
                </div>
              </div>
              <div v-if="messages.length === 0" class="no-messages">
                <el-empty description="该会话暂无消息"></el-empty>
              </div>
            </div>
          </el-card>

          <el-card v-else shadow="hover">
            <el-empty description="请选择要查看的聊天会话"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "AdminMessageManage",
  data() {
    return {
      username: sessionStorage.getItem('username') || '管理员',
      userId: parseInt(sessionStorage.getItem('userId') || '0'),
      
      chatSessions: [],
      selectedSession: null,
      currentSessionInfo: '',
      
      messages: [],
    }
  },
  computed: {
    showMessageArea() {
      return this.selectedSession != null;
    }
  },
  mounted() {
    this.loadAllChatSessions();
  },
  methods: {
    async loadAllChatSessions() {
      try {
        const response = await this.$axios.get('/admin/chat/sessions/all');
        if (response.data && response.data.success) {
          this.chatSessions = response.data.data;
        }
      } catch (error) {
        console.error('加载聊天会话失败:', error);
        this.$message.error('加载聊天会话失败');
      }
    },
    
    async loadSessionMessages() {
      if (!this.selectedSession) {
        this.messages = [];
        return;
      }
      
      // 设置当前会话信息
      const session = this.chatSessions.find(s => s.sessionId === this.selectedSession);
      if (session) {
        this.currentSessionInfo = `${session.vehicleInfo} | 租客: ${session.tenantName} | 车主: ${session.ownerName}`;
      }
      
      try {
        const response = await this.$axios.get(`/messages/session/list?sessionId=${this.selectedSession}`);
        if (response.data && response.data.success) {
          this.messages = response.data.data;
          this.$nextTick(() => {
            this.scrollToBottom();
          });
        }
      } catch (error) {
        console.error('加载消息失败:', error);
        this.$message.error('加载消息失败');
      }
    },
    
    handleDeleteSession() {
      if (!this.selectedSession) return;
      
      this.$confirm('此操作将永久删除该会话及所有消息，是否继续？', '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.deleteSession();
      }).catch(() => {
        this.$message.info('已取消删除');
      });
    },
    
    async deleteSession() {
      try {
        const response = await this.$axios.delete(`/admin/chat/session/${this.selectedSession}`, {
          params: { adminId: this.userId }
        });
        
        if (response.data && response.data.success) {
          this.$message.success('会话已删除');
          // 重置选择
          this.selectedSession = null;
          this.messages = [];
          this.currentSessionInfo = '';
          // 重新加载列表
          this.loadAllChatSessions();
        } else {
          this.$message.error(response.data.message || '删除失败');
        }
      } catch (error) {
        console.error('删除会话失败:', error);
        this.$message.error('删除失败');
      }
    },
    
    scrollToBottom() {
      const container = this.$refs.messageList;
      if (container) {
        this.$nextTick(() => {
          container.scrollTop = container.scrollHeight;
        });
      }
    },
    
    formatTime(timeStr) {
      if (!timeStr) return '';
      const date = new Date(timeStr);
      return date.toLocaleString('zh-CN', {
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      });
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
/* 复用原有样式 */
.message-container {
  height: calc(100vh - 300px) !important;
  max-height: 520px !important;
  min-height: 520px !important;
  display: flex !important;
  flex-direction: column !important;
  overflow: hidden !important;
}

.message-list {
  flex: 1 1 auto !important;
  height: 380px !important;  /* 管理员区域更高 */
  max-height: 380px !important;
  overflow-y: scroll !important;
  overflow-x: hidden !important;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 4px;
  scroll-behavior: smooth;
}

/* 消息样式与之前一致 */
.message-item {
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
}

.message-item.sent {
  justify-content: flex-end;
}

.message-item.received {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 65%;
  padding: 12px 16px;
  border-radius: 8px;
  position: relative;
  word-wrap: break-word;
}

.message-item.sent .message-bubble {
  background-color: #409EFF;
  color: white;
  border-bottom-right-radius: 2px;
}

.message-item.received .message-bubble {
  background-color: #f0f0f0;
  color: #333;
  border-bottom-left-radius: 2px;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 12px;
}

.sender-name {
  font-weight: bold;
  margin-right: 10px;
  color: #303133;
}

.message-time {
  opacity: 0.7;
  font-size: 11px;
}

.message-content {
  line-height: 1.5;
  font-size: 14px;
}

.no-messages {
  text-align: center;
  padding: 40px 0;
}

/* 滚动条样式 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>