<template>
	<view class="container">
		<!-- 筛选条件区域 -->
		<view class="filter-section">
			<view class="filter-header" @click="toggleFilters">
				<text class="filter-title">筛选条件</text>
				<!-- <text class="filter-toggle">{{ filtersExpanded ? '收起' : '展开' }}</text> -->
				<view class="filter-arrow" :class="{ 'rotate': filtersExpanded }"></view>
			</view>
			
			<view class="filter-content" v-show="filtersExpanded">
				<view class="filter-row">
					<view class="filter-item">
						<text class="filter-label">客户名称</text>
						<input class="filter-input" v-model="filters.customerName" placeholder="请输入客户名称" />
					</view>
				</view>
				<view class="filter-row">
					<view class="filter-item">
						<text class="filter-label">手机号</text>
						<input class="filter-input" v-model="filters.phone" placeholder="请输入手机号" />
					</view>
				</view>
			</view>
			
			<view class="filter-actions">
				<button class="btn-search" @click="search">查询</button>
				<button class="btn-reset" @click="reset">重置</button>
			</view>
		</view>
		
		<view class="customer-list">
			<view class="list-header">
				<text class="list-title">客户列表</text>
				<text class="list-count">共{{ totalCount }}个客户</text>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			
			<!-- 空状态 -->
			<view v-else-if="customerList.length === 0" class="empty">
				<text class="empty-text">暂无客户数据</text>
			</view>
			
			<!-- 客户列表 -->
			<view v-else class="customer-items">
				<view v-for="(customer, index) in customerList" :key="customer.id || index" class="customer-item" @click="makePhoneCall(customer)">
					<view class="customer-main">
						<view class="customer-info">
							<text class="customer-name">{{ customer.customerName || '未命名' }}</text>
							<text class="customer-phone">{{ customer.phone || '未设置' }}</text>
							<text class="customer-tags">标签：{{ customer.tags || '无' }}</text>
							<text class="customer-amount">消费金额：{{ customer.consumptionAmount || 0 }}元</text>
						</view>
					</view>
					<text class="customer-time">创建时间：{{ formatTime(customer.createTime) }}</text>
					<view class="call-icon" v-if="customer.phone">📞</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getCustomerList } from '@/api/customer.js';
	export default {
		data() {
			return {
				customerList: [],
				totalCount: 0,
				loading: false,
				currentPage: 1,
			pageSize: 10,
			filters: {
				customerName: '',
				phone: ''
			},
			filterTimer: null,
			filtersExpanded: false
			}
		},
		onLoad() {
			this.loadCustomerList();
		},
		methods: {
			/**
			 * 加载客户列表
			 */
			async loadCustomerList() {
			try {
				this.loading = true;
				// 获取当前登录用户的ID（这里假设从本地存储获取，实际项目中可能需要从其他地方获取）
				const userId = uni.getStorageSync('userId') || '';
				const response = await getCustomerList({
					pageNum: this.currentPage,
					pageSize: this.pageSize,
					userId: userId,
					...this.getFilterParams()
				});
					this.customerList = response.rows || [];
					this.totalCount = response.total || 0;
				} catch (error) {
					console.error('获取客户列表失败:', error);
					uni.showToast({
						title: '获取客户列表失败',
						icon: 'none'
					});
				} finally {
					this.loading = false;
				}
			},
			
			/**
			 * 格式化时间
			 */
			formatTime(timeStr) {
				if (!timeStr) return '未知';
				return timeStr;
			},
			
			/**
			 * 获取筛选参数
			 */
			getFilterParams() {
				const params = {};
				if (this.filters.customerName.trim()) {
					params.customerName = this.filters.customerName.trim();
				}
				if (this.filters.phone.trim()) {
					params.phone = this.filters.phone.trim();
				}
				return params;
			},
		
		/**
			 * 搜索
			 */
			search() {
				this.currentPage = 1;
				this.loadCustomerList();
			},
			
			/**
			 * 重置
			 */
			reset() {
				this.filters = {
					customerName: '',
					phone: ''
				};
				this.currentPage = 1;
				this.loadCustomerList();
			},
			
			/**
			 * 切换筛选条件展开/收起
			 */
			toggleFilters() {
				this.filtersExpanded = !this.filtersExpanded;
			},
		
		/**
		 * 拨打电话
		 */
		makePhoneCall(customer) {
				if (!customer.phone) {
					uni.showToast({
						title: '该客户没有电话号码',
						icon: 'none'
					});
					return;
				}
				
				uni.makePhoneCall({
					phoneNumber: customer.phone,
					success: () => {
						console.log('拨打电话成功', customer.phone);
					},
					fail: (error) => {
						console.error('拨打电话失败:', error);
						if (error.errMsg !== 'makePhoneCall:fail cancel') {
							uni.showToast({
								title: '拨打电话失败',
								icon: 'none'
							});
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
	
	.customer-list {
		background-color: #fff;
		border-radius: 10rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
		overflow: hidden;
	}
	
	.list-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 2rpx solid #f0f0f0;
	}
	
	.list-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}
	
	.list-count {
		font-size: 24rpx;
		color: #999;
	}
	
	.loading {
		padding: 100rpx 0;
		text-align: center;
	}
	
	.empty {
		padding: 160rpx 0;
		text-align: center;
	}
	
	.empty-text {
		font-size: 28rpx;
		color: #999;
	}
	
	.filter-section {
		background-color: #fff;
		border-radius: 12rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
		overflow: hidden;
	}
	
	.filter-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16rpx 24rpx;
		background-color: #f8f8f8;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.filter-title {
		font-size: 26rpx;
		color: #333;
		font-weight: 500;
	}
	
	.filter-toggle {
		font-size: 24rpx;
		color: #666;
		margin-right: 8rpx;
	}
	
	.filter-arrow {
		width: 0;
		height: 0;
		border-left: 10rpx solid transparent;
		border-right: 10rpx solid transparent;
		border-top: 16rpx solid #999;
		transition: transform 0.3s ease;
	}
	
	.filter-arrow.rotate {
		transform: rotate(180deg);
	}
	
	.filter-content {
		padding: 24rpx;
	}
	
	.filter-row {
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
		margin-bottom: 16rpx;
	}
	
	.filter-row:last-child {
		margin-bottom: 0;
	}
	
	.filter-item {
		display: flex;
		align-items: center;
		width: calc(50% - 8rpx);
		margin-bottom: 16rpx;
	}
	
	.filter-row:first-child .filter-item {
		width: 100%;
	}
	
	.filter-label {
		font-size: 24rpx;
		color: #666;
		width: 100rpx;
		flex-shrink: 0;
	}
	
	.filter-input {
		flex: 1;
		height: 68rpx;
		border: 1rpx solid #e0e0e0;
		border-radius: 8rpx;
		padding: 0 20rpx;
		font-size: 24rpx;
		transition: all 0.3s;
		background-color: #fafafa;
	}
	
	.filter-input:focus {
		border-color: #007aff;
		outline: none;
		background-color: #fff;
	}
	
	.filter-actions {
		display: flex;
		justify-content: flex-end;
		gap: 16rpx;
		padding: 16rpx 24rpx;
		border-top: 1rpx solid #f0f0f0;
	}
	
	.btn-search {
		height: 72rpx;
		padding: 0 36rpx;
		font-size: 24rpx;
		color: #fff;
		background-color: #007aff;
		border: none;
		border-radius: 8rpx;
		line-height: 72rpx;
		transition: background-color 0.3s;
	}
	
	.btn-search:active {
		background-color: #0051a8;
	}
	
	.btn-reset {
		height: 72rpx;
		padding: 0 36rpx;
		font-size: 24rpx;
		color: #666;
		background-color: #f5f5f5;
		border: 1rpx solid #e0e0e0;
		border-radius: 8rpx;
		line-height: 72rpx;
		transition: all 0.3s;
	}
	
	.btn-reset:active {
		background-color: #e9e9e9;
	}
	
	.customer-items {
		padding: 0;
	}
	
	.customer-item {
		padding: 20rpx 30rpx;
		border-bottom: 2rpx solid #f0f0f0;
		position: relative;
	}
	
	.customer-item:last-child {
		border-bottom: none;
	}
	
	.customer-main {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		margin-bottom: 10rpx;
	}
	
	.customer-info {
		flex: 1;
	}
	
	.customer-name {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
		display: block;
		margin-bottom: 8rpx;
	}
	
	.customer-phone {
		font-size: 26rpx;
		color: #666;
		display: block;
		margin-bottom: 8rpx;
	}
	
	.customer-tags {
		font-size: 24rpx;
		color: #999;
		display: block;
		margin-bottom: 8rpx;
	}
	
	.customer-amount {
		font-size: 26rpx;
		color: #e74c3c;
		display: block;
		font-weight: bold;
	}
	
	.customer-time {
		font-size: 22rpx;
		color: #999;
	}
	
	.call-icon {
		position: absolute;
		right: 30rpx;
		top: 50%;
		transform: translateY(-50%);
		font-size: 40rpx;
		color: #07c160;
	}
</style>
