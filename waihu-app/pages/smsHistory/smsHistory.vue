<template>
	<view class="container">
		<view class="content">
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			<view v-else-if="smsRecords.length === 0" class="empty">
				<text class="empty-text">暂无短信记录</text>
			</view>
			<view v-else class="sms-list">
				<view v-for="record in smsRecords" :key="record.id" class="sms-item" @click="viewSmsDetail(record)">
					<view class="sms-header">
						<text class="customer-name">{{ record.customerName || '未知客户' }}</text>
						<text class="sms-time">{{ formatTime(record.sendTime) }}</text>
					</view>
					<view class="sms-info">
						<text class="phone-number">{{ record.phone }}</text>
						<view class="sms-status" :class="getStatusClass(record.sendStatus)">
							<text>{{ getStatusText(record.sendStatus) }}</text>
						</view>
					</view>
					<view class="sms-content">
						<text class="content-text">{{ record.smsContent || '无内容' }}</text>
					</view>
					<view v-if="record.replyContent" class="sms-reply">
						<text class="reply-label">回复记录：</text>
						<text class="reply-count">{{ getReplyCount(record.replyContent) }}条</text>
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
		
		<!-- 短信详情弹窗 -->
		<view v-if="showDetailDialog" class="detail-overlay" @click="closeDetailDialog">
			<view class="detail-content" @click.stop>
				<view class="detail-header">
					<text class="detail-title">短信详情</text>
					<text class="close-btn" @click="closeDetailDialog">✕</text>
				</view>
				<view class="detail-body">
					<view class="detail-item">
						<text class="detail-label">客户姓名：</text>
						<text class="detail-value">{{ currentRecord?.customerName || '未知客户' }}</text>
					</view>
					<view class="detail-item">
						<text class="detail-label">手机号码：</text>
						<text class="detail-value">{{ currentRecord?.phone }}</text>
					</view>
					<view class="detail-item">
						<text class="detail-label">发送时间：</text>
						<text class="detail-value">{{ formatTime(currentRecord?.sendTime) }}</text>
					</view>
					<view class="detail-item">
						<text class="detail-label">发送状态：</text>
						<text class="detail-value">{{ getStatusText(currentRecord?.sendStatus) }}</text>
					</view>
					<view class="detail-item full">
						<text class="detail-label">短信内容：</text>
						<text class="detail-value">{{ currentRecord?.smsContent }}</text>
					</view>
					<view v-if="currentRecord?.replyContent" class="detail-item full">
						<text class="detail-label">聊天记录：</text>
						<view class="chat-history">
							<view v-for="(chat, index) in parseChatHistory(currentRecord.replyContent)" :key="index" class="chat-item" :class="chat.type">
								<view class="chat-bubble">
									<text class="chat-content">{{ chat.content }}</text>
									<text class="chat-time">{{ chat.time }}</text>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	// 导入短信记录API
	import smsRecordApi from '../../api/smsRecord.js';
	
	export default {
		data() {
			return {
				smsRecords: [],
				loading: false,
				currentPage: 1,
				pageSize: 10,
				totalCount: 0,
				showDetailDialog: false,
				currentRecord: null
			}
		},
		onLoad() {
			this.loadSmsRecords();
		},
		onShow() {
			// 页面显示时刷新数据
			this.loadSmsRecords();
		},
		methods: {
			// 加载短信记录列表
			async loadSmsRecords() {
				this.loading = true;
				try {
					// 使用API文件中的方法请求数据，并配置不显示内置loading
					const response = await smsRecordApi.getSmsRecordList({
						pageNum: this.currentPage,
						pageSize: this.pageSize
					}, {showLoading: false});
					
					this.smsRecords = response.rows || [];
					this.totalCount = response.total || 0;
				} catch (error) {
					console.error('加载短信记录失败:', error);
				} finally {
					this.loading = false;
				}
			},
			
			// 获取状态样式类
			getStatusClass(status) {
				const statusMap = {
					'0': 'status-pending',
					'1': 'status-success',
					'2': 'status-failed'
				};
				return statusMap[status] || 'status-pending';
			},
			
			// 获取状态文本
			getStatusText(status) {
				const statusMap = {
					'0': '待发送',
					'1': '已发送',
					'2': '发送失败'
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
			
			// 获取回复数量
			getReplyCount(replyContent) {
				if (!replyContent) return 0;
				try {
					const chatHistory = JSON.parse(replyContent);
					return Array.isArray(chatHistory) ? chatHistory.length : 0;
				} catch (error) {
					return 0;
				}
			},
			
			// 解析聊天记录
			parseChatHistory(replyContent) {
				if (!replyContent) return [];
				try {
					const chatHistory = JSON.parse(replyContent);
					return Array.isArray(chatHistory) ? chatHistory : [];
				} catch (error) {
					console.error('解析聊天记录失败:', error);
					return [];
				}
			},
			
			// 查看短信详情
			viewSmsDetail(record) {
				this.currentRecord = record;
				this.showDetailDialog = true;
			},
			
			// 关闭详情弹窗
			closeDetailDialog() {
				this.showDetailDialog = false;
				this.currentRecord = null;
			},
			
			// 跳转到首页
			toFirstPage() {
				if (this.currentPage !== 1) {
					this.currentPage = 1;
					this.loadSmsRecords();
				}
			},
			
			// 跳转到上一页
			toPrevPage() {
				if (this.currentPage > 1) {
					this.currentPage--;
					this.loadSmsRecords();
				}
			},
			
			// 跳转到下一页
			toNextPage() {
				const totalPages = Math.ceil(this.totalCount / this.pageSize);
				if (this.currentPage < totalPages) {
					this.currentPage++;
					this.loadSmsRecords();
				}
			},
			
			// 跳转到末页
			toLastPage() {
				const totalPages = Math.ceil(this.totalCount / this.pageSize);
				if (this.currentPage !== totalPages) {
					this.currentPage = totalPages;
					this.loadSmsRecords();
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
				this.loadSmsRecords();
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
	
	.sms-list {
		padding: 0;
	}
	
	.sms-item {
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		transition: background-color 0.3s;
	}
	
	.sms-item:active {
		background-color: #f5f5f5;
	}
	
	.sms-item:last-child {
		border-bottom: none;
	}
	
	.sms-header {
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
	
	.sms-time {
		font-size: 24rpx;
		color: #999;
	}
	
	.sms-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 15rpx;
	}
	
	.phone-number {
		font-size: 28rpx;
		color: #666;
	}
	
	.sms-status {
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
	
	.sms-content {
		margin-bottom: 10rpx;
	}
	
	.content-text {
		font-size: 26rpx;
		color: #666;
		line-height: 1.6;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
		text-overflow: ellipsis;
	}
	
	.sms-reply {
		display: flex;
		align-items: center;
		gap: 8rpx;
	}
	
	.reply-label {
		font-size: 24rpx;
		color: #999;
	}
	
	.reply-count {
		font-size: 24rpx;
		color: #2196f3;
		font-weight: bold;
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
	
	/* 详情弹窗样式 */
	.detail-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}
	
	.detail-content {
		width: 90%;
		max-width: 600rpx;
		max-height: 80vh;
		background-color: #fff;
		border-radius: 20rpx;
		overflow: hidden;
		display: flex;
		flex-direction: column;
	}
	
	.detail-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.detail-title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
	}
	
	.close-btn {
		font-size: 40rpx;
		color: #999;
		width: 40rpx;
		height: 40rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.detail-body {
		padding: 30rpx;
		overflow-y: auto;
		flex: 1;
	}
	
	.detail-item {
		display: flex;
		margin-bottom: 20rpx;
	}
	
	.detail-item.full {
		flex-direction: column;
	}
	
	.detail-label {
		font-size: 28rpx;
		color: #999;
		min-width: 160rpx;
		margin-bottom: 10rpx;
	}
	
	.detail-value {
		font-size: 28rpx;
		color: #333;
		flex: 1;
		word-break: break-all;
	}
	
	/* 聊天记录样式 */
	.chat-history {
		margin-top: 10rpx;
		background-color: #f5f5f5;
		border-radius: 10rpx;
		padding: 20rpx;
		max-height: 400rpx;
		overflow-y: auto;
	}
	
	.chat-item {
		margin-bottom: 20rpx;
	}
	
	.chat-item:last-child {
		margin-bottom: 0;
	}
	
	.chat-bubble {
		display: inline-block;
		max-width: 80%;
		padding: 16rpx 20rpx;
		border-radius: 16rpx;
		word-break: break-all;
	}
	
	.chat-item.sent .chat-bubble {
		background-color: #007aff;
		margin-left: auto;
		float: right;
	}
	
	.chat-item.sent .chat-content {
		color: #fff;
	}
	
	.chat-item.received .chat-bubble {
		background-color: #fff;
		float: left;
	}
	
	.chat-item.received .chat-content {
		color: #333;
	}
	
	.chat-content {
		font-size: 26rpx;
		line-height: 1.5;
		display: block;
		margin-bottom: 8rpx;
	}
	
	.chat-time {
		font-size: 20rpx;
		color: rgba(255, 255, 255, 0.7);
		display: block;
	}
	
	.chat-item.received .chat-time {
		color: #999;
	}
</style>
