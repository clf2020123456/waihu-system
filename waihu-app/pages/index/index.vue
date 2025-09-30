<template>
	<view class="container">
		<view class="header">
			<image class="logo" src="/static/logo.png"></image>
			<text class="title">外呼系统</text>
			<text class="subtitle">任务管理</text>
		</view>
		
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
						<view class="task-status" :class="getStatusClass(task.taskStatus)">
							<text>{{ getStatusText(task.taskStatus) }}</text>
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
</template>

<script>
	import { get } from '@/utils/request.js';
	
	export default {
		data() {
			return {
				taskList: [],
				loading: false,
				taskStats: {
					total: 0,
					running: 0,
					completed: 0
				}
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
				uni.showModal({
					title: '任务详情',
					content: `任务名称：${task.taskName}\n状态：${this.getStatusText(task.taskStatus)}\n号码数量：${task.customerCount || 0}\n时间间隔：${task.randomInterval}秒\n创建时间：${this.formatTime(task.createTime)}`,
					showCancel: false
				});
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
	
	/* 头部区域 - iOS风格 */
	.header {
		background: linear-gradient(180deg, #007AFF 0%, #0051D5 100%);
		padding: 120rpx 40rpx 60rpx;
		text-align: center;
		position: relative;
	}
	
	.logo {
		width: 100rpx;
		height: 100rpx;
		margin-bottom: 24rpx;
		border-radius: 20rpx;
		box-shadow: 0 8rpx 24rpx rgba(0, 122, 255, 0.3);
	}
	
	.title {
		font-size: 44rpx;
		font-weight: 700;
		color: #ffffff;
		display: block;
		margin-bottom: 8rpx;
		letter-spacing: -0.5rpx;
	}
	
	.subtitle {
		font-size: 28rpx;
		color: rgba(255, 255, 255, 0.8);
		display: block;
		font-weight: 400;
	}
	
	/* 统计卡片 - iOS卡片风格 */
	.task-stats {
		display: flex;
		background-color: #ffffff;
		margin: -30rpx 32rpx 32rpx;
		border-radius: 24rpx;
		padding: 40rpx 0;
		box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.08);
		position: relative;
		z-index: 10;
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
	}
	
	.stats-label {
		font-size: 26rpx;
		color: #8e8e93;
		display: block;
		font-weight: 500;
	}
	
	/* 任务列表区域 */
	.task-list {
		background-color: #ffffff;
		margin: 0 32rpx;
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.08);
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
		transition: background-color 0.2s ease;
	}
	
	.task-item:last-child {
		border-bottom: none;
	}
	
	.task-item:active {
		background-color: #f2f2f7;
	}
	
	.task-header {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		margin-bottom: 16rpx;
	}
	
	.task-name {
		font-size: 32rpx;
		font-weight: 600;
		color: #000000;
		flex: 1;
		margin-right: 16rpx;
		line-height: 1.4;
		letter-spacing: -0.3rpx;
	}
	
	.task-status {
		padding: 8rpx 16rpx;
		border-radius: 12rpx;
		font-size: 24rpx;
		font-weight: 600;
		text-align: center;
		min-width: 80rpx;
	}
	
	.status-pending {
		background-color: #fff3cd;
		color: #856404;
	}
	
	.status-running {
		background-color: #d1ecf1;
		color: #0c5460;
	}
	
	.status-completed {
		background-color: #d4edda;
		color: #155724;
	}
	
	.status-cancelled {
		background-color: #f8d7da;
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
</style>
