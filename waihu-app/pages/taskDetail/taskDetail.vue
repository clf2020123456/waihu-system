<template>
  <view class="container">
    <view class="header">
      <button class="auto-call-btn" :class="isAutoCalling ? 'calling' : ''" @click="toggleAutoCall">
        {{ isAutoCalling ? '停止拨号' : '一键拨号' }}
      </button>
      <button class="sms-btn" @click="showSmsDialog">
        批量短信
      </button>
    </view>
    
    <!-- 客户列表 -->
    <view class="customer-list">
      <view class="list-header">
        <text class="list-title">客户列表</text>
        <text class="list-count">(共{{ customerList.length }}个)</text>
      </view>
      
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
      
      <view v-else-if="customerList.length === 0" class="empty">
        <text class="empty-icon">👥</text>
        <text class="empty-text">暂无客户</text>
      </view>
      
      <view v-else class="customer-items">
        <view v-for="(item, index) in customerList" :key="item.id || index" class="customer-item">
          <view class="customer-main">
            <view class="customer-info">
              <text class="customer-name">{{ item.customerName || '未命名' }}</text>
              <text class="customer-phone">{{ item.phone || '未设置' }}</text>
              <text class="customer-tags">标签：{{ item.tags || '无' }}</text>
              <text class="customer-amount">消费金额：{{ item.consumptionAmount || 0 }}元</text>
            </view>
            <view class="customer-status" :class="getRelationStatusClass(item.status)">
              <text>{{ getRelationStatusText(item.status) }}</text>
            </view>
          </view>
          <text class="customer-type">类型：{{ item.type === '1' ? '电话' : '短信' }}</text>
        </view>
      </view>
    </view>
    
    <!-- 批量短信编辑弹窗 -->
    <view v-if="smsDialogVisible" class="sms-popup-overlay">
      <view class="sms-popup-content">
        <view class="sms-dialog">
          <view class="sms-title">批量发送短信</view>
          <view class="task-info-brief">
            <text class="info-text">发送数量：{{ currentTask?.customerCount || 0 }}条</text>
          </view>
          <view class="sms-input-container">
            <textarea
              class="sms-input"
              v-model="smsContent"
              placeholder="请输入短信内容..."
              placeholder-style="color: #8e8e93;"
              :maxlength="maxSmsLength"
              show-confirm-bar="false"
            ></textarea>
            <view class="char-count">{{ smsContent.length }}/{{ maxSmsLength }}</view>
          </view>
          <view class="dialog-buttons">
            <view class="dialog-btn cancel-btn" @click="smsDialogVisible = false">取消</view>
            <view class="dialog-btn confirm-btn" @click="sendBatchSms">发送</view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
  import { getTaskDetail, getTaskCustomerList } from '@/api/task.js';
import { post } from '@/utils/request.js';
  
  export default {
    data() {
      return {
        taskId: '',
        customerList: [],
        loading: false,
        
        // 一键拨号相关状态
        isAutoCalling: false,
        currentCallIndex: -1,
        isInCall: false,
        callTimer: null,
        
        // 批量短信相关状态
        smsDialogVisible: false,
        smsContent: '',
        maxSmsLength: 70,
        currentTask: null
      }
  
  /* 批量短信弹窗样式 */
  .sms-popup-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 999;
  }
  
  .sms-popup-content {
    width: 90%;
    max-width: 600rpx;
    background-color: #ffffff;
    border-radius: 24rpx;
    overflow: hidden;
    box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.2);
  }
  
  .sms-dialog {
    padding: 32rpx;
  }
  
  .sms-title {
    font-size: 36rpx;
    font-weight: 700;
    color: #2c3e50;
    text-align: center;
    margin-bottom: 24rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .task-info-brief {
    background: rgba(102, 126, 234, 0.05);
    padding: 16rpx;
    border-radius: 16rpx;
    margin-bottom: 24rpx;
  }
  
  .info-text {
    font-size: 26rpx;
    color: #7f8c8d;
    display: block;
    text-align: center;
  }
  
  .sms-input-container {
    position: relative;
    margin-bottom: 32rpx;
  }
  
  .sms-input {
    width: 100%;
    height: 300rpx;
    padding: 20rpx;
    border: 2rpx solid rgba(102, 126, 234, 0.2);
    border-radius: 16rpx;
    font-size: 28rpx;
    color: #2c3e50;
    background-color: rgba(255, 255, 255, 0.8);
    resize: none;
    box-sizing: border-box;
  }
  
  .char-count {
    position: absolute;
    right: 20rpx;
    bottom: 10rpx;
    font-size: 22rpx;
    color: #7f8c8d;
    background-color: rgba(255, 255, 255, 0.8);
    padding: 4rpx 12rpx;
    border-radius: 12rpx;
  }
  
  .dialog-buttons {
    display: flex;
    justify-content: space-between;
  }
  
  .dialog-btn {
    flex: 1;
    padding: 20rpx;
    font-size: 28rpx;
    font-weight: 600;
    text-align: center;
    border-radius: 16rpx;
    transition: all 0.3s ease;
    margin: 0 8rpx;
  }
  
  .cancel-btn {
    background-color: #ecf0f1;
    color: #7f8c8d;
  }
  
  .cancel-btn:active {
    background-color: #bdc3c7;
  }
  
  .confirm-btn {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    color: #ffffff;
  }
  
  .confirm-btn:active {
    opacity: 0.9;
  }
    },
    onHide() {
      // 页面隐藏时停止自动拨号
      this.stopAutoCall();
    },
    onUnload() {
      // 页面卸载时清理定时器和状态
      this.stopAutoCall();
    },
    onLoad(options) {
      // 获取传入的taskId
      this.taskId = options.taskId || '';
      const autoCall = options.autoCall === 'true';
      
      if (this.taskId) {
        // 保存原始方法实现但添加Promise支持
        const originalLoadMethod = async () => {
          this.loading = true;
          try {
            const response = await getTaskCustomerList(this.taskId);
            this.customerList = response.rows || [];
            return this.customerList;
          } catch (error) {
            console.error('加载客户列表失败:', error);
            uni.showToast({
              title: error.message || '加载失败',
              icon: 'none'
            });
            throw error;
          } finally {
            this.loading = false;
          }
        };
        
        originalLoadMethod().then(() => {
          // 加载完客户列表后，如果需要自动拨号，则启动一键拨号
          if (autoCall) {
            this.startAutoCall();
          }
        });
      }
    },
    methods: {
      // 加载客户列表
      async loadCustomerList() {
        this.loading = true;
        try {
          const response = await getTaskCustomerList(this.taskId);
          this.customerList = response.rows || [];
        } catch (error) {
          console.error('加载客户列表失败:', error);
          uni.showToast({
            title: error.message || '加载失败',
            icon: 'none'
          });
        } finally {
          this.loading = false;
        }
      },
      
      // 切换自动拨号状态
      toggleAutoCall() {
        if (this.isAutoCalling) {
          this.stopAutoCall();
        } else {
          this.startAutoCall();
        }
      },
      
      // 开始自动拨号
      startAutoCall() {
        if (this.customerList.length === 0) {
          uni.showToast({
            title: '暂无客户号码',
            icon: 'none'
          });
          return;
        }
        
        this.isAutoCalling = true;
        this.currentCallIndex = -1;
        this.isInCall = false;
        
        uni.showToast({
          title: '开始自动拨号',
          icon: 'success'
        });
        
        // 立即拨打第一个号码
        this.dialNextNumber();
      },
      
      // 停止自动拨号
      stopAutoCall() {
        this.isAutoCalling = false;
        this.currentCallIndex = -1;
        this.isInCall = false;
        
        // 清除定时器
        if (this.callTimer) {
          clearInterval(this.callTimer);
          this.callTimer = null;
        }
        
        uni.showToast({
          title: '已停止自动拨号',
          icon: 'success'
        });
      },
      
      // 拨打下一个号码
      dialNextNumber() {
        if (!this.isAutoCalling) return;
        
        // 查找下一个待拨打的号码
        let nextIndex = this.currentCallIndex + 1;
        
        if (nextIndex >= this.customerList.length) {
          // 已拨打完所有号码
          this.stopAutoCall();
          uni.showModal({
            title: '提示',
            content: '已完成所有号码的拨打',
            showCancel: false
          });
          return;
        }
        
        this.currentCallIndex = nextIndex;
        const customer = this.customerList[nextIndex];
        
        // 拨打电话
        this.makePhoneCall(customer.phone);
      },
      
      // 拨打电话
      makePhoneCall(phoneNumber) {
        if (!phoneNumber) {
          console.error('无效的电话号码');
          // 继续拨打下一个
          setTimeout(() => this.dialNextNumber(), 1000);
          return;
        }
        
        this.isInCall = true;
        
        // 使用uni.makePhoneCall拨打电话
        uni.makePhoneCall({
          phoneNumber: phoneNumber,
          success: () => {
            console.log('拨打电话成功', phoneNumber);
            // 通话开始
            this.startCheckingCallStatus();
          },
          fail: (err) => {
            console.error('拨打电话失败', err);
            this.isInCall = false;
            
            // 如果是用户取消，继续拨打下一个
            if (err.errMsg.includes('cancel')) {
              setTimeout(() => this.dialNextNumber(), 1000);
            }
          }
        });
      },
      
      // 开始检查通话状态（模拟）
      startCheckingCallStatus() {
        // 在实际应用中，这里需要监听系统通话状态
        // 这里使用定时器模拟通话结束检测
        if (this.callTimer) {
          clearInterval(this.callTimer);
        }
        
        // 每3秒检查一次通话状态
        this.callTimer = setInterval(() => {
          this.checkCallStatus();
        }, 3000);
      },
      
      // 检查通话状态（模拟）
      checkCallStatus() {
        // 注意：这里是模拟通话状态检测
        // 在实际项目中，应该使用原生API获取真实的通话状态
        
        // 假设通话时长不超过60秒
        const randomDuration = Math.random() * 60 + 10; // 10-70秒的随机通话时长
        
        if (this.isInCall) {
          // 模拟通话结束
          setTimeout(() => {
            this.isInCall = false;
            
            if (this.callTimer) {
              clearInterval(this.callTimer);
              this.callTimer = null;
            }
            
            // 通话结束后，等待3秒再拨打下一个
            setTimeout(() => this.dialNextNumber(), 3000);
          }, randomDuration * 1000);
        }
      },
      
      // 获取关联状态样式
      getRelationStatusClass(status) {
        const statusMap = {
          '0': 'status-pending',
          '1': 'status-processing',
          '2': 'status-success',
          '3': 'status-failed'
        };
        return statusMap[status] || 'status-pending';
      },
      
      // 获取关联状态文本
      getRelationStatusText(status) {
        const statusMap = {
          '0': '待处理',
          '1': '处理中',
          '2': '成功',
          '3': '失败'
        };
        return statusMap[status] || '未知';
      },
      
      // 显示短信编辑弹窗
      showSmsDialog() {
        this.currentTask = {
          id: this.taskId,
          customerCount: this.customerList.length
        };
        this.smsContent = '';
        this.smsDialogVisible = true;
      },
      
      // 发送批量短信
      async sendBatchSms() {
        if (!this.currentTask) {
          uni.showToast({
            title: '任务信息错误',
            icon: 'none'
          });
          this.smsDialogVisible = false;
          return;
        }
        
        if (!this.smsContent.trim()) {
          uni.showToast({
            title: '短信内容不能为空',
            icon: 'none'
          });
          return;
        }
        
        if (this.smsContent.length > this.maxSmsLength) {
          uni.showToast({
            title: `短信内容不能超过${this.maxSmsLength}个字符`,
            icon: 'none'
          });
          return;
        }
        
        try {
          // 显示加载提示
          uni.showLoading({
            title: '发送中...'
          });
          
          // 调用后端API发送批量短信
          const response = await post('/system/sms/sendBatch', {
            taskId: this.currentTask.id,
            content: this.smsContent
          });
          
          if (response.code === 200) {
            uni.showToast({
              title: '发送成功',
              icon: 'success'
            });
            this.smsDialogVisible = false;
          } else {
            uni.showToast({
              title: response.msg || '发送失败',
              icon: 'none'
            });
          }
        } catch (error) {
          console.error('发送短信失败:', error);
          uni.showToast({
            title: error.message || '发送失败',
            icon: 'none'
          });
        } finally {
          uni.hideLoading();
        }
      },
       

    }
  }
</script>

<style>
  .container {
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    min-height: 100vh;
    padding-bottom: 30rpx;
  }
  
  /* 头部 */
  .header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 40rpx 32rpx;
    border-bottom: none;
    position: sticky;
    top: 0;
    z-index: 100;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.2);
  }
  
  .sms-btn {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    color: #ffffff;
    padding: 16rpx 28rpx;
    border-radius: 20rpx;
    font-size: 26rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(79, 172, 254, 0.3);
    transition: all 0.3s ease;
    margin-right: 16rpx;
    position: relative;
    overflow: hidden;
  }
  
  .sms-btn::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: left 0.5s;
  }
  
  .sms-btn:active::before {
    left: 100%;
  }
  
  .sms-btn:active {
    transform: scale(0.95);
  }
  
  .title {
    font-size: 36rpx;
    font-weight: 700;
    color: #ffffff;
    text-shadow: 0 1rpx 2rpx rgba(0, 0, 0, 0.1);
  }
  
  .auto-call-btn {
    background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
    color: #ffffff;
    padding: 16rpx 28rpx;
    border-radius: 20rpx;
    font-size: 26rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(255, 107, 107, 0.3);
    transition: all 0.3s ease;
    position: relative;
    overflow: hidden;
  }
  
  .auto-call-btn::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: left 0.5s;
  }
  
  .auto-call-btn:active::before {
    left: 100%;
  }
  
  .auto-call-btn.calling {
    background: linear-gradient(135deg, #ff4757 0%, #c44569 100%);
    box-shadow: 0 8rpx 24rpx rgba(255, 71, 87, 0.4);
    animation: pulse 2s infinite;
  }
  
  @keyframes pulse {
    0% { transform: scale(1); }
    50% { transform: scale(1.05); }
    100% { transform: scale(1); }
  }
  
  .auto-call-btn:active {
    transform: scale(0.95);
  }
  
  /* 客户列表 */
  .customer-list {
    background: rgba(255, 255, 255, 0.95);
    margin: 24rpx 24rpx 0;
    border-radius: 24rpx;
    overflow: hidden;
    box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
    backdrop-filter: blur(10rpx);
    border: 1rpx solid rgba(255, 255, 255, 0.2);
  }
  
  .list-header {
    display: flex;
    align-items: center;
    padding: 30rpx 32rpx 24rpx;
    border-bottom: 2rpx solid rgba(102, 126, 234, 0.1);
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  }
  
  .list-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #2c3e50;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .list-count {
    font-size: 24rpx;
    color: #7f8c8d;
    margin-left: 12rpx;
    background: rgba(102, 126, 234, 0.1);
    padding: 6rpx 12rpx;
    border-radius: 16rpx;
    font-weight: 500;
  }
  
  /* 加载状态 */
  .loading {
    padding: 80rpx 40rpx;
    text-align: center;
  }
  
  .loading text {
    font-size: 32rpx;
    color: #7f8c8d;
    font-weight: 500;
  }
  
  /* 空状态 */
  .empty {
    padding: 120rpx 40rpx;
    text-align: center;
  }
  
  .empty-icon {
    font-size: 120rpx;
    display: block;
    margin-bottom: 32rpx;
    opacity: 0.7;
    filter: grayscale(0.3);
  }
  
  .empty-text {
    font-size: 36rpx;
    color: #7f8c8d;
    font-weight: 600;
  }
  
  /* 客户项 */
  .customer-items {
    padding: 0 32rpx 32rpx;
  }
  
  .customer-item {
    padding: 28rpx 0;
    border-bottom: 2rpx solid rgba(102, 126, 234, 0.08);
    transition: all 0.3s ease;
    position: relative;
  }
  
  .customer-item:hover {
    background: rgba(102, 126, 234, 0.02);
    transform: translateY(-2rpx);
  }
  
  .customer-item:last-child {
    border-bottom: none;
  }
  
  .customer-main {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16rpx;
  }
  
  .customer-info {
    flex: 1;
    margin-right: 16rpx;
  }
  
  .customer-name {
    font-size: 32rpx;
    font-weight: 700;
    color: #2c3e50;
    display: block;
    margin-bottom: 8rpx;
    line-height: 1.2;
  }
  
  .customer-phone {
    font-size: 28rpx;
    color: #34495e;
    display: block;
    margin-bottom: 8rpx;
    font-weight: 500;
    background: rgba(52, 152, 219, 0.1);
    padding: 6rpx 12rpx;
    border-radius: 16rpx;
    display: inline-block;
  }
  
  .customer-tags {
    font-size: 26rpx;
    color: #7f8c8d;
    display: block;
    margin-bottom: 8rpx;
    font-weight: 500;
  }
  
  .customer-amount {
    font-size: 28rpx;
    color: #e74c3c;
    display: block;
    font-weight: 700;
    background: rgba(231, 76, 60, 0.1);
    padding: 6rpx 12rpx;
    border-radius: 16rpx;
    display: inline-block;
  }
  
  .customer-status {
    padding: 10rpx 16rpx;
    border-radius: 16rpx;
    font-size: 24rpx;
    font-weight: 600;
    text-align: center;
    min-width: 100rpx;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
    transition: all 0.3s ease;
  }
  
  .customer-type {
    font-size: 24rpx;
    color: #7f8c8d;
    font-weight: 500;
    background: rgba(127, 140, 141, 0.1);
    padding: 4rpx 10rpx;
    border-radius: 12rpx;
    display: inline-block;
  }
  
  /* 状态颜色 */
  .status-pending {
    background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(243, 156, 18, 0.3);
  }
  
  .status-running {
    background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
  }
  
  .status-processing {
    background: linear-gradient(135deg, #9b59b6 0%, #8e44ad 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(155, 89, 182, 0.3);
  }
  
  .status-completed {
    background: linear-gradient(135deg, #27ae60 0%, #229954 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(39, 174, 96, 0.3);
  }
  
  .status-success {
    background: linear-gradient(135deg, #27ae60 0%, #229954 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(39, 174, 96, 0.3);
  }
  
  .status-failed {
    background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(231, 76, 60, 0.3);
  }
  
  .status-cancelled {
    background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
    color: #ffffff;
    box-shadow: 0 4rpx 12rpx rgba(149, 165, 166, 0.3);
  }
  
  /* 响应式优化 */
  @media screen and (max-width: 750rpx) {
    .header {
      padding: 40rpx 32rpx;
    }
    
    .title {
      font-size: 36rpx;
    }
    
    .auto-call-btn {
      padding: 16rpx 28rpx;
      font-size: 26rpx;
    }
    
    .customer-list {
      margin: 32rpx 24rpx 0;
    }
    
    .list-header {
      padding: 32rpx 32rpx 24rpx;
    }
    
    .customer-items {
      padding: 0 32rpx 32rpx;
    }
  }
</style>