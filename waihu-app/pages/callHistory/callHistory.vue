<template>
	<view class="container">
		<view class="content">
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			<view v-else-if="callRecords.length === 0" class="empty">
				<text class="empty-text">暂无通话记录</text>
			</view>
			<view v-else class="call-list">
				<view v-for="record in callRecords" :key="record.id" class="call-item">
					<view class="call-content">
						<view class="call-header">
							<text class="customer-name">{{ record.customerName || '未知客户' }}</text>
							<text class="call-time">{{ formatTime(record.callTime) }}</text>
						</view>
						<view class="call-info">
							<text class="phone-number">{{ record.phone }}</text>
							<view class="call-status" :class="getStatusClass(record.callStatus)">
								<text>{{ record.tags }}</text>
							</view>
						</view>
						<view v-if="record.callDuration" class="call-footer">
							<text class="duration">通话时长：{{ formatDuration(record.callDuration) }}</text>
							<!-- <text v-if="record.callRecordingUrl" class="recording" @click="playRecording(record.callRecordingUrl, record.id)">
								{{ currentPlayingId === record.id ? '⏸ 暂停' : '🎵 播放录音' }}
							</text> -->
						</view>
					</view>
					<view class="call-actions">
						<button class="delete-btn" @click="handleDelete(record.id)">删除</button>
					</view>
				</view>
			</view>
			
			<!-- 分页控件 -->
			<view class="pagination" v-if="totalCount > 0">
				<view class="pagination-info">
					<text>共 {{ totalCount }} 条记录</text>
					<text>第 {{ currentPage }} / {{ Math.ceil(totalCount / pageSize) }} 页</text>
				</view>
				<view class="pagination-controls">
					<button class="page-btn" :disabled="currentPage <= 1" @click="toFirstPage">首页</button>
					<button class="page-btn" :disabled="currentPage <= 1" @click="toPrevPage">上一页</button>
					<button class="page-btn" :disabled="currentPage >= Math.ceil(totalCount / pageSize)" @click="toNextPage">下一页</button>
					<button class="page-btn" :disabled="currentPage >= Math.ceil(totalCount / pageSize)" @click="toLastPage">末页</button>
					<view class="page-jump">
						<text>跳至</text>
						<input class="page-input" type="number" :value="currentPage" @input="handlePageInput" min="1" :max="Math.ceil(totalCount / pageSize)" />
						<text>页</text>
						<button class="jump-btn" @click="jumpToPage">确定</button>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	// 导入通话记录API
	import callRecordApi from '../../api/callRecord.js';
		export default {
	data() {
		return {
			callRecords: [],
			loading: false,
			currentPage: 1,
			pageSize: 10,
			totalCount: 0,
			audioContext: null, // 音频上下文
			currentPlayingId: null // 当前播放的录音ID
		}
	},
	onLoad() {
		this.loadCallRecords();
		// 创建音频上下文
		this.audioContext = uni.createInnerAudioContext();
		this.audioContext.onEnded(() => {
			this.currentPlayingId = null;
		});
		this.audioContext.onError((err) => {
			console.error('音频播放错误:', err);
			uni.showToast({
				title: '播放失败',
				icon: 'none'
			});
			this.currentPlayingId = null;
		});
	},
	onShow() {
		// 页面显示时刷新数据
		this.loadCallRecords();
	},
	onUnload() {
		// 页面卸载时销毁音频上下文
		if (this.audioContext) {
			this.audioContext.destroy();
		}
	},
		methods: {
		// 加载通话记录列表
		async loadCallRecords() {
			this.loading = true;
			try {
				// 使用API文件中的方法请求数据，并配置不显示内置loading
				const response = await callRecordApi.getCallRecordList({
					pageNum: this.currentPage,
					pageSize: this.pageSize
				},{showLoading: false});
				
				// request.js已经处理了响应状态的检查
				this.callRecords = response.rows || [];
				this.totalCount = response.total || 0;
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
			
		// 播放录音
		playRecording(url, recordId) {
			if (!url) {
				uni.showToast({
					title: '暂无录音',
					icon: 'none'
				});
				return;
			}
			
			try {
				// 如果正在播放同一个录音，则暂停
				if (this.currentPlayingId === recordId) {
					this.audioContext.pause();
					this.currentPlayingId = null;
					return;
				}
				
				// 如果正在播放其他录音，先停止
				if (this.currentPlayingId !== null) {
					this.audioContext.stop();
				}
				
				// 播放新录音
				this.audioContext.src = url;
				this.audioContext.play();
				this.currentPlayingId = recordId;
				
				uni.showToast({
					title: '开始播放',
					icon: 'none',
					duration: 1000
				});
			} catch (error) {
				console.error('播放录音失败:', error);
				uni.showToast({
					title: '播放失败',
					icon: 'none'
				});
			}
		},
		
		// 跳转到首页
		toFirstPage() {
			if (this.currentPage !== 1) {
				this.currentPage = 1;
				this.loadCallRecords();
			}
		},
		
		// 跳转到上一页
		toPrevPage() {
			if (this.currentPage > 1) {
				this.currentPage--;
				this.loadCallRecords();
			}
		},
		
		// 跳转到下一页
		toNextPage() {
			const totalPages = Math.ceil(this.totalCount / this.pageSize);
			if (this.currentPage < totalPages) {
				this.currentPage++;
				this.loadCallRecords();
			}
		},
		
		// 跳转到末页
		toLastPage() {
			const totalPages = Math.ceil(this.totalCount / this.pageSize);
			if (this.currentPage !== totalPages) {
				this.currentPage = totalPages;
				this.loadCallRecords();
			}
		},
		
		// 处理页码输入
		handlePageInput(e) {
			let page = parseInt(e.detail.value);
			if (isNaN(page) || page < 1) {
				page = 1;
			}
			const totalPages = Math.ceil(this.totalCount / this.pageSize);
			if (page > totalPages) {
				page = totalPages;
			}
			this.currentPage = page;
		},
		
		// 跳转到指定页码
		jumpToPage() {
			this.loadCallRecords();
		},
		
		// 删除通话记录
		handleDelete(recordId) {
			uni.showModal({
				title: '确认删除',
				content: '确定要删除这条通话记录吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							await callRecordApi.deleteMyCallRecord([recordId]);
							uni.showToast({
								title: '删除成功',
								icon: 'success'
							});
							// 删除成功后刷新列表
							this.loadCallRecords();
						} catch (error) {
							console.error('删除通话记录失败:', error);
							// 错误处理已在request.js中处理
						}
					}
				}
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
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.call-item:last-child {
		border-bottom: none;
	}
	
	.call-content {
		flex: 1;
		min-width: 0;
	}
	
	.call-actions {
		margin-left: 20rpx;
		flex-shrink: 0;
	}
	
	.delete-btn {
		padding: 0 24rpx;
		height: 56rpx;
		line-height: 56rpx;
		font-size: 24rpx;
		color: #fff;
		background-color: #ff4d4f;
		border: none;
		border-radius: 8rpx;
		transition: background-color 0.3s;
	}
	
	.delete-btn:active {
		background-color: #d93026;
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
	
	/* 分页控件样式 */
	.pagination {
		padding: 20rpx 30rpx;
		background-color: #fff;
		border-top: 2rpx solid #f0f0f0;
	}
	
	.pagination-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		font-size: 24rpx;
		color: #666;
	}
	
	.pagination-controls {
		display: flex;
		justify-content: center;
		align-items: center;
		flex-wrap: wrap;
		gap: 16rpx;
	}
	
	.page-btn {
		padding: 0 20rpx;
		height: 64rpx;
		line-height: 64rpx;
		font-size: 24rpx;
		color: #666;
		background-color: #f5f5f5;
		border: 1rpx solid #e0e0e0;
		border-radius: 8rpx;
		transition: all 0.3s;
	}
	
	.page-btn:active {
		background-color: #e9e9e9;
	}
	
	.page-btn:disabled {
		opacity: 0.5;
		cursor: not-allowed;
	}
	
	.page-jump {
		display: flex;
		align-items: center;
		gap: 10rpx;
		font-size: 24rpx;
		color: #666;
	}
	
	.page-input {
		width: 80rpx;
		height: 64rpx;
		text-align: center;
		border: 1rpx solid #e0e0e0;
		border-radius: 8rpx;
		font-size: 24rpx;
		background-color: #fafafa;
	}
	
	.page-input:focus {
		border-color: #007aff;
		outline: none;
		background-color: #fff;
	}
	
	.jump-btn {
		padding: 0 20rpx;
		height: 64rpx;
		line-height: 64rpx;
		font-size: 24rpx;
		color: #fff;
		background-color: #007aff;
		border: none;
		border-radius: 8rpx;
		transition: background-color 0.3s;
	}
	
	.jump-btn:active {
		background-color: #0051a8;
	}
</style>
