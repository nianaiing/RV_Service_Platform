<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 停车场推荐</span>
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
            router
          >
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
        
        <!-- 主内容区域 -->
        <el-main>
          <!-- 搜索筛选区域 -->
          <el-card shadow="hover" class="search-section">
            <div slot="header" class="card-header">
              <span style="font-size: 16px; font-weight: bold;">搜索停车场</span>
              <el-button type="success" size="small" @click="openUploadDialog" icon="el-icon-upload">上传停车场</el-button>
            </div>
            
            <el-form :inline="true" :model="searchForm" class="demo-form-inline">
              <el-form-item label="名称">
                <el-input v-model="searchForm.name" placeholder="停车场名称" clearable style="width: 150px"></el-input>
              </el-form-item>
              <el-form-item label="地址">
                <el-input v-model="searchForm.address" placeholder="地址" clearable style="width: 150px"></el-input>
              </el-form-item>
              <el-form-item label="设施">
                <el-select v-model="searchForm.facilities" placeholder="选择设施" clearable style="width: 120px">
                  <el-option label="充电桩" value="充电桩"></el-option>
                  <el-option label="卫生间" value="卫生间"></el-option>
                  <el-option label="水源" value="水源"></el-option>
                  <el-option label="24小时" value="24小时"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="searchParkings" icon="el-icon-search">搜索</el-button>
                <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 停车场展示区域 -->
          <el-card shadow="hover" class="list-section">
            <div slot="header" class="card-header">
              <span style="font-size: 16px; font-weight: bold;">
                {{ searchPerformed ? '搜索结果' : '推荐停车场' }}
                <span v-if="parkingList.length > 0" style="font-size: 14px; color: #666; margin-left: 10px;">
                  (共 {{ parkingList.length }} 个)
                </span>
              </span>
            </div>
            
            <!-- 无数据提示 -->
            <el-empty v-if="parkingList.length === 0" description="暂无停车场信息"></el-empty>
            
            <!-- 停车场卡片列表 -->
            <el-row :gutter="20" v-else>
              <el-col :span="8" v-for="parking in parkingList" :key="parking.parkingId" style="margin-bottom: 20px;">
                <el-card :body-style="{ padding: '0px' }" shadow="hover" class="parking-card">
                  <!-- ✅ 修复：确保正确显示第一张图片 -->
                  <img :src="parking.primaryImage" class="parking-image" @error="handleImageError">
                  <div class="parking-info">
                    <h4>{{ parking.name }}</h4>
                    <p class="address">{{ parking.address }}</p>
                    <p class="facilities">
                      <el-tag v-for="facility in parseFacilities(parking.facilities)" :key="facility" size="mini" type="info">
                        {{ facility }}
                      </el-tag>
                    </p>
                    <p class="hours">{{ parking.openingHours }}</p>
                    <p class="fee">{{ parking.feeInfo }}</p>
                    <div class="bottom clearfix">
                      <el-button type="primary" size="small" @click="viewDetail(parking.parkingId)">查看详情</el-button>
                      <el-button type="success" size="small" @click="addReview(parking.parkingId)">写评价</el-button>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-card>

          <!-- 上传弹窗 -->
          <el-dialog
            title="上传停车场信息"
            :visible.sync="uploadDialogVisible"
            width="50%"
            :close-on-click-modal="false"
            :before-close="handleDialogClose"
            class="upload-dialog">
            
            <el-form :model="uploadForm" :rules="uploadRules" ref="uploadForm" label-width="100px">
              <el-form-item label="停车场名称" prop="name">
                <el-input v-model="uploadForm.name" placeholder="请输入停车场名称"></el-input>
              </el-form-item>
              
              <el-form-item label="详细地址" prop="address">
                <el-input v-model="uploadForm.address" placeholder="请输入详细地址"></el-input>
              </el-form-item>
              
              <el-form-item label="描述" prop="description">
                <el-input type="textarea" v-model="uploadForm.description" rows="4" 
                          placeholder="请描述停车场特色、环境等"></el-input>
              </el-form-item>
              
              <el-form-item label="设施标签" prop="facilities">
                <el-checkbox-group v-model="uploadForm.facilities">
                  <el-checkbox label="充电桩"></el-checkbox>
                  <el-checkbox label="卫生间"></el-checkbox>
                  <el-checkbox label="水源"></el-checkbox>
                  <el-checkbox label="24小时"></el-checkbox>
                  <el-checkbox label="监控"></el-checkbox>
                  <el-checkbox label="便利店"></el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              
              <el-form-item label="开放时间" prop="openingHours">
                <el-input v-model="uploadForm.openingHours" placeholder="如：24小时/08:00-22:00"></el-input>
              </el-form-item>
              
              <el-form-item label="收费信息" prop="feeInfo">
                <el-input v-model="uploadForm.feeInfo" placeholder="如：免费/10元/小时"></el-input>
              </el-form-item>
              
              <el-form-item label="上传图片">
                <el-upload
                  ref="upload"
                  action="#"
                  list-type="picture-card"
                  :on-change="handleFileChange"
                  :before-upload="beforeUpload"
                  :auto-upload="false"
                  :multiple="true"
                  :limit="5"
                  :on-exceed="handleExceed">
                  <i class="el-icon-plus"></i>
                  <div slot="tip" class="el-upload__tip">最多上传5张图片，支持jpg/png格式，单张不超过2MB</div>
                </el-upload>
              </el-form-item>
            </el-form>
            
            <div slot="footer" class="dialog-footer">
              <el-button @click="uploadDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitUpload" :loading="loading">提交审核</el-button>
            </div>
          </el-dialog>

          <!-- 评价弹窗 -->
          <el-dialog
            title="写评价"
            :visible.sync="reviewDialogVisible"
            width="50%"
            :close-on-click-modal="false"
            class="review-dialog">
            
            <el-form :model="reviewForm" :rules="reviewRules" ref="reviewForm" label-width="80px">
              <el-form-item label="评分" prop="rating">
                <el-rate
                  v-model="reviewForm.rating"
                  show-score
                  text-color="#ff9900"
                  score-template="{value} 分"
                  :colors="['#99A9BF', '#F7BA2A', '#FF9900']">
                </el-rate>
              </el-form-item>
              
              <el-form-item label="评论内容" prop="comment">
                <el-input
                  type="textarea"
                  v-model="reviewForm.comment"
                  rows="4"
                  placeholder="请分享您的停车体验..."
                  maxlength="500"
                  show-word-limit>
                </el-input>
              </el-form-item>
              
              <el-form-item label="体验描述" prop="experience">
                <el-input
                  type="textarea"
                  v-model="reviewForm.experience"
                  rows="3"
                  placeholder="可选：详细描述您的体验经历..."
                  maxlength="300"
                  show-word-limit>
                </el-input>
              </el-form-item>
              
              <el-form-item label="访问日期" prop="visitDate">
                <el-date-picker
                  v-model="reviewForm.visitDate"
                  type="date"
                  format="yyyy-MM-dd"
                  value-format="yyyy-MM-dd"
                  placeholder="请选择访问日期"
                  style="width: 100%">
                </el-date-picker>
              </el-form-item>
            </el-form>
            
            <div slot="footer" class="dialog-footer">
              <el-button @click="reviewDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitReview" :loading="loading">提交评价</el-button>
            </div>
          </el-dialog>

          <!-- 停车场详情对话框 -->
          <el-dialog
            title="停车场详情"
            :visible.sync="detailDialogVisible"
            width="60%"
            :close-on-click-modal="false"
            class="detail-dialog">
            
            <div v-loading="detailLoading">
              <!-- 基本信息 -->
              <el-descriptions :column="2" border>
                <el-descriptions-item label="名称">{{ currentParking.name }}</el-descriptions-item>
                <el-descriptions-item label="地址">{{ currentParking.address }}</el-descriptions-item>
                <el-descriptions-item label="上传者">{{ currentParking.uploadUserName }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="currentParking.status === 'approved' ? 'success' : 'info'" size="small">
                    {{ currentParking.status === 'approved' ? '已审核' : '待审核' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="开放时间">{{ currentParking.openingHours }}</el-descriptions-item>
                <el-descriptions-item label="收费信息">{{ currentParking.feeInfo }}</el-descriptions-item>
              </el-descriptions>
              
              <!-- 设施标签 -->
              <div style="margin: 20px 0;">
                <span style="font-weight: bold;">设施标签：</span>
                <el-tag v-for="facility in parseFacilities(currentParking.facilities)" :key="facility" 
                        type="success" size="mini" style="margin-right: 5px; margin-bottom: 5px;">
                  {{ facility }}
                </el-tag>
              </div>
              
              <!-- 描述 -->
              <div style="margin: 20px 0;">
                <span style="font-weight: bold;">描述：</span>
                <p style="color: #666; margin-top: 10px;">{{ currentParking.description }}</p>
              </div>
              
              <!-- 图片展示 -->
              <div style="margin: 20px 0;" v-if="parkingImages.length > 0">
                <span style="font-weight: bold;">图片：</span>
                <el-row :gutter="10" style="margin-top: 10px;">
                  <el-col :span="6" v-for="(img, index) in parkingImages" :key="index">
                    <el-image
                      :src="img.imageUrl"
                      :preview-src-list="parkingImages.map(i => i.imageUrl)"
                      style="width: 100%; height: 150px; border-radius: 4px; cursor: pointer;"
                      fit="cover"
                      @error="handleImageError">
                      <div slot="error" style="height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f7fa; color: #999;">
                        图片加载失败
                      </div>
                    </el-image>
                  </el-col>
                </el-row>
              </div>
              
              <!-- 评价区域 -->
              <el-divider></el-divider>
              <div style="margin-top: 30px;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                  <span style="font-size: 16px; font-weight: bold;">用户评价</span>
                  <el-button type="success" size="small" @click="addReview(currentParking.parkingId)" icon="el-icon-edit">
                    写评价
                  </el-button>
                </div>
                
                <!-- 评价列表 -->
                <div v-if="parkingReviews.length > 0">
                  <div v-for="review in parkingReviews" :key="review.reviewId" style="border-bottom: 1px solid #eee; padding: 15px 0;">
                    <div style="display: flex; justify-content: space-between; margin-bottom: 10px;">
                      <span style="font-weight: bold;">{{ review.reviewerName || '匿名用户' }}</span>
                      <span style="color: #999; font-size: 12px;">{{ formatDate(review.createdAt) }}</span>
                    </div>
                    <el-rate
                      v-model="review.rating"
                      disabled
                      show-score
                      text-color="#ff9900"
                      score-template="{value} 分"
                      style="margin-bottom: 10px;">
                    </el-rate>
                    <p style="color: #333; margin: 5px 0;">{{ review.comment }}</p>
                    <p v-if="review.experience" style="color: #666; font-size: 14px; margin: 5px 0;">
                      体验：{{ review.experience }}
                    </p>
                    <p v-if="review.visitDate" style="color: #999; font-size: 12px; margin: 5px 0;">
                      访问日期：{{ review.visitDate }}
                    </p>
                  </div>
                </div>
                <el-empty v-else description="暂无评价"></el-empty>
              </div>
            </div>
            
            <div slot="footer" class="dialog-footer">
              <el-button @click="detailDialogVisible = false">关闭</el-button>
            </div>
          </el-dialog>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "ParkingList",
  data() {
    return {
      username: sessionStorage.getItem('username') || '游客',
      searchPerformed: false,
      searchForm: {
        name: '',
        address: '',
        facilities: ''
      },
      parkingList: [],
      
      uploadDialogVisible: false,
      loading: false,
      uploadForm: {
        name: '',
        address: '',
        description: '',
        facilities: [],
        openingHours: '',
        feeInfo: ''
      },
      fileList: [],
      uploadRules: {
        name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
      },

      detailDialogVisible: false,
      detailLoading: false,
      currentParking: {},
      parkingImages: [],
      parkingReviews: [],
      
      // ✅ 新增：评价弹窗状态
      reviewDialogVisible: false,
      reviewForm: {
        parkingId: null,
        rating: 5,
        comment: '',
        experience: '',
        visitDate: ''
      },
      reviewRules: {
        rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
        comment: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
      },
      
      // ✅ 添加图片加载状态
      imageLoading: false
    };
  },
  mounted() {
    this.searchParkings();
  },
  methods: {
    // 搜索停车场
    searchParkings() {
      this.$axios.get('/parkings/list', { params: this.searchForm })
        .then(async res => {
          if (res.data.success) {
            this.parkingList = res.data.data;
            this.searchPerformed = true;
            
            // ✅ 初始化默认图片
            this.parkingList.forEach(parking => {
              this.$set(parking, 'primaryImage', 'http://localhost:10086/uploads/default-parking.jpg');
            });
            
            // ✅ 异步加载真实图片
            this.imageLoading = true;
            await this.loadParkingImages();
            this.imageLoading = false;
          }
        })
        .catch(err => {
          this.$message.error('搜索失败: ' + (err.response?.data?.message || '未知错误'));
          this.imageLoading = false;
        });
    },
    
    // ✅ 核心修复：加载停车场第一张图片
    async loadParkingImages() {
      if (!this.parkingList || this.parkingList.length === 0) return;
      
      // 使用 Promise.allSettled 确保即使部分失败也不影响其他
      const loadPromises = this.parkingList.map(parking => 
        this.loadSingleParkingImage(parking)
      );
      
      await Promise.allSettled(loadPromises);
      console.log('🎉 所有停车场图片加载完成');
    },
    
    // ✅ 加载单个停车场的图片
    async loadSingleParkingImage(parking) {
      try {
        // 检查必要的 parkingId
        if (!parking.parkingId) {
          console.warn('⚠️ 停车场对象缺少 parkingId:', parking);
          return;
        }
        
        // ✅ 修正API路径：必须包含 /api 前缀
        const res = await this.$axios.get(`/parkings/detail/${parking.parkingId}`);
        
        if (res.data?.success && res.data.images?.length > 0) {
          // 成功获取到图片，设置第一张
          const firstImage = res.data.images[0].imageUrl;
          this.$set(parking, 'primaryImage', firstImage);
          console.log(`✅ 停车场 ${parking.name} (ID: ${parking.parkingId}) 加载图片成功:`, firstImage);
        } else {
          // 没有图片，保持默认
          console.log(`⚠️ 停车场 ${parking.name} (ID: ${parking.parkingId}) 暂无图片`);
        }
      } catch (error) {
        // 请求失败，保持默认
        console.error(`❌ 加载停车场 ${parking.name} (ID: ${parking.parkingId}) 图片失败:`, error.message);
      }
    },
    
    resetSearch() {
      this.searchForm = { name: '', address: '', facilities: '' };
      this.searchPerformed = false;
      this.searchParkings();
    },
    
    parseFacilities(facilities) {
      if (!facilities) return [];
      try {
        return JSON.parse(facilities);
      } catch {
        return facilities.split(',');
      }
    },
    
    viewDetail(parkingId) {
      this.detailDialogVisible = true;
      this.detailLoading = true;
      this.currentParking = {};
      this.parkingImages = [];
      this.parkingReviews = [];
      
      Promise.all([
        this.$axios.get(`/parkings/detail/${parkingId}`),
        this.$axios.get(`/parkings/reviews/list/${parkingId}`)
      ])
      .then(([detailRes, reviewRes]) => {
        if (detailRes.data.success) {
          this.currentParking = detailRes.data.parking || {};
          this.parkingImages = detailRes.data.images || [];
        }
        if (reviewRes.data.success) {
          this.parkingReviews = reviewRes.data.data || [];
        }
      })
      .catch(err => {
        this.$message.error('加载详情失败: ' + (err.response?.data?.message || err.message));
      })
      .finally(() => {
        this.detailLoading = false;
      });
    },
    
    // ✅ 新增：打开评价弹窗（替代原有路由跳转）
    addReview(parkingId) {
      this.reviewForm = {
        parkingId: parkingId,
        rating: 5,
        comment: '',
        experience: '',
        visitDate: new Date().toISOString().split('T')[0] // 默认今天
      };
      this.reviewDialogVisible = true;
    },
    
    // ✅ 新增：提交评价
    async submitReview() {
      this.$refs.reviewForm.validate(async (valid) => {
        if (!valid) return;
        
        this.loading = true;
        try {
          const userId = parseInt(sessionStorage.getItem('userId') || '0');
          if (!userId) {
            this.$message.error('请先登录');
            this.loading = false;
            return;
          }
          
          const reviewData = {
            parkingId: this.reviewForm.parkingId,
            userId: userId,
            rating: this.reviewForm.rating,
            comment: this.reviewForm.comment,
            experience: this.reviewForm.experience,
            visitDate: this.reviewForm.visitDate
          };
          
          const res = await this.$axios.post('/parkings/reviews/add', reviewData);
          
          if (res.data.success) {
            this.$message.success('评价提交成功！');
            this.reviewDialogVisible = false;
            
            // 如果详情弹窗打开，刷新评价列表
            if (this.detailDialogVisible) {
              this.refreshReviews(this.currentParking.parkingId);
            }
          } else {
            this.$message.error(res.data.message || '提交失败');
          }
        } catch (err) {
          console.error('提交评价失败:', err);
          this.$message.error('提交失败: ' + (err.response?.data?.message || err.message));
        } finally {
          this.loading = false;
        }
      });
    },
    
    // ✅ 新增：刷新评价列表
    async refreshReviews(parkingId) {
      try {
        const reviewRes = await this.$axios.get(`/parkings/reviews/list/${parkingId}`);
        if (reviewRes.data.success) {
          this.parkingReviews = reviewRes.data.data || [];
        }
      } catch (err) {
        console.error('刷新评价列表失败:', err);
      }
    },
    
    // ✅ 修复：使用正确的默认图片路径
    handleImageError(event) {
      event.target.src = 'http://localhost:10086/uploads/default-vehicle.jpg';
    },
    
    logout() {
      sessionStorage.clear();
      this.$message({ message: '已退出登录', type: 'success' });
      this.$router.replace('/login');
    },
    
    openUploadDialog() {
      this.uploadDialogVisible = true;
      this.resetUploadForm();
    },
    
    resetUploadForm() {
      this.uploadForm = {
        name: '',
        address: '',
        description: '',
        facilities: [],
        openingHours: '',
        feeInfo: ''
      };
      this.fileList = [];
      if (this.$refs.upload) {
        this.$refs.upload.clearFiles();
      }
    },
    
    handleDialogClose(done) {
      this.$confirm('确定要关闭弹窗吗？未保存的信息将丢失', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(() => {
        this.resetUploadForm();
        done();
      }).catch(() => {});
    },
    
    handleFileChange(file, fileList) {
      this.fileList = fileList;
    },
    
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;
      if (!isImage) {
        this.$message.error('只能上传图片文件');
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB');
      }
      return isImage && isLt2M;
    },
    
    handleExceed(files, fileList) {
      this.$message.warning(`最多只能上传 5 张图片，已选择 ${fileList.length} 张`);
    },
    
    async submitUpload() {
      this.$refs.uploadForm.validate(async (valid) => {
        if (!valid) return;
        
        this.loading = true;
        try {
          const parkingData = { 
            ...this.uploadForm, 
            facilities: JSON.stringify(this.uploadForm.facilities),
            userId: parseInt(sessionStorage.getItem('userId') || '0')
          };
          
          if (!parkingData.userId) {
            this.$message.error('请先登录');
            this.loading = false;
            return;
          }
          
          const res1 = await this.$axios.post('/parkings/upload', parkingData);
          
          if (!res1.data.success) {
            this.$message.error(res1.data.message || '提交失败');
            this.loading = false;
            return;
          }
          
          const parkingId = res1.data.parkingId;
          
          if (this.fileList.length > 0) {
            for (let file of this.fileList) {
              const formData = new FormData();
              formData.append('file', file.raw);
              formData.append('parkingId', parkingId);
              
              await this.$axios.post('/parkings/images/upload', formData, {
                headers: { 'Content-Type': 'multipart/form-data' }
              });
            }
          }
          
          this.$message.success('提交成功，等待管理员审核');
          this.uploadDialogVisible = false;
          this.resetUploadForm();
          this.searchParkings();
          
        } catch (err) {
          console.error('提交失败:', err);
          this.$message.error('提交失败: ' + (err.response?.data?.message || err.message));
        } finally {
          this.loading = false;
        }
      });
    },
    
    formatDate(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return date.toLocaleString('zh-CN');
    }
  }
};
</script>

<style scoped>
.search-section {
  margin-bottom: 20px;
}

.list-section {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.parking-card {
  border-radius: 8px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.parking-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.parking-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.parking-info {
  padding: 14px;
}

.parking-info h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.address {
  color: #666;
  font-size: 14px;
  margin: 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.facilities {
  margin: 8px 0;
  min-height: 25px;
}

.facilities .el-tag {
  margin-right: 5px;
  margin-bottom: 5px;
}

.hours, .fee {
  color: #999;
  font-size: 13px;
  margin: 4px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.upload-dialog ::v-deep .el-dialog__body {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px 40px;
}

.upload-dialog ::v-deep .el-upload-list--picture-card .el-upload-list__item {
  width: 100px;
  height: 100px;
}

.upload-dialog ::v-deep .el-upload--picture-card {
  width: 100px;
  height: 100px;
  line-height: 100px;
}

.detail-dialog ::v-deep .el-dialog__body {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px;
}

.detail-dialog ::v-deep .el-descriptions-item__label {
  font-weight: bold;
  text-align: right;
  width: 100px;
}

/* ✅ 新增：评价弹窗样式 */
.review-dialog ::v-deep .el-rate {
  font-size: 24px;
  margin-top: 8px;
}

.review-dialog ::v-deep .el-dialog__body {
  padding: 20px 40px;
}
</style>