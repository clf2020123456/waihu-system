<template>
  <view class="container">
    <view class="header">
      <text class="title">任务详情</text>
      <button class="auto-call-btn" :class="isAutoCalling ? 'calling' : ''" @click="toggleAutoCall">
        {{ isAutoCalling ? '停止拨号' : '一键拨号' }}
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
  </view>
</template>

<script>
  import { getTaskDetail, getTaskCustomerList } from '@/api/task.js';
  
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
        callTimer: null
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
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.2);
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