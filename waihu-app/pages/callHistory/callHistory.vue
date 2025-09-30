<template>
	<view class="container">
		<view class="header">
			<text class="title">历史通话</text>
		</view>
		<view class="content">
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			<view v-else-if="callRecords.length === 0" class="empty">
				<text class="empty-text">暂无通话记录</text>
			</view>
			<view v-else class="call-list">
				<view v-for="record in callRecords" :key="record.id" class="call-item">
					<view class="call-header">
						<text class="customer-name">{{ record.customerName || '未知客户' }}</text>
						<text class="call-time">{{ formatTime(record.callTime) }}</text>
					</view>
					<view class="call-info">
						<text class="phone-number">{{ record.phoneNumber }}</text>
						<view class="call-status" :class="getStatusClass(record.callStatus)">
							<text>{{ getStatusText(record.callStatus) }}</text>
						</view>
					</view>
					<view v-if="record.callDuration" class="call-footer">
						<text class="duration">通话时长：{{ formatDuration(record.callDuration) }}</text>
						<text v-if="record.recordingUrl" class="recording" @click="playRecording(record.recordingUrl)">🎵 播放录音</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	// 导入通话记录API
	const callRecordApi = require('../../api/callRecord.js');
		export default {
		data() {
			return {
				callRecords: [],
				loading: false
			}
		},
		onLoad() {
			this.loadCallRecords();
		},
		onShow() {
			// 页面显示时刷新数据
			this.loadCallRecords();
		},
		methods: {
			// 加载通话记录列表
			async loadCallRecords() {
				this.loading = true;
				try {
					// 使用API文件中的方法请求数据，并配置不显示内置loading
					const response = await callRecordApi.getCallRecordList({},{showLoading: false});
					
					// request.js已经处理了响应状态的检查
					this.callRecords = response.rows || [];
				} catch (error) {
					console.error('加载通话记录失败:', error);
					// 错误处理已在request.js中处理
				} finally {
					this.loading = false;
				}
			},
			
			// 获取状态样式类
			getStatusClass(status) {
				const statusMap = {
					'0': 'status-pending',
					'1': 'status-success',
					'2': 'status-failed',
					'3': 'status-missed'
				};
				return statusMap[status] || 'status-pending';
			},
			
			// 获取状态文本
			getStatusText(status) {
				const statusMap = {
					'0': '待通话',
					'1': '已接通',
					'2': '未接通',
					'3': '已挂断'
				};
				return statusMap[status] || '未知状态';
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
			
			// 格式化通话时长
			formatDuration(seconds) {
				if (!seconds || seconds <= 0) return '0秒';
				const minutes = Math.floor(seconds / 60);
				const remainingSeconds = seconds % 60;
				if (minutes > 0) {
					return `${minutes}分${remainingSeconds}秒`;
				} else {
					return `${remainingSeconds}秒`;
				}
			},
			
			// 播放录音（占位函数）
			playRecording(url) {
				uni.showToast({
					title: '播放录音功能待实现',
					icon: 'none'
				});
			}
		}
	}
</script>

<style>
	.container {
		padding: 20rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.header {
		background-color: #fff;
		padding: 30rpx;
		border-radius: 10rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
	}
	
	.title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
	}
	
	.content {
		background-color: #fff;
		border-radius: 10rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
		overflow: hidden;
	}
	
	.loading {
		padding: 60rpx 0;
		text-align: center;
	}
	
	.loading text {
		font-size: 28rpx;
		color: #999;
	}
	
	.empty {
		padding: 100rpx 0;
		text-align: center;
	}
	
	.empty-text {
		font-size: 28rpx;
		color: #999;
	}
	
	.call-list {
		padding: 0;
	}
	
	.call-item {
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.call-item:last-child {
		border-bottom: none;
	}
	
	.call-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15rpx;
	}
	
	.customer-name {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}
	
	.call-time {
		font-size: 24rpx;
		color: #999;
	}
	
	.call-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15rpx;
	}
	
	.phone-number {
		font-size: 28rpx;
		color: #666;
	}
	
	.call-status {
		padding: 8rpx 16rpx;
		border-radius: 15rpx;
		font-size: 24rpx;
	}
	
	.status-pending {
		background-color: #fff7e6;
		color: #ff9800;
	}
	
	.status-success {
		background-color: #e8f5e9;
		color: #4caf50;
	}
	
	.status-failed {
		background-color: #ffebee;
		color: #f44336;
	}
	
	.status-missed {
		background-color: #e3f2fd;
		color: #2196f3;
	}
	
	.call-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.duration {
		font-size: 24rpx;
		color: #999;
	}
	
	.recording {
		font-size: 24rpx;
		color: #2196f3;
	}
</style>
