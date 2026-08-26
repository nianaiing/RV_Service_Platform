<template>
  <div>
    <el-container>
      <!-- 顶部Header -->
      <el-header style="background-color: #409EFF; color: white; line-height: 60px; display: flex; justify-content: space-between; align-items: center; border-radius: 3px">
        <span style="font-size: 20px;">房车服务平台 - 车辆管理</span>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 10px; font-size: 16px;">{{ username || '游客' }}</span>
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
          <!-- 添加车辆按钮 -->
          <div class="action-bar">
            <el-button type="primary" icon="el-icon-plus" @click="showAddVehicleDialog">添加车辆</el-button>
          </div>

          <!-- 我的车辆列表 -->
          <div class="vehicle-list-section">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>我的车辆</span>
                  <el-input
                    v-model="searchText"
                    placeholder="搜索车辆"
                    prefix-icon="el-icon-search"
                    style="width: 200px"
                    clearable
                    @input="filterVehicles"
                  ></el-input>
                </div>
              </template>
              
              <!-- 加载状态 -->
              <div v-if="loading" style="text-align: center; padding: 40px;">
                <i class="el-icon-loading" style="font-size: 24px;"></i>
                <p>加载中...</p>
              </div>
              
              <!-- 车辆列表 -->
              <el-row :gutter="20" v-else-if="filteredVehicles && filteredVehicles.length > 0">
                <el-col 
                  :span="8" 
                  v-for="vehicle in filteredVehicles"
                  :key="vehicle.vehicleId" 
                  style="margin-bottom: 20px;"
                  :data-vehicle-id="vehicle.vehicleId">
                  
                  <el-card :body-style="{ padding: '0px' }" shadow="never">
                    <img :src="vehicle.primaryImage || '/default-vehicle.jpg'" class="vehicle-image" @error="handleImageError">
                    <div style="padding: 14px;" v-if="vehicle">
                      <div class="vehicle-info">
                        <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
                        <p class="vehicle-type">{{ getVehicleTypeText(vehicle.vehicleType) }}</p>
                        <p class="vehicle-price">¥{{ vehicle.dailyPrice }}/天</p>
                        <p class="vehicle-specs">
                          <el-tag size="mini">{{ getFuelTypeText(vehicle.fuelType) }}</el-tag>
                          <el-tag size="mini">{{ getTransmissionText(vehicle.transmission) }}</el-tag>
                          <el-tag size="mini" v-if="vehicle.vehicleSize">{{ vehicle.vehicleSize }}</el-tag>
                        </p>
                        <!-- ✅ 修复：使用正确方法显示状态 -->
                        <p class="vehicle-status">
                          <el-tag :type="getStatusTagType(vehicle.status)" size="small">
                            {{ getStatusText(vehicle.status) }}
                          </el-tag>
                        </p>
                      </div>
                      <div class="bottom clearfix">
                        <el-button size="small" @click.stop="editVehicle(vehicle.vehicleId)">编辑</el-button>
                        <el-button 
                          size="small" 
                          type="primary" 
                          @click.stop="uploadImages(vehicle.vehicleId)">
                          上传图片
                        </el-button>
                        <el-button 
                          size="small" 
                          type="danger" 
                          @click.stop="deleteVehicle(vehicle.vehicleId)">
                          删除
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
              
              <!-- 空状态 -->
              <el-empty v-else description="暂无车辆"></el-empty>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 添加车辆对话框 -->
    <el-dialog
      title="添加车辆"
      :visible.sync="addVehicleDialogVisible"
      width="600px"
      @close="resetVehicleForm"
      :close-on-click-modal="false">
      <el-form :model="vehicleForm" :rules="vehicleRules" ref="vehicleForm" label-width="120px">
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="vehicleForm.brand" placeholder="如：奔驰"></el-input>
        </el-form-item>
        
        <el-form-item label="型号" prop="model">
          <el-input v-model="vehicleForm.model" placeholder="如：斯宾特"></el-input>
        </el-form-item>
        
        <el-form-item label="车辆类型" prop="vehicleType">
          <el-select v-model="vehicleForm.vehicleType" placeholder="请选择" style="width: 100%">
            <el-option label="房车" value="motorhome"></el-option>
            <el-option label="拖挂房车" value="trailer"></el-option>
            <el-option label="露营车" value="campervan"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="车牌号" prop="licensePlate">
          <el-input v-model="vehicleForm.licensePlate" placeholder="如：京A12345"></el-input>
        </el-form-item>
        
        <el-form-item label="年份" prop="year">
          <el-date-picker
            v-model="vehicleForm.year"
            type="year"
            placeholder="选择年份"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
        
        <el-form-item label="车辆大小" prop="vehicleSize">
          <el-select v-model="vehicleForm.vehicleSize" placeholder="请选择" style="width: 100%">
            <el-option label="小型" value="小型"></el-option>
            <el-option label="中型" value="中型"></el-option>
            <el-option label="大型" value="大型"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="燃料类型" prop="fuelType">
          <el-select v-model="vehicleForm.fuelType" placeholder="请选择" style="width: 100%">
            <el-option label="汽油" value="gasoline"></el-option>
            <el-option label="柴油" value="diesel"></el-option>
            <el-option label="电动" value="electric"></el-option>
            <el-option label="混动" value="hybrid"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="变速箱" prop="transmission">
          <el-select v-model="vehicleForm.transmission" placeholder="请选择" style="width: 100%">
            <el-option label="手动" value="manual"></el-option>
            <el-option label="自动" value="automatic"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="日租金" prop="dailyPrice">
          <el-input-number
            v-model="vehicleForm.dailyPrice"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%">
          </el-input-number>
        </el-form-item>
        
        <el-form-item label="车辆地址" prop="address">
          <el-input
            v-model="vehicleForm.address"
            type="textarea"
            :rows="2"
            placeholder="请输入车辆停放地址">
          </el-input>
        </el-form-item>
        
        <el-form-item label="车辆描述" prop="description">
          <el-input
            v-model="vehicleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入车辆详细描述">
          </el-input>
        </el-form-item>
        
        <el-form-item label="特色设施">
          <el-checkbox-group v-model="vehicleForm.features">
            <el-checkbox label="空调">空调</el-checkbox>
            <el-checkbox label="厨房">厨房</el-checkbox>
            <el-checkbox label="卫生间">卫生间</el-checkbox>
            <el-checkbox label="电视">电视</el-checkbox>
            <el-checkbox label="冰箱">冰箱</el-checkbox>
            <el-checkbox label="热水器">热水器</el-checkbox>
            <el-checkbox label="太阳能板">太阳能板</el-checkbox>
            <el-checkbox label="GPS导航">GPS导航</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addVehicleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitVehicle" :loading="submitting">确认添加</el-button>
      </div>
    </el-dialog>

    <!-- 编辑车辆对话框 -->
    <el-dialog
      title="编辑车辆信息"
      :visible.sync="editVehicleDialogVisible"
      width="600px"
      @close="resetEditForm"
      :close-on-click-modal="false">
      <el-form :model="editForm" :rules="vehicleRules" ref="editForm" label-width="120px">
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="editForm.brand" placeholder="如：奔驰"></el-input>
        </el-form-item>
        
        <el-form-item label="型号" prop="model">
          <el-input v-model="editForm.model" placeholder="如：斯宾特"></el-input>
        </el-form-item>
        
        <el-form-item label="车辆类型" prop="vehicleType">
          <el-select v-model="editForm.vehicleType" placeholder="请选择" style="width: 100%">
            <el-option label="房车" value="motorhome"></el-option>
            <el-option label="拖挂房车" value="trailer"></el-option>
            <el-option label="露营车" value="campervan"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="车牌号" prop="licensePlate">
          <el-input v-model="editForm.licensePlate" placeholder="如：京A12345" disabled></el-input>
          <el-alert title="车牌号不可修改" type="info" :closable="false" show-icon style="margin-top: 8px;"></el-alert>
        </el-form-item>
        
        <el-form-item label="年份" prop="year">
          <el-date-picker
            v-model="editForm.year"
            type="year"
            placeholder="选择年份"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
        
        <el-form-item label="车辆大小" prop="vehicleSize">
          <el-select v-model="editForm.vehicleSize" placeholder="请选择" style="width: 100%">
            <el-option label="小型" value="小型"></el-option>
            <el-option label="中型" value="中型"></el-option>
            <el-option label="大型" value="大型"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="燃料类型" prop="fuelType">
          <el-select v-model="editForm.fuelType" placeholder="请选择" style="width: 100%">
            <el-option label="汽油" value="gasoline"></el-option>
            <el-option label="柴油" value="diesel"></el-option>
            <el-option label="电动" value="electric"></el-option>
            <el-option label="混动" value="hybrid"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="变速箱" prop="transmission">
          <el-select v-model="editForm.transmission" placeholder="请选择" style="width: 100%">
            <el-option label="手动" value="manual"></el-option>
            <el-option label="自动" value="automatic"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="日租金" prop="dailyPrice">
          <el-input-number
            v-model="editForm.dailyPrice"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%">
          </el-input-number>
        </el-form-item>
        
        <el-form-item label="车辆地址" prop="address">
          <el-input
            v-model="editForm.address"
            type="textarea"
            :rows="2"
            placeholder="请输入车辆停放地址">
          </el-input>
        </el-form-item>
        
        <el-form-item label="车辆描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入车辆详细描述">
          </el-input>
        </el-form-item>
        
        <el-form-item label="特色设施">
          <el-checkbox-group v-model="editForm.features">
            <el-checkbox label="空调">空调</el-checkbox>
            <el-checkbox label="厨房">厨房</el-checkbox>
            <el-checkbox label="卫生间">卫生间</el-checkbox>
            <el-checkbox label="电视">电视</el-checkbox>
            <el-checkbox label="冰箱">冰箱</el-checkbox>
            <el-checkbox label="热水器">热水器</el-checkbox>
            <el-checkbox label="太阳能板">太阳能板</el-checkbox>
            <el-checkbox label="GPS导航">GPS导航</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <!-- ✅ 状态栏禁用 -->
        <el-form-item label="车辆状态" prop="status">
          <el-select v-model="editForm.status" placeholder="请选择状态" style="width: 100%" disabled>
            <el-option label="可租" value="active"></el-option>
            <el-option label="不可租" value="inactive"></el-option>
            <el-option label="已下架" value="suspended"></el-option>
            <el-option label="未审核" value="pending"></el-option>
          </el-select>
          <el-alert 
    title="修改车辆信息后，状态将重置为“未审核”，需管理员重新审核" 
    type="warning" 
    :closable="false" 
    show-icon 
    style="margin-top: 8px;">
  </el-alert>
          <el-alert title="状态由管理员审核后自动更新" type="info" :closable="false" show-icon style="margin-top: 8px;"></el-alert>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="editVehicleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditVehicle" :loading="submitting">保存修改</el-button>
      </div>
    </el-dialog>

    <!-- 图片上传对话框 -->
    <el-dialog
      title="管理车辆图片"
      :visible.sync="imageDialogVisible"
      width="700px"
      @close="closeImageDialog"
      :close-on-click-modal="false">
      
      <!-- 上传区域 -->
      <div class="upload-container">
        <el-upload
          ref="imageUpload"
          class="upload-area"
          drag
          action="/api/owner/vehicles/images/upload"
          :data="{ vehicleId: currentVehicleId }"
          :headers="uploadHeaders"
          name="file"
          accept="image/*"
          :limit="10"
          :before-upload="beforeUpload"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :file-list="fileList"
          list-type="picture-card">
          <i class="el-icon-upload"></i>
          <div class="el-upload__tip" slot="tip">只能上传jpg/png文件，且不超过5MB</div>
        </el-upload>
      </div>

      <!-- 已上传图片列表 -->
      <div class="image-list" v-if="vehicleImages && vehicleImages.length > 0">
        <h4>已上传图片（共 {{ vehicleImages.length }} 张）</h4>
        <el-row :gutter="10">
          <el-col 
            :span="8" 
            v-for="image in vehicleImages" 
            :key="image.imageId"
            style="margin-bottom: 20px;">
            
            <el-card :body-style="{ padding: '0px' }" shadow="hover" 
              :class="{ 'primary-image-card': image.isPrimary }">
              
              <img :src="image.imageUrl + '?t=' + Date.now()" 
                class="preview-image" 
                @error="handleImageError">
              
              <div class="image-actions">
                <el-button 
                  size="mini" 
                  type="primary" 
                  @click="setPrimary(image.imageId)"
                  :disabled="image.isPrimary"
                  :loading="settingPrimary === image.imageId">
                  {{ image.isPrimary ? '主图' : '设为主图' }}
                </el-button>
                <el-button 
                  size="mini" 
                  type="danger" 
                  icon="el-icon-delete" 
                  @click="deleteImage(image.imageId)">
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <div v-else-if="vehicleImages && vehicleImages.length === 0">
        <p style="color: #999; text-align: center; padding:20px;">暂无图片，请上传</p>
      </div>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeImageDialog">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
const DEFAULT_IMAGE = 'http://localhost:10086/uploads/default-vehicle.jpg';
export default {
  name: "VehicleManage",
  data() {
    return {
      // ========== 用户与列表数据 ==========
      username: null,
      searchText: '',
      vehicleList: [],
      filteredVehicles: [],
      loading: false, // 新增加载状态
      
      // ========== 添加车辆对话框 ==========
      addVehicleDialogVisible: false,
      submitting: false,
      newlyAddedVehicleId: null,
      vehicleForm: {
        brand: '',
        model: '',
        vehicleType: '',
        licensePlate: '',
        year: null,
        vehicleSize: '',
        fuelType: '',
        transmission: '',
        dailyPrice: 0,
        address: '',
        description: '',
        features: []
      },
      vehicleRules: {
        brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }],
        model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
        vehicleType: [{ required: true, message: '请选择车辆类型', trigger: 'change' }],
        licensePlate: [
          { required: true, message: '请输入车牌号', trigger: 'blur' },
          { pattern: /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{4,5}[A-Z0-9挂学警港澳]$/, message: '车牌号格式不正确', trigger: 'blur' }
        ],
        dailyPrice: [
          { required: true, message: '请输入日租金', trigger: 'blur' },
          { type: 'number', min: 1, message: '日租金必须大于0', trigger: 'blur' }
        ],
        year: [{ required: true, message: '请选择年份', trigger: 'change' }],
        fuelType: [{ required: true, message: '请选择燃料类型', trigger: 'change' }],
        transmission: [{ required: true, message: '请选择变速箱类型', trigger: 'change' }]
      },
      
      // ========== 图片管理对话框 ==========
      imageDialogVisible: false,
      currentVehicleId: null,
      vehicleImages: [],
      fileList: [],
      uploadHeaders: {},
      settingPrimary: null,
      
      // ========== 编辑车辆对话框 ==========
      editVehicleDialogVisible: false,
      currentEditVehicle: null,
      editForm: {
        vehicleId: null,
        brand: '',
        model: '',
        vehicleType: '',
        licensePlate: '',
        year: null,
        vehicleSize: '',
        fuelType: '',
        transmission: '',
        dailyPrice: 0,
        address: '',
        description: '',
        features: [],
        status: 'active'
      }
    }
  },
  mounted() {
    this.username = sessionStorage.getItem('username');
    const token = sessionStorage.getItem('token');
    if (token) {
      this.uploadHeaders = { token: token };
    }
    const userId = sessionStorage.getItem('userId');
    if (!userId) {
      this.$message.error('用户未登录');
      this.$router.replace('/login');
      return;
    }
    this.loadVehicleList();
  },
  methods: {
    async loadVehicleList() {
      this.loading = true; // 显示加载状态
      try {
        const ownerId = sessionStorage.getItem('userId');
        if (!ownerId) {
          this.$message.error('用户未登录');
          this.$router.replace('/login');
          return;
        }
        
        // 加载车辆列表
        const response = await this.$axios.get(`/owner/vehicles/list?ownerId=${ownerId}`);
        console.log('📦 车辆列表数据:', response.data);
        
        this.vehicleList = response.data;
        this.filteredVehicles = response.data;
        
        // ✅ 并行加载所有车辆的图片（关键修复）
        const imagePromises = this.vehicleList.map(async (vehicle) => {
          try {
            if (!vehicle.vehicleId) {
              console.warn('车辆ID不存在:', vehicle);
              return;
            }
            
            const imageResponse = await this.$axios.get(
              `/owner/vehicles/images/list?vehicleId=${vehicle.vehicleId}`
            );
            
            if (imageResponse.data.success && imageResponse.data.data?.length > 0) {
              const images = imageResponse.data.data;
              const primaryImg = images.find(img => img.isPrimary) || images[0];
              this.$set(vehicle, 'primaryImage', primaryImg.imageUrl);
            } else {
              this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
            }
          } catch (imgError) {
            console.error(`加载车辆 ${vehicle.vehicleId} 图片失败:`, imgError);
            this.$set(vehicle, 'primaryImage', DEFAULT_IMAGE);
          }
        });
        
        // 等待所有图片加载完成
        await Promise.allSettled(imagePromises);
        
      } catch (error) {
        console.error('加载车辆列表失败:', error);
        this.$message.error('加载车辆列表失败');
      } finally {
        this.loading = false; // 隐藏加载状态
      }
    },
    
    filterVehicles() {
      if (!this.searchText) {
        this.filteredVehicles = this.vehicleList;
      } else {
        const keyword = this.searchText.toLowerCase();
        this.filteredVehicles = this.vehicleList.filter(v => 
          v.brand.toLowerCase().includes(keyword) || 
          v.model.toLowerCase().includes(keyword) ||
          v.licensePlate.toLowerCase().includes(keyword)
        );
      }
    },
    
    showAddVehicleDialog() {
      this.addVehicleDialogVisible = true;
      this.resetVehicleForm();
    },
    
    resetVehicleForm() {
      this.vehicleForm = {
        brand: '',
        model: '',
        vehicleType: '',
        licensePlate: '',
        year: null,
        vehicleSize: '',
        fuelType: '',
        transmission: '',
        dailyPrice: 0,
        address: '',
        description: '',
        features: []
      };
      if (this.$refs.vehicleForm) {
        this.$refs.vehicleForm.resetFields();
      }
    },
    
    async submitVehicle() {
      this.$refs.vehicleForm.validate(async (valid) => {
        if (!valid) return;
        const ownerIdStr = sessionStorage.getItem('userId');
        if (!ownerIdStr || ownerIdStr === 'null' || ownerIdStr === 'undefined') {
          this.$message.error('用户未登录或登录信息已过期，请重新登录');
          this.$router.push('/login');
          return;
        }
        const ownerId = parseInt(sessionStorage.getItem('userId'), 10);
        if (isNaN(ownerId) || ownerId <= 0) {
          this.$message.error(`用户ID格式无效: ${ownerIdStr}`);
          return;
        }
        try {
          this.submitting = true;
          const submitData = {
            ...this.vehicleForm,
            ownerId: ownerId,
            year: this.vehicleForm.year ? new Date(this.vehicleForm.year).getFullYear() : null,
            features: JSON.stringify(this.vehicleForm.features),
            status: 'pending' // ✅ 默认状态改为未审核
          };
          const response = await this.$axios.post('/owner/vehicles/add', submitData);
          if (response.data.success === true) {
            this.$message.success('车辆添加成功，等待管理员审核！');
            this.addVehicleDialogVisible = false;
            this.newlyAddedVehicleId = response.data.vehicleId;
            await this.loadVehicleList();
          } else {
            this.$message.error(response.data.message || '添加失败');
          }
        } catch (error) {
          console.error('添加车辆失败:', error);
          this.$message.error(error.response?.data?.message || '添加车辆失败');
        } finally {
          this.submitting = false;
        }
      });
    },
    
    getVehicleTypeText(type) {
      const typeMap = {
        'motorhome': '房车',
        'trailer': '拖挂房车',
        'campervan': '露营车'
      };
      return typeMap[type] || type;
    },
    
    getFuelTypeText(type) {
      const typeMap = {
        'gasoline': '汽油',
        'diesel': '柴油',
        'electric': '电动',
        'hybrid': '混动'
      };
      return typeMap[type] || type;
    },
    
    getTransmissionText(type) {
      const typeMap = {
        'manual': '手动',
        'automatic': '自动'
      };
      return typeMap[type] || type;
    },
    
    getStatusText(status) {
      const statusMap = {
        'active': '可租',
        'inactive': '不可租',
        'suspended': '已下架',
        'pending': '未审核'
      };
      return statusMap[status] || '未知';
    },
    
    // ✅ 修复：添加缺失的方法
    getStatusTagType(status) {
      const typeMap = {
        'pending': 'warning',
        'active': 'success',
        'inactive': 'info',
        'suspended': 'danger'
      };
      return typeMap[status] || 'info';
    },
    
    // ✅ 修复：点击编辑按钮
    async editVehicle(vehicleId) {
      console.log('📝 点击编辑，vehicleId:', vehicleId);
      try {
        this.addVehicleDialogVisible = false;
        this.imageDialogVisible = false;
        
        const response = await this.$axios.get(`/owner/vehicles/findById/${vehicleId}`);
        if (response.data) {
          const vehicle = response.data;
          this.editForm = {
            vehicleId: vehicle.vehicleId || vehicle.vehicle_id,
            brand: vehicle.brand,
            model: vehicle.model,
            vehicleType: vehicle.vehicleType || vehicle.vehicle_type,
            licensePlate: vehicle.licensePlate || vehicle.license_plate,
            year: vehicle.year ? new Date(vehicle.year.toString()) : null,
            vehicleSize: vehicle.vehicleSize || vehicle.vehicle_size,
            fuelType: vehicle.fuelType || vehicle.fuel_type,
            transmission: vehicle.transmission,
            dailyPrice: vehicle.dailyPrice || vehicle.daily_price,
            address: vehicle.address,
            description: vehicle.desciption || vehicle.description,
            features: vehicle.features ? JSON.parse(vehicle.features) : [],
            status: vehicle.status || 'pending'
          };
          this.$nextTick(() => {
            this.editVehicleDialogVisible = true;
          });
        } else {
          this.$message.error('获取车辆信息失败');
        }
      } catch (error) {
        console.error('加载车辆信息失败:', error);
        this.$message.error('加载车辆信息失败');
      }
    },
    
    // ✅ 提交编辑表单
    async submitEditVehicle() {
      this.$refs.editForm.validate(async (valid) => {
        if (!valid) return;
        
        const loading = this.$loading({
          lock: true,
          text: '正在保存修改...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        
        try {
          this.submitting = true;
          const submitData = {
            ...this.editForm,
            year: this.editForm.year ? new Date(this.editForm.year).getFullYear() : null,
            features: JSON.stringify(this.editForm.features),
            status: 'pending'
          };
          const response = await this.$axios.post('/owner/vehicles/update', submitData);
          if (response.data) {
            this.$message.success('车辆信息修改成功！');
            this.editVehicleDialogVisible = false;
            await this.loadVehicleList();
          } else {
            this.$message.error(response.data.message || '修改失败');
          }
        } catch (error) {
          console.error('修改车辆失败:', error);
          this.$message.error(error.response?.data?.message || '修改失败');
        } finally {
          this.submitting = false;
          loading.close();
        }
      });
    },
    
    // ✅ 重置编辑表单
    resetEditForm() {
      this.editForm = {
        vehicleId: null,
        brand: '',
        model: '',
        vehicleType: '',
        licensePlate: '',
        year: null,
        vehicleSize: '',
        fuelType: '',
        transmission: '',
        dailyPrice: 0,
        address: '',
        description: '',
        features: [],
        status: 'active'
      };
      if (this.$refs.editForm) {
        this.$refs.editForm.resetFields();
      }
    },
    
    uploadImages(vehicleId) {
      this.addVehicleDialogVisible = false;
      this.editVehicleDialogVisible = false;
      this.currentVehicleId = vehicleId;
      this.imageDialogVisible = true;
      this.loadVehicleImages();
    },
    
    async loadVehicleImages() {
      if (!this.currentVehicleId) return;
      try {
        const timestamp = Date.now();
        const response = await this.$axios.get(
          `/owner/vehicles/images/list?vehicleId=${this.currentVehicleId}&_t=${timestamp}`
        );
        if (response.data.success) {
          this.vehicleImages = JSON.parse(JSON.stringify(response.data.data));
        } else {
          this.$message.error(response.data.message || '加载图片失败');
        }
      } catch (error) {
        console.error('加载车辆图片失败:', error);
        this.$message.error('加载图片失败');
      }
    },
    
    // 在 methods 中找到 setPrimary 方法并修改
async setPrimary(imageId) {
  const loading = this.$loading({
    lock: true,
    text: '正在设置主图...',
    spinner: 'el-icon-loading',
    background: 'rgba(0, 0, 0, 0.7)'
  });
  try {
    const response = await this.$axios.post('/owner/vehicles/images/set-primary', {
      imageId: imageId,
      vehicleId: this.currentVehicleId
    });
    
    if (response.data.success) {
      this.$message.success('设置主图成功');
      
      // ✅ 关键修复1：刷新图片列表
      await this.loadVehicleImages();
      
      // ✅ 关键修复2：同步更新车辆列表中的主图数据
      const updatedVehicle = this.vehicleList.find(v => v.vehicleId === this.currentVehicleId);
      if (updatedVehicle) {
        // 获取最新的主图
        const images = await this.$axios.get(`/owner/vehicles/images/list?vehicleId=${this.currentVehicleId}`);
        if (images.data.success && images.data.data.length > 0) {
          const primaryImg = images.data.data.find(img => img.isPrimary);
          if (primaryImg) {
            // 使用 $set 确保响应式更新
            this.$set(updatedVehicle, 'primaryImage', primaryImg.imageUrl + '?t=' + Date.now());
          }
        }
      }
      
      // ✅ 关键修复3：添加延迟确保数据同步
      setTimeout(() => {
        this.loadVehicleList(); // 刷新整个车辆列表
      }, 500);
    } else {
      this.$message.error(response.data.message || '设置主图失败');
    }
  } catch (error) {
    console.error('设置主图失败:', error);
    this.$message.error('设置主图失败');
  } finally {
    loading.close();
  }
},
    
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt5M = file.size / 1024 / 1024 < 5;
      if (!isImage) {
        this.$message.error('只能上传图片文件!');
      }
      if (!isLt5M) {
        this.$message.error('图片大小不能超过 5MB!');
      }
      return isImage && isLt5M;
    },
    
    handleUploadSuccess(response, file, fileList) {
      if (response && response.success === true) {
        this.$message.success('上传成功');
        this.$nextTick(() => {
          this.loadVehicleImages();
        });
      } else {
        this.$message.error(response?.message || '上传失败');
      }
    },
    
    handleUploadError(err, file, fileList) {
      console.error('上传失败:', err);
      this.$message.error('上传失败: ' + (err.message || '未知错误'));
    },
    
    async deleteImage(imageId) {
      try {
        await this.$confirm('确认删除该图片？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        const response = await this.$axios.delete(`/owner/vehicles/images/${imageId}`);
        if (response.data.success) {
          this.$message.success('删除成功');
          this.loadVehicleImages();
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    
    closeImageDialog() {
      this.imageDialogVisible = false;
      this.currentVehicleId = null;
      this.vehicleImages = [];
      this.fileList = [];
    },
    
    async deleteVehicle(vehicleId) {
      try {
        await this.$confirm('确认删除该车辆？相关数据将被清除', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        await this.$axios.delete(`/owner/vehicles/${vehicleId}`);
        this.$message.success('删除成功');
        await this.loadVehicleList();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除车辆失败:', error);
          this.$message.error('删除失败');
        }
      }
    },
    
    handleImageError(event) {
      event.target.src = DEFAULT_IMAGE;
      event.target.alt = '';
      event.target.role = 'presentation';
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
.action-bar {
  margin-bottom: 20px;
  text-align: right;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vehicle-image {
  width: 100%;
  height: 150px;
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
  margin: 8px 0;
}

.vehicle-specs {
  margin: 8px 0;
}

.vehicle-specs .el-tag {
  margin-right: 8px;
  margin-bottom: 5px;
}

.vehicle-status {
  margin: 8px 0;
}

.bottom {
  margin-top: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.newly-added-highlight {
  animation: highlight 3s ease-in-out;
}

@keyframes highlight {
  0% {
    box-shadow: 0 0 0 3px #67C23A;
    transform: scale(1.02);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(103, 194, 58, 0.5);
    transform: scale(1.02);
  }
  100% {
    box-shadow: none;
    transform: scale(1);
  }
}

.upload-area {
  margin-bottom: 20px;
}

.preview-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  display: block;
}

.image-actions {
  padding: 10px;
  text-align: center;
  display: flex;
  justify-content: space-around;
}

.image-list h4 {
  margin: 0 0 15px 0;
  color: #333;
}

.primary-image-card {
  border: 2px solid #67C23A;
  transition: all 0.3s ease;
}

.el-upload__tip{
  padding-left: 80px;
  padding-top: 50px;
}

.upload-container{
  padding-left: 150px;
}
</style>