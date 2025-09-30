<template>
	<view class="container">
		<view class="task-stats">
			<view class="stats-item">
				<text class="stats-number">{{ taskStats.total }}</text>
				<text class="stats-label">总任务</text>
			</view>
			<view class="stats-item">
				<text class="stats-number">{{ taskStats.running }}</text>
				<text class="stats-label">进行中</text>
			</view>
			<view class="stats-item">
				<text class="stats-number">{{ taskStats.completed }}</text>
				<text class="stats-label">已完成</text>
			</view>
		</view>
		
		<view class="task-list">
			<view class="list-header">
				<text class="list-title">任务列表</text>
				<view class="refresh-btn" @click="loadTaskList">
					<text class="refresh-icon">🔄</text>
				</view>
			</view>
			
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			
			<view v-else-if="taskList.length === 0" class="empty">
				<text class="empty-icon">📋</text>
				<text class="empty-text">暂无任务</text>
			</view>
			
			<view v-else class="task-items">
				<view v-for="task in taskList" :key="task.id" class="task-item" @click="viewTaskDetail(task)">
					<view class="task-header">
						<text class="task-name">{{ task.taskName }}</text>
						<view class="header-actions">
							<view class="task-status" :class="getStatusClass(task.taskStatus)">
								<text>{{ getStatusText(task.taskStatus) }}</text>
							</view>
							<!-- 一键拨号按钮 -->
							<button class="dial-btn" @click.stop="startTaskAutoCall(task)">
								一键拨号
							</button>
							<!-- 批量短信按钮 -->
							<button class="sms-btn" @click.stop="showSmsDialog(task)">
								批量短信
							</button>
						</view>
					</view>
					
					<view class="task-info">
						<view class="info-item">
							<text class="info-label">号码数量</text>
							<text class="info-value">{{ task.customerCount || 0 }}</text>
						</view>
						<view class="info-item">
							<text class="info-label">时间间隔</text>
							<text class="info-value">{{ task.randomInterval }}秒</text>
						</view>
					</view>
					
					<view class="task-footer">
						<text class="create-time">创建时间：{{ formatTime(task.createTime) }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
	
	<!-- 批量短信编辑弹窗 -->
	<view v-if="smsDialogVisible" class="sms-popup-overlay">
		<view class="sms-popup-content">
		<view class="sms-dialog">
			<view class="sms-title">批量发送短信</view>
			<view class="task-info-brief">
				<text class="info-text">任务名称：{{ currentTask?.taskName }}</text>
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
</template>

<script>
		import { get, post } from '@/utils/request.js';
		
		export default {

				data() {
					return {
					taskList: [],
					loading: false,
					taskStats: {
						total: 0,
						running: 0,
						completed: 0
					},
					smsDialogVisible: false,
					currentTask: null,
					smsContent: '',
					maxSmsLength: 70
				}
			},
			onLoad() {
				this.loadTaskList();
			},
			onShow() {
				// 页面显示时刷新数据
				this.loadTaskList();
			},
			methods: {
				// 加载任务列表
				async loadTaskList() {
					this.loading = true;
					try {
						const response = await get('/system/task/list', {}, {
							showLoading: false
						});
							
						this.taskList = response.rows || [];
						this.calculateStats();
					} catch (error) {
						console.error('加载任务列表失败:', error);
						uni.showToast({
							title: error.message || '加载失败',
							icon: 'none'
						});
					} finally {
						this.loading = false;
					}
				},
				
				// 计算任务统计
				calculateStats() {
					this.taskStats.total = this.taskList.length;
					this.taskStats.running = this.taskList.filter(task => task.taskStatus === '1').length;
					this.taskStats.completed = this.taskList.filter(task => task.taskStatus === '2').length;
				},
				
				// 获取状态样式类
				getStatusClass(status) {
					const statusMap = {
						'0': 'status-pending',
						'1': 'status-running',
						'2': 'status-completed',
						'3': 'status-cancelled'
					};
					return statusMap[status] || 'status-pending';
				},
				
				// 获取状态文本
				getStatusText(status) {
					const statusMap = {
						'0': '待处理',
						'1': '进行中',
						'2': '已完成',
						'3': '已取消'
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
				
				// 查看任务详情
				viewTaskDetail(task) {
					uni.navigateTo({
						url: `/pages/taskDetail/taskDetail?taskId=${task.id}`
					});
				},
				
				// 开始任务的自动拨号
				startTaskAutoCall(task) {
					// 直接跳转到任务详情页并启动一键拨号
					uni.navigateTo({
						url: `/pages/taskDetail/taskDetail?taskId=${task.id}&autoCall=true`
					});
				},
				
				// 显示短信编辑弹窗
				showSmsDialog(task) {
					this.currentTask = task;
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
						console.error('发送批量短信失败:', error);
						uni.showToast({
							title: error.message || '发送失败',
							icon: 'none'
						});
					} finally {
						uni.hideLoading();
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
	}
	
	.stats-label {
		font-size: 26rpx;
		color: #8e8e93;
		display: block;
		font-weight: 500;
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
	
	.task-name {
		font-size: 32rpx;
		font-weight: 600;
		color: #000000;
		letter-spacing: -0.3rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		display: block;
		margin-bottom: 8rpx;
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
		justify-content: space-between;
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
	}
	
	.create-time {
		font-size: 24rpx;
		color: #8e8e93;
		font-weight: 400;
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
	
	/* 批量短信按钮 */
	.sms-btn {
		background-color: #5AC8FA;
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
</style>
