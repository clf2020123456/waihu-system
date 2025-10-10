<template>
	<view class="container">
		<!-- 筛选条件区域 -->
		<view class="filter-section">
			<view class="filter-header" @click="toggleFilters">
				<view class="filter-header-left">
					<view class="filter-icon">🔍</view>
					<text class="filter-title">筛选条件</text>
					<view class="filter-badge" v-if="activeFilterCount > 0">{{ activeFilterCount }}</view>
				</view>
				<view class="filter-arrow" :class="{ 'rotate': filtersExpanded }"></view>
			</view>
			
			<view class="filter-content" v-show="filtersExpanded">
				<view class="filter-grid">
					<view class="filter-item">
						<view class="filter-label-wrapper">
							<text class="filter-label">👤 客户名称</text>
						</view>
						<input class="filter-input" v-model="filters.customerName" placeholder="请输入客户名称" />
					</view>
					
					<view class="filter-item">
						<view class="filter-label-wrapper">
							<text class="filter-label">📱 手机号</text>
						</view>
						<input class="filter-input" v-model="filters.phone" placeholder="请输入手机号" type="number" />
					</view>
					
					<view class="filter-item">
						<view class="filter-label-wrapper">
							<text class="filter-label">🏷️ 标签</text>
						</view>
						<input class="filter-input" v-model="filters.tags" placeholder="请输入标签" />
					</view>
					
					<view class="filter-item filter-item-full">
						<view class="filter-label-wrapper">
							<text class="filter-label">💰 消费金额</text>
						</view>
						<view class="amount-range">
							<input class="filter-input amount-input" v-model="filters.minAmount" placeholder="最低金额" type="number" />
							<text class="range-separator">-</text>
							<input class="filter-input amount-input" v-model="filters.maxAmount" placeholder="最高金额" type="number" />
						</view>
					</view>
				</view>
				
				<view class="filter-actions">
					<button class="btn-reset" @click="reset">
						<text class="btn-icon">🔄</text>
						<text>重置</text>
					</button>
					<button class="btn-search" @click="search">
						<text class="btn-icon">🔍</text>
						<text>查询</text>
					</button>
				</view>
			</view>
		</view>
		
		<view class="customer-list">
			<view class="list-header">
				<view class="list-header-left">
					<text class="list-title">客户列表</text>
					<view class="list-count-badge">{{ totalCount }}</view>
				</view>
				<view class="list-header-actions">
					<button class="action-btn download-btn" @click="handleDownloadTemplate">
						<text class="action-icon">📥</text>
						<text class="action-text">模板</text>
					</button>
					<button class="action-btn import-btn" @click="handleImport">
						<text class="action-icon">📤</text>
						<text class="action-text">导入</text>
					</button>
				</view>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="loading" class="loading">
				<view class="loading-spinner"></view>
				<text class="loading-text">加载中...</text>
			</view>
			
			<!-- 空状态 -->
			<view v-else-if="customerList.length === 0" class="empty">
				<view class="empty-icon">📋</view>
				<text class="empty-text">暂无客户数据</text>
				<text class="empty-hint">试试调整筛选条件</text>
			</view>
			
			<!-- 客户列表 -->
			<view v-else class="customer-items">
				<view v-for="(customer, index) in customerList" :key="customer.id || index" class="customer-item">
					<view class="customer-card">
						<view class="customer-header">
							<view class="customer-avatar">
								<text class="avatar-text">{{ getAvatarText(customer.customerName) }}</text>
							</view>
							<view class="customer-main-info">
								<text class="customer-name">{{ customer.customerName || '未命名' }}</text>
								<view class="customer-phone-row">
									<!-- <text class="phone-icon"></text> -->
									<text class="customer-phone">{{ customer.phone || '未设置' }}</text>
								</view>
							</view>
							<view class="call-button" v-if="customer.phone" @click="makePhoneCall(customer)">
								<text class="call-icon">📞</text>
							</view>
						</view>
						
						<view class="customer-details">
							<view class="detail-item" v-if="customer.tags">
								<text class="detail-label">🏷️ 标签</text>
								<view class="tag-container">
									<text class="tag-item" v-for="(tag, tagIndex) in getTagArray(customer.tags)" :key="tagIndex">{{ tag }}</text>
								</view>
							</view>
							
							<view class="detail-row">
								<view class="detail-item">
									<text class="detail-label">💰 消费金额</text>
									<text class="detail-value amount-value">¥{{ formatAmount(customer.consumptionAmount) }}</text>
								</view>
								<view class="detail-item">
									<text class="detail-label">🕐 创建时间</text>
									<text class="detail-value">{{ formatTime(customer.createTime) }}</text>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>

			<!-- 分页控件 -->
			<view class="pagination" v-if="totalCount > 0">
				<view class="pagination-info">
					<text class="pagination-text">共 {{ totalCount }} 条</text>
					<text class="pagination-text">第 {{ currentPage }}/{{ Math.ceil(totalCount / pageSize) }} 页</text>
				</view>
				<view class="pagination-controls">
					<button class="page-btn" :class="{ 'disabled': currentPage <= 1 }" :disabled="currentPage <= 1" @click="toFirstPage">
						<text>⏮️</text>
					</button>
					<button class="page-btn" :class="{ 'disabled': currentPage <= 1 }" :disabled="currentPage <= 1" @click="toPrevPage">
						<text>◀️</text>
					</button>
					<view class="page-indicator">
						<text>{{ currentPage }}</text>
					</view>
					<button class="page-btn" :class="{ 'disabled': currentPage >= Math.ceil(totalCount / pageSize) }" :disabled="currentPage >= Math.ceil(totalCount / pageSize)" @click="toNextPage">
						<text>▶️</text>
					</button>
					<button class="page-btn" :class="{ 'disabled': currentPage >= Math.ceil(totalCount / pageSize) }" :disabled="currentPage >= Math.ceil(totalCount / pageSize)" @click="toLastPage">
						<text>⏭️</text>
					</button>
					<view class="page-jump">
						<input class="page-input" type="number" :value="currentPage" @input="handlePageInput" @confirm="jumpToPage" min="1" :max="Math.ceil(totalCount / pageSize)" />
						<button class="jump-btn" @click="jumpToPage">跳转</button>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getCustomerList, downloadTemplate, importCustomer } from '@/api/customer.js';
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
					phone: '',
					tags: '',
					minAmount: '',
					maxAmount: ''
				},
				filterTimer: null,
				filtersExpanded: true,
				showImportDialog: false,
				importing: false
			}
		},
		computed: {
			// 计算激活的筛选条件数量
			activeFilterCount() {
				let count = 0;
				if (this.filters.customerName.trim()) count++;
				if (this.filters.phone.trim()) count++;
				if (this.filters.tags.trim()) count++;
				if (this.filters.minAmount) count++;
				if (this.filters.maxAmount) count++;
				return count;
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
				if (this.filters.tags.trim()) {
					params.tags = this.filters.tags.trim();
				}
				if (this.filters.minAmount) {
					params.minAmount = this.filters.minAmount;
				}
				if (this.filters.maxAmount) {
					params.maxAmount = this.filters.maxAmount;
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
					phone: '',
					tags: '',
					minAmount: '',
					maxAmount: ''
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
			},
			
			/**
			 * 跳转到首页
			 */
			toFirstPage() {
				if (this.currentPage !== 1) {
					this.currentPage = 1;
					this.loadCustomerList();
				}
			},
			
			/**
			 * 跳转到上一页
			 */
			toPrevPage() {
				if (this.currentPage > 1) {
					this.currentPage--;
					this.loadCustomerList();
				}
			},
			
			/**
			 * 跳转到下一页
			 */
			toNextPage() {
				const totalPages = Math.ceil(this.totalCount / this.pageSize);
				if (this.currentPage < totalPages) {
					this.currentPage++;
					this.loadCustomerList();
				}
			},
			
			/**
			 * 跳转到末页
			 */
			toLastPage() {
				const totalPages = Math.ceil(this.totalCount / this.pageSize);
				if (this.currentPage !== totalPages) {
					this.currentPage = totalPages;
					this.loadCustomerList();
				}
			},
			
			/**
			 * 处理页码输入
			 */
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
			
			/**
			 * 跳转到指定页码
			 */
			jumpToPage() {
				this.loadCustomerList();
			},
			
			/**
			 * 获取头像文字（取客户名称首字）
			 */
			getAvatarText(name) {
				if (!name || name === '未命名') return '?';
				return name.charAt(0).toUpperCase();
			},
			
			/**
			 * 格式化金额
			 */
			formatAmount(amount) {
				if (!amount && amount !== 0) return '0.00';
				return parseFloat(amount).toFixed(2);
			},
			
			/**
			 * 获取标签数组
			 */
			getTagArray(tags) {
				if (!tags) return [];
				if (typeof tags === 'string') {
					return tags.split(',').map(tag => tag.trim()).filter(tag => tag);
				}
				return Array.isArray(tags) ? tags : [];
			},
			
			/**
			 * 下载导入模板
			 */
			async handleDownloadTemplate() {
				try {
					uni.showLoading({
						title: '正在下载...',
						mask: true
					});
					
					const res = await downloadTemplate();
					
					uni.hideLoading();
					
					// 保存文件
					uni.saveFile({
						tempFilePath: res.tempFilePath,
						success: (saveRes) => {
							uni.showToast({
								title: '模板已保存',
								icon: 'success',
								duration: 2000
							});
							
							// 打开文档
							uni.openDocument({
								filePath: saveRes.savedFilePath,
								showMenu: true,
								success: () => {
									console.log('打开文档成功');
								},
								fail: (err) => {
									console.error('打开文档失败:', err);
									uni.showModal({
										title: '提示',
										content: '文件已保存到: ' + saveRes.savedFilePath,
										showCancel: false
									});
								}
							});
						},
						fail: (err) => {
							console.error('保存文件失败:', err);
							uni.showToast({
								title: '保存失败',
								icon: 'none'
							});
						}
					});
				} catch (error) {
					uni.hideLoading();
					console.error('下载模板失败:', error);
					uni.showToast({
						title: '下载失败',
						icon: 'none'
					});
				}
			},
			
			/**
			 * 导入客户
			 */
			handleImport() {
				uni.chooseMessageFile({
					count: 1,
					extension: ['xls', 'xlsx'],
					success: async (res) => {
						if (res.tempFiles && res.tempFiles.length > 0) {
							const file = res.tempFiles[0];
							
							// 检查文件大小（限制10MB）
							if (file.size > 10 * 1024 * 1024) {
								uni.showToast({
									title: '文件大小不能超过10MB',
									icon: 'none'
								});
								return;
							}
							
							// 确认导入
							uni.showModal({
								title: '确认导入',
								content: `确定要导入文件"${file.name}"吗？`,
								success: async (modalRes) => {
									if (modalRes.confirm) {
										await this.performImport(file.path);
									}
								}
							});
						}
					},
					fail: (err) => {
						console.error('选择文件失败:', err);
						// 如果选择聊天文件失败，尝试使用普通文件选择
						this.handleImportFallback();
					}
				});
			},
			
			/**
			 * 备选导入方法（使用文件管理器）
			 */
			handleImportFallback() {
				// #ifdef APP-PLUS
				uni.chooseFile({
					count: 1,
					extension: ['.xls', '.xlsx'],
					success: async (res) => {
						if (res.tempFilePaths && res.tempFilePaths.length > 0) {
							await this.performImport(res.tempFilePaths[0]);
						}
					},
					fail: (err) => {
						console.error('选择文件失败:', err);
						uni.showToast({
							title: '选择文件失败',
							icon: 'none'
						});
					}
				});
				// #endif
				
				// #ifdef H5
				uni.showToast({
					title: 'H5环境暂不支持导入',
					icon: 'none'
				});
				// #endif
			},
			
			/**
			 * 执行导入
			 */
			async performImport(filePath) {
				try {
					this.importing = true;
					uni.showLoading({
						title: '正在导入...',
						mask: true
					});
					
					const result = await importCustomer(filePath);
					
					uni.hideLoading();
					this.importing = false;
					
					if (result.code === 200) {
						uni.showToast({
							title: result.msg || '导入成功',
							icon: 'success',
							duration: 2000
						});
						
						// 重新加载列表
						this.currentPage = 1;
						this.loadCustomerList();
					} else {
						uni.showModal({
							title: '导入失败',
							content: result.msg || '导入失败，请检查文件格式',
							showCancel: false
						});
					}
				} catch (error) {
					uni.hideLoading();
					this.importing = false;
					console.error('导入失败:', error);
					uni.showModal({
						title: '导入失败',
						content: error.message || '导入过程中发生错误，请重试',
						showCancel: false
					});
				}
			}
		}
	}
</script>

<style>
	/* 整体容器 */
	.container {
		padding: 16rpx;
		background: linear-gradient(180deg, #f0f4f8 0%, #e8ecf1 100%);
		min-height: 100vh;
	}
	
	/* ========== 筛选区域样式 ========== */
	.filter-section {
		background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
		border-radius: 12rpx;
		margin-bottom: 16rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
		overflow: hidden;
	}
	
	.filter-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16rpx 20rpx;
		background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
		cursor: pointer;
	}
	
	.filter-header-left {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}
	
	.filter-icon {
		font-size: 28rpx;
		animation: pulse 2s ease-in-out infinite;
	}
	
	@keyframes pulse {
		0%, 100% { transform: scale(1); }
		50% { transform: scale(1.1); }
	}
	
	.filter-title {
		font-size: 28rpx;
		color: #ffffff;
		font-weight: 600;
		letter-spacing: 0.5rpx;
	}
	
	.filter-badge {
		min-width: 32rpx;
		height: 32rpx;
		line-height: 32rpx;
		text-align: center;
		background-color: #ff6b6b;
		color: #fff;
		font-size: 20rpx;
		border-radius: 16rpx;
		padding: 0 8rpx;
		font-weight: bold;
		box-shadow: 0 2rpx 6rpx rgba(255, 107, 107, 0.4);
	}
	
	.filter-arrow {
		width: 0;
		height: 0;
		border-left: 10rpx solid transparent;
		border-right: 10rpx solid transparent;
		border-top: 16rpx solid #ffffff;
		transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	}
	
	.filter-arrow.rotate {
		transform: rotate(180deg);
	}
	
	.filter-content {
		padding: 20rpx;
		background-color: #ffffff;
	}
	
	.filter-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}
	
	.filter-item {
		flex: 1;
		min-width: calc(50% - 8rpx);
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}
	
	.filter-item-full {
		flex: 100%;
		min-width: 100%;
	}
	
	.filter-label-wrapper {
		display: flex;
		align-items: center;
	}
	
	.filter-label {
		font-size: 24rpx;
		color: #4a5568;
		font-weight: 500;
	}
	
	.filter-input {
		height: 68rpx;
		border: 2rpx solid #e2e8f0;
		border-radius: 10rpx;
		padding: 0 20rpx;
		font-size: 26rpx;
		color: #2d3748;
		background-color: #f7fafc;
		transition: all 0.3s ease;
	}
	
	.filter-input:focus {
		border-color: #667eea;
		background-color: #ffffff;
		box-shadow: 0 0 0 3rpx rgba(102, 126, 234, 0.1);
	}
	
	.amount-range {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}
	
	.amount-input {
		flex: 1;
	}
	
	.range-separator {
		font-size: 24rpx;
		color: #a0aec0;
		font-weight: 500;
	}
	
	.filter-actions {
		display: flex;
		justify-content: flex-end;
		gap: 16rpx;
		padding-top: 16rpx;
		border-top: 2rpx solid #f0f0f0;
	}
	
	.btn-reset,
	.btn-search {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
		height: 68rpx;
		padding: 0 32rpx;
		font-size: 26rpx;
		border-radius: 10rpx;
		font-weight: 500;
		transition: all 0.3s ease;
		border: none;
	}
	
	.btn-icon {
		font-size: 28rpx;
	}
	
	.btn-reset {
		color: #718096;
		background-color: #edf2f7;
		border: 2rpx solid #e2e8f0;
	}
	
	.btn-reset:active {
		background-color: #e2e8f0;
		transform: scale(0.98);
	}
	
	.btn-search {
		color: #ffffff;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.4);
	}
	
	.btn-search:active {
		box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.4);
		transform: scale(0.98);
	}
	
	/* ========== 客户列表样式 ========== */
	.customer-list {
		background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
		border-radius: 12rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
		overflow: hidden;
	}
	
	.list-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 16rpx 20rpx;
		background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
	}
	
	.list-header-left {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}
	
	.list-header-actions {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}
	
	.action-btn {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		min-width: 80rpx;
		height: 68rpx;
		padding: 6rpx 12rpx;
		background-color: rgba(255, 255, 255, 0.2);
		border: 2rpx solid rgba(255, 255, 255, 0.3);
		border-radius: 10rpx;
		transition: all 0.3s ease;
		font-size: 20rpx;
		color: #ffffff;
	}
	
	.action-btn:active {
		background-color: rgba(255, 255, 255, 0.3);
		transform: scale(0.95);
	}
	
	.action-icon {
		font-size: 28rpx;
		margin-bottom: 4rpx;
	}
	
	.action-text {
		font-size: 20rpx;
		color: #ffffff;
		font-weight: 500;
	}
	
	.download-btn:active {
		box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.4);
	}
	
	.import-btn:active {
		box-shadow: 0 2rpx 8rpx rgba(118, 75, 162, 0.4);
	}
	
	.list-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #ffffff;
		letter-spacing: 0.5rpx;
	}
	
	.list-count-badge {
		min-width: 38rpx;
		height: 38rpx;
		line-height: 38rpx;
		text-align: center;
		background-color: #ff6b6b;
		color: #fff;
		font-size: 22rpx;
		border-radius: 19rpx;
		padding: 0 10rpx;
		font-weight: bold;
		box-shadow: 0 2rpx 6rpx rgba(255, 107, 107, 0.4);
	}
	
	/* 加载状态 */
	.loading {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 80rpx 0;
		gap: 16rpx;
	}
	
	.loading-spinner {
		width: 50rpx;
		height: 50rpx;
		border: 4rpx solid #e2e8f0;
		border-top-color: #667eea;
		border-radius: 50%;
		animation: spin 1s linear infinite;
	}
	
	@keyframes spin {
		to { transform: rotate(360deg); }
	}
	
	.loading-text {
		font-size: 26rpx;
		color: #718096;
	}
	
	/* 空状态 */
	.empty {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 100rpx 0;
		gap: 16rpx;
	}
	
	.empty-icon {
		font-size: 100rpx;
		opacity: 0.3;
	}
	
	.empty-text {
		font-size: 28rpx;
		color: #718096;
		font-weight: 500;
	}
	
	.empty-hint {
		font-size: 24rpx;
		color: #a0aec0;
	}
	
	/* 客户列表项 */
	.customer-items {
		padding: 12rpx;
	}
	
	.customer-item {
		margin-bottom: 12rpx;
	}
	
	.customer-item:last-child {
		margin-bottom: 0;
	}
	
	.customer-card {
		background: #ffffff;
		border-radius: 12rpx;
		padding: 16rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
		transition: all 0.3s ease;
		border: 2rpx solid transparent;
	}
	
	.customer-card:active {
		transform: scale(0.98);
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
	}
	
	.customer-header {
		display: flex;
		align-items: center;
		gap: 16rpx;
		margin-bottom: 12rpx;
		padding-bottom: 12rpx;
		border-bottom: 2rpx solid #f7fafc;
	}
	
	.customer-avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 36rpx;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
	}
	
	.avatar-text {
		font-size: 30rpx;
		color: #ffffff;
		font-weight: bold;
	}
	
	.customer-main-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}
	
	.customer-name {
		font-size: 28rpx;
		font-weight: 600;
		color: #2d3748;
		line-height: 1.3;
	}
	
	.customer-phone-row {
		display: flex;
		align-items: center;
		gap: 6rpx;
	}
	
	.phone-icon {
		font-size: 20rpx;
	}
	
	.customer-phone {
		font-size: 24rpx;
		color: #718096;
		font-family: 'Courier New', monospace;
	}
	
	.call-button {
		width: 72rpx;
		height: 72rpx;
		border-radius: 36rpx;
		background: linear-gradient(135deg, #007AFF 0%, #007AFF 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-shadow: 0 2rpx 8rpx rgba(72, 187, 120, 0.3);
		transition: all 0.3s ease;
	}
	
	.call-button:active {
		transform: scale(0.9);
		box-shadow: 0 2rpx 6rpx rgba(72, 187, 120, 0.3);
	}
	
	.call-icon {
		font-size: 36rpx;
	}
	
	.customer-details {
		display: flex;
		flex-direction: column;
		gap: 12rpx;
	}
	
	.detail-row {
		display: flex;
		gap: 12rpx;
	}
	
	.detail-item {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
		padding: 12rpx;
		background-color: #f7fafc;
		border-radius: 10rpx;
	}
	
	.detail-label {
		font-size: 22rpx;
		color: #a0aec0;
		font-weight: 500;
	}
	
	.detail-value {
		font-size: 26rpx;
		color: #2d3748;
		font-weight: 500;
	}
	
	.amount-value {
		color: #f56565;
		font-weight: 600;
		font-size: 28rpx;
	}
	
	.tag-container {
		display: flex;
		flex-wrap: wrap;
		gap: 8rpx;
	}
	
	.tag-item {
		padding: 6rpx 16rpx;
		background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
		color: #667eea;
		border-radius: 16rpx;
		font-size: 22rpx;
		font-weight: 500;
		border: 1rpx solid #667eea30;
	}
	
	/* ========== 分页样式 ========== */
	.pagination {
		padding: 16rpx 20rpx;
		background-color: #ffffff;
		border-top: 2rpx solid #f0f0f0;
	}
	
	.pagination-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16rpx;
	}
	
	.pagination-text {
		font-size: 24rpx;
		color: #718096;
		font-weight: 500;
	}
	
	.pagination-controls {
		display: flex;
		justify-content: center;
		align-items: center;
		flex-wrap: wrap;
		gap: 8rpx;
	}
	
	.page-btn {
		min-width: 60rpx;
		height: 60rpx;
		padding: 0 12rpx;
		font-size: 28rpx;
		color: #4a5568;
		background-color: #f7fafc;
		border: 2rpx solid #e2e8f0;
		border-radius: 10rpx;
		transition: all 0.3s ease;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.page-btn:active {
		background-color: #edf2f7;
		transform: scale(0.95);
	}
	
	.page-btn.disabled {
		opacity: 0.4;
		cursor: not-allowed;
	}
	
	.page-indicator {
		min-width: 60rpx;
		height: 60rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		color: #ffffff;
		font-size: 26rpx;
		font-weight: 600;
		border-radius: 10rpx;
		box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
	}
	
	.page-jump {
		display: flex;
		align-items: center;
		gap: 8rpx;
		margin-left: 4rpx;
	}
	
	.page-input {
		width: 88rpx;
		height: 60rpx;
		text-align: center;
		border: 2rpx solid #e2e8f0;
		border-radius: 10rpx;
		font-size: 26rpx;
		background-color: #f7fafc;
		color: #2d3748;
		font-weight: 500;
		transition: all 0.3s ease;
	}
	
	.page-input:focus {
		border-color: #667eea;
		background-color: #ffffff;
		box-shadow: 0 0 0 3rpx rgba(102, 126, 234, 0.1);
	}
	
	.jump-btn {
		padding: 0 24rpx;
		height: 60rpx;
		font-size: 24rpx;
		color: #ffffff;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		border: none;
		border-radius: 10rpx;
		transition: all 0.3s ease;
		font-weight: 500;
		box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
	}
	
	.jump-btn:active {
		box-shadow: 0 2rpx 6rpx rgba(102, 126, 234, 0.3);
		transform: scale(0.95);
	}
</style>
