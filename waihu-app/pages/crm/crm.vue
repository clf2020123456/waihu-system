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
				<!-- <view class="list-header-actions">
					<button class="action-btn download-btn" @click="handleDownloadTemplate">
						<text class="action-icon">📥</text>
						<text class="action-text">下载模板</text>
					</button>
					<button class="action-btn import-btn" @click="handleImport">
						<text class="action-icon">📤</text>
						<text class="action-text">导入客户</text>
					</button>
				</view> -->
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
						
						<view class="detail-item" v-if="customer.remark">
							<text class="detail-label">📝 备注</text>
							<text class="detail-value remark-value">{{ customer.remark }}</text>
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
				filtersExpanded: true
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
						title: '正在下载模板...',
						mask: true
					});
					
					const res = await downloadTemplate();
					
					uni.hideLoading();
					
					// 保存文件
					uni.saveFile({
						tempFilePath: res.tempFilePath,
						success: (saveRes) => {
							// 显示成功提示
							uni.showModal({
								title: '✅ 下载成功',
								content: `📄 客户导入模板已保存\n\n📍 文件位置：\n${saveRes.savedFilePath}\n\n💡 提示：点击"确定"打开文件查看`,
								confirmText: '打开文件',
								cancelText: '稍后查看',
								success: (modalRes) => {
									if (modalRes.confirm) {
										// 尝试打开文档
										uni.openDocument({
											filePath: saveRes.savedFilePath,
											showMenu: true,
											success: () => {
												console.log('打开文档成功');
											},
											fail: (err) => {
												console.error('打开文档失败:', err);
												uni.showToast({
													title: '请在文件管理器中查看',
													icon: 'none',
													duration: 2000
												});
											}
										});
									}
								}
							});
						},
						fail: (err) => {
							console.error('保存文件失败:', err);
							uni.showModal({
								title: '❌ 保存失败',
								content: '文件保存失败，请检查存储权限或稍后重试',
								showCancel: false,
								confirmText: '我知道了'
							});
						}
					});
				} catch (error) {
					uni.hideLoading();
					console.error('下载模板失败:', error);
					uni.showModal({
						title: '❌ 下载失败',
						content: '模板下载失败，请检查网络连接或稍后重试\n\n错误信息：' + (error.message || '未知错误'),
						showCancel: false,
						confirmText: '我知道了'
					});
				}
			},
			
		/**
		 * 导入客户 - 选择文件并上传
		 */
		handleImport() {
			console.log('=== handleImport 被调用 ===');
			// 显示操作选择
			uni.showActionSheet({
				itemList: ['从文件管理器选择', '查看导入说明'],
				success: (res) => {
					console.log('用户选择了选项:', res.tapIndex);
					if (res.tapIndex === 0) {
						// 选择文件
						console.log('准备调用 chooseAndUploadFile');
						this.chooseAndUploadFile();
					} else if (res.tapIndex === 1) {
						// 显示说明
						console.log('显示导入说明');
						this.showImportGuide();
					}
				},
				fail: (err) => {
					console.log('showActionSheet 失败:', err);
				}
			});
		},
			
			/**
			 * 选择并上传文件
			 */
			chooseAndUploadFile() {
				// #ifdef H5
				// H5端使用原生input选择文件
				this.chooseFileForH5();
				// #endif
				
				// #ifdef APP-PLUS
				// App端使用plus的文件选择
				this.chooseFileForApp();
				// #endif
				
				// #ifdef MP-WEIXIN
				// 微信小程序使用chooseMessageFile
				uni.chooseMessageFile({
					count: 1,
					type: 'file',
					extension: ['.xls', '.xlsx'],
					success: (res) => {
						console.log('选择文件成功:', res);
						if (res.tempFiles && res.tempFiles.length > 0) {
							const tempFilePath = res.tempFiles[0].path;
							console.log('文件路径:', tempFilePath);
							this.uploadExcelFile(tempFilePath);
						} else {
							uni.showToast({
								title: '未选择文件',
								icon: 'none'
							});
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
			},
			
		/**
		 * App端选择文件
		 */
		chooseFileForApp() {
			// #ifdef APP-PLUS
			try {
				console.log('=== chooseFileForApp 开始执行 ===');
				
				// 使用 uni.chooseFile API（推荐方式）
				// 注意：这需要在manifest.json中配置权限
				uni.chooseFile({
					count: 1,
					extension: ['.xls', '.xlsx'],
					success: (res) => {
						console.log('chooseFile 成功:', res);
						if (res.tempFiles && res.tempFiles.length > 0) {
							const tempFilePath = res.tempFiles[0].path;
							console.log('选择的文件路径:', tempFilePath);
							this.uploadExcelFile(tempFilePath);
						} else {
							console.log('tempFiles 为空');
							uni.showToast({
								title: '未选择文件',
								icon: 'none'
							});
						}
					},
					fail: (err) => {
						console.error('chooseFile 失败:', err);
						// 如果 uni.chooseFile 不支持，使用原生方法
						this.chooseFileForAppNative();
					}
				});
			} catch (e) {
				console.error('chooseFile 异常:', e);
				// 降级到原生方法
				this.chooseFileForAppNative();
			}
			// #endif
		},
		
		/**
		 * App端选择文件（原生方法）
		 */
		chooseFileForAppNative() {
			// #ifdef APP-PLUS
			try {
				console.log('=== 使用原生方法选择文件 ===');
				const main = plus.android.runtimeMainActivity();
				const Intent = plus.android.importClass('android.content.Intent');
				const intent = new Intent(Intent.ACTION_GET_CONTENT);
				intent.setType('*/*'); // 所有文件类型
				intent.addCategory(Intent.CATEGORY_OPENABLE);
				
				// 保存当前上下文
				const that = this;
				const requestCode = 1001;
				
				// 定义 onActivityResult 回调
				const onActivityResultCallback = (requestCode, resultCode, data) => {
					console.log('onActivityResult 被调用 - requestCode:', requestCode, 'resultCode:', resultCode);
					
					// 移除监听器（只执行一次）
					plus.globalEvent.removeEventListener('onActivityResult', onActivityResultCallback);
					
					if (requestCode === 1001 && resultCode === -1 && data) { // RESULT_OK = -1
						try {
							const uri = data.getData();
							console.log('选择的文件URI:', uri.toString());
							
							// 将URI转换为真实路径
							const filePath = that.getRealPathFromURI(uri);
							console.log('文件路径:', filePath);
							
							if (filePath) {
								that.uploadExcelFile(filePath);
							} else {
								uni.showToast({
									title: '获取文件路径失败',
									icon: 'none'
								});
							}
						} catch (e) {
							console.error('处理文件失败:', e);
							uni.showToast({
								title: '处理文件失败: ' + e.message,
								icon: 'none',
								duration: 3000
							});
						}
					} else {
						console.log('用户取消选择或返回结果无效');
					}
				};
				
				// 添加 onActivityResult 监听器
				plus.globalEvent.addEventListener('onActivityResult', onActivityResultCallback);
				
				// 启动文件选择器
				main.startActivityForResult(intent, requestCode);
				console.log('文件选择器已启动');
			} catch (e) {
				console.error('打开文件选择器失败:', e);
				uni.showModal({
					title: '提示',
					content: '打开文件选择器失败。请确保已授予应用存储权限。错误: ' + e.message,
					showCancel: false
				});
			}
			// #endif
		},
			
			/**
			 * 从URI获取真实文件路径
			 */
			getRealPathFromURI(uri) {
				// #ifdef APP-PLUS
				try {
					const main = plus.android.runtimeMainActivity();
					const ContentResolver = plus.android.importClass('android.content.ContentResolver');
					const Cursor = plus.android.importClass('android.database.Cursor');
					
					const resolver = main.getContentResolver();
					const cursor = resolver.query(uri, null, null, null, null);
					
					if (cursor && cursor.moveToFirst()) {
						const columnIndex = cursor.getColumnIndex('_data');
						if (columnIndex !== -1) {
							const filePath = cursor.getString(columnIndex);
							cursor.close();
							return filePath;
						}
						cursor.close();
					}
					
					// 如果上面的方法失败，尝试直接使用URI路径
					const uriString = uri.toString();
					if (uriString.startsWith('file://')) {
						return uriString.replace('file://', '');
					}
					
					// 对于content://格式的URI，尝试复制到临时文件
					return this.copyUriToTempFile(uri);
				} catch (e) {
					console.error('getRealPathFromURI error:', e);
					return null;
				}
				// #endif
			},
			
			/**
			 * 将URI内容复制到临时文件
			 */
			copyUriToTempFile(uri) {
				// #ifdef APP-PLUS
				try {
					const main = plus.android.runtimeMainActivity();
					const InputStream = plus.android.importClass('java.io.InputStream');
					const FileOutputStream = plus.android.importClass('java.io.FileOutputStream');
					const File = plus.android.importClass('java.io.File');
					
					const resolver = main.getContentResolver();
					const inputStream = resolver.openInputStream(uri);
					
					// 创建临时文件
					const tempDir = plus.io.convertLocalFileSystemURL('_doc/');
					const tempFileName = 'import_temp_' + Date.now() + '.xlsx';
					const tempFilePath = tempDir + tempFileName;
					
					const file = new File(tempFilePath);
					const outputStream = new FileOutputStream(file);
					
					// 复制内容
					const buffer = plus.android.newArray('byte', 1024);
					let len;
					while ((len = inputStream.read(buffer)) > 0) {
						outputStream.write(buffer, 0, len);
					}
					
					inputStream.close();
					outputStream.close();
					
					return tempFilePath;
				} catch (e) {
					console.error('copyUriToTempFile error:', e);
					return null;
				}
				// #endif
			},
			
		/**
		 * H5端选择文件
		 */
		chooseFileForH5() {
			console.log('H5端开始选择文件...');
			// 创建文件选择input
			const input = document.createElement('input');
			input.type = 'file';
			input.accept = '.xls,.xlsx,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
			input.onchange = (e) => {
				const file = e.target.files[0];
				console.log('选择的文件:', file);
				if (file) {
					console.log('文件名:', file.name, '文件大小:', file.size, '文件类型:', file.type);
					// H5端需要使用文件对象
					this.uploadExcelFileH5(file);
				} else {
					console.log('未选择文件');
					uni.showToast({
						title: '未选择文件',
						icon: 'none'
					});
				}
			};
			input.click();
		},
			
			/**
			 * 上传Excel文件 (App端和小程序)
			 */
			async uploadExcelFile(filePath) {
				try {
					uni.showLoading({
						title: '正在导入...',
						mask: true
					});
					
					const result = await importCustomer(filePath);
					
					uni.hideLoading();
					
					// 显示导入结果
					uni.showModal({
						title: '✅ 导入成功',
						content: result.msg || '客户数据已成功导入',
						showCancel: false,
						success: () => {
							// 重新加载客户列表
							this.loadCustomerList();
						}
					});
				} catch (error) {
					uni.hideLoading();
					console.error('导入失败:', error);
					uni.showModal({
						title: '❌ 导入失败',
						content: error.message || '导入失败，请检查文件格式是否正确',
						showCancel: false
					});
				}
			},
			
		/**
		 * 上传Excel文件 (H5端)
		 */
		async uploadExcelFileH5(file) {
			try {
				console.log('开始上传Excel文件(H5):', file);
				uni.showLoading({
					title: '正在导入...',
					mask: true
				});
				
				// H5端直接传递File对象
				console.log('调用importCustomer接口...');
				const result = await importCustomer(file);
				console.log('导入成功，结果:', result);
				
				uni.hideLoading();
				
				// 显示导入结果
				uni.showModal({
					title: '✅ 导入成功',
					content: result.msg || '客户数据已成功导入',
					showCancel: false,
					success: () => {
						// 重新加载客户列表
						this.loadCustomerList();
					}
				});
			} catch (error) {
				uni.hideLoading();
				console.error('导入失败:', error);
				uni.showModal({
					title: '❌ 导入失败',
					content: error.message || '导入失败，请检查文件格式是否正确',
					showCancel: false
				});
			}
		},
			
			/**
			 * 显示导入说明
			 */
			showImportGuide() {
				uni.showModal({
					title: '💡 导入客户说明',
					content: '📋 操作步骤：\n\n1️⃣ 点击"下载模板"下载Excel模板到手机\n\n2️⃣ 使用WPS或Excel打开模板，填写客户信息（姓名、手机号为必填项）\n\n3️⃣ 保存文件后，通过微信/QQ发送给自己（或文件传输助手）\n\n4️⃣ 点击"导入客户"→"从文件管理器选择"\n\n5️⃣ 从聊天记录中选择刚才发送的Excel文件\n\n6️⃣ 等待上传和导入完成\n\n💡 提示：\n• 支持 .xls 和 .xlsx 格式\n• 重复客户自动跳过\n• 导入的客户会自动关联到您的账户',
					confirmText: '我知道了',
					showCancel: false
				});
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
		flex-direction: row;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		min-width: 120rpx;
		height: 68rpx;
		padding: 0 20rpx;
		background: linear-gradient(135deg, rgba(255, 255, 255, 0.25) 0%, rgba(255, 255, 255, 0.15) 100%);
		border: 2rpx solid rgba(255, 255, 255, 0.4);
		border-radius: 34rpx;
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		font-size: 24rpx;
		color: #ffffff;
		backdrop-filter: blur(10rpx);
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	}
	
	.action-btn:active {
		background: linear-gradient(135deg, rgba(255, 255, 255, 0.35) 0%, rgba(255, 255, 255, 0.25) 100%);
		transform: scale(0.96) translateY(2rpx);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
	}
	
	.action-icon {
		font-size: 32rpx;
		line-height: 1;
	}
	
	.action-text {
		font-size: 24rpx;
		color: #ffffff;
		font-weight: 600;
		letter-spacing: 0.5rpx;
	}
	
	.download-btn {
		background: linear-gradient(135deg, rgba(52, 199, 89, 0.3) 0%, rgba(48, 209, 88, 0.2) 100%);
		border-color: rgba(52, 199, 89, 0.5);
	}
	
	.download-btn:active {
		background: linear-gradient(135deg, rgba(52, 199, 89, 0.4) 0%, rgba(48, 209, 88, 0.3) 100%);
		box-shadow: 0 2rpx 8rpx rgba(52, 199, 89, 0.3);
	}
	
	.import-btn {
		background: linear-gradient(135deg, rgba(255, 159, 10, 0.3) 0%, rgba(255, 149, 0, 0.2) 100%);
		border-color: rgba(255, 159, 10, 0.5);
	}
	
	.import-btn:active {
		background: linear-gradient(135deg, rgba(255, 159, 10, 0.4) 0%, rgba(255, 149, 0, 0.3) 100%);
		box-shadow: 0 2rpx 8rpx rgba(255, 159, 10, 0.3);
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
	
	.remark-value {
		color: #4a5568;
		font-size: 24rpx;
		line-height: 1.6;
		word-break: break-all;
		white-space: pre-wrap;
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
