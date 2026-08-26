<template>
  <div>
    <el-container>
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车主交流服务</span>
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
          <el-card shadow="hover" style="margin-bottom: 20px;">
            <el-select v-model="selectedSession" placeholder="请选择聊天" style="width: 100%" @change="loadSessionMessages" clearable>
              <el-option
                v-for="session in chatSessions"
                :key="session.sessionId"
                :label="`${session.vehicleInfo} - 租客: ${session.tenantName}`"
                :value="session.sessionId">
              </el-option>
            </el-select>
          </el-card>

          <el-card shadow="hover" v-if="showMessageArea" class="message-container">
            <!-- 消息列表区域 -->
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
                <el-empty description="暂无消息，开始交流吧"></el-empty>
              </div>
            </div>

            <!-- 发送消息区域 -->
            <div class="message-input-area">
              <el-input
                v-model="newMessage"
                type="textarea"
                :rows="3"
                placeholder="输入消息...按 Enter 发送"
                @keyup.enter.native="sendMessage">
              </el-input>
              <el-button
                type="primary"
                @click="sendMessage"
                :loading="sending"
                style="margin-left: 10px; margin-top: 10px; width: 100px;"
                icon="el-icon-s-promotion">
                发送
              </el-button>
            </div>
          </el-card>

          <el-card v-else shadow="hover">
            <el-empty description="请选择要交流的车辆咨询"></el-empty>
          </el-card>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "OwnerMessages",
  data() {
    return {
      username: sessionStorage.getItem('username') || '车主',
      userId: parseInt(sessionStorage.getItem('userId') || '0'),
      userType: sessionStorage.getItem('type') || 'owner',
      
      chatSessions: [],
      selectedSession: null,
      
      messages: [],
      newMessage: '',
      sending: false,
      pollingInterval: null,
      
      initialSessionId: this.$route.query.sessionId || null,
      stats: {
      unreadMessages: 0 // 初始化未读消息数量
    }

    }
  },
  computed: {
    showMessageArea() {
      return this.selectedSession != null;
    }
  },
  // 修改 mounted 钩子，等待会话加载完成
mounted() {
  this.loadChatSessions().then(() => {
    if (this.initialSessionId) {
      this.selectedSession = parseInt(this.initialSessionId);
      this.$nextTick(() => {
        this.loadSessionMessages();
      });
    }
  });
},
  beforeDestroy() {
    this.clearPolling();
  },
  methods: {
    async loadChatSessions() {
  try {
    // ✅ 修改为正确的车主端接口
    const response = await this.$axios.get('/chat/sessions/owner', {
      params: { ownerId: this.userId }  // ✅ 参数改为ownerId
    });
    if (response.data && response.data.success) {
      this.chatSessions = response.data.data;
      console.log('车主会话加载成功:', this.chatSessions); // 调试用
    }
    return response.data;
  } catch (error) {
    console.error('加载车主聊天会话失败:', error);
    this.$message.error('加载聊天会话失败');
    throw error;
  }
},
    
    async loadSessionMessages() {
  if (!this.selectedSession) {
    this.messages = [];
    this.clearPolling();
    return;
  }

  try {
    const response = await this.$axios.get(`/messages/session/list?sessionId=${this.selectedSession}`);
    if (response.data && response.data.success) {
      this.messages = response.data.data;
      this.$nextTick(() => {
        this.scrollToBottom();
      });

      // 标记消息为已读
      await this.$axios.post(`/messages/mark-read?sessionId=${this.selectedSession}&userId=${this.userId}`);

      // 更新未读消息计数
      await this.fetchUnreadCount();
    }
  } catch (error) {
    console.error('加载消息失败:', error);
    this.$message.error('加载消息失败');
  }

  this.startPolling();
},
    
    startPolling() {
      this.clearPolling();
      this.pollingInterval = setInterval(() => {
        if (this.selectedSession) {
          this.pollSessionMessages();
        }
      }, 3000);
    },
    
    clearPolling() {
      if (this.pollingInterval) {
        clearInterval(this.pollingInterval);
        this.pollingInterval = null;
      }
    },
    
    async pollSessionMessages() {
      if (!this.selectedSession) return;
      try {
        const response = await this.$axios.get(`/messages/session/list?sessionId=${this.selectedSession}`);
        if (response.data && response.data.success) {
          const newMessages = response.data.data;
          if (newMessages.length > this.messages.length) {
            this.messages = newMessages;
            this.$nextTick(() => {
              this.scrollToBottom();
            });
          }
        }
      } catch (error) {
        console.error('轮询消息失败:', error);
      }
    },
    
    async sendMessage() {
  if (!this.newMessage.trim()) {
    this.$message.warning('请输入消息内容');
    return;
  }

  if (!this.selectedSession) {
    this.$message.warning('请先选择聊天会话');
    return;
  }

  this.sending = true;

  try {
    const message = {
      senderId: this.userId,
      sessionId: this.selectedSession,
      content: this.newMessage.trim(),
      messageType: 'text'
    };

    const response = await this.$axios.post('/messages/session/send', message);

    if (response.data && response.data.success) {
      this.newMessage = '';
      this.loadSessionMessages();
    } else {
      this.$message.error(response.data.message || '发送失败');
    }
  } catch (error) {
    console.error('发送消息失败:', error);
    this.$message.error('发送失败');
  } finally {
    this.sending = false;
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
    async fetchUnreadCount() {
  try {
    const response = await this.$axios.get('/messages/unread-count', {
      params: { userId: this.userId }
    });
    if (response.data && response.data.success) {
      this.stats.unreadMessages = response.data.data.count; // 更新未读消息数量
    } else {
      this.$message.error('获取未读消息数量失败');
    }
  } catch (error) {
    console.error('获取未读消息数量失败:', error);
    this.$message.error('获取未读消息数量失败');
  }
},
    
    logout() {
      this.clearPolling();
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    }
  }
}
</script>

<style scoped>
/* ✅ 修复核心CSS：使用!important强制覆盖 */
.message-container {
  height: calc(100vh - 300px) !important;
  max-height: 520px !important;
  min-height: 520px !important;
  display: flex !important;
  flex-direction: column !important;
  overflow: hidden !important;
}

/* ✅ 修复：消息列表区域强制滚动 */
.message-list {
  flex: 1 1 auto !important;
  height: 280px !important;                /* ✅ 关键：固定像素高度 */
  max-height: 280px !important;            /* ✅ 关键：最大高度限制 */
  overflow-y: scroll !important;           /* ✅ 关键：强制显示滚动条 */
  overflow-x: hidden !important;           /* 隐藏横向滚动 */
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 4px;
  margin-bottom: 20px;
  scroll-behavior: smooth;
}

/* 消息项样式 */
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
  max-width: 60%;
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
}

.message-time {
  opacity: 0.7;
  font-size: 11px;
}

.message-content {
  line-height: 1.5;
  font-size: 14px;
}

.message-input-area {
  display: flex;
  flex-direction: column;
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