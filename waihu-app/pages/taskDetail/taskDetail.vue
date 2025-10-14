<template>
  <view class="container">
    <!-- 头部 -->
    <!-- <view class="header">
      <button class="sms-btn" @click="showSmsDialog">
        批量短信
      </button>
      <button class="auto-call-btn" :class="{ calling: isAutoCalling }" @click="toggleAutoCall">
        {{ isAutoCalling ? '停止自动拨号' : '一键拨号' }}
      </button>
    </view> -->

    <!-- 客户列表 -->
    <view class="customer-list">
      <view class="list-header">
        <view class="header-top">
          <text class="list-title">任务客户</text>
          <text class="list-count">共 {{ total }} 位 · 当前页 {{ customerList.length }} 位</text>
        </view>
        
        <!-- 拨号进度 -->
        <view class="call-progress">
          <view class="progress-info">
            <text class="progress-label">拨号进度</text>
            <text class="progress-stats">{{ totalDialedCount }}/{{ total }} ({{ progressPercentage }}%)</text>
          </view>
          <view class="progress-bar-container">
            <view class="progress-bar" :style="{ width: progressPercentage + '%' }"></view>
          </view>
        </view>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>

      <!-- 空状态 -->
      <view v-else-if="customerList.length === 0" class="empty">
        <text class="empty-icon">📞</text>
        <text class="empty-text">暂无客户数据</text>
      </view>

      <!-- 客户列表 -->
      <view v-else class="customer-items">
        <view class="customer-item" v-for="(customer, index) in customerList" :key="customer.id">
          <view class="customer-main">
            <view class="customer-info">
              <text class="customer-name">{{ customer.customerName }}</text>
              <text class="customer-phone">{{ customer.phone }}</text>
              <text class="customer-tags">{{ customer.tags || '无标签' }}</text>
              <text class="customer-remark" v-if="customer.customerRemark">备注：{{ customer.customerRemark }}</text>
              <text class="customer-amount">消费金额：${{ customer.consumptionAmount || '0' }}</text>
            </view>
            <view class="customer-actions">
              <!-- <view class="customer-status" :class="getRelationStatusClass(customer.status)">
                {{ customer.tags || '无标签' }}
              </view> -->
              <button class="call-btn" @click.stop="callCustomer(customer)">
                拨打
              </button>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 分页控件 -->
      <view v-if="total > 0" class="pagination">
        <view class="pagination-info">
          <text class="page-stats">共 {{ total }} 条 · 第 {{ pageNum }}/{{ totalPages }} 页</text>
        </view>
        <view class="pagination-controls">
          <button 
            class="page-btn" 
            :class="{ disabled: pageNum <= 1 }" 
            :disabled="pageNum <= 1"
            @click="prevPage"
          >
            上页
          </button>
          <view class="page-numbers">
            <view 
              v-for="page in getPageNumbers()" 
              :key="page"
              class="page-number"
              :class="{ active: page === pageNum, ellipsis: page === '...' }"
              @click="page !== '...' && goToPage(page)"
            >
              <text>{{ page }}</text>
            </view>
          </view>
          <button 
            class="page-btn" 
            :class="{ disabled: pageNum >= totalPages }" 
            :disabled="pageNum >= totalPages"
            @click="nextPage"
          >
            下页
          </button>
        </view>
      </view>
    </view>

    <!-- 批量短信弹窗 -->
    <view v-if="smsDialogVisible" class="sms-popup-overlay">
      <view class="sms-popup">
        <view class="popup-header">
          <text class="popup-title">发送批量短信</text>
          <text class="close-btn" @click="closeSmsDialog">✕</text>
        </view>
        <view class="popup-content">
          <text class="popup-subtitle">任务: #{{ currentTask?.id }} ({{ currentTask?.customerCount }}位客户)</text>
          <textarea class="sms-textarea" v-model="smsContent" placeholder="请输入短信内容..." maxlength="{maxSmsLength}"></textarea>
          <text class="char-count">{{ smsContent.length }}/{{ maxSmsLength }}</text>
        </view>
        <view class="dialog-buttons">
          <button class="dialog-btn cancel-btn" @click="closeSmsDialog">取消</button>
          <button class="dialog-btn confirm-btn" @click="sendBatchSms">发送</button>
        </view>
      </view>
    </view>
    
    <!-- 标签选择弹窗 -->
    <view v-if="tagSelectorVisible" class="tag-selector-overlay">
      <view class="tag-selector-content">
        <view class="tag-selector-header">
          <text class="selector-title">选择标签</text>
        </view>
        <view class="tag-selector-body">
          <view class="customer-info-box">
            <text class="customer-name-text">{{ currentCustomer?.customerName }}</text>
            <text class="customer-phone-text">{{ currentCustomer?.phone }}</text>
          </view>
          
          <!-- 电话状态标签 -->
          <view class="tag-group">
            <text class="group-title">电话状态</text>
            <view class="tag-list">
              <view 
                v-for="tag in phoneStatusTags" 
                :key="tag.dictValue"
                class="tag-item"
                :class="{ 'tag-selected': selectedTag === tag.dictLabel }"
                @click="selectTag(tag.dictLabel)"
              >
                <text>{{ tag.dictLabel }}</text>
              </view>
            </view>
          </view>
          
          <!-- 用户自定义标签 -->
          <view class="tag-group">
            <text class="group-title">自定义标签</text>
            <view class="tag-list">
              <view 
                v-for="tag in userDefinedTags" 
                :key="tag.id"
                class="tag-item"
                :class="{ 'tag-selected': selectedTag === tag.tagName }"
                @click="selectTag(tag.tagName)"
              >
                <text>{{ tag.tagName }}</text>
              </view>
            </view>
          </view>
        </view>
        <view class="tag-selector-footer">
          <view class="dialog-btn cancel-btn" @click="skipTagging">取消</view>
          <view class="dialog-btn confirm-btn" @click="confirmTagSelection">确定</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { get, put } from '../../utils/request.js';
import { getTaskCustomerList } from '../../api/task.js';
import callRecordApi from '../../api/callRecord.js';

export default {
  data() {
    return {
      taskId: '',
      customerList: [],
      loading: false,
      isAutoCalling: false,
      currentCallIndex: -1,
      isInCall: false,
      callTimer: null,
      smsDialogVisible: false,
      smsContent: '',
      currentTask: null,
      maxSmsLength: 500,
      callTimeout: 300000, // 通话超时时间（5分钟）
      tagSelectorVisible: false, // 标签选择器是否可见
      currentCustomer: null, // 当前正在打标签的客户
      currentCallRecord: null, // 当前通话记录
      selectedTag: '', // 当前选择的标签
      phoneStatusTags: [], // 电话状态标签列表
      userDefinedTags: [], // 用户自定义标签列表
      // 分页相关
      pageNum: 1, // 当前页码
      pageSize: 10, // 每页显示数量
      total: 0, // 总记录数
      totalDialedCount: 0, // 总的已拨打数量
      // SIM卡相关
      simCards: [], // SIM卡列表
      currentSimSlot: -1 // 当前选择的SIM卡槽 (-1表示默认)
    };
  },
  computed: {
    // 计算拨号进度百分比（基于总的已拨打数量）
    progressPercentage() {
      if (this.total === 0) return 0;
      const percentage = (this.totalDialedCount / this.total) * 100;
      return Math.min(100, Math.max(0, Math.round(percentage))); // 保证在0-100之间
    },
    // 计算总页数
    totalPages() {
      return Math.ceil(this.total / this.pageSize);
    }
  },
  onShow() {
    // 页面显示时检查是否需要自动拨号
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
    
    // 加载标签数据
    this.loadPhoneStatusTags();
    this.loadUserDefinedTags();
    
    // 获取SIM卡列表并加载选择的卡
    this.getSIMCards();
    
    if (this.taskId) {
      // 加载客户列表
      this.loadCustomerList().then(() => {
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
        const response = await getTaskCustomerList(this.taskId, {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        });
        this.customerList = response.rows || [];
        this.total = response.total || 0;
        
        // 统计总的已拨打数量（需要获取所有客户的标签状态）
        await this.loadDialedCount();
      } catch (error) {
        console.error('加载客户列表失败:', error);
        uni.showToast({
          title: error.message || '加载失败',
          icon: 'none',
          duration: 1000
        });
      } finally {
        this.loading = false;
      }
    },
    
    // 加载已拨打数量统计
    async loadDialedCount() {
      try {
        // 获取所有客户数据用于统计（使用较大的pageSize确保获取所有数据）
        const response = await getTaskCustomerList(this.taskId, {
          pageNum: 1,
          pageSize: 10000 // 使用较大的值获取所有记录
        });
        const allCustomers = response.rows || [];
        
        // 统计标签不为空且不为"未拨号"或"无标签"的客户数量
        this.totalDialedCount = allCustomers.filter(customer => {
          const tag = customer.tags;
          // 只要有标签且不是这些默认值就算已拨打
          return tag && 
                 tag.trim() !== '' && 
                 tag !== '未拨号' && 
                 tag !== '无标签';
        }).length;
        
        console.log('已拨打统计:', this.totalDialedCount, '总数:', this.total, '百分比:', this.progressPercentage);
      } catch (error) {
        console.error('加载已拨打数量统计失败:', error);
        this.totalDialedCount = 0;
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
          icon: 'none',
          duration: 1000
        });
        return;
      }
      
      this.isAutoCalling = true;
      this.currentCallIndex = -1;
      this.isInCall = false;
      
      uni.showToast({
        title: '开始自动拨号',
        icon: 'success',
        duration: 1000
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
        icon: 'success',
        duration: 1000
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
    
    // 关闭短信编辑弹窗
    closeSmsDialog() {
      this.smsDialogVisible = false;
    },
    
    // 发送批量短信
    async sendBatchSms() {
      if (!this.currentTask) {
        uni.showToast({
          title: '任务信息错误',
          icon: 'none',
          duration: 1000
        });
        this.smsDialogVisible = false;
        return;
      }
      
      if (!this.smsContent.trim()) {
        uni.showToast({
          title: '短信内容不能为空',
          icon: 'none',
          duration: 1000
        });
        return;
      }
      
      if (this.smsContent.length > this.maxSmsLength) {
        uni.showToast({
          title: `短信内容不能超过${this.maxSmsLength}个字符`,
          icon: 'none',
          duration: 1000
        });
        return;
      }
      
      try {
        // 显示加载提示
        uni.showLoading({
          title: '发送中...'
        });
        
        // 调用后端API发送批量短信
        const response = await get('/system/sms/sendBatch', {
          taskId: this.currentTask.id,
          content: this.smsContent
        });
        
        if (response.code === 200) {
          uni.showToast({
            title: '发送成功',
            icon: 'success',
            duration: 1000
          });
          this.smsDialogVisible = false;
        } else {
          uni.showToast({
            title: response.msg || '发送失败',
            icon: 'none',
            duration: 1000
          });
        }
      } catch (error) {
        console.error('发送短信失败:', error);
        uni.showToast({
          title: error.message || '发送失败',
          icon: 'none',
          duration: 1000
        });
      } finally {
        uni.hideLoading();
      }
    },
    
    // 拨打客户电话
    callCustomer(customer) {
      if (!customer.phone) {
        uni.showToast({
          title: '客户没有电话号码',
          icon: 'none',
          duration: 1000
        });
        return;
      }
      
      // 创建通话记录
      const callRecord = {
        relationId: customer.id,
        customerName: customer.customerName || '未知客户',
        phone: customer.phone,
        callDuration: 0,
        callRecordingUrl: null,
        taskId: this.taskId,
        batchNo: customer.batchNo || null,
        tags: customer.tags || null,
        consumptionAmount: customer.consumptionAmount
      };
      
      // 拨打电话
      this.makePhoneCallWithRecording(customer, callRecord);
    },
    
    // 拨打电话并录音
    makePhoneCallWithRecording(customer, callRecord) {
      console.log(`开始拨打给${customer.phone}`);
      
      try {
        // #ifdef APP-PLUS
        if (plus.os.name === 'Android' && this.simCards.length > 1 && this.currentSimSlot !== -1) {
          // 多卡情况，使用Intent指定卡槽
          console.log(`使用卡槽 ${this.currentSimSlot} 拨打电话: ${customer.phone}`);
          
          const main = plus.android.runtimeMainActivity();
          const Intent = plus.android.importClass('android.content.Intent');
          const Uri = plus.android.importClass('android.net.Uri');
          
          // 使用ACTION_DIAL而不是ACTION_CALL（不需要CALL_PHONE权限）
          const intent = new Intent(Intent.ACTION_DIAL);
          intent.setData(Uri.parse('tel:' + customer.phone));
          
          // 指定SIM卡槽
          const simCard = this.simCards.find(sim => sim.slotIndex === this.currentSimSlot);
          if (simCard && simCard.subscriptionId) {
            // 尝试多种方式设置SIM卡槽（不同厂商可能使用不同的参数名）
            intent.putExtra('com.android.phone.extra.slot', this.currentSimSlot);
            intent.putExtra('subscription', simCard.subscriptionId);
            intent.putExtra('Subscription', simCard.subscriptionId);
            intent.putExtra('simSlot', this.currentSimSlot);
            intent.putExtra('phone', this.currentSimSlot);
            intent.putExtra('com.android.phone.DialerIndex', this.currentSimSlot);
            console.log(`已设置SIM卡参数: slotIndex=${this.currentSimSlot}, subscriptionId=${simCard.subscriptionId}`);
          }
          
          main.startActivity(intent);
          console.log(`使用卡槽 ${this.currentSimSlot} 拨打电话成功`);
        } else {
          // 单卡或未指定卡槽，使用默认方式
          plus.device.dial(customer.phone, false); // false表示打开拨号界面
          console.log(`拨打电话成功: ${customer.phone}`);
        }
        // #endif
        
        // #ifndef APP-PLUS
        plus.device.dial(customer.phone, false);
        console.log(`拨打电话成功: ${customer.phone}`);
        // #endif
        
        // 开始录音
        this.startCallRecording(callRecord, () => {
          console.log('开始录音');
        });
        
        // 开始监听通话状态
        this.startCallStatusMonitoring(callRecord, customer);
        
      } catch (error) {
        console.error(`拨打电话失败(${customer.phone}):`, error);
        this.saveCallRecord(callRecord);
      }
    },
    
    // 开始录音
    startCallRecording(callRecord, onSuccess) {
      try {
        // 创建录音管理器
        const recordingManager = uni.getRecorderManager();
        
        // 录音配置
        const options = {
          duration: 600000, // 最长10分钟
          sampleRate: 16000,
          numberOfChannels: 1,
          encodeBitRate: 96000,
          format: 'mp3',
          frameSize: 50
        };
        
        // 录音开始
        recordingManager.start(options);
        
        // 录音开始成功
        recordingManager.onStart(() => {
          console.log('录音开始');
          onSuccess();
        });
        
        // 录音结束
        recordingManager.onStop((res) => {
          console.log('录音结束', res);
          callRecord.callRecordingUrl = res.tempFilePath;
        });
        
        // 录音错误
        recordingManager.onError((err) => {
          console.error('录音错误:', err);
        });
        
        // 保存录音管理器引用
        callRecord.recordingManager = recordingManager;
        
      } catch (error) {
        console.error('启动录音失败:', error);
      }
    },
    
    // 开始监听通话状态
    startCallStatusMonitoring(callRecord, customer) {
      const startTime = Date.now();
      let isCallActive = true;
      
      console.log(`开始监听通话状态: ${callRecord.phone}`);
      
      // 显示通话开始提示
      uni.showToast({
        title: `正在拨打 ${callRecord.phone}`,
        icon: 'none',
        duration: 2000
      });
      
      // 使用固定时间间隔，5分钟后自动结束
      const timeoutTimer = setTimeout(() => {
        if (isCallActive) {
          console.log('通话时间到，自动结束');
          isCallActive = false;
          
          // 停止录音
          if (callRecord.recordingManager) {
            callRecord.recordingManager.stop();
          }
          
          // 计算通话时长
          const elapsed = Date.now() - startTime;
          callRecord.callDuration = Math.floor(elapsed / 1000);
          
          // 显示超时提示
          uni.showToast({
            title: `通话超时，请打标签`,
            icon: 'none',
            duration: 1500
          });
          
          // 显示标签选择器
          this.showTagSelector(customer, callRecord);
        }
      }, this.callTimeout);
      
      // 同时尝试检测通话状态
      const statusTimer = setInterval(() => {
        if (!isCallActive) return;
        
        // 检查通话状态
        this.getCallStatus((status) => {
          console.log(`当前电话状态: ${status}`);
          
          // 如果状态为空闲(0)或错误(-1)，认为通话结束
          if (status === 0 || status === -1) {
            if (isCallActive) {
              console.log('检测到通话结束');
              clearInterval(statusTimer);
              clearTimeout(timeoutTimer);
              isCallActive = false;
              
              // 停止录音
              if (callRecord.recordingManager) {
                callRecord.recordingManager.stop();
              }
              
              // 计算通话时长
              const elapsed = Date.now() - startTime;
              callRecord.callDuration = Math.floor(elapsed / 1000);
              
              // 显示通话结束提示
              // uni.showToast({
              //   title: `通话结束，请打标签`,
              //   icon: 'success',
              //   duration: 1500
              // });
              
              // 显示标签选择器
              this.showTagSelector(customer, callRecord);
            }
          }
        });
      }, 3000); // 每3秒检查一次
      
      // 保存定时器引用
      callRecord.statusTimer = statusTimer;
      callRecord.timeoutTimer = timeoutTimer;
    },
    
    // 获取电话状态（Android App端）
    getCallStatus(callback) {
      try {
        if (!plus || !plus.android) {
          callback(-1);
          return;
        }
        
        let maintest = plus.android.runtimeMainActivity();
        let Contexttest = plus.android.importClass("android.content.Context");
        let telephonyManager = plus.android.importClass("android.telephony.TelephonyManager");
        let telManager = maintest.getSystemService(Contexttest.TELEPHONY_SERVICE);
        
        // 获取当前电话状态
        let currentStatus = telManager.getCallState();
        callback(currentStatus);
        
      } catch (error) {
        console.error('获取电话状态失败:', error);
        callback(-1);
      }
    },
    
    // 保存通话记录
    async saveCallRecord(callRecord) {
      try {
        // 调用API保存通话记录
        console.log('保存通话记录', callRecord.consumptionAmount);
        await callRecordApi.createCallRecord(callRecord);
        console.log('通话记录保存成功');
      } catch (error) {
        console.error('保存通话记录失败:', error);
      }
    },
    
    // 加载电话状态标签
    async loadPhoneStatusTags() {
      try {
        const response = await get('/system/dict/data/type/phone_status', {}, {
          showLoading: false
        });
        this.phoneStatusTags = response.data || [];
      } catch (error) {
        console.error('加载电话状态标签失败:', error);
      }
    },
    
    // 加载用户自定义标签
    async loadUserDefinedTags() {
      try {
        const response = await get('/system/userDefinedTag/tagsByUser', {}, {
          showLoading: false
        });
        this.userDefinedTags = response.data || [];
      } catch (error) {
        console.error('加载用户自定义标签失败:', error);
      }
    },
    
    // 选择标签
    selectTag(tagName) {
      this.selectedTag = tagName;
    },
    
    // 显示标签选择器
    showTagSelector(customer, callRecord) {
      this.currentCustomer = customer;
      this.currentCallRecord = callRecord;
      this.selectedTag = customer.tags || ''; // 预选已有的标签
      this.tagSelectorVisible = true;
    },
    
    // 跳过打标签
    skipTagging() {
      this.tagSelectorVisible = false;
      this.selectedTag = '';
      
      // 保存通话记录（不更新标签）
      if (this.currentCallRecord) {
        this.saveCallRecord(this.currentCallRecord);
      }
      
      this.currentCustomer = null;
      this.currentCallRecord = null;
    },
    
    // 确认标签选择
    async confirmTagSelection() {
      if (!this.selectedTag) {
        uni.showToast({
          title: '请选择标签',
          icon: 'none',
          duration: 1000
        });
        return;
      }
      
      try {
        // 更新客户标签
        await put('/system/customer', {
          id: this.currentCustomer.customerId,
          tags: this.selectedTag
        });
        
        console.log('标签更新成功:', this.selectedTag);
        
        // 更新通话记录中的标签
        if (this.currentCallRecord) {
          this.currentCallRecord.tags = this.selectedTag;
          // 保存通话记录
          await this.saveCallRecord(this.currentCallRecord);
        }
        
        // 更新本地列表中的客户标签
        const customerIndex = this.customerList.findIndex(c => c.id === this.currentCustomer.id);
        if (customerIndex !== -1) {
          this.customerList[customerIndex].tags = this.selectedTag;
        }
        
        // 重新加载已拨打数量统计
        await this.loadDialedCount();
        
        // 关闭弹窗
        this.tagSelectorVisible = false;
        this.selectedTag = '';
        this.currentCustomer = null;
        this.currentCallRecord = null;
        
        uni.showToast({
          title: '标签已保存',
          icon: 'success',
          duration: 1000
        });
      } catch (error) {
        console.error('更新标签失败:', error);
        uni.showToast({
          title: '更新标签失败',
          icon: 'none',
          duration: 1000
        });
      }
    },
    
    // 上一页
    prevPage() {
      if (this.pageNum > 1) {
        this.pageNum--;
        this.loadCustomerList();
        // 滚动到顶部
        uni.pageScrollTo({
          scrollTop: 0,
          duration: 300
        });
      }
    },
    
    // 下一页
    nextPage() {
      if (this.pageNum < this.totalPages) {
        this.pageNum++;
        this.loadCustomerList();
        // 滚动到顶部
        uni.pageScrollTo({
          scrollTop: 0,
          duration: 300
        });
      }
    },
    
    // 跳转到指定页
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages && page !== this.pageNum) {
        this.pageNum = page;
        this.loadCustomerList();
        // 滚动到顶部
        uni.pageScrollTo({
          scrollTop: 0,
          duration: 300
        });
      }
    },
    
    // 生成页码数组（显示当前页前后各2页）
    getPageNumbers() {
      const pages = [];
      const total = this.totalPages;
      const current = this.pageNum;
      
      if (total <= 7) {
        // 总页数小于等于7，全部显示
        for (let i = 1; i <= total; i++) {
          pages.push(i);
        }
      } else {
        // 总页数大于7，显示省略号
        if (current <= 4) {
          // 当前页靠前
          for (let i = 1; i <= 5; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(total);
        } else if (current >= total - 3) {
          // 当前页靠后
          pages.push(1);
          pages.push('...');
          for (let i = total - 4; i <= total; i++) {
            pages.push(i);
          }
        } else {
          // 当前页在中间
          pages.push(1);
          pages.push('...');
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(total);
        }
      }
      
      return pages;
    },
    
    // 获取SIM卡列表
    async getSIMCards() {
      try {
        // #ifdef APP-PLUS
        if (plus.os.name === 'Android') {
          const main = plus.android.runtimeMainActivity();
          const Context = plus.android.importClass('android.content.Context');
          const SubscriptionManager = plus.android.importClass('android.telephony.SubscriptionManager');
          
          // 获取SubscriptionManager
          const subscriptionManager = main.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
          
          // 获取所有激活的SIM卡
          const activeSubscriptions = subscriptionManager.getActiveSubscriptionInfoList();
          
          if (activeSubscriptions) {
            const simList = [];
            
            // 使用plus.android.invoke来调用size()方法
            const listSize = plus.android.invoke(activeSubscriptions, 'size');
            console.log(`检测到SIM卡数量: ${listSize}`);
            
            if (listSize > 0) {
              for (let i = 0; i < listSize; i++) {
                try {
                  // 使用plus.android.invoke来调用get()方法
                  const subInfo = plus.android.invoke(activeSubscriptions, 'get', i);
                  
                  // 获取SIM卡信息
                  const simSlotIndex = plus.android.invoke(subInfo, 'getSimSlotIndex');
                  const subscriptionId = plus.android.invoke(subInfo, 'getSubscriptionId');
                  const carrierName = plus.android.invoke(subInfo, 'getCarrierName');
                  const displayName = plus.android.invoke(subInfo, 'getDisplayName');
                  const number = plus.android.invoke(subInfo, 'getNumber');
                  
                  simList.push({
                    slotIndex: simSlotIndex,
                    carrierName: carrierName ? carrierName.toString() : `卡${simSlotIndex + 1}`,
                    displayName: displayName ? displayName.toString() : `卡${simSlotIndex + 1}`,
                    number: number ? number.toString() : '',
                    subscriptionId: subscriptionId
                  });
                  
                  console.log(`SIM卡${i + 1}信息:`, {
                    slotIndex: simSlotIndex,
                    subscriptionId: subscriptionId,
                    carrierName: carrierName ? carrierName.toString() : '',
                    displayName: displayName ? displayName.toString() : '',
                    number: number ? number.toString() : ''
                  });
                } catch (e) {
                  console.error(`获取SIM卡${i + 1}信息失败:`, e);
                }
              }
              
            this.simCards = simList;
            console.log(`✅ 成功获取 ${simList.length} 张SIM卡信息`);
            
            // 从本地存储加载首页设置的通话卡
            const savedCallSimSlot = uni.getStorageSync('callSimSlot');
            
            // 如果只有一张卡，默认选择
            if (simList.length === 1) {
              this.currentSimSlot = simList[0].slotIndex;
              console.log(`只有一张卡，默认选择卡槽 ${this.currentSimSlot}`);
            } else if (savedCallSimSlot !== undefined && savedCallSimSlot !== null && savedCallSimSlot !== '') {
              // 多张卡且首页有选择通话卡，使用首页设置的通话卡
              const savedSlot = parseInt(savedCallSimSlot);
              // -1表示系统默认，或者验证保存的卡槽是否仍然有效
              if (savedSlot === -1 || simList.some(sim => sim.slotIndex === savedSlot)) {
                this.currentSimSlot = savedSlot;
                console.log(`✅ 成功加载首页设置的通话卡槽: ${this.currentSimSlot === -1 ? '系统默认' : this.currentSimSlot}`);
                
                // 显示提示
                if (savedSlot === -1) {
                  uni.showToast({
                    title: '当前使用系统默认通话卡',
                    icon: 'none',
                    duration: 1500
                  });
                } else {
                  const simCard = simList.find(sim => sim.slotIndex === savedSlot);
                  const cardName = simCard ? simCard.displayName : `卡${savedSlot + 1}`;
                  uni.showToast({
                    title: `当前使用${cardName}拨号`,
                    icon: 'none',
                    duration: 1500
                  });
                }
              } else {
                console.log('首页设置的通话卡槽已无效');
              }
            }
            } else {
              console.log('未检测到激活的SIM卡');
              this.simCards = [];
            }
          } else {
            console.log('getActiveSubscriptionInfoList返回null');
            this.simCards = [];
          }
        }
        // #endif
      } catch (error) {
        console.error('获取SIM卡列表失败:', error);
        this.simCards = [];
      }
    }
  }
};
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
    background: #07c160;
    color: #ffffff;
    padding: 16rpx 28rpx;
    border-radius: 20rpx;
    font-size: 26rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(7, 193, 96, 0.3);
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
    background: #1aad19;
    color: #ffffff;
    padding: 16rpx 28rpx;
    border-radius: 20rpx;
    font-size: 26rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(26, 173, 25, 0.3);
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
    padding: 30rpx 32rpx 24rpx;
    border-bottom: 2rpx solid rgba(102, 126, 234, 0.1);
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  }
  
  .header-top {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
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
  
  /* 拨号进度样式 */
  .call-progress {
    width: 100%;
  }
  
  .progress-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12rpx;
  }
  
  .progress-label {
    font-size: 26rpx;
    color: #2c3e50;
    font-weight: 600;
  }
  
  .progress-stats {
    font-size: 24rpx;
    color: #667eea;
    font-weight: 600;
  }
  
  .progress-bar-container {
    width: 100%;
    height: 16rpx;
    background-color: rgba(102, 126, 234, 0.1);
    border-radius: 8rpx;
    overflow: hidden;
    position: relative;
  }
  
  .progress-bar {
    height: 100%;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8rpx;
    transition: width 0.3s ease;
    position: relative;
    overflow: hidden;
  }
  
  .progress-bar::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
    animation: shimmer 2s infinite;
  }
  
  @keyframes shimmer {
    0% { transform: translateX(-100%); }
    100% { transform: translateX(100%); }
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
  
  .customer-actions {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 12rpx;
  }
  
  .customer-name {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    display: block;
    margin-bottom: 4rpx;
    line-height: 1.2;
  }
  
  .customer-phone {
    font-size: 26rpx;
    color: #666;
    display: block;
    margin-bottom: 4rpx;
  }
  
  .customer-tags {
    font-size: 24rpx;
    color: #999;
    display: block;
    margin-bottom: 4rpx;
  }
  
  .customer-remark {
    font-size: 24rpx;
    color: #666;
    display: block;
    margin-bottom: 4rpx;
    font-style: italic;
    line-height: 1.4;
  }
  
  .customer-id {
    font-size: 24rpx;
    color: #666;
    display: block;
    margin-bottom: 4rpx;
  }
  
  .customer-time {
    font-size: 22rpx;
    color: #999;
    display: block;
    margin-bottom: 4rpx;
  }
  
  .customer-amount {
    font-size: 26rpx;
    color: #e74c3c;
    display: block;
    font-weight: bold;
    margin-bottom: 4rpx;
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
  
  /* 拨打按钮 */
  .call-btn {
    background-color: #007AFF;
    color: #ffffff;
    padding: 8rpx 24rpx;
    border-radius: 16rpx;
    font-size: 24rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.3);
    transition: all 0.3s ease;
    min-width: 100rpx;
  }
  
  .call-btn:active {
    transform: scale(0.95);
    opacity: 0.8;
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
  
  /* 批量短信弹窗样式 */
  .sms-popup-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 9999;
  }
  
  .sms-popup {
    background: #ffffff;
    width: 90%;
    max-width: 600rpx;
    border-radius: 24rpx;
    overflow: hidden;
    box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.2);
  }
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 32rpx;
    border-bottom: 2rpx solid rgba(102, 126, 234, 0.1);
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  }
  
  .popup-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #2c3e50;
  }
  
  .close-btn {
    font-size: 40rpx;
    color: #7f8c8d;
    transition: color 0.3s ease;
  }
  
  .close-btn:active {
    color: #e74c3c;
    transform: scale(1.2);
  }
  
  .popup-content {
    padding: 32rpx;
  }
  
  .popup-subtitle {
    font-size: 26rpx;
    color: #7f8c8d;
    display: block;
    margin-bottom: 24rpx;
    font-weight: 500;
  }
  
  .sms-textarea {
    width: 100%;
    height: 300rpx;
    background: rgba(248, 249, 250, 1);
    border: 2rpx solid rgba(102, 126, 234, 0.1);
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: #2c3e50;
    resize: none;
    box-sizing: border-box;
  }
  
  .sms-textarea:focus {
    border-color: #667eea;
    outline: none;
    box-shadow: 0 0 0 8rpx rgba(102, 126, 234, 0.1);
  }
  
  .char-count {
    display: block;
    text-align: right;
    margin-top: 12rpx;
    font-size: 24rpx;
    color: #7f8c8d;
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
  
  /* 标签选择器样式 */
  .tag-selector-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 9999;
  }
  
  .tag-selector-content {
    width: 85%;
    max-width: 600rpx;
    background-color: white;
    border-radius: 24rpx;
    overflow: hidden;
    max-height: 80vh;
    display: flex;
    flex-direction: column;
  }
  
  .tag-selector-header {
    padding: 32rpx;
    border-bottom: 2rpx solid rgba(102, 126, 234, 0.1);
    text-align: center;
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  }
  
  .selector-title {
    font-size: 36rpx;
    font-weight: bold;
    color: #2c3e50;
  }
  
  .tag-selector-body {
    padding: 24rpx 32rpx;
    overflow-y: auto;
    flex: 1;
  }
  
  .customer-info-box {
    background-color: rgba(102, 126, 234, 0.08);
    padding: 24rpx;
    border-radius: 16rpx;
    margin-bottom: 24rpx;
  }
  
  .customer-name-text {
    display: block;
    font-size: 30rpx;
    font-weight: bold;
    color: #2c3e50;
    margin-bottom: 8rpx;
  }
  
  .customer-phone-text {
    display: block;
    font-size: 26rpx;
    color: #7f8c8d;
  }
  
  .tag-group {
    margin-bottom: 32rpx;
  }
  
  .group-title {
    display: block;
    font-size: 28rpx;
    font-weight: bold;
    color: #2c3e50;
    margin-bottom: 16rpx;
  }
  
  .tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
  }
  
  .tag-item {
    padding: 12rpx 24rpx;
    background-color: rgba(102, 126, 234, 0.08);
    border-radius: 16rpx;
    border: 2rpx solid transparent;
    transition: all 0.3s ease;
  }
  
  .tag-item text {
    font-size: 26rpx;
    color: #2c3e50;
  }
  
  .tag-selected {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-color: #667eea;
    box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.3);
  }
  
  .tag-selected text {
    color: #ffffff;
    font-weight: bold;
  }
  
  .tag-selector-footer {
    display: flex;
    border-top: 2rpx solid rgba(102, 126, 234, 0.1);
  }
  
  .tag-selector-footer .dialog-btn {
    flex: 1;
    padding: 24rpx 0;
    text-align: center;
    font-size: 28rpx;
    font-weight: 600;
    transition: all 0.3s ease;
  }
  
  .tag-selector-footer .cancel-btn {
    background-color: #ecf0f1;
    color: #2c3e50;
    border-bottom-left-radius: 24rpx;
  }
  
  .tag-selector-footer .cancel-btn:active {
    background-color: #bdc3c7;
  }
  
  .tag-selector-footer .confirm-btn {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    color: #ffffff;
    border-bottom-right-radius: 24rpx;
  }
  
  .tag-selector-footer .confirm-btn:active {
    opacity: 0.9;
  }
  
  /* 分页样式 */
  .pagination {
    padding: 32rpx;
    background: rgba(255, 255, 255, 0.95);
    border-top: 2rpx solid rgba(102, 126, 234, 0.1);
  }
  
  .pagination-info {
    text-align: center;
    margin-bottom: 20rpx;
  }
  
  .page-stats {
    font-size: 26rpx;
    color: #7f8c8d;
    font-weight: 500;
  }
  
  .pagination-controls {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16rpx;
  }
  
  .page-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #ffffff;
    padding: 8rpx 20rpx;
    border-radius: 12rpx;
    font-size: 22rpx;
    font-weight: 600;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.3);
    transition: all 0.3s ease;
  }
  
  .page-btn:active {
    transform: scale(0.95);
    opacity: 0.9;
  }
  
  .page-btn.disabled {
    background: linear-gradient(135deg, #bdc3c7 0%, #95a5a6 100%);
    box-shadow: 0 2rpx 8rpx rgba(149, 165, 166, 0.2);
    opacity: 0.6;
  }
  
  .page-numbers {
    display: flex;
    align-items: center;
    gap: 8rpx;
  }
  
  .page-number {
    min-width: 56rpx;
    height: 56rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(102, 126, 234, 0.08);
    border-radius: 12rpx;
    font-size: 24rpx;
    color: #2c3e50;
    font-weight: 500;
    transition: all 0.3s ease;
    cursor: pointer;
  }
  
  .page-number text {
    font-size: 24rpx;
    color: #2c3e50;
  }
  
  .page-number.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.3);
    transform: scale(1.1);
  }
  
  .page-number.active text {
    color: #ffffff;
    font-weight: bold;
  }
  
  .page-number.ellipsis {
    background: transparent;
    cursor: default;
    min-width: 40rpx;
  }
  
  .page-number.ellipsis text {
    color: #7f8c8d;
  }
  
  .page-number:not(.ellipsis):not(.active):active {
    transform: scale(0.95);
    background: rgba(102, 126, 234, 0.15);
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