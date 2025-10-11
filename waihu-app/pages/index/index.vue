<template>
	<view class="container">
		<!-- App内悬浮窗 - 只在需要时显示 -->
		<view v-if="floatingWindowVisible" class="app-floating-window">
			<view class="floating-close-btn-top" @click="closeFloatingWindow">
				<text class="close-text">✕</text>
			</view>
			<view class="floating-content">
				<text class="floating-customer-name">📞 {{ floatingData.customerName }}</text>
				<text class="floating-phone">{{ floatingData.phone }}</text>
				<text v-if="floatingData.consumptionAmount !== null && floatingData.consumptionAmount !== undefined" class="floating-amount">
					💰 消费金额: ¥{{ floatingData.consumptionAmount }}
				</text>
				<text v-if="floatingData.remark" class="floating-remark">
					📝 备注: {{ floatingData.remark }}
				</text>
			</view>
		</view>
		
		<view class="task-stats">
			<view class="stats-item" :class="{ 'stats-item-active': currentFilter === 'all' }" @click="filterTasks('all')">
				<text class="stats-number">{{ taskStats.total }}</text>
				<text class="stats-label">总任务</text>
			</view>
			<view class="stats-item" :class="{ 'stats-item-active': currentFilter === 'running' }" @click="filterTasks('running')">
				<text class="stats-number">{{ taskStats.running }}</text>
				<text class="stats-label">进行中</text>
			</view>
			<view class="stats-item" :class="{ 'stats-item-active': currentFilter === 'completed' }" @click="filterTasks('completed')">
				<text class="stats-number">{{ taskStats.completed }}</text>
				<text class="stats-label">已完成</text>
			</view>
		</view>
		
		<view class="task-list">
			<view class="list-header">
				<text class="list-title">任务列表</text>
				<view class="header-right-actions">
					<!-- SIM卡设置按钮（仅在多卡时显示） -->
					<view class="sim-setting-btn" @click="openSimSettings">
						<text class="sim-setting-icon">📱</text>
						<text class="sim-setting-text">{{ currentSimSlot === -1 ? '选择卡' : `卡${currentSimSlot + 1}` }}</text>
					</view>
					<view class="refresh-btn" @click="loadTaskList">
						<text class="refresh-icon">🔄</text>
					</view>
				</view>
			</view>
			
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			
			<view v-else-if="filteredTaskList.length === 0" class="empty">
				<text class="empty-icon">📋</text>
				<text class="empty-text">暂无任务</text>
			</view>
			
			<view v-else class="task-items">
				<view v-for="item in filteredTaskList" :key="item.itemType + '_' + item.id" class="task-item" @click="sendingTasks.length === 0 && handleItemClick(item)">
					<!-- 任务项 -->
					<template v-if="item.itemType === 'task'">
						<view class="task-header">
							<view class="task-name-row">
								<text class="task-name">{{ item.taskName }}</text>
							<!-- 只有电话任务才显示打标签开关 -->
							<view v-if="isPhoneTask(item.taskName)" class="tag-switch-wrapper" :class="{ 'tag-switch-disabled': sendingTasks.length > 0 }" @click.stop="sendingTasks.length === 0 && toggleTagging(item)">
									<text class="tag-switch-label">打标签</text>
									<view class="tag-switch" :class="{ 'tag-switch-on': item.enableTagging === '1' }">
										<view class="tag-switch-handle"></view>
									</view>
								</view>
							</view>
							<view class="header-actions">
								<view class="task-status" :class="getStatusClass(item.taskStatus)">
									<text>{{ getStatusText(item.taskStatus) }}</text>
								</view>
					<!-- 根据任务类型显示不同按钮 -->
					<template v-if="isPhoneTask(item.taskName)">
							<button class="dial-btn" :disabled="sendingTasks.length > 0" @click.stop="startTaskAutoCall(item)">
								{{ isBatchTask(item) ? '批量拨号' : '单个拨号' }}
							</button>
								<!-- 显示终止按钮（如果正在发送） -->
								<template v-if="sendingTasks.includes(item.id)">
									<button class="stop-btn" @click.stop="stopBatchSms(item.id)">
										终止拨号
									</button>
								</template>
								<!-- 间隔时间设置 -->
								<view class="interval-setting">
									<text class="interval-label">间隔</text>
									<text class="interval-value">
										{{ getIntervalDisplayText(item) }}
									</text>
									<button class="edit-interval-btn" :disabled="sendingTasks.length > 0" @click.stop="showIntervalEditor(item)">
										编辑
									</button>
								</view>
							</template>
					<template v-else-if="isSmsTask(item.taskName)">
							<button class="sms-btn" :disabled="sendingTasks.length > 0" @click.stop="sendBatchSmsDirect(item)">
								{{ isBatchTask(item) ? '批量短信' : '单个短信' }}
							</button>
								<!-- 显示终止按钮（如果正在发送） -->
								<template v-if="sendingTasks.includes(item.id)">
									<button class="stop-btn" @click.stop="stopBatchSms(item.id)">
										终止短信
									</button>
								</template>
								<!-- 间隔时间设置 -->
								<view class="interval-setting">
									<text class="interval-label">间隔</text>
									<text class="interval-value">
										{{ getIntervalDisplayText(item) }}
									</text>
									<button class="edit-interval-btn" :disabled="sendingTasks.length > 0" @click.stop="showIntervalEditor(item)">
										编辑
									</button>
								</view>
							</template>
						</view>
					</view>
					
					<view class="task-info">
						<view class="info-item">
							<text class="info-label">号码数量</text>
							<text class="info-value"  style="margin-left: 10rpx;">{{ item.customerCount || 0 }}</text>
						</view>
					</view>
					</template>
					
					<!-- 一键请求项 -->
					<template v-else-if="item.itemType === 'instantRequest'">
						<view class="task-header">
							<view class="task-name-row">
								<text class="task-name">
									{{ item.requestType === '1' ? '🔔 一键拨号' : '💬 一键短信' }}
								</text>
							</view>
							<view class="header-actions">
								<view class="task-status" :class="getInstantRequestStatusClass(item.status)">
									<text>{{ getInstantRequestStatusText(item.status) }}</text>
								</view>
							</view>
						</view>
						
						<view class="task-info">
							<view class="info-item">
								<text class="info-label">手机号</text>
								<text class="info-value" style="margin-left: 10rpx;">{{ item.phone }}</text>
							</view>
							<view v-if="item.requestType === '2'" class="info-item">
								<text class="info-label">短信内容</text>
								<text class="info-value" style="margin-left: 10rpx;">{{ item.smsContent ? (item.smsContent.length > 10 ? item.smsContent.substring(0, 10) + '...' : item.smsContent) : '' }}</text>
							</view>
						</view>
						
						<view v-if="item.executeTime" class="task-footer">
							<text class="create-time">执行时间：{{ formatTime(item.executeTime) }}</text>
						</view>
						<view v-else class="task-footer">
							<text class="create-time">创建时间：{{ formatTime(item.createTime) }}</text>
						</view>
					</template>
				</view>
			</view>
			
			<!-- 分页控件 -->
			<view v-if="!loading && filteredTaskList.length > 0" class="pagination">
				<view class="pagination-info">
					<text class="page-info-text">共 {{ taskTotal + instantTotal }} 条</text>
				</view>
				<view class="pagination-buttons">
					<button 
						class="page-btn" 
						:class="{ 'page-btn-disabled': taskPageNum === 1 && instantPageNum === 1 }"
						:disabled="taskPageNum === 1 && instantPageNum === 1"
						@click="taskPageNum > 1 ? taskPrevPage() : instantPrevPage()"
					>
						上一页
					</button>
					<text class="page-number">{{ Math.max(taskPageNum, instantPageNum) }}</text>
					<button 
						class="page-btn" 
						:class="{ 'page-btn-disabled': taskPageNum >= Math.ceil(taskTotal / taskPageSize) && instantPageNum >= Math.ceil(instantTotal / instantPageSize) }"
						:disabled="taskPageNum >= Math.ceil(taskTotal / taskPageSize) && instantPageNum >= Math.ceil(instantTotal / instantPageSize)"
						@click="taskPageNum < Math.ceil(taskTotal / taskPageSize) ? taskNextPage() : instantNextPage()"
					>
						下一页
					</button>
				</view>
			</view>
		</view>
	</view>
	
	<!-- 时间间隔编辑器弹窗 -->
	<view v-if="intervalEditorVisible" class="interval-editor-overlay">
		<view class="interval-editor-content">
			<view class="interval-editor-header">
				<text class="editor-title">编辑发送间隔</text>
			</view>
			<view class="interval-editor-body">
				<!-- 间隔类型选择 -->
				<view class="interval-type-selector">
					<radio-group @change="onIntervalTypeChange">
						<view class="radio-item">
							<radio :checked="intervalType === 'fixed'" value="fixed" />固定时间
						</view>
						<view class="radio-item">
							<radio :checked="intervalType === 'random'" value="random" />随机时间
						</view>
					</radio-group>
				</view>
				
				<!-- 固定时间设置 -->
				<view class="interval-setting-item" v-if="intervalType === 'fixed'">
					<text class="setting-label">固定间隔时间</text>
					<view class="input-group">
						<input type="number" v-model.number="fixedInterval" class="number-input" min="1" max="60" placeholder="5" />
						<text class="time-unit">秒</text>
					</view>
				</view>
				
				<!-- 随机时间设置 -->
				<view class="interval-setting-item" v-else>
					<text class="setting-label">随机间隔范围</text>
					<view class="random-range-group">
						<input type="number" v-model.number="randomMin" class="number-input" min="1" max="60" placeholder="1" />
						<text class="range-separator">~</text>
						<input type="number" v-model.number="randomMax" class="number-input" min="1" max="60" placeholder="5" />
						<text class="time-unit">秒</text>
					</view>
					<text class="range-tip">最小值必须小于最大值</text>
				</view>
			</view>
			<view class="interval-editor-footer">
				<view class="dialog-btn cancel-btn" @click="intervalEditorVisible = false">取消</view>
				<view class="dialog-btn confirm-btn" @click="saveIntervalSetting">确定</view>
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
				<view class="customer-info">
					<text class="customer-name">{{ currentCustomer?.customerName }}</text>
					<text class="customer-phone">{{ currentCustomer?.phone }}</text>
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
				<view class="dialog-btn cancel-btn" @click="skipTagging">跳过</view>
				<view class="dialog-btn confirm-btn" @click="confirmTagSelection">确定</view>
			</view>
		</view>
	</view>
	
	<!-- SIM卡选择弹窗 -->
	<view v-if="simSelectorVisible" class="sim-selector-overlay">
		<view class="sim-selector-content">
			<view class="sim-selector-header">
				<text class="selector-title">选择拨号卡</text>
			</view>
			<view class="sim-selector-body">
				<view 
					v-for="sim in simCards" 
					:key="sim.slotIndex"
					class="sim-card-item"
					:class="{ 'sim-card-selected': currentSimSlot === sim.slotIndex }"
					@click="selectSIMCard(sim.slotIndex)"
				>
					<view class="sim-card-icon">📱</view>
					<view class="sim-card-info">
						<text class="sim-card-name">{{ sim.displayName }}</text>
						<text class="sim-carrier">{{ sim.carrierName }}</text>
						<text v-if="sim.number" class="sim-number">{{ sim.number }}</text>
					</view>
					<view v-if="currentSimSlot === sim.slotIndex" class="sim-card-check">✓</view>
				</view>
			</view>
			<view v-if="isSettingMode" class="sim-selector-footer">
				<view class="dialog-btn cancel-btn" @click="cancelSimSelection">取消</view>
			</view>
		</view>
	</view>
</template>

<script>
		import { get, post, put, del, BASE_URL } from '@/utils/request.js';
import { getTaskCustomerList } from '@/api/task.js';
import callRecordApi from '@/api/callRecord.js';
import smsRecordApi from '@/api/smsRecord.js';
import { getPendingRequests, updateRequestStatus, getInstantRequestList } from '@/api/instantRequest.js';
import { userApi } from '@/api/user.js';
		
		export default {

		data() {
			return {
			taskList: [],
			instantRequestList: [], // 一键请求列表
			loading: false,
			userId: null, // 当前登录用户ID
			taskStats: {
				total: 0,
				running: 0,
				completed: 0
			},
			currentFilter: 'all', // 当前过滤状态: 'all', 'running', 'completed'
				sendingTasks: [], // 正在发送短信/拨号的任务ID列表
				defaultInterval: 5, // 默认发送间隔（秒）
				intervalEditorVisible: false, // 时间间隔编辑器是否可见
				currentEditTask: null, // 当前正在编辑的任务
				intervalType: 'fixed', // 间隔类型：'fixed' 或 'random'
				fixedInterval: 5, // 固定间隔时间
				randomMin: 1, // 随机间隔最小值
				randomMax: 5, // 随机间隔最大值
				callTimeout: 300000, // 通话超时时间（5分钟）
				tagSelectorVisible: false, // 标签选择器是否可见
				currentCustomer: null, // 当前正在打标签的客户
				currentCallRecord: null, // 当前通话记录
				selectedTag: '', // 当前选择的标签
				phoneStatusTags: [], // 电话状态标签列表
				userDefinedTags: [], // 用户自定义标签列表
				pendingCallNext: null, // 待执行的下一个拨号回调
				currentTaskId: null, // 当前任务ID
				// App内悬浮窗相关
				floatingWindowVisible: false, // 悬浮窗是否可见
				floatingData: { // 悬浮窗显示的数据
					customerName: '',
					phone: '',
					consumptionAmount: null,
					remark: ''
				},
			instantRequestTimer: null, // 一键拨号/短信轮询定时器
			isProcessingInstantRequest: false, // 是否正在处理一键请求
			// 分页相关
			taskPageNum: 1, // 任务列表当前页
			taskPageSize: 10, // 任务列表每页数量
			taskTotal: 0, // 任务列表总数
			instantPageNum: 1, // 一键请求当前页
			instantPageSize: 10, // 一键请求每页数量
			instantTotal: 0, // 一键请求总数
			// SIM卡相关
			simCards: [], // SIM卡列表
			currentSimSlot: -1, // 当前选择的SIM卡槽 (-1表示默认)
			simSelectorVisible: false, // SIM卡选择器是否可见
			pendingCallData: null, // 待拨打的电话数据
			isSettingMode: false, // 是否为设置模式
		}
	},
			computed: {
				// 过滤后的任务列表（包含任务和一键请求）
				filteredTaskList() {
					// 合并任务和一键请求
					const allItems = [
						...this.taskList.map(task => ({ ...task, itemType: 'task' })),
						...this.instantRequestList.map(req => ({ ...req, itemType: 'instantRequest' }))
					];
					
					if (this.currentFilter === 'all') {
						return allItems;
					} else if (this.currentFilter === 'running') {
						return allItems.filter(item => {
							if (item.itemType === 'task') {
								return item.taskStatus === '2';
							} else {
								return item.status === '1'; // 处理中
							}
						});
					} else if (this.currentFilter === 'completed') {
						return allItems.filter(item => {
							if (item.itemType === 'task') {
								return item.taskStatus === '3';
							} else {
								return item.status === '2' || item.status === '3'; // 已完成或失败
							}
						});
					}
					return allItems;
				}
			},
		onLoad() {
			this.loadTaskList();
			this.loadPhoneStatusTags();
			this.loadUserDefinedTags();
			// 获取SIM卡列表
			this.getSIMCards();
			// 启动一键请求轮询
			this.startInstantRequestPolling();
		},
			onShow() {
				// 页面显示时刷新数据并检查正在进行的通话
				this.loadTaskList();
				this.checkActiveCalls();
				// 重新启动轮询
				this.startInstantRequestPolling();
			},
			onHide() {
				// 页面隐藏时保留所有任务，但停止轮询
				this.stopInstantRequestPolling();
			},
			onUnload() {
				// 页面卸载时清理任务和轮询
				this.sendingTasks = [];
				this.stopInstantRequestPolling();
			},
		methods: {
			// 获取当前登录用户ID
			async getUserId() {
				try {
					const result = await userApi.getUserInfo();
					if (result.code === 200 && result.user) {
						this.userId = result.user.userId;
						console.log('获取到用户ID:', this.userId);
					}
				} catch (error) {
					console.error('获取用户信息失败:', error);
					// 如果获取失败，尝试从本地存储读取
					const storedUserId = uni.getStorageSync('userId');
					if (storedUserId) {
						this.userId = storedUserId;
					}
				}
			},
			
			// 过滤任务列表
			filterTasks(filterType) {
				this.currentFilter = filterType;
			},
			
			// 日期格式化函数 - 将 Date 对象格式化为 yyyy-MM-dd HH:mm:ss
			formatDateTime(date) {
				if (!date) return null;
				const d = new Date(date);
				const year = d.getFullYear();
				const month = String(d.getMonth() + 1).padStart(2, '0');
				const day = String(d.getDate()).padStart(2, '0');
				const hours = String(d.getHours()).padStart(2, '0');
				const minutes = String(d.getMinutes()).padStart(2, '0');
				const seconds = String(d.getSeconds()).padStart(2, '0');
				return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
			},
			
			// 截断错误消息 - 确保不超过数据库字段长度
			truncateErrorMsg(errorMsg, maxLength = 2000) {
				if (!errorMsg) return '';
				if (errorMsg.length <= maxLength) return errorMsg;
				return errorMsg.substring(0, maxLength - 3) + '...';
			},
			
			// 加载任务列表
			async loadTaskList() {
				this.loading = true;
				try {
					// 确保已获取用户ID
					if (!this.userId) {
						await this.getUserId();
					}
					
					// 并行加载任务和一键请求（支持分页）
					const [taskResponse, instantResponse] = await Promise.all([
						get('/system/task/list', {
							pageNum: this.taskPageNum,
							pageSize: this.taskPageSize,
							createUserId: this.userId // 传入当前登录用户ID，只查询自己的任务
						}, { showLoading: false }),
						getInstantRequestList({ 
							pageNum: this.instantPageNum,
							pageSize: this.instantPageSize 
						})
					]);
						
					this.taskList = taskResponse.rows || [];
					this.taskTotal = taskResponse.total || 0;
					this.instantRequestList = instantResponse.rows || [];
					this.instantTotal = instantResponse.total || 0;
					this.calculateStats();
				} catch (error) {
					console.error('加载列表失败:', error);
					uni.showToast({
						title: error.message || '加载失败',
						icon: 'none',
						duration: 1000
					});
					} finally {
						this.loading = false;
					}
				},
				
			// 计算任务统计（包含任务和一键请求）
			calculateStats() {
				// 任务统计 - 使用total而不是length（因为有分页）
				const taskTotal = this.taskTotal || 0;
				const taskRunning = this.taskList.filter(task => task.taskStatus === '2').length;
				const taskCompleted = this.taskList.filter(task => task.taskStatus === '3').length;
				
				// 一键请求统计
				const requestTotal = this.instantTotal || 0;
				const requestRunning = this.instantRequestList.filter(req => req.status === '1').length; // 处理中
				const requestCompleted = this.instantRequestList.filter(req => req.status === '2' || req.status === '3').length; // 已完成或失败
				
				// 合并统计 - 注意：running和completed只统计当前页，total显示全部
				this.taskStats.total = taskTotal + requestTotal;
				this.taskStats.running = taskRunning + requestRunning;
				this.taskStats.completed = taskCompleted + requestCompleted;
			},
				
				// 获取状态样式类
				getStatusClass(status) {
					const statusMap = {
						'1': 'status-pending',
						'2': 'status-running',
						'3': 'status-completed',
						'4': 'status-cancelled'
					};
					return statusMap[status] || 'status-pending';
				},
				
				// 获取状态文本
				getStatusText(status) {
					const statusMap = {
						'1': '待处理',
						'2': '进行中',
						'3': '已完成',
						'4': '已取消'
					};
					return statusMap[status] || '未知';
				},
				
				// 格式化时间
				formatTime(timeStr) {
					if (!timeStr) return '';
					const date = new Date(timeStr);
					return date.toLocaleString('zh-CN', {
						year: 'numeric',
						month: '2-digit',
						day: '2-digit',
						hour: '2-digit',
						minute: '2-digit'
					});
				},
				
		// 处理列表项点击
		handleItemClick(item) {
			if (item.itemType === 'task') {
				this.viewTaskDetail(item);
			} else if (item.itemType === 'instantRequest') {
				this.viewInstantRequestDetail(item);
			}
		},
		
		// 任务列表上一页
		taskPrevPage() {
			if (this.taskPageNum > 1) {
				this.taskPageNum--;
				this.loadTaskList();
			}
		},
		
		// 任务列表下一页
		taskNextPage() {
			const maxPage = Math.ceil(this.taskTotal / this.taskPageSize);
			if (this.taskPageNum < maxPage) {
				this.taskPageNum++;
				this.loadTaskList();
			}
		},
		
		// 一键请求上一页
		instantPrevPage() {
			if (this.instantPageNum > 1) {
				this.instantPageNum--;
				this.loadTaskList();
			}
		},
		
		// 一键请求下一页
		instantNextPage() {
			const maxPage = Math.ceil(this.instantTotal / this.instantPageSize);
			if (this.instantPageNum < maxPage) {
				this.instantPageNum++;
				this.loadTaskList();
			}
		},
		
		// 判断是否为批量任务（根据客户数量判断）
		isBatchTask(item) {
			// 如果客户数量大于1，认为是批量任务
			return item.customerCount && item.customerCount > 1;
		},
				
				// 查看任务详情
				viewTaskDetail(task) {
					uni.navigateTo({
						url: `/pages/taskDetail/taskDetail?taskId=${task.id}`
					});
				},
				
				// 查看一键请求详情
				viewInstantRequestDetail(request) {
					let detailText = `手机号：${request.phone}\n`;
					detailText += `请求类型：${request.requestType === '1' ? '拨号' : '短信'}\n`;
					if (request.requestType === '2' && request.smsContent) {
						detailText += `短信内容：${request.smsContent}\n`;
					}
					detailText += `状态：${this.getInstantRequestStatusText(request.status)}\n`;
					if (request.executeTime) {
						detailText += `执行时间：${this.formatTime(request.executeTime)}\n`;
					}
					if (request.errorMsg) {
						detailText += `错误信息：${request.errorMsg}`;
					}
					
					uni.showModal({
						title: '一键请求详情',
						content: detailText,
						showCancel: false
					});
				},
				
				// 获取一键请求状态样式类
				getInstantRequestStatusClass(status) {
					const statusMap = {
						'0': 'status-pending',    // 待处理
						'1': 'status-running',    // 处理中
						'2': 'status-completed',  // 已完成
						'3': 'status-cancelled'   // 失败
					};
					return statusMap[status] || 'status-pending';
				},
				
				// 获取一键请求状态文本
				getInstantRequestStatusText(status) {
					const statusMap = {
						'0': '待处理',
						'1': '处理中',
						'2': '已完成',
						'3': '失败'
					};
					return statusMap[status] || '未知';
				},
				
		// 开始任务自动拨号
		async startTaskAutoCall(task) {
			try {
				// 获取任务关联的客户列表
				const customerResponse = await getTaskCustomerList(task.id, {pageSize: 9999});
				const customers = customerResponse.rows || [];
					
				if (customers.length === 0) {
					uni.showToast({
						title: '暂无客户数据',
						icon: 'none',
						duration: 1000
					});
					return;
				}
					
				// 过滤出有效的手机号码
				const validCustomers = customers.filter(c => c.phone && /^1[3-9]\d{9}$/.test(c.phone));
				console.log("有效号码",validCustomers);
				if (validCustomers.length === 0) {
					uni.showToast({
						title: '暂无有效的手机号码',
						icon: 'none',
						duration: 1000
					});
					return;
				}
				
				// 获取该任务的通话记录，找出已拨打过的客户
				let calledCustomerIds = [];
				try {
					const recordResponse = await callRecordApi.getCallRecordList({
						taskId: task.id,
						pageSize: 9999
					});
					const callRecords = recordResponse.rows || [];
					calledCustomerIds = callRecords.map(record => record.relationId).filter(id => id);
					console.log(`该任务已拨打过${calledCustomerIds.length}个客户`);
				} catch (error) {
					console.warn('获取通话记录失败，将拨打所有客户:', error);
				}
				
				// 过滤出未拨打的客户
				let customersToCall = validCustomers.filter(c => !calledCustomerIds.includes(c.id));
				
				// 如果所有客户都拨打过了，从头开始
				if (customersToCall.length === 0) {
					console.log('所有客户都已拨打过，从头开始');
					customersToCall = validCustomers;
					uni.showToast({
						title: '所有客户已拨打，重新开始',
						icon: 'none',
						duration: 1500
					});
				} else {
					console.log(`找到${customersToCall.length}个未拨打的客户`);
				}
						
				// 更新任务状态为进行中（2）
				await put('/system/task', {
					id: task.id,
					taskStatus: '2'
				});
				task.taskStatus = '2';
				this.calculateStats(); // 更新统计数据
				
					// 添加到发送任务列表
					this.sendingTasks.push(task.id);
						
				// 根据数量判断是批量还是单个，显示不同提示
				const isBatch = customersToCall.length > 1;
				const actionText = isBatch ? '批量拨打' : '拨打';
				uni.showToast({
					title: `开始${actionText}(${customersToCall.length}个号码)`,
					icon: 'none',
					duration: 1000
				});
					
				// 开始自动拨号，传入整个任务对象以获取正确的间隔设置
				this.startAutoCall(customersToCall, task.id, task);
			} catch (error) {
				console.error('获取客户列表失败:', error);
				uni.showToast({
					title: error.message || '获取客户列表失败',
					icon: 'none',
					duration: 1000
				});
			}
		},
				
				// 自动拨号功能
				startAutoCall(customers, taskId, task) {
					let index = 0;
					const total = customers.length;
					
					console.log(`开始自动拨号，总共${total}个号码`);
					
					// 定义拨打下一个号码的函数
					const callNext = async () => {
						try {
							// App端检查页面实例是否仍然有效
							// #ifdef APP-PLUS
							if (!this || !this.$el) {
								console.warn('页面实例已销毁，停止拨号');
								this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
								return;
							}
							// #endif
							
						if (index >= total || !this.sendingTasks.includes(taskId)) {
							// 拨打完成或已终止
							this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
							
							// 如果是正常完成才提示和更新状态
							if (index >= total) {
								// 更新任务状态为已完成（3）
								try {
									await put('/system/task', {
										id: taskId,
										taskStatus: '3'
									});
									task.taskStatus = '3';
									this.calculateStats(); // 更新统计数据
								} catch (error) {
									console.error('更新任务状态失败:', error);
								}
								
								uni.showToast({
									title: `拨打完成(${total}个号码)`,
									icon: 'success',
									duration: 1000
								});
							}
							return;
						}
							
							const customer = customers[index];
							console.log(`准备拨打第${index + 1}个号码: ${customer.phone}`);
							
							// 定义通话结束回调函数
							const callNextCustomer = async () => {
								console.log("通话结束，准备拨打下一个");
								index++;
								
								// 如果还有下一个号码，按设置的间隔时间拨打
								if (index < total && this.sendingTasks.includes(taskId)) {
									const intervalTime = this.getNextInterval(task);
									console.log(`等待${intervalTime}秒后拨打下一个号码`);
									setTimeout(() => {
										callNext();
									}, intervalTime * 1000);
							} else {
								// 所有号码拨打完成
								this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
								if (index >= total) {
									// 更新任务状态为已完成（3）
									try {
										await put('/system/task', {
											id: taskId,
											taskStatus: '3'
										});
										task.taskStatus = '3';
										this.calculateStats(); // 更新统计数据
									} catch (error) {
										console.error('更新任务状态失败:', error);
									}
									
									uni.showToast({
										title: `拨打完成(${total}个号码)`,
										icon: 'success',
										duration: 1000
									});
								}
							}
							};
							
							// 拨打当前号码
							this.makePhoneCallWithRecording(customer, taskId, callNextCustomer, task);
							
						} catch (error) {
							console.error('拨号过程出错:', error);
							this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
						}
					};
					
					// 开始拨打第一个号码
					callNext();
				},
				
			// 请求电话状态权限
			async requestPhoneStatePermission() {
				try {
					// #ifdef APP-PLUS
					if (plus.os.name === 'Android') {
						const main = plus.android.runtimeMainActivity();
						const PackageManager = plus.android.importClass('android.content.pm.PackageManager');
						const Build = plus.android.importClass('android.os.Build');
						
						// Android 6.0 及以上需要动态请求权限
						if (Build.VERSION.SDK_INT >= 23) {
							const READ_PHONE_STATE = 'android.permission.READ_PHONE_STATE';
							const result = main.checkSelfPermission(READ_PHONE_STATE);
							
							if (result !== PackageManager.PERMISSION_GRANTED) {
								console.log('请求电话状态权限...');
								main.requestPermissions([READ_PHONE_STATE], 1003);
								
								// 等待权限结果
								return new Promise((resolve) => {
									setTimeout(() => {
										const newResult = main.checkSelfPermission(READ_PHONE_STATE);
										if (newResult === PackageManager.PERMISSION_GRANTED) {
											console.log('✅ 电话状态权限已授予');
											resolve(true);
										} else {
											console.log('❌ 电话状态权限被拒绝');
											resolve(false);
										}
									}, 1000);
								});
							} else {
								console.log('✅ 已有电话状态权限');
								return true;
							}
						}
					}
					// #endif
					return true;
				} catch (error) {
					console.error('请求电话状态权限失败:', error);
					return false;
				}
			},
			
			// 获取SIM卡列表
			async getSIMCards() {
				try {
					// 先请求权限
					const hasPermission = await this.requestPhoneStatePermission();
					if (!hasPermission) {
						console.warn('⚠️ 没有电话状态权限，无法获取SIM卡信息');
						return;
					}
					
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
								
								// 从本地存储加载之前的选择
								const savedSimSlot = uni.getStorageSync('selectedSimSlot');
								
								// 如果只有一张卡，默认选择
								if (simList.length === 1) {
									this.currentSimSlot = simList[0].slotIndex;
									console.log(`只有一张卡，默认选择卡槽 ${this.currentSimSlot}`);
								} else if (savedSimSlot !== undefined && savedSimSlot !== null && savedSimSlot !== '') {
									// 多张卡且之前有选择，恢复之前的选择
									const savedSlot = parseInt(savedSimSlot);
									// 验证保存的卡槽是否仍然有效
									if (simList.some(sim => sim.slotIndex === savedSlot)) {
										this.currentSimSlot = savedSlot;
										console.log(`恢复之前的选择: 卡槽 ${this.currentSimSlot}`);
									} else {
										console.log('之前选择的卡槽已无效，需要重新选择');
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
			},
			
			// 显示SIM卡选择器
			showSimSelector(customer, taskId, onCallEnd, task) {
				this.isSettingMode = false;
				this.pendingCallData = { customer, taskId, onCallEnd, task };
				this.simSelectorVisible = true;
			},
			
			// 打开SIM卡设置（从顶部按钮）
			openSimSettings() {
				this.isSettingMode = true;
				this.simSelectorVisible = true;
				
				// 显示提示
				uni.showToast({
					title: '请选择拨号卡',
					icon: 'none',
					duration: 1500
				});
			},
			
			// 选择SIM卡
			selectSIMCard(slotIndex) {
				this.currentSimSlot = slotIndex;
				
				// 保存选择到本地存储
				uni.setStorageSync('selectedSimSlot', slotIndex);
				console.log(`已选择SIM卡槽: ${slotIndex}`);
				
				// 显示提示
				const simCard = this.simCards.find(sim => sim.slotIndex === slotIndex);
				const cardName = simCard ? simCard.displayName : `卡${slotIndex + 1}`;
				uni.showToast({
					title: `已切换至${cardName}`,
					icon: 'success',
					duration: 1500
				});
				
				this.simSelectorVisible = false;
				
				// 如果不是设置模式，继续拨打电话
				if (!this.isSettingMode && this.pendingCallData) {
					const { customer, taskId, onCallEnd, task } = this.pendingCallData;
					this.makePhoneCallWithSIM(customer, taskId, onCallEnd, task);
					this.pendingCallData = null;
				}
				
				this.isSettingMode = false;
			},
			
			// 取消SIM卡选择
			cancelSimSelection() {
				this.simSelectorVisible = false;
				this.isSettingMode = false;
				this.pendingCallData = null;
			},
			
			// 拨打电话并录音
			makePhoneCallWithRecording(customer, taskId, onCallEnd, task) {
				// 检查是否有多张SIM卡且未选择
				if (this.simCards.length > 1 && this.currentSimSlot === -1) {
					// 显示SIM卡选择器
					this.showSimSelector(customer, taskId, onCallEnd, task);
					return;
				}
				
				// 继续拨打电话
				this.makePhoneCallWithSIM(customer, taskId, onCallEnd, task);
			},
			
			// 使用指定SIM卡拨打电话
			makePhoneCallWithSIM(customer, taskId, onCallEnd, task) {
					console.log(`开始拨打给${customer.phone}`);
					
					// 创建通话记录
					const callRecord = {
						relationId: customer.id,
						customerName: customer.customerName || '未知客户',
						phone: customer.phone,
						callDuration: 0,
						callRecordingUrl: null,
						taskId: taskId,
						batchNo: customer.batchNo || null,
						tags: customer.tags || null,
						consumptionAmount: customer.consumptionAmount,
						recordingStarted: false,  // 标记录音是否已启动
						callStartTime: Date.now(),  // 记录通话开始时间戳
						callStartTimeDate: new Date()  // 记录完整时间对象
					};
					console.log('consumptionAmount', callRecord.consumptionAmount);
					console.log('通话开始时间:', new Date(callRecord.callStartTime).toLocaleString());
					
				// 显示悬浮窗（传入客户名称、电话、消费金额、备注）
				this.showFloatingWindow(customer.customerName || '未知客户', customer.phone, customer.consumptionAmount, customer.customerRemark);
				
				// 上报实时通话状态到服务器
				this.reportActiveCall(customer, taskId, task);
					
					// 使用Intent进行拨号，支持指定SIM卡（Android App端）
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
							
							// 指定SIM卡槽（注意：部分厂商可能不支持）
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
						
						// 显示提示：引导用户点击系统录音按钮
						uni.showToast({
							title: '请在通话界面点击录音按钮',
							icon: 'none',
							duration: 3000
						});
						
						// 不在这里启动录音，等检测到通话开始后再启动
						// 开始监听通话状态
						this.startCallStatusMonitoring(callRecord, () => {
							// 通话结束，保存记录
							console.log('consumptionAmount', callRecord.consumptionAmount);
							this.saveCallRecord(callRecord);
							console.log("通话结束，保存记录");
							
							// 清除实时通话状态
							this.clearActiveCall();
							
							onCallEnd();
						}, customer, taskId, task);
						
					} catch (error) {
						console.error(`拨打电话失败(${customer.phone}):`, error);
						this.saveCallRecord(callRecord);
						
						// 清除实时通话状态
						this.clearActiveCall();
						
						onCallEnd();
					}
				},
				
			// 开始录音（Android原生通话录音）
			startCallRecording(callRecord, onSuccess) {
				try {
					// #ifdef APP-PLUS
					if (plus.os.name === 'Android') {
					console.log('开始Android原生通话录音');
					
					// 检查录音权限
					const main = plus.android.runtimeMainActivity();
					const PackageManager = plus.android.importClass('android.content.pm.PackageManager');
					const RECORD_AUDIO = 'android.permission.RECORD_AUDIO';
					const hasPermission = main.checkSelfPermission(RECORD_AUDIO);
					
					if (hasPermission !== PackageManager.PERMISSION_GRANTED) {
						console.error('❌ 缺少录音权限');
						uni.showToast({
							title: '缺少录音权限',
							icon: 'none',
							duration: 2000
						});
						if (onSuccess) onSuccess();
						return;
					}
					
					console.log('✅ 录音权限已授予');
					
					// 导入Android类
					const MediaRecorder = plus.android.importClass('android.media.MediaRecorder');
					const File = plus.android.importClass('java.io.File');
					const AudioSource = plus.android.importClass('android.media.MediaRecorder$AudioSource');
					
					// 创建录音文件路径（先创建）
					const timestamp = new Date().getTime();
					const fileName = `call_${timestamp}.m4a`;  // 改为.m4a格式
					
					// 使用应用私有目录（复用已有的main变量）
					const filesDir = main.getFilesDir();
						const recordingsDir = new File(filesDir, 'recordings');
						
						// 确保目录存在
						if (!recordingsDir.exists()) {
							recordingsDir.mkdirs();
						}
						
						const outputFile = new File(recordingsDir, fileName);
						const outputPath = outputFile.getAbsolutePath();
						
						console.log('录音文件路径:', outputPath);
						
						// 创建MediaRecorder实例
						const recorder = new MediaRecorder();
						
				// 尝试不同的音频源，按优先级排序
				// 注意：VOICE_CALL在大部分设备上被限制，建议直接使用MIC
				let audioSourceSet = false;
				let usedAudioSource = null;
				const audioSources = [
					{ name: 'MIC', value: 1 },                  // 麦克风（单向，但最稳定）- 优先使用
					{ name: 'VOICE_COMMUNICATION', value: 7 },  // 语音通信（部分设备支持）
					{ name: 'VOICE_CALL', value: 4 }            // 通话录音（双向，但大部分设备已被限制）
				];
					
					for (let source of audioSources) {
						try {
							console.log(`尝试使用音频源: ${source.name} (${source.value})`);
							recorder.setAudioSource(source.value);
							audioSourceSet = true;
							usedAudioSource = source.name;
							console.log(`✅ 成功设置音频源: ${source.name}`);
							
							// 显示提示
							uni.showToast({
								title: `音频源: ${source.name}`,
								icon: 'none',
								duration: 2000
							});
							break;
						} catch (e) {
							console.warn(`❌ 音频源 ${source.name} 不可用:`, e.message);
							// 如果设置失败，需要重新创建recorder
							if (source !== audioSources[audioSources.length - 1]) {
								try {
									recorder.reset();
								} catch (resetError) {
									// 忽略reset错误
								}
							}
						}
					}
					
					if (!audioSourceSet) {
						console.error('❌ 所有音频源都不可用');
						uni.showToast({
							title: '设备不支持录音',
							icon: 'none',
							duration: 2000
						});
						if (onSuccess) onSuccess();
						return;
					}
					
					// 保存使用的音频源信息
					callRecord.audioSource = usedAudioSource;
						
						// 设置输出格式
						recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
						
						// 设置音频编码器
						recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
						
						// 设置采样率和比特率
						recorder.setAudioSamplingRate(44100);  // 提高采样率
						recorder.setAudioEncodingBitRate(128000);  // 提高比特率
						recorder.setAudioChannels(1);  // 单声道
						
						// 设置输出文件
						recorder.setOutputFile(outputPath);
						
						// 准备录音
						try {
							recorder.prepare();
							console.log('录音准备完成');
						} catch (prepareError) {
							console.error('录音准备失败:', prepareError);
							if (onSuccess) onSuccess();
							return;
						}
						
						// 开始录音
						try {
							recorder.start();
							console.log('通话录音已开始');
							
							// 保存录音器引用和文件路径
							callRecord.nativeRecorder = recorder;
							callRecord.recordingFilePath = outputPath;
							callRecord.recordingStartTime = Date.now();
							
							if (onSuccess) onSuccess();
						} catch (startError) {
							console.error('录音启动失败:', startError);
							try {
								recorder.release();
							} catch (e) {}
							if (onSuccess) onSuccess();
						}
						
					} else {
						// iOS或其他平台使用uni录音API（无法录制通话）
						console.warn('iOS平台不支持通话录音');
						if (onSuccess) onSuccess();
					}
					// #endif
					
					// #ifndef APP-PLUS
					console.warn('非APP平台不支持通话录音');
					if (onSuccess) onSuccess();
					// #endif
					
				} catch (error) {
					console.error('启动通话录音失败:', error);
					if (onSuccess) onSuccess();
				}
			},
			
			// 停止录音
			stopCallRecording(callRecord) {
				try {
					// #ifdef APP-PLUS
					if (plus.os.name === 'Android' && callRecord.nativeRecorder) {
						console.log('停止通话录音');
						console.log(`使用的音频源: ${callRecord.audioSource || '未知'}`);
						
						try {
							// 计算录音时长
							const recordingDuration = callRecord.recordingStartTime 
								? (Date.now() - callRecord.recordingStartTime) / 1000 
								: 0;
							console.log(`录音时长: ${recordingDuration}秒`);
							
							// 只有录音超过1秒才停止（避免停止未真正开始的录音）
							if (recordingDuration > 1) {
								// 停止录音
								callRecord.nativeRecorder.stop();
								console.log('录音已停止');
							} else {
								console.warn('⚠️ 录音时间过短，可能未正常启动');
							}
							
							// 释放资源
							callRecord.nativeRecorder.release();
							console.log('录音资源已释放');
							
							// 检查文件是否存在且大小大于0
							if (callRecord.recordingFilePath) {
								const File = plus.android.importClass('java.io.File');
								const file = new File(callRecord.recordingFilePath);
								
								if (file.exists()) {
									const fileSize = file.length();
									const fileSizeKB = (fileSize / 1024).toFixed(2);
									console.log(`📁 录音文件大小: ${fileSize} bytes (${fileSizeKB} KB)`);
									
									if (fileSize > 0) {
										// 将文件路径保存到callRecordingUrl字段
										callRecord.callRecordingUrl = callRecord.recordingFilePath;
										console.log('✅ 通话录音已保存:', callRecord.recordingFilePath);
										
										// 显示成功提示
										uni.showToast({
											title: `录音成功 ${fileSizeKB}KB`,
											icon: 'success',
											duration: 1500
										});
									} else {
										console.error('❌ 录音文件为空(0字节)');
										console.error(`   音频源: ${callRecord.audioSource}`);
										console.error('   可能原因: 设备不支持该音频源录音或权限被限制');
										callRecord.callRecordingUrl = null;
										
										// 显示警告提示
										uni.showToast({
											title: `录音失败: ${callRecord.audioSource}不可用`,
											icon: 'none',
											duration: 2000
										});
										
										// 删除空文件
										try {
											file.delete();
										} catch (delError) {}
									}
								} else {
									console.warn('⚠️ 录音文件不存在');
									callRecord.callRecordingUrl = null;
								}
							}
							
						} catch (e) {
							console.error('停止录音时出错:', e);
							// 尝试释放资源
							try {
								if (callRecord.nativeRecorder) {
									callRecord.nativeRecorder.release();
								}
							} catch (releaseError) {}
							callRecord.callRecordingUrl = null;
						}
					}
					// #endif
				} catch (error) {
					console.error('停止录音失败:', error);
				}
			},
				
				// 开始监听通话状态
				startCallStatusMonitoring(callRecord, onCallEnd, customer, taskId, task) {
					const startTime = Date.now();
					let isCallActive = true;
					
					console.log(`开始监听通话状态: ${callRecord.phone}`);
					
				// 显示通话开始提示
				uni.showToast({
					title: `正在拨打 ${callRecord.phone}`,
					icon: 'none',
					duration: 1000
				});
					
				// 使用固定时间间隔，5分钟后自动继续下一个号码
				const timeoutTimer = setTimeout(() => {
					if (isCallActive) {
						console.log('通话时间到，自动继续下一个号码');
						isCallActive = false;
						
						// 停止录音（如果已启动）
						if (callRecord.recordingStarted) {
							this.stopCallRecording(callRecord);
						}
						
						// 计算通话时长
						const elapsed = Date.now() - startTime;
						callRecord.callDuration = Math.floor(elapsed / 1000);
						callRecord.callEndTime = Date.now();  // 记录通话结束时间
							
					// 显示超时提示
					uni.showToast({
						title: `通话超时，正在查找录音...`,
						icon: 'none',
						duration: 1500
					});
					
					// 延迟3秒后查找系统录音文件
					setTimeout(async () => {
						await this.searchCallRecordingFile(callRecord);
						
						// 清除实时通话状态
						this.clearActiveCall();
						
						// 检查是否需要打标签
						if (task && task.enableTagging === '1') {
							// 显示标签选择器
							this.showTagSelector(customer, callRecord, onCallEnd, taskId);
						} else {
							// 关闭打标签，默认设置为"已拨号"
							callRecord.tags = '已拨号';
							console.log('打标签已关闭，默认设置标签为: 已拨号');
							
							// 直接执行下一个拨号
							setTimeout(() => {
								onCallEnd();
							}, 100);
						}
					}, 3000); // 延迟3秒等待系统保存录音文件
						}
					}, this.callTimeout); // 使用配置的超时时间
					
				// 同时尝试检测通话状态，如果检测到通话结束则提前继续
				const statusTimer = setInterval(() => {
					if (!isCallActive) return;
					
					// 检查通话状态
					this.getCallStatus((status) => {
						console.log(`当前电话状态: ${status}`);
						
						// 状态说明: 0=IDLE(空闲), 1=RINGING(响铃), 2=OFFHOOK(通话中)
						
						// 如果检测到通话开始(OFFHOOK状态)且录音未启动，则启动录音
						if (status === 2 && !callRecord.recordingStarted) {
							console.log('检测到通话建立，启动录音');
							callRecord.recordingStarted = true;
							this.startCallRecording(callRecord, () => {
								console.log('通话录音已启动');
							});
						}
						
					// 如果状态为空闲(0)或错误(-1)，认为通话结束
					if (status === 0 || status === -1) {
						if (isCallActive) {
						console.log('检测到通话结束，提前继续下一个号码');
						clearInterval(statusTimer);
						clearTimeout(timeoutTimer);
						isCallActive = false;
						
						// 停止录音（如果已启动）
						if (callRecord.recordingStarted) {
							this.stopCallRecording(callRecord);
						}
						
						// 计算通话时长
						const elapsed = Date.now() - startTime;
						callRecord.callDuration = Math.floor(elapsed / 1000);
						callRecord.callEndTime = Date.now();  // 记录通话结束时间
							
					// 显示通话结束提示
					uni.showToast({
						title: `通话结束，正在查找录音...`,
						icon: 'success',
						duration: 1500
					});
					
					// 延迟3秒后查找系统录音文件
					setTimeout(async () => {
						await this.searchCallRecordingFile(callRecord);
						
						// 清除实时通话状态
						this.clearActiveCall();
						
						// 检查是否需要打标签
						if (task && task.enableTagging === '1') {
							// 显示标签选择器
							this.showTagSelector(customer, callRecord, onCallEnd, taskId);
						} else {
							// 关闭打标签，默认设置为"已拨号"
							callRecord.tags = '已拨号';
							console.log('打标签已关闭，默认设置标签为: 已拨号');
							
							// 直接执行下一个拨号
							setTimeout(() => {
								onCallEnd();
							}, 100);
						}
					}, 3000); // 延迟3秒等待系统保存录音文件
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
						
						// 注册电话状态变化监听器
						let receiver = plus.android.implements('io.dcloud.android.content.BroadcastReceiver', {
							onReceive: (context, intent) => {
								plus.android.importClass(intent);
								let status = telManager.getCallState();
								callback(status);
							}
						});
						
						let IntentFilter = plus.android.importClass("android.content.IntentFilter");
						let filter = new IntentFilter();
						filter.addAction(telephonyManager.ACTION_PHONE_STATE_CHANGED);
						maintest.registerReceiver(receiver, filter);
						
					} catch (error) {
						console.error('获取电话状态失败:', error);
						callback(-1);
					}
				},
				
			// 保存通话记录
			async saveCallRecord(callRecord) {
				try {
					// 如果有录音文件，先上传
					if (callRecord.callRecordingUrl) {
						console.log('准备上传录音文件:', callRecord.callRecordingUrl);
						const uploadedUrl = await this.uploadRecording(callRecord.callRecordingUrl);
						if (uploadedUrl) {
							callRecord.callRecordingUrl = uploadedUrl;
							console.log('录音上传成功，URL:', uploadedUrl);
						} else {
							console.warn('录音上传失败，将保存本地路径');
						}
					}
					
					// 如果tags为空，默认设置为"已拨号"
					if (!callRecord.tags || callRecord.tags.trim() === '') {
						callRecord.tags = '已拨号';
						console.log('tags为空，默认设置为: 已拨号');
					}
					
					// 调用API保存通话记录
					console.log('保存通话记录', callRecord.tags);
					const response = await callRecordApi.createCallRecord(callRecord);
					console.log('通话记录保存成功');
					
					// 返回保存后的记录ID（如果API返回了）
					if (response && response.data && response.data.callRecordId) {
						callRecord.callRecordId = response.data.callRecordId;
						console.log('通话记录ID:', callRecord.callRecordId);
						return response.data.callRecordId;
					}
					
					return null;
				} catch (error) {
					console.error('保存通话记录失败:', error);
					return null;
				}
			},
			
			// 上传录音文件
			async uploadRecording(filePath) {
				try {
					return new Promise((resolve, reject) => {
						// 处理Android原生文件路径
						let uploadPath = filePath;
						
						// #ifdef APP-PLUS
						if (plus.os.name === 'Android' && filePath) {
							// 如果是绝对路径（/data/ 或 /storage/ 开头）且不是file://格式，则添加file://前缀
							if ((filePath.startsWith('/data/') || filePath.startsWith('/storage/')) && !filePath.startsWith('file://')) {
								uploadPath = 'file://' + filePath;
								console.log('转换为file://格式:', uploadPath);
							}
						}
						// #endif
						
						console.log('准备上传录音文件:', uploadPath);
						
						uni.uploadFile({
							url: BASE_URL + '/common/uploads',
							filePath: uploadPath,
							name: 'files',
							header: {
								'Authorization': 'Bearer ' + uni.getStorageSync('token')
							},
							success: (uploadFileRes) => {
								console.log('上传响应:', uploadFileRes);
								if (uploadFileRes.statusCode === 200) {
									const result = JSON.parse(uploadFileRes.data);
									if (result.code === 200) {
										// 从返回的 urls 中获取第一个 URL（urls在根级别）
										const urls = result.urls;
										if (urls) {
											// urls 可能是单个URL字符串或逗号分隔的多个URL
											const urlArray = urls.split(',');
											const uploadedUrl = urlArray[0];
											console.log('录音上传成功，URL:', uploadedUrl);
											resolve(uploadedUrl);
										} else {
											console.error('上传响应中没有urls字段');
											resolve(null);
										}
									} else {
										console.error('上传失败:', result.msg);
										resolve(null);
									}
								} else {
									console.error('上传失败，状态码:', uploadFileRes.statusCode);
									resolve(null);
								}
							},
							fail: (error) => {
								console.error('上传录音文件失败:', error);
								resolve(null);
							}
						});
					});
				} catch (error) {
					console.error('上传录音出错:', error);
					return null;
				}
			},
				
				// 检查活跃的通话
				checkActiveCalls() {
					// 检查是否有正在进行的自动拨号任务
				if (this.sendingTasks.length > 0) {
					console.log('检测到正在进行的自动拨号任务');
					// 显示恢复提示
					uni.showToast({
						title: '检测到正在进行的拨号任务',
						icon: 'none',
						duration: 1000
					});
						
						// 检查是否有拨号任务被中断
						this.sendingTasks.forEach(taskId => {
							const task = this.taskList.find(t => t.id === taskId);
							if (task && task.taskName.includes('电话')) {
								console.log(`恢复拨号任务: ${task.taskName}`);
								// 这里可以添加恢复拨号的逻辑
							}
						});
					}
				},
				
				
				// 判断是否为电话任务
				isPhoneTask(taskName) {
					return taskName && taskName.includes('电话');
				},
				
				// 判断是否为短信任务
				isSmsTask(taskName) {
					return taskName && taskName.includes('短信');
				},
				
				// 获取间隔时间显示文本
				getIntervalDisplayText(task) {
					// 检查是否有随机间隔信息（优先检查randomMin和randomMax）
					if (task.intervalType === 'random' && task.randomMin !== undefined && task.randomMax !== undefined) {
						return `${task.randomMin}~${task.randomMax}秒`;
					}
					
					// 检查randomInterval字段
					if (task.randomInterval !== undefined) {
						// 如果是字符串格式 "1-5"
						if (typeof task.randomInterval === 'string' && task.randomInterval.includes('-')) {
							return `${task.randomInterval}秒`;
						}
						// 如果是数字格式
						if (typeof task.randomInterval === 'number') {
							return `${task.randomInterval}秒`;
						}
					}
					
					// 默认显示固定间隔
					return `${task.interval || this.defaultInterval}秒`;
				},
				
				// 处理间隔类型变化
				onIntervalTypeChange(e) {
					this.intervalType = e.detail.value;
				},
				
				// 显示间隔时间编辑器
				showIntervalEditor(task) {
					this.currentEditTask = task;
					
					// 检查randomInterval字段
					if (task.randomInterval !== undefined) {
						// 如果是字符串格式 "1-5"，解析为随机时间
						if (typeof task.randomInterval === 'string' && task.randomInterval.includes('-')) {
							const parts = task.randomInterval.split('-');
							if (parts.length === 2) {
								const min = parseInt(parts[0]);
								const max = parseInt(parts[1]);
								if (!isNaN(min) && !isNaN(max)) {
									this.intervalType = 'random';
									this.randomMin = min;
									this.randomMax = max;
									this.intervalEditorVisible = true;
									return;
								}
							}
						}
						// 如果是数字格式，设置为固定时间
						if (typeof task.randomInterval === 'number') {
							this.intervalType = 'fixed';
							this.fixedInterval = task.randomInterval;
							this.intervalEditorVisible = true;
							return;
						}
					}
					
					// 检查是否有随机间隔信息
					if (task.intervalType === 'random' && task.randomMin !== undefined && task.randomMax !== undefined) {
						this.intervalType = 'random';
						this.randomMin = task.randomMin;
						this.randomMax = task.randomMax;
					} else {
						this.intervalType = 'fixed';
						this.fixedInterval = task.interval || this.defaultInterval;
					}
					
					// 显示编辑器
					this.intervalEditorVisible = true;
				},
				
				// 更新任务间隔时间
				async updateTaskInterval(task) {
					try {
						// 统一使用randomInterval参数存储和读取
						const interval = task.interval !== null && task.interval !== undefined ? task.interval : (typeof task.randomInterval === 'number' ? task.randomInterval : this.defaultInterval);
						await put('/system/task', {
							id: task.id,
							randomInterval: interval,
							intervalType: 'fixed' // 设置为固定时间模式
						});
						// 更新成功，统一设置回randomInterval参数
						task.randomInterval = interval;
						task.intervalType = 'fixed';
						task.interval = undefined; // 清除旧的interval字段
						// 更新成功，不需要提示
				} catch (error) {
					console.error('更新任务间隔失败:', error);
					uni.showToast({
						title: '更新间隔失败',
						icon: 'none',
						duration: 1000
					});
						// 恢复原值 - 统一使用randomInterval
						if (task.intervalType === 'fixed') {
							task.randomInterval = typeof task.randomInterval === 'number' ? task.randomInterval : this.defaultInterval;
						}
					}
				},
				
				// 短信发送队列
				async sendSmsQueue(customers, taskId, task) {
					let index = 0;
					const total = customers.length;
					
					// 定义发送下一条的函数
					const sendNext = async () => {
						try {
							// App端检查页面实例是否仍然有效
							// #ifdef APP-PLUS
							if (!this || !this.$el) {
								console.warn('页面实例已销毁，停止短信发送');
								this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
								return;
							}
							// #endif
							
							if (index >= total || !this.sendingTasks.includes(taskId)) {
								// 发送完成或已终止
								this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
								
								// 如果是正常完成才提示和更新状态
								if (index >= total) {
									// 更新任务状态为已完成（3）
									try {
										await put('/system/task', {
											id: taskId,
											taskStatus: '3'
										});
										task.taskStatus = '3';
										this.calculateStats(); // 更新统计数据
									} catch (error) {
										console.error('更新任务状态失败:', error);
									}
									
									uni.showToast({
										title: `发送完成(${total}条)`,
										icon: 'success',
										duration: 1000
									});
								}
								return;
							}
							
						const customer = customers[index];
						// 根据任务设置选择短信内容
						let smsContent;
						if (task.useDefaultSms === '1') {
							// 使用客户的默认短信
							smsContent = customer.defaultSmsContent || '您好，这是默认短信内容';
						} else {
							// 使用任务自定义的短信
							smsContent = task.smsContent || '您的业务已处理完成，请及时查看。';
						}
						
						// 创建短信记录对象
						const smsRecord = {
							relationId: customer.id,
							customerName: customer.customerName || '未知客户',
							phone: customer.phone,
							smsContent: smsContent,  // 修改为 smsContent
							taskId: taskId,
							batchNo: customer.batchNo || null,
							tags: customer.tags || null,
							consumptionAmount: customer.consumptionAmount
						};
							
							// 使用原生方式发送短信
							this.sendSms(null, customer.phone, smsContent, async (success) => {
								try {
									if (success) {
										// 发送成功，立即读取聊天历史记录
										this.readSmsHistory(customer.phone, async (chatHistoryJson, chatHistory) => {
											if (chatHistoryJson) {
												console.log(`读取到${customer.phone}的聊天记录:`, chatHistory);
												// 将聊天历史JSON保存到记录中
												smsRecord.replyContent = chatHistoryJson;
											}
											
											// 保存记录
											try {
												await smsRecordApi.createSmsRecord(smsRecord);
												console.log(`已发送短信给${customer.phone} (${index + 1}/${total})`);
											} catch (error) {
												console.error('保存短信记录失败:', error);
											}
										});
									} else {
										console.error(`发送短信失败(${customer.phone})`);
									}
									
									index++;
									
									// 如果还有下一条，按设置的间隔时间发送
									if (index < total && this.sendingTasks.includes(taskId)) {
										const intervalTime = this.getNextInterval(task);
										console.log(`等待${intervalTime}秒后发送下一条短信`);
										setTimeout(() => {
											sendNext();
										}, intervalTime * 1000);
									} else {
										// 所有短信发送完成
										this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
										if (index >= total) {
											// 更新任务状态为已完成（3）
											try {
												await put('/system/task', {
													id: taskId,
													taskStatus: '3'
												});
												task.taskStatus = '3';
												this.calculateStats(); // 更新统计数据
											} catch (error) {
												console.error('更新任务状态失败:', error);
											}
											
											uni.showToast({
												title: `发送完成(${total}条)`,
												icon: 'success',
												duration: 1000
											});
										}
									}
								} catch (error) {
									console.error('保存短信记录失败:', error);
									// 即使保存失败也继续发送下一条
									index++;
									if (index < total && this.sendingTasks.includes(taskId)) {
										const intervalTime = this.getNextInterval(task);
										setTimeout(() => {
											sendNext();
										}, intervalTime * 1000);
									} else {
										this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
									}
								}
							});
							
						} catch (error) {
							console.error('短信发送过程出错:', error);
							this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
						}
					};
					
					// 开始发送第一条短信
					sendNext();
				},
				
				// 获取下一次发送的间隔时间
				getNextInterval(task) {
					// 如果是随机时间模式且有有效的随机范围
					if (task.intervalType === 'random' && task.randomMin !== undefined && task.randomMax !== undefined && task.randomMin < task.randomMax) {
						// 生成随机时间
						return Math.floor(Math.random() * (task.randomMax - task.randomMin + 1)) + task.randomMin;
					}
					
					// 检查randomInterval字段
					if (task.randomInterval !== undefined) {
						// 如果是字符串格式 "1-5"，解析为随机时间
						if (typeof task.randomInterval === 'string' && task.randomInterval.includes('-')) {
							const parts = task.randomInterval.split('-');
							if (parts.length === 2) {
								const min = parseInt(parts[0]);
								const max = parseInt(parts[1]);
								if (!isNaN(min) && !isNaN(max) && min < max) {
									// 生成随机时间
									return Math.floor(Math.random() * (max - min + 1)) + min;
								}
							}
						}
						// 如果是数字格式
						if (typeof task.randomInterval === 'number') {
							return task.randomInterval;
						}
					}
					
					// 默认使用固定间隔
					return task.interval || this.defaultInterval;
				},
				
				// 请求短信权限
				requestSmsPermission(callback) {
					// #ifdef APP-PLUS
					if (plus.os.name === 'Android') {
						const main = plus.android.runtimeMainActivity();
						const PackageManager = plus.android.importClass('android.content.pm.PackageManager');
						const Build = plus.android.importClass('android.os.Build');
						
						// Android 6.0 及以上需要动态请求权限
						if (Build.VERSION.SDK_INT >= 23) {
							const SEND_SMS = 'android.permission.SEND_SMS';
							const READ_SMS = 'android.permission.READ_SMS';
							const result = main.checkSelfPermission(SEND_SMS);
							const readResult = main.checkSelfPermission(READ_SMS);
							
							if (result !== PackageManager.PERMISSION_GRANTED || readResult !== PackageManager.PERMISSION_GRANTED) {
								console.log('请求短信权限...');
								// 请求发送和读取权限
								main.requestPermissions([SEND_SMS, READ_SMS], 1001);
								
								// 等待权限结果
								setTimeout(() => {
									const newResult = main.checkSelfPermission(SEND_SMS);
									const newReadResult = main.checkSelfPermission(READ_SMS);
									if (newResult === PackageManager.PERMISSION_GRANTED && newReadResult === PackageManager.PERMISSION_GRANTED) {
										console.log('短信权限已授予');
										if (callback) callback(true);
									} else {
										console.log('短信权限被拒绝');
										uni.showToast({
											title: '需要短信权限才能发送',
											icon: 'none',
											duration: 2000
										});
										if (callback) callback(false);
									}
								}, 1000);
							} else {
								console.log('已有短信权限');
								if (callback) callback(true);
							}
						} else {
							// Android 6.0 以下直接认为有权限
							if (callback) callback(true);
						}
					} else {
						// iOS 或其他平台
						if (callback) callback(true);
					}
					// #endif
					
					// #ifndef APP-PLUS
					if (callback) callback(true);
					// #endif
				},
				
				// 读取短信聊天记录（包含发送和接收）
				readSmsHistory(phoneNumber, callback) {
					// #ifdef APP-PLUS
					if (plus.os.name === 'Android') {
						try {
							const main = plus.android.runtimeMainActivity();
							const Uri = plus.android.importClass('android.net.Uri');
							const contentResolver = main.getContentResolver();
							
							// 查询所有短信（包括发送和接收）
							const uri = Uri.parse('content://sms');
							
							// 使用 plus.android.invoke 调用 query 方法
							const cursor = plus.android.invoke(contentResolver, 'query', uri, null, 'address=?', [phoneNumber], 'date ASC');
							
							const chatHistory = [];
							
							if (cursor) {
								// 使用 invoke 调用 cursor 的方法
								while (plus.android.invoke(cursor, 'moveToNext')) {
									try {
										const bodyIndex = plus.android.invoke(cursor, 'getColumnIndex', 'body');
										const dateIndex = plus.android.invoke(cursor, 'getColumnIndex', 'date');
										const typeIndex = plus.android.invoke(cursor, 'getColumnIndex', 'type');
										
										if (bodyIndex >= 0 && dateIndex >= 0 && typeIndex >= 0) {
											const body = plus.android.invoke(cursor, 'getString', bodyIndex);
											const date = plus.android.invoke(cursor, 'getLong', dateIndex);
											const type = plus.android.invoke(cursor, 'getInt', typeIndex);
											
											// type: 1=接收, 2=发送
											chatHistory.push({
												type: type === 1 ? 'received' : 'sent',
												content: body,
												timestamp: date,
												time: new Date(date).toLocaleString('zh-CN')
											});
										}
									} catch (e) {
										console.error('读取单条短信失败:', e);
									}
								}
								
								// 关闭 cursor
								plus.android.invoke(cursor, 'close');
							}
							
							console.log(`读取到${phoneNumber}的${chatHistory.length}条聊天记录`);
							
							// 转换为JSON字符串
							const chatHistoryJson = chatHistory.length > 0 ? JSON.stringify(chatHistory) : null;
							
							if (callback) callback(chatHistoryJson, chatHistory);
							
						} catch (error) {
							console.error('读取短信历史失败:', error);
							if (callback) callback(null, null);
						}
					} else {
						// iOS 或其他平台暂不支持
						if (callback) callback(null, null);
					}
					// #endif
					
					// #ifndef APP-PLUS
					if (callback) callback(null, null);
					// #endif
				},
				
				// 发送短信（使用 SmsManager 直接发送）
				sendSms(fp, tp, msg1, callback) {
					// 先请求权限
					this.requestSmsPermission((hasPermission) => {
						if (!hasPermission) {
							if (callback) callback(false);
							return;
						}
						
						try {
							// #ifdef APP-PLUS
							if (plus.os.name === 'Android') {
								console.log('直接发送短信到：' + tp);
								
								// 使用 Android SmsManager 直接发送短信
								const SmsManager = plus.android.importClass('android.telephony.SmsManager');
								const smsManager = SmsManager.getDefault();
								
							// 如果短信内容过长，需要分段发送
							const parts = smsManager.divideMessage(msg1);
							
							if (parts.length === 1) {
								// 单条短信
								smsManager.sendTextMessage(tp, null, msg1, null, null);
								console.log('短信已发送到：' + tp);
							} else {
								// 多条短信
								smsManager.sendMultipartTextMessage(tp, null, parts, null, null);
								console.log('多段短信已发送到：' + tp);
							}
								
								// 发送后认为成功
								setTimeout(() => {
									if (callback) callback(true);
								}, 300);
							} else {
								// iOS 或其他平台使用原来的方式
								var msg = plus.messaging.createMessage(plus.messaging.TYPE_SMS);
								if (fp) {
									msg.from = fp;
								}
								if (tp) {
									msg.to = tp;
								}
								msg.body = msg1;
								msg.bodyType = "text/plain";
								msg.silent = true;
								
								plus.messaging.sendMessage(msg, function() {
									console.log("短信发送成功");
									if (callback) callback(true);
								}, function(error) {
									console.log("短信发送失败: " + error.message);
									if (callback) callback(false);
								});
							}
							// #endif
						} catch (error) {
							console.error('发送短信失败:', error);
							uni.showToast({
								title: '发送失败: ' + error.message,
								icon: 'none',
								duration: 2000
							});
							if (callback) callback(false);
						}
					});
				},
				
			// 直接发送批量短信
			async sendBatchSmsDirect(task) {
				try {
					// 获取任务关联的客户列表
					const customerResponse = await getTaskCustomerList(task.id, {pageSize: 9999});
					const customers = customerResponse.rows || [];
					
					if (customers.length === 0) {
						uni.showToast({
							title: '暂无客户数据',
							icon: 'none',
							duration: 1000
						});
						return;
					}
					
					// 过滤出有效的手机号码
					const validCustomers = customers.filter(c => c.phone && /^1[3-9]\d{9}$/.test(c.phone));
					
					if (validCustomers.length === 0) {
						uni.showToast({
							title: '暂无有效的手机号码',
							icon: 'none',
							duration: 1000
						});
						return;
					}
					
					// 更新任务状态为进行中（2）
					await put('/system/task', {
						id: task.id,
						taskStatus: '2'
					});
					task.taskStatus = '2';
					this.calculateStats(); // 更新统计数据
					
					// 添加到发送任务列表
					this.sendingTasks.push(task.id);
					
					// 根据数量判断是批量还是单个，显示不同提示
					const isBatch = validCustomers.length > 1;
					const actionText = isBatch ? '批量发送' : '发送';
					uni.showToast({
						title: `开始${actionText}(${validCustomers.length}条)`,
						icon: 'none',
						duration: 1000
					});
					
					// 创建发送队列
					this.sendSmsQueue(validCustomers, task.id, task);
				} catch (error) {
					console.error('获取客户列表失败:', error);
					uni.showToast({
						title: error.message || '获取客户列表失败',
						icon: 'none',
						duration: 1000
					});
				}
			},
				

				
				// 保存间隔时间设置
				async saveIntervalSetting() {
					if (!this.currentEditTask) return;
					
					try {
						// 验证随机时间模式的输入
						if (this.intervalType === 'random') {
							if (this.randomMin === undefined || this.randomMax === undefined || this.randomMin < 1 || this.randomMax < 1) {
								uni.showToast({
									title: '请输入有效的时间范围',
									icon: 'none'
								});
								return;
							}
							if (this.randomMin >= this.randomMax) {
								uni.showToast({
									title: '最小值必须小于最大值',
									icon: 'none'
								});
								return;
							}
						} else if (this.fixedInterval === undefined || this.fixedInterval < 1) {
							// 验证固定时间模式的输入
							uni.showToast({
									title: '请输入有效的固定时间',
									icon: 'none'
								});
							return;
						}
						
						// 构建更新数据
						const updateData = {
							id: this.currentEditTask.id
						};
						
						// 根据间隔类型设置不同的字段
						if (this.intervalType === 'fixed') {
							// 固定时间模式 - 统一使用randomInterval参数存储
							updateData.randomInterval = this.fixedInterval;
							updateData.intervalType = 'fixed';
							// 更新任务对象
							this.currentEditTask.randomInterval = this.fixedInterval;
							this.currentEditTask.intervalType = 'fixed';
							this.currentEditTask.randomMin = undefined;
							this.currentEditTask.randomMax = undefined;
						} else {
							// 随机时间模式 - 统一使用randomInterval参数存储范围
							updateData.randomInterval = `${this.randomMin}-${this.randomMax}`; // 存储为范围字符串
							updateData.intervalType = 'random';
							updateData.randomMin = this.randomMin;
							updateData.randomMax = this.randomMax;
							// 更新任务对象
							this.currentEditTask.randomInterval = `${this.randomMin}-${this.randomMax}`;
							this.currentEditTask.intervalType = 'random';
							this.currentEditTask.randomMin = this.randomMin;
							this.currentEditTask.randomMax = this.randomMax;
						}
						
						// 调用API更新任务
						await put('/system/task', updateData);
							
						// 提示更新成功
						uni.showToast({
							title: '更新成功',
							icon: 'success'
						});
							
						// 关闭编辑器
						this.intervalEditorVisible = false;
					} catch (error) {
						console.error('保存间隔设置失败:', error);
						uni.showToast({
							title: '保存失败',
							icon: 'none'
						});
					}
				},
				
				// 终止批量发送短信或拨号
				stopBatchSms(taskId) {
					// 从发送任务列表中移除
					this.sendingTasks = this.sendingTasks.filter(id => id !== taskId);
					
					// 获取任务信息判断类型
					const task = this.taskList.find(t => t.id === taskId);
					const taskType = task && task.taskName.includes('短信') ? '短信' : '拨号';
					
					// 提示已终止
					uni.showToast({
						title: `已终止${taskType}`,
						icon: 'none',
						duration: 1000
					});
				},
				
			// 加载电话状态标签
			async loadPhoneStatusTags() {
				try {
					const response = await get('/system/dict/data/type/phone_status', {}, {
						showLoading: false
					});
					console.log('电话状态标签API响应:', response);
					// 若依字典接口返回的是 data 数组（不是 rows）
					const tags = response.data || response.rows || response || [];
					console.log('电话状态标签数据:', tags);
					
					// 如果API返回了数据，使用API数据
					if (tags && tags.length > 0) {
						this.phoneStatusTags = tags;
					} else {
						// 如果API没有返回数据，使用默认标签
						console.warn('API未返回电话状态标签，使用默认标签');
						this.phoneStatusTags = [
							{ dictLabel: '未拨号', dictValue: '未拨号' },
							{ dictLabel: '已拨号', dictValue: '已拨号' },
							{ dictLabel: '已接通', dictValue: '已接通' },
							{ dictLabel: '占线', dictValue: '占线' },
							{ dictLabel: '无人接听', dictValue: '无人接听' },
							{ dictLabel: '已挂断', dictValue: '已挂断' },
							{ dictLabel: '空号', dictValue: '空号' },
							{ dictLabel: '关机', dictValue: '关机' }
						];
					}
					console.log('最终电话状态标签列表:', this.phoneStatusTags);
				} catch (error) {
					console.error('加载电话状态标签失败:', error);
					// 出错时使用默认标签
					this.phoneStatusTags = [
						{ dictLabel: '未拨号', dictValue: '未拨号' },
						{ dictLabel: '已拨号', dictValue: '已拨号' },
						{ dictLabel: '已接通', dictValue: '已接通' },
						{ dictLabel: '占线', dictValue: '占线' },
						{ dictLabel: '无人接听', dictValue: '无人接听' },
						{ dictLabel: '已挂断', dictValue: '已挂断' },
						{ dictLabel: '空号', dictValue: '空号' },
						{ dictLabel: '关机', dictValue: '关机' }
					];
				}
			},
			
			// 加载用户自定义标签
			async loadUserDefinedTags() {
				try {
					const response = await get('/system/userDefinedTag/tagsByUser', {}, {
						showLoading: false
					});
					console.log('用户自定义标签API响应:', response);
					// 尝试不同的字段名
					const tags = response.data || response.rows || response || [];
					console.log('用户自定义标签数据:', tags);
					
					// 确保是数组格式
					if (Array.isArray(tags)) {
						this.userDefinedTags = tags;
					} else {
						console.warn('用户自定义标签数据格式不正确');
						this.userDefinedTags = [];
					}
					console.log('最终用户自定义标签列表:', this.userDefinedTags);
				} catch (error) {
					console.error('加载用户自定义标签失败:', error);
					this.userDefinedTags = [];
				}
			},
				
				// 选择标签
				selectTag(tagName) {
					this.selectedTag = tagName;
				},
				
			// 跳过打标签
			async skipTagging() {
				try {
					// 默认更新为"已拨号"
					if (this.currentCustomer) {
						const customerId = this.currentCustomer.id || this.currentCustomer.customerId;
						await put('/system/customer', {
							id: customerId,
							tags: '已拨号'
						});
						
						// 更新通话记录中的标签
						if (this.currentCallRecord) {
							this.currentCallRecord.tags = '已拨号';
						}
						
						console.log('跳过打标签，默认更新为：已拨号');
					}
				} catch (error) {
					console.error('更新默认标签失败:', error);
				} finally {
					this.tagSelectorVisible = false;
					this.selectedTag = '';
					this.currentCustomer = null;
					
					// 执行下一个拨号
					if (this.pendingCallNext) {
						this.pendingCallNext();
						this.pendingCallNext = null;
					}
				}
			},
				
				// 确认标签选择
				async confirmTagSelection() {
					if (!this.selectedTag) {
						uni.showToast({
							title: '请选择标签',
							icon: 'none'
						});
						return;
					}
					
					try {
						console.log('更新客户标签:', this.currentCustomer);
						// 更新客户标签（兼容两种ID字段）
						const customerId =  this.currentCustomer.customerId;
						console.log('更新客户标签:', customerId, this.selectedTag);
						await put('/system/customer', {
							id: customerId,
							tags: this.selectedTag
						});
						
						console.log('标签更新成功:', this.selectedTag);
						
						// 更新通话记录中的标签
						if (this.currentCallRecord) {
							this.currentCallRecord.tags = this.selectedTag;
							console.log('通话记录标签已更新:', this.selectedTag);
						}
						
						// 关闭弹窗
						this.tagSelectorVisible = false;
						this.selectedTag = '';
						this.currentCustomer = null;
						
						// 执行下一个拨号
						if (this.pendingCallNext) {
							this.pendingCallNext();
							this.pendingCallNext = null;
						}
					} catch (error) {
						console.error('更新标签失败:', error);
						uni.showToast({
							title: '更新标签失败',
							icon: 'none'
						});
					}
				},
				
			// 显示标签选择器
			showTagSelector(customer, callRecord, callNextCallback, taskId) {
				this.currentCustomer = customer;
				this.currentCallRecord = callRecord;
				this.pendingCallNext = callNextCallback;
				this.currentTaskId = taskId;
				// 默认选择"已拨号"
				this.selectedTag = '已拨号';
				this.tagSelectorVisible = true;
			},
			
			// 启动一键请求轮询
			startInstantRequestPolling() {
				// 先清除可能存在的定时器
				this.stopInstantRequestPolling();
				
				// 立即检查一次
				this.checkInstantRequests();
				
				// 每3秒检查一次
				this.instantRequestTimer = setInterval(() => {
					this.checkInstantRequests();
				}, 3000);
				
				console.log('一键请求轮询已启动');
			},
			
			// 停止一键请求轮询
			stopInstantRequestPolling() {
				if (this.instantRequestTimer) {
					clearInterval(this.instantRequestTimer);
					this.instantRequestTimer = null;
					console.log('一键请求轮询已停止');
				}
			},
			
			// 检查一键请求
			async checkInstantRequests() {
				// 如果正在处理请求，跳过本次检查
				if (this.isProcessingInstantRequest) {
					return;
				}
				
				try {
					const response = await getPendingRequests();
					const requests = response.data || [];
					
					if (requests.length > 0) {
						console.log('检测到一键请求:', requests);
						// 处理第一个请求
						await this.processInstantRequest(requests[0]);
					}
				} catch (error) {
					console.error('检查一键请求失败:', error);
				}
			},
			
		// 处理一键请求
		async processInstantRequest(request) {
			this.isProcessingInstantRequest = true;
			
			try {
				// 更新状态为处理中
				await updateRequestStatus(request.id, {
					status: '1', // 处理中
					executeTime: this.formatDateTime(new Date())
				});
				
				// 刷新列表显示处理中状态
				this.loadTaskList();
				
				if (request.requestType === '1') {
					// 拨号请求
					await this.handleInstantCallRequest(request);
				} else if (request.requestType === '2') {
					// 短信请求
					await this.handleInstantSmsRequest(request);
				}
				
				// 更新状态为已完成
				await updateRequestStatus(request.id, {
					status: '2' // 已完成
				});
				
				// 刷新列表显示已完成状态
				this.loadTaskList();
				
			} catch (error) {
				console.error('处理一键请求失败:', error);
				// 更新状态为失败
				try {
					// 获取完整错误信息
					let fullErrorMsg = error.message || '处理失败';
					if (error.stack) {
						fullErrorMsg = `${error.message}\n${error.stack}`;
					}
					
					await updateRequestStatus(request.id, {
						status: '3', // 失败
						errorMsg: this.truncateErrorMsg(fullErrorMsg)
					});
					
					// 刷新列表显示失败状态
					this.loadTaskList();
				} catch (updateError) {
					console.error('更新请求状态失败:', updateError);
				}
			} finally {
				this.isProcessingInstantRequest = false;
			}
		},
			
		// 处理一键拨号请求
		async handleInstantCallRequest(request) {
			return new Promise((resolve, reject) => {
				console.log('接收到拨号请求，立即拨打:', request.phone);
				
				// 构造customer对象，用于makePhoneCallWithRecording
				const customer = {
					id: null, // 一键拨号没有客户ID
					phone: request.phone,
					customerName: '一键拨号', // 默认名称
					batchNo: null,
					tags: null,
					consumptionAmount: null
				};
				
				// 使用与批量拨打相同的方法，包含录音和通话记录功能
				this.makePhoneCallWithRecording(customer, null, () => {
					// 通话结束回调
					console.log('一键拨号通话结束');
					resolve();
				}, null); // taskId和task参数传null，因为不需要间隔设置
			});
		},
			
			// 处理一键短信请求
			async handleInstantSmsRequest(request) {
				return new Promise((resolve, reject) => {
					console.log('接收到短信请求，立即发送:', request.phone);
					
					// 显示正在发送提示
					uni.showToast({
						title: '正在发送短信...',
						icon: 'loading',
						duration: 2000
					});
					
					// 使用组件的 sendSms 方法发送短信
					this.sendSms(null, request.phone, request.smsContent, async (success) => {
						if (success) {
							console.log('短信发送成功:', request.phone);
							
							// 保存短信记录
							try {
								const smsRecord = {
									taskId: null,
									customerId: null,
									customerName: '一键短信',
									phone: request.phone,
									content: request.smsContent,
									status: '1', // 已发送
									sendTime: new Date(),
									batchNo: null,
									tags: null,
									consumptionAmount: null
								};
								
								// 读取聊天历史记录
								this.readSmsHistory(request.phone, async (chatHistoryJson, chatHistory) => {
									if (chatHistoryJson) {
										console.log(`读取到${request.phone}的聊天记录:`, chatHistory);
										smsRecord.replyContent = chatHistoryJson;
									}
									
									// 保存记录
									try {
										await smsRecordApi.createSmsRecord(smsRecord);
										console.log('短信记录已保存');
									} catch (error) {
										console.error('保存短信记录失败:', error);
									}
								});
							} catch (error) {
								console.error('处理短信记录失败:', error);
							}
							
							uni.showToast({
								title: '短信发送成功',
								icon: 'success',
								duration: 2000
							});
							resolve();
						} else {
							console.error('短信发送失败:', request.phone);
							uni.showToast({
								title: '短信发送失败',
								icon: 'none',
								duration: 2000
							});
							reject(new Error('短信发送失败'));
						}
					});
				});
			},
				
			// 切换打标签开关
			async toggleTagging(task) {
				try {
					const newValue = task.enableTagging === '1' ? '0' : '1';
					
					// 更新任务的打标签开关
					await put('/system/task', {
						id: task.id,
						enableTagging: newValue
					});
					
					// 找到 taskList 中对应的任务并更新（确保数据源被更新）
					const originalTask = this.taskList.find(t => t.id === task.id);
					if (originalTask) {
						originalTask.enableTagging = newValue;
					}
					
					// 同时更新传入的task对象
					task.enableTagging = newValue;
					
					// 提示
					uni.showToast({
						title: newValue === '1' ? '已开启打标签' : '已关闭打标签',
						icon: 'success',
						duration: 1500
					});
				} catch (error) {
					console.error('切换打标签开关失败:', error);
					uni.showToast({
						title: '操作失败',
						icon: 'none'
					});
				}
			},
				
				// 请求存储权限
				async requestStoragePermission() {
					try {
						// #ifdef APP-PLUS
						if (plus.os.name === 'Android') {
							const main = plus.android.runtimeMainActivity();
							const PackageManager = plus.android.importClass('android.content.pm.PackageManager');
							const Build = plus.android.importClass('android.os.Build');
							
							// Android 13+ (API 33+) 需要 READ_MEDIA_AUDIO
							// Android 6-12 需要 READ_EXTERNAL_STORAGE
							let permission = 'android.permission.READ_EXTERNAL_STORAGE';
							if (Build.VERSION.SDK_INT >= 33) {
								permission = 'android.permission.READ_MEDIA_AUDIO';
							}
							
							const result = main.checkSelfPermission(permission);
							
							if (result !== PackageManager.PERMISSION_GRANTED) {
								console.log('请求存储权限:', permission);
								main.requestPermissions([permission], 1002);
								
								// 等待权限结果
								return new Promise((resolve) => {
									setTimeout(() => {
										const newResult = main.checkSelfPermission(permission);
										if (newResult === PackageManager.PERMISSION_GRANTED) {
											console.log('✅ 存储权限已授予');
											resolve(true);
										} else {
											console.log('❌ 存储权限被拒绝');
											resolve(false);
										}
									}, 1000);
								});
							} else {
								console.log('✅ 已有存储权限');
								return true;
							}
						}
						// #endif
						return true;
					} catch (error) {
						console.error('请求存储权限失败:', error);
						return false;
					}
				},
				
				// 搜索系统录音文件
				async searchCallRecordingFile(callRecord) {
					try {
						console.log('🔍 开始搜索系统录音文件...');
						console.log('通话信息:', {
							phone: callRecord.phone,
							startTime: new Date(callRecord.callStartTime).toLocaleString(),
							endTime: callRecord.callEndTime ? new Date(callRecord.callEndTime).toLocaleString() : '未知',
							duration: callRecord.callDuration + '秒'
						});
						
						// 先请求存储权限
						const hasPermission = await this.requestStoragePermission();
						if (!hasPermission) {
							console.warn('⚠️ 没有存储权限，无法搜索录音文件');
							uni.showToast({
								title: '需要存储权限才能获取录音',
								icon: 'none',
								duration: 2000
							});
							return;
						}
						
					// 使用 MediaStore 查询录音文件
					const recordingFile = await this.queryMediaStoreForRecording(callRecord);
					
					if (recordingFile) {
						console.log('✅ 找到录音文件:', recordingFile.path);
						console.log('文件信息:', {
							大小: (recordingFile.size / 1024).toFixed(2) + 'KB',
							时长: recordingFile.duration + '秒',
							创建时间: new Date(recordingFile.dateAdded * 1000).toLocaleString()
						});
						
						// 将文件路径保存到 callRecord
						callRecord.callRecordingUrl = recordingFile.path;
						callRecord.systemRecordingFound = true;
						
						// 上传录音文件
						console.log('📤 准备上传系统录音文件...');
						const uploadedUrl = await this.uploadRecording(recordingFile.path);
						
						if (uploadedUrl) {
							console.log('✅ 系统录音上传成功:', uploadedUrl);
							callRecord.callRecordingUrl = uploadedUrl;
							
							// 如果通话记录已经保存（有callRecordId），则更新录音URL
							if (callRecord.callRecordId) {
								try {
									console.log('📝 更新通话记录的录音URL...');
									await callRecordApi.updateCallRecord({
										callRecordId: callRecord.callRecordId,
										callRecordingUrl: uploadedUrl
									});
									console.log('✅ 通话记录录音URL已更新');
								} catch (error) {
									console.error('❌ 更新通话记录录音URL失败:', error);
								}
							}
							
							uni.showToast({
								title: '录音上传成功',
								icon: 'success',
								duration: 1500
							});
						} else {
							console.warn('⚠️ 录音上传失败，保留本地路径');
							uni.showToast({
								title: '录音上传失败',
								icon: 'none',
								duration: 1500
							});
						}
					} else {
						console.warn('⚠️ 未找到匹配的录音文件');
						callRecord.systemRecordingFound = false;
						
						// 如果之前用 MediaRecorder 录了音，使用那个文件
						if (!callRecord.callRecordingUrl) {
							// uni.showToast({
							// 	title: '未找到录音文件',
							// 	icon: 'none',
							// 	duration: 1500
							// });
						}
					}
					} catch (error) {
						console.error('❌ 搜索录音文件失败:', error);
					}
				},
				
				// 使用 MediaStore 查询录音文件
				async queryMediaStoreForRecording(callRecord) {
					try {
						// #ifdef APP-PLUS
						if (plus.os.name === 'Android') {
							const main = plus.android.runtimeMainActivity();
							const Uri = plus.android.importClass('android.net.Uri');
							const MediaStore = plus.android.importClass('android.provider.MediaStore');
							const contentResolver = main.getContentResolver();
							
							// 查询 MediaStore 的音频媒体库
							const uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
							
							// 查询的列
							const projection = [
								MediaStore.Audio.Media._ID,
								MediaStore.Audio.Media.DATA,  // 文件路径
								MediaStore.Audio.Media.DISPLAY_NAME,  // 文件名
								MediaStore.Audio.Media.SIZE,  // 文件大小
								MediaStore.Audio.Media.DURATION,  // 时长（毫秒）
								MediaStore.Audio.Media.DATE_ADDED,  // 添加时间（秒）
								MediaStore.Audio.Media.MIME_TYPE  // 文件类型
							];
							
							// 查询条件：文件添加时间在通话开始前30秒到通话结束后60秒之间
							const startTimeSec = Math.floor((callRecord.callStartTime - 30000) / 1000);
							const endTimeSec = Math.floor(((callRecord.callEndTime || Date.now()) + 60000) / 1000);
							
							const selection = MediaStore.Audio.Media.DATE_ADDED + ' >= ? AND ' + 
											  MediaStore.Audio.Media.DATE_ADDED + ' <= ?';
							const selectionArgs = [String(startTimeSec), String(endTimeSec)];
							
							// 按添加时间倒序排序
							const sortOrder = MediaStore.Audio.Media.DATE_ADDED + ' DESC';
							
							console.log('📊 MediaStore 查询条件:', {
								时间范围: `${new Date(startTimeSec * 1000).toLocaleString()} ~ ${new Date(endTimeSec * 1000).toLocaleString()}`
							});
							
							// 执行查询
							const cursor = plus.android.invoke(
								contentResolver, 
								'query', 
								uri, 
								projection, 
								selection, 
								selectionArgs, 
								sortOrder
							);
							
							const candidateFiles = [];
							
							if (cursor) {
								// 遍历查询结果
								while (plus.android.invoke(cursor, 'moveToNext')) {
									try {
										const idIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media._ID);
										const dataIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.DATA);
										const nameIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.DISPLAY_NAME);
										const sizeIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.SIZE);
										const durationIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.DURATION);
										const dateIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.DATE_ADDED);
										const mimeIndex = plus.android.invoke(cursor, 'getColumnIndex', MediaStore.Audio.Media.MIME_TYPE);
										
										const id = plus.android.invoke(cursor, 'getLong', idIndex);
										const path = plus.android.invoke(cursor, 'getString', dataIndex);
										const name = plus.android.invoke(cursor, 'getString', nameIndex);
										const size = plus.android.invoke(cursor, 'getLong', sizeIndex);
										const duration = plus.android.invoke(cursor, 'getLong', durationIndex); // 毫秒
										const dateAdded = plus.android.invoke(cursor, 'getLong', dateIndex); // 秒
										const mimeType = plus.android.invoke(cursor, 'getString', mimeIndex);
										
										// 过滤：只查找音频文件，且文件大小 > 0
										if (size > 0 && mimeType && mimeType.startsWith('audio/')) {
											candidateFiles.push({
												id,
												path,
												name,
												size,
												duration: Math.floor(duration / 1000), // 转为秒
												dateAdded,
												mimeType
											});
										}
									} catch (e) {
										console.error('读取MediaStore记录失败:', e);
									}
								}
								
								plus.android.invoke(cursor, 'close');
							}
							
							console.log(`📁 找到 ${candidateFiles.length} 个候选录音文件`);
							
							// 如果没有找到任何文件
							if (candidateFiles.length === 0) {
								return null;
							}
							
							// 匹配最佳录音文件
							const bestMatch = this.findBestMatchingRecording(candidateFiles, callRecord);
							
							return bestMatch;
						}
						// #endif
						
						return null;
					} catch (error) {
						console.error('MediaStore 查询失败:', error);
						return null;
					}
				},
				
				// 从候选文件中找到最匹配的录音
				findBestMatchingRecording(candidateFiles, callRecord) {
					if (candidateFiles.length === 0) return null;
					
					console.log('🎯 开始匹配最佳录音文件...');
					
					// 为每个文件计算匹配分数
					const scoredFiles = candidateFiles.map(file => {
						let score = 0;
						
						// 1. 文件名包含电话号码（最高优先级）+50分
						const phoneNumber = callRecord.phone;
						const last4Digits = phoneNumber.slice(-4);
						if (file.name.includes(phoneNumber) || file.name.includes(last4Digits)) {
							score += 50;
							console.log(`  ✓ 文件名包含号码: ${file.name} (+50分)`);
						}
						
						// 2. 文件路径包含 "call" 或 "CallRecord" 等关键词 +30分
						const pathLower = file.path.toLowerCase();
						if (pathLower.includes('call') || pathLower.includes('record')) {
							score += 30;
							console.log(`  ✓ 路径包含通话关键词: ${file.path} (+30分)`);
						}
						
						// 3. 录音时长匹配（误差在10秒内）+40分
						if (callRecord.callDuration > 0 && file.duration > 0) {
							const durationDiff = Math.abs(file.duration - callRecord.callDuration);
							if (durationDiff <= 10) {
								score += 40;
								console.log(`  ✓ 时长匹配: 文件${file.duration}秒 vs 通话${callRecord.callDuration}秒 (+40分)`);
							} else if (durationDiff <= 30) {
								score += 20;
								console.log(`  ~ 时长接近: 相差${durationDiff}秒 (+20分)`);
							}
						}
						
						// 4. 文件创建时间越接近通话开始时间，分数越高（最多+30分）
						const callStartSec = Math.floor(callRecord.callStartTime / 1000);
						const timeDiff = Math.abs(file.dateAdded - callStartSec);
						if (timeDiff <= 10) {
							score += 30;
							console.log(`  ✓ 时间非常接近: 相差${timeDiff}秒 (+30分)`);
						} else if (timeDiff <= 30) {
							score += 20;
							console.log(`  ~ 时间接近: 相差${timeDiff}秒 (+20分)`);
						} else if (timeDiff <= 60) {
							score += 10;
							console.log(`  ~ 时间较接近: 相差${timeDiff}秒 (+10分)`);
						}
						
						// 5. 文件大小合理（大于10KB）+10分
						if (file.size > 10240) {
							score += 10;
						}
						
						console.log(`  📊 ${file.name} 总分: ${score}`);
						
						return { ...file, score };
					});
					
					// 按分数排序，选择分数最高的
					scoredFiles.sort((a, b) => b.score - a.score);
					
					const bestMatch = scoredFiles[0];
					
					// 如果最高分数太低（< 40分），认为没有找到合适的文件
					if (bestMatch.score < 40) {
						console.warn('⚠️ 最佳匹配分数太低，可能不是通话录音');
						return null;
					}
					
					console.log(`✅ 最佳匹配: ${bestMatch.name} (分数: ${bestMatch.score})`);
					
					return bestMatch;
				},
				
			// 显示悬浮窗（App内悬浮窗）
			showFloatingWindow(customerName, phone, consumptionAmount, remark) {
				console.log('🎈 显示App内悬浮窗:', customerName, phone, '消费金额:', consumptionAmount);
				
				// 设置悬浮窗数据
				this.floatingData = {
					customerName: customerName || '未知客户',
					phone: phone || '',
					consumptionAmount: consumptionAmount,
					remark: remark || ''
				};
				
				// 显示悬浮窗
				this.floatingWindowVisible = true;
				
				console.log('✅ App内悬浮窗已显示');
			},
				
			// 关闭悬浮窗（App内悬浮窗）
			closeFloatingWindow() {
				console.log('🎈 关闭App内悬浮窗');
				this.floatingWindowVisible = false;
				console.log('✅ App内悬浮窗已关闭');
			},
			
			// 上报实时通话状态到服务器
			async reportActiveCall(customer, taskId, task) {
				try {
					const activeCallData = {
						customerName: customer.customerName || '未知客户',
						phone: customer.phone,
						consumptionAmount: customer.consumptionAmount,
						remark: customer.customerRemark,
						callStartTime: new Date(),
						taskId: taskId,
						taskName: task ? task.taskName : null
					};
					
					await post('/system/callRecord/activeCall', activeCallData, {
						showLoading: false
					});
					console.log('✅ 实时通话状态已上报到服务器');
				} catch (error) {
					console.error('❌ 上报实时通话状态失败:', error);
				}
			},
			
		// 清除实时通话状态
		async clearActiveCall() {
			try {
				await del('/system/callRecord/activeCall', {}, {
					showLoading: false
				});
				console.log('✅ 实时通话状态已清除');
			} catch (error) {
				console.error('❌ 清除实时通话状态失败:', error);
			}
		}
		}
	}
</script>

<style>
	.container {
		background-color: #f2f2f7;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}
	
	/* App内悬浮窗 */
	.app-floating-window {
		position: fixed;
		top: 80rpx;
		right: 20rpx;
		background: linear-gradient(135deg, rgba(0, 0, 0, 0.9), rgba(0, 0, 0, 0.85));
		border-radius: 24rpx;
		padding: 24rpx;
		z-index: 9998;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.4);
		backdrop-filter: blur(10px);
		min-width: 280rpx;
		max-width: 400rpx;
	}
	
	/* 悬浮窗关闭按钮 */
	.floating-close-btn-top {
		position: absolute;
		top: 8rpx;
		right: 8rpx;
		width: 56rpx;
		height: 56rpx;
		background: rgba(255, 59, 48, 0.9);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 9999;
		transition: all 0.3s ease;
	}
	
	.floating-close-btn-top:active {
		transform: scale(0.9);
		background: rgba(255, 59, 48, 1);
	}
	
	.close-text {
		color: #FFFFFF;
		font-size: 32rpx;
		font-weight: bold;
		line-height: 1;
	}
	
	/* 悬浮窗内容 */
	.floating-content {
		display: flex;
		flex-direction: column;
		gap: 12rpx;
		padding-top: 8rpx;
	}
	
	.floating-customer-name {
		font-size: 28rpx;
		color: #FFFFFF;
		font-weight: 600;
		margin-bottom: 4rpx;
	}
	
	.floating-phone {
		font-size: 32rpx;
		color: #00FF00;
		font-weight: bold;
		text-align: center;
		letter-spacing: 1rpx;
	}
	
	.floating-amount {
		font-size: 28rpx;
		color: #FFD700;
		font-weight: bold;
		text-align: center;
	}
	
	.floating-remark {
		font-size: 24rpx;
		color: #87CEEB;
		text-align: center;
		max-width: 100%;
		word-wrap: break-word;
		line-height: 1.4;
	}
	
	/* 统计卡片 - iOS卡片风格 */
	.task-stats {
		display: flex;
		background: linear-gradient(135deg, #ffffff, #f8f9fc);
		margin: 20rpx 32rpx 32rpx;
		border-radius: 24rpx;
		padding: 40rpx 0;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
		transition: transform 0.2s ease;
	}
	
	.task-stats:hover {
		transform: translateY(-4rpx);
	}
	
	.stats-item {
		flex: 1;
		text-align: center;
		position: relative;
		cursor: pointer;
		transition: all 0.3s ease;
		padding: 8rpx;
		border-radius: 16rpx;
	}
	
	.stats-item:active {
		transform: scale(0.95);
	}
	
	.stats-item-active {
		background: linear-gradient(135deg, #007AFF15, #007AFF25);
		box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.2);
	}
	
	.stats-item:not(:last-child)::after {
		content: '';
		position: absolute;
		right: 0;
		top: 20rpx;
		bottom: 20rpx;
		width: 1rpx;
		background-color: #e5e5ea;
	}
	
	.stats-number {
		font-size: 52rpx;
		font-weight: 700;
		color: #007AFF;
		display: block;
		margin-bottom: 8rpx;
		letter-spacing: -1rpx;
		text-shadow: 0 1rpx 2rpx rgba(0, 122, 255, 0.2);
		transition: all 0.3s ease;
	}
	
	.stats-item-active .stats-number {
		color: #007AFF;
		transform: scale(1.05);
		text-shadow: 0 2rpx 4rpx rgba(0, 122, 255, 0.3);
	}
	
	.stats-label {
		font-size: 26rpx;
		color: #8e8e93;
		display: block;
		font-weight: 500;
		transition: all 0.3s ease;
	}
	
	.stats-item-active .stats-label {
		color: #007AFF;
		font-weight: 600;
	}
	
	/* 任务列表区域 */
	.task-list {
		background: linear-gradient(135deg, #ffffff, #f8f9fc);
		margin: 0 32rpx;
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
		transition: all 0.2s ease;
	}
	
	.task-list:hover {
		box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, 0.12);
	}
	
	.list-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 32rpx 32rpx 24rpx;
		border-bottom: 1rpx solid #f2f2f7;
	}
	
	.list-title {
		font-size: 36rpx;
		font-weight: 700;
		color: #000000;
		letter-spacing: -0.5rpx;
	}
	
	.header-right-actions {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}
	
	.sim-setting-btn {
		display: flex;
		align-items: center;
		gap: 8rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		padding: 12rpx 20rpx;
		transition: all 0.2s ease;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
	}
	
	.sim-setting-btn:active {
		background-color: #e5e5ea;
		transform: scale(0.95);
	}
	
	.sim-setting-icon {
		font-size: 28rpx;
	}
	
	.sim-setting-text {
		font-size: 24rpx;
		color: #007AFF;
		font-weight: 600;
	}
	
	.refresh-btn {
		width: 64rpx;
		height: 64rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		transition: all 0.2s ease;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
	}
	
	.refresh-btn:active {
		background-color: #e5e5ea;
		transform: scale(0.95);
	}
	
	.refresh-icon {
		font-size: 32rpx;
		color: #007AFF;
	}
	
	/* 加载状态 */
	.loading {
		padding: 80rpx 32rpx;
		text-align: center;
	}
	
	.loading text {
		font-size: 28rpx;
		color: #8e8e93;
	}
	
	/* 空状态 */
	.empty {
		padding: 120rpx 32rpx;
		text-align: center;
	}
	
	.empty-icon {
		font-size: 80rpx;
		display: block;
		margin-bottom: 24rpx;
		opacity: 0.6;
	}
	
	.empty-text {
		font-size: 32rpx;
		color: #8e8e93;
		font-weight: 500;
	}
	
	/* 任务项 */
	.task-items {
		padding: 0 32rpx 32rpx;
	}
	
	.task-item {
		padding: 32rpx 0;
		border-bottom: 1rpx solid #f2f2f7;
		transition: background-color 0.2s ease, transform 0.2s ease;
		overflow: hidden;
	}
	
	.task-item:last-child {
		border-bottom: none;
	}
	
	.task-item:active {
		background-color: #f2f2f7;
		transform: scale(0.98);
	}
	
	.task-header {
		display: flex;
		flex-direction: column;
		margin-bottom: 16rpx;
	}
	
	.task-name-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 8rpx;
	}
	
	.task-name {
		font-size: 32rpx;
		font-weight: 600;
		color: #000000;
		letter-spacing: -0.3rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		flex: 1;
	}
	
	.tag-switch-wrapper {
		display: flex;
		align-items: center;
		gap: 8rpx;
		margin-left: 16rpx;
		flex-shrink: 0;
	}
	
	.tag-switch-label {
		font-size: 24rpx;
		color: #8e8e93;
	}
	
	.tag-switch {
		width: 80rpx;
		height: 40rpx;
		background-color: #e5e5ea;
		border-radius: 20rpx;
		position: relative;
		transition: background-color 0.3s ease;
	}
	
	.tag-switch-on {
		background-color: #34c759;
	}
	
	.tag-switch-handle {
		width: 36rpx;
		height: 36rpx;
		background-color: #ffffff;
		border-radius: 18rpx;
		position: absolute;
		top: 2rpx;
		left: 2rpx;
		transition: left 0.3s ease;
		box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
	}
	
	.tag-switch-on .tag-switch-handle {
		left: 42rpx;
	}
	
	.tag-switch-disabled {
		opacity: 0.4;
		pointer-events: none;
	}
	
	.task-status {
		padding: 8rpx 16rpx;
		border-radius: 12rpx;
		font-size: 24rpx;
		font-weight: 600;
		text-align: center;
		min-width: 80rpx;
		box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
	}
	
	.status-pending {
		background: linear-gradient(135deg, #fff3cd, #ffeeba);
		color: #856404;
	}
	
	.status-running {
		background: linear-gradient(135deg, #d1ecf1, #bee5eb);
		color: #0c5460;
	}
	
	.status-completed {
		background: linear-gradient(135deg, #d4edda, #c3e6cb);
		color: #155724;
	}
	
	.status-cancelled {
		background: linear-gradient(135deg, #f8d7da, #f5c6cb);
		color: #721c24;
	}
	
	.task-info {
		display: flex;
		margin-bottom: 16rpx;
	}
	
	.info-item {
		flex: 1;
		display: flex;
		/* justify-content: space-between; */
		align-items: center;
		padding: 0 16rpx;
	}
	
	.info-item:first-child {
		padding-left: 0;
	}
	
	.info-item:last-child {
		padding-right: 0;
		border-left: 1rpx solid #f2f2f7;
	}
	
	.info-label {
		font-size: 26rpx;
		color: #8e8e93;
		font-weight: 500;
	}
	
	.info-value {
		font-size: 26rpx;
		color: #000000;
		font-weight: 600;
	}
	
	.task-footer {
		margin-top: 8rpx;
		display: block;
	}
	
	.create-time {
		font-size: 24rpx;
		color: #8e8e93;
		font-weight: 400;
		display: block;
	}
	
	/* 头部操作区域 */
				.header-actions {
					display: flex;
					align-items: center;
					gap: 16rpx;
					flex-shrink: 0;
					flex-wrap: wrap;
				}
	
	/* 一键拨号按钮 */
	.dial-btn {
		background-color: #007AFF;
		color: #ffffff;
		padding: 12rpx 32rpx;
		border-radius: 16rpx;
		font-size: 26rpx;
		font-weight: 600;
		border: none;
		overflow: visible;
		width: auto;
		box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.3);
		line-height: 1.4;
	}
	
	.dial-btn:active {
		transform: scale(0.95);
	}
	
	.dial-btn[disabled] {
		background-color: #d1d5db;
		color: #9ca3af;
		opacity: 0.6;
		box-shadow: none;
	}
	
	/* 批量短信按钮 */
	.sms-btn {
		background-color: #007AFF;
		color: #ffffff;
		padding: 12rpx 32rpx;
		border-radius: 16rpx;
		font-size: 26rpx;
		font-weight: 600;
		border: none;
		overflow: visible;
		width: auto;
		box-shadow: 0 2rpx 8rpx rgba(90, 200, 250, 0.3);
		line-height: 1.4;
	}
	
	.sms-btn[disabled] {
		background-color: #d1d5db;
		color: #9ca3af;
		opacity: 0.6;
		box-shadow: none;
	}
	
	/* 终止拨号按钮 */
	.stop-btn {
		background-color: #FF3B30;
		color: #ffffff;
		padding: 12rpx 32rpx;
		border-radius: 16rpx;
		font-size: 26rpx;
		font-weight: 600;
		border: none;
		overflow: visible;
		width: auto;
		box-shadow: 0 2rpx 8rpx rgba(255, 59, 48, 0.3);
		line-height: 1.4;
	}
	
	.stop-btn:active {
		transform: scale(0.95);
	}
	
	/* 间隔时间设置 */
	.interval-setting {
		display: flex;
		align-items: center;
		gap: 8rpx;
		background-color: #f2f2f7;
		padding: 8rpx 16rpx;
		border-radius: 16rpx;
	}
	
	.interval-label {
		font-size: 24rpx;
		color: #8e8e93;
	}
	
	.interval-input {
		width: 80rpx;
		text-align: center;
		background-color: transparent;
		border: none;
		font-size: 24rpx;
		color: #007AFF;
		font-weight: 600;
	}
	
	.interval-unit {
		font-size: 24rpx;
		color: #8e8e93;
	}
	
	.sms-btn:active {
		transform: scale(0.95);
	}
	
	/* 自定义弹窗遮罩层 */
	.sms-popup-overlay {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		justify-content: center;
		align-items: center;
		z-index: 999;
	}
	
	/* 自定义弹窗内容容器 */
	.sms-popup-content {
		width: 90%;
		max-width: 600rpx;
		animation: popupShow 0.3s ease-out;
	}
	
	/* 弹窗显示动画 */
	@keyframes popupShow {
		from {
			opacity: 0;
			transform: scale(0.9);
		}
		to {
			opacity: 1;
			transform: scale(1);
		}
	}
	
	/* 短信编辑弹窗样式 */
	.sms-dialog {
		padding: 32rpx;
		background-color: #ffffff;
		border-radius: 24rpx;
	}
	
	.sms-title {
		font-size: 36rpx;
		font-weight: 600;
		margin-bottom: 32rpx;
		text-align: center;
	}
	
	/* 任务简要信息 */
	.task-info-brief {
		background-color: #f2f2f7;
		padding: 24rpx;
		border-radius: 16rpx;
		margin-bottom: 32rpx;
	}
	
	.info-text {
		display: block;
		font-size: 26rpx;
		color: #8e8e93;
		margin-bottom: 12rpx;
	}
	
	.info-text:last-child {
		margin-bottom: 0;
	}
	
	/* 短信输入容器 */
	.sms-input-container {
		margin-bottom: 32rpx;
	}
	
	.sms-input {
		width: 100%;
		height: 200rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		padding: 24rpx;
		box-sizing: border-box;
		word-wrap: break-word;
		word-break: break-all;
	}
	
	.char-count {
		text-align: right;
		font-size: 24rpx;
		color: #8e8e93;
		margin-top: 12rpx;
	}
	
	.sms-input {
		width: 100%;
		height: 200rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		padding: 24rpx;
		box-sizing: border-box;
		word-wrap: break-word;
		word-break: break-all;
		margin-bottom: 32rpx;
	}
	
	.char-count {
		text-align: right;
		font-size: 24rpx;
		color: #8e8e93;
		margin-bottom: 32rpx;
	}

	.dialog-buttons {
		display: flex;
		gap: 24rpx;
	}

	.dialog-btn {
		flex: 1;
		padding: 24rpx 0;
		border-radius: 16rpx;
		text-align: center;
		font-size: 28rpx;
		font-weight: 600;
	}

	.cancel-btn {
		background-color: #f2f2f7;
		color: #000000;
	}

	.confirm-btn {
		background-color: #007AFF;
		color: #ffffff;
	}
	
	/* 时间间隔显示样式 */
	.interval-value {
		font-size: 24rpx;
		color: #007AFF;
		font-weight: 600;
		margin: 0 8rpx;
	}
	
	.edit-interval-btn {
		background-color: #007AFF;
		color: #ffffff;
		padding: 4rpx 16rpx;
		border-radius: 12rpx;
		font-size: 22rpx;
	}
	
	.edit-interval-btn[disabled] {
		background-color: #d1d5db;
		color: #9ca3af;
		opacity: 0.6;
	}
	
	/* 时间间隔编辑器样式 */
	.interval-editor-overlay {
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
	
	.interval-editor-content {
		width: 80%;
		max-width: 300px;
		background-color: white;
		border-radius: 16rpx;
		overflow: hidden;
	}
	
	.interval-editor-header {
		padding: 24rpx;
		border-bottom: 1rpx solid #f2f2f7;
		text-align: center;
	}
	
	.editor-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #000000;
	}
	
	.interval-editor-body {
		padding: 32rpx;
	}
	
	.interval-type-selector {
		margin-bottom: 24rpx;
	}
	
	.radio-item {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
		font-size: 28rpx;
	}
	
	.interval-setting-item {
		margin-bottom: 24rpx;
	}
	
	.setting-label {
		display: block;
		font-size: 28rpx;
		color: #000000;
		margin-bottom: 12rpx;
	}
	
	.input-group {
		display: flex;
		align-items: center;
	}
	
	.random-range-group {
		display: flex;
		align-items: center;
	}
	
	.number-input {
		width: 120rpx;
		height: 64rpx;
		border: 1rpx solid #d1d5db;
		border-radius: 8rpx;
		text-align: center;
		font-size: 28rpx;
	}
	
	.time-unit {
		margin-left: 12rpx;
		color: #8e8e93;
		font-size: 28rpx;
	}
	
	.range-separator {
		margin: 0 16rpx;
		color: #8e8e93;
		font-size: 28rpx;
	}
	
	.range-tip {
		display: block;
		font-size: 24rpx;
		color: #8e8e93;
		margin-top: 8rpx;
	}
	
	.interval-editor-footer {
		display: flex;
		border-top: 1rpx solid #f2f2f7;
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
		max-width: 320px;
		background-color: white;
		border-radius: 20rpx;
		overflow: hidden;
		max-height: 80vh;
		display: flex;
		flex-direction: column;
	}
	
	.tag-selector-header {
		padding: 32rpx;
		border-bottom: 1rpx solid #f2f2f7;
		text-align: center;
	}
	
	.selector-title {
		font-size: 36rpx;
		font-weight: bold;
		color: #000000;
	}
	
	.tag-selector-body {
		padding: 24rpx 32rpx;
		overflow-y: auto;
		flex: 1;
	}
	
	.customer-info {
		background-color: #f2f2f7;
		padding: 24rpx;
		border-radius: 16rpx;
		margin-bottom: 24rpx;
	}
	
	.customer-name {
		display: block;
		font-size: 30rpx;
		font-weight: bold;
		color: #000000;
		margin-bottom: 8rpx;
	}
	
	.customer-phone {
		display: block;
		font-size: 26rpx;
		color: #8e8e93;
	}
	
	.tag-group {
		margin-bottom: 32rpx;
	}
	
	.group-title {
		display: block;
		font-size: 28rpx;
		font-weight: bold;
		color: #000000;
		margin-bottom: 16rpx;
	}
	
	.tag-list {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}
	
	.tag-item {
		padding: 12rpx 24rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		border: 2rpx solid transparent;
		transition: all 0.2s ease;
	}
	
	.tag-item text {
		font-size: 26rpx;
		color: #000000;
	}
	
	.tag-selected {
		background-color: #007AFF;
		border-color: #007AFF;
	}
	
	.tag-selected text {
		color: #ffffff;
		font-weight: bold;
	}
	
	.tag-selector-footer {
		display: flex;
		border-top: 1rpx solid #f2f2f7;
		padding: 0;
	}
	
	.tag-selector-footer .dialog-btn {
		flex: 1;
		padding: 28rpx 0;
		text-align: center;
		font-size: 30rpx;
		font-weight: 600;
		border-radius: 0;
	}
	
	.tag-selector-footer .cancel-btn {
		border-right: 1rpx solid #f2f2f7;
	}
	
	/* 分页控件样式 */
	.pagination {
		padding: 32rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-top: 1rpx solid #f2f2f7;
	}
	
	.pagination-info {
		flex: 1;
	}
	
	.page-info-text {
		font-size: 26rpx;
		color: #8e8e93;
		font-weight: 500;
	}
	
	.pagination-buttons {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}
	
	.page-btn {
		background-color: #007AFF;
		color: #ffffff;
		padding: 12rpx 24rpx;
		border-radius: 12rpx;
		font-size: 26rpx;
		font-weight: 600;
		border: none;
		min-width: 120rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.3);
		transition: all 0.2s ease;
	}
	
	.page-btn:active {
		transform: scale(0.95);
		opacity: 0.9;
	}
	
	.page-btn-disabled {
		background-color: #e5e5ea;
		color: #8e8e93;
		box-shadow: none;
		opacity: 0.6;
	}
	
	.page-number {
		font-size: 28rpx;
		color: #000000;
		font-weight: 600;
		min-width: 60rpx;
		text-align: center;
	}
	
	/* SIM卡选择器样式 */
	.sim-selector-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 10000;
	}
	
	.sim-selector-content {
		width: 85%;
		max-width: 320px;
		background-color: white;
		border-radius: 20rpx;
		overflow: hidden;
		animation: popupShow 0.3s ease-out;
	}
	
	.sim-selector-header {
		padding: 32rpx;
		border-bottom: 1rpx solid #f2f2f7;
		text-align: center;
	}
	
	.sim-selector-body {
		padding: 24rpx;
	}
	
	.sim-card-item {
		display: flex;
		align-items: center;
		padding: 24rpx;
		background-color: #f2f2f7;
		border-radius: 16rpx;
		margin-bottom: 16rpx;
		transition: all 0.2s ease;
		position: relative;
	}
	
	.sim-card-item:last-child {
		margin-bottom: 0;
	}
	
	.sim-card-item:active {
		transform: scale(0.98);
		background-color: #e5e5ea;
	}
	
	.sim-card-selected {
		background-color: #007AFF;
	}
	
	.sim-card-icon {
		font-size: 48rpx;
		margin-right: 16rpx;
	}
	
	.sim-card-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 4rpx;
	}
	
	.sim-card-name {
		font-size: 30rpx;
		font-weight: bold;
		color: #000000;
	}
	
	.sim-card-selected .sim-card-name {
		color: #ffffff;
	}
	
	.sim-carrier {
		font-size: 24rpx;
		color: #8e8e93;
	}
	
	.sim-card-selected .sim-carrier {
		color: #ffffff;
		opacity: 0.8;
	}
	
	.sim-number {
		font-size: 22rpx;
		color: #8e8e93;
		margin-top: 4rpx;
	}
	
	.sim-card-selected .sim-number {
		color: #ffffff;
		opacity: 0.7;
	}
	
	.sim-card-check {
		font-size: 40rpx;
		color: #ffffff;
		font-weight: bold;
		margin-left: 16rpx;
	}
	
	.sim-selector-footer {
		display: flex;
		border-top: 1rpx solid #f2f2f7;
		padding: 0;
	}
	
	.sim-selector-footer .dialog-btn {
		flex: 1;
		padding: 28rpx 0;
		text-align: center;
		font-size: 30rpx;
		font-weight: 600;
		border-radius: 0;
	}
	
	.sim-selector-footer .cancel-btn {
		background-color: #f2f2f7;
		color: #000000;
	}
</style>

