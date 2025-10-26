<template>
	<view class="container">
		<!-- 渐变背景 -->
		<view class="gradient-bg"></view>
		
		<view class="content">
			<!-- 未登录状态 -->
			<view v-if="!isLoggedIn" class="login-section">
				<view class="login-icon">
					<text class="icon">👤</text>
				</view>
				<text class="welcome-text">欢迎使用手机智拨号系统</text>
				<text class="prompt-text">请先登录以查看个人信息和工作统计</text>
				<button @click="goToLogin" class="login-btn">立即登录</button>
			</view>
			
			<!-- 已登录状态 -->
			<view v-else class="user-section">
				<!-- 用户信息区域 -->
				<view class="user-header">
					<view class="avatar">
						<text class="avatar-text">{{ getUserInitial() }}</text>
					</view>
					<view class="user-info">
						<text class="user-name">{{ userInfo.nickName || userInfo.userName }}</text>
						<text class="user-role">坐席</text>
					</view>
				</view>
				
				<!-- 统计信息卡片 -->
				<view class="stats-card">
					<text class="card-title">今日工作统计</text>
					<view class="stats-grid">
						<view class="stats-item">
							<text class="stats-number">{{ callStats.totalCalls || '0' }}</text>
							<text class="stats-label">拨号总数</text>
						</view>
						<view class="stats-item">
							<text class="stats-number success">{{ callStats.answeredCount || '0' }}</text>
							<text class="stats-label">已接听</text>
						</view>
						<view class="stats-item">
							<text class="stats-number warning">{{ callStats.unansweredCount || '0' }}</text>
							<text class="stats-label">未接听</text>
						</view>
						<view class="stats-item">
							<text class="stats-number danger">{{ callStats.rejectedCount || '0' }}</text>
							<text class="stats-label">拒接</text>
						</view>
						<view class="stats-item">
							<text class="stats-number info">{{ formatDuration(callStats.totalDuration) }}</text>
							<text class="stats-label">通话时长</text>
						</view>
						<view class="stats-item">
							<text class="stats-number primary">{{ callStats.uniquePhoneCount || '0' }}</text>
							<text class="stats-label">通话号码数</text>
						</view>
					</view>
				</view>
				
				<!-- 功能菜单 -->
				<view class="menu-section">
					<view class="menu-list">
						<view class="menu-item" @click="goToCallHistory">
							<view class="menu-icon">📞</view>
							<text class="menu-text">通话记录</text>
							<view class="menu-arrow">→</view>
						</view>
						<view class="menu-item" @click="goToCustomerList">
							<view class="menu-icon">👥</view>
							<text class="menu-text">客户管理</text>
							<view class="menu-arrow">→</view>
						</view>
						<view class="menu-item" @click="goToSmsHistory">
							<view class="menu-icon">📧</view>
							<text class="menu-text">短信记录</text>
							<view class="menu-arrow">→</view>
						</view>
						<!-- #ifdef APP-PLUS -->
						<view class="menu-item" :class="{ 'updating': isUpdating }" @click="handleCheckUpdate">
							<view class="menu-icon" :class="{ 'rotating': isUpdating }">🔄</view>
							<text class="menu-text">{{ isUpdating ? '更新中...' : '检查更新' }}</text>
							<text class="version-text">v{{ appVersion }}</text>
						</view>
						<!-- #endif -->
						<view class="menu-item logout" @click="handleLogout">
							<view class="menu-icon">🚪</view>
							<text class="menu-text">退出登录</text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { userApi } from '@/api/user.js';
	import callRecordApi from '@/api/callRecord.js';
	import { clearToken, isLoggedIn } from '@/utils/request.js';
	// #ifdef APP-PLUS
	import { doUpdate } from '@/utils/update.js';
	// #endif
	
	export default {
		data() {
			return {
				// 登录状态
				isLoggedIn: false,
				
				// 用户信息
				userInfo: {},
				
				// 通话统计信息
				callStats: {
					totalCalls: 0,           // 拨号总数
					answeredCount: 0,        // 已接听
					unansweredCount: 0,      // 未接听
					rejectedCount: 0,        // 拒接
					totalDuration: 0,        // 通话总时长(秒)
					uniquePhoneCount: 0      // 通话号码数
				},
				
				// 应用版本号
				appVersion: '1.0.0',
				
				// 更新状态
				isUpdating: false
			}
		},
		onLoad() {
			this.checkLoginStatus();
			this.getAppVersion();
		},
		onShow() {
			// 每次显示页面时检查登录状态
			this.checkLoginStatus();
		},
		methods: {
			// 检查登录状态
			checkLoginStatus() {
				this.isLoggedIn = isLoggedIn();
				if (this.isLoggedIn) {
					this.getUserInfo();
				}
			},
			
			// 获取用户信息
			async getUserInfo() {
				try {
					const result = await userApi.getUserInfo();
					if (result.code === 200) {
						this.userInfo = result.user;
						// 获取用户信息后，获取统计信息
						this.getCallStats();
					}
				} catch (error) {
					console.error('获取用户信息失败:', error);
					this.isLoggedIn = false;
					clearToken();
				}
			},
			
		// 获取通话统计信息
		async getCallStats() {
			try {
				// 获取今天的日期范围
				const today = new Date();
				const year = today.getFullYear();
				const month = String(today.getMonth() + 1).padStart(2, '0');
				const day = String(today.getDate()).padStart(2, '0');
				const todayStr = `${year}-${month}-${day}`;
				
				// 调用统计接口（后端会自动根据token获取当前用户ID）
				const params = {
					startTime: `${todayStr} 00:00:00`,
					endTime: `${todayStr} 23:59:59`
				};
				
				const result = await callRecordApi.getCallStatistics(params);
				
				if (result.code === 200 && result.data) {
					const data = result.data;
					this.callStats = {
						totalCalls: data.dialedCount || 0,           // 拨号总数（已拨号数量）
						answeredCount: data.answeredCount || 0,      // 已接听
						unansweredCount: data.unansweredCount || 0,  // 未接听
						rejectedCount: data.rejectedCount || 0,      // 拒接
						totalDuration: data.totalCallDuration || 0,  // 通话总时长(秒)
						uniquePhoneCount: data.uniquePhoneCount || 0 // 通话号码数
					};
				} else {
					// 如果接口返回失败，使用默认值
					this.callStats = {
						totalCalls: 0,
						answeredCount: 0,
						unansweredCount: 0,
						rejectedCount: 0,
						totalDuration: 0,
						uniquePhoneCount: 0
					};
				}
			} catch (error) {
				console.error('获取统计信息失败:', error);
				// 发生错误时使用默认值
				this.callStats = {
					totalCalls: 0,
					answeredCount: 0,
					unansweredCount: 0,
					rejectedCount: 0,
					totalDuration: 0,
					uniquePhoneCount: 0
				};
			}
		},
			
			// 跳转到登录页面
			goToLogin() {
				uni.navigateTo({
					url: '/pages/login/login'
				});
			},
			
			// 处理退出登录
			handleLogout() {
				uni.showModal({
					title: '确认退出',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							// 清除token
							clearToken();
							
							// 重置状态
							this.isLoggedIn = false;
							this.userInfo = {};
							
							uni.showToast({
								title: '已退出登录',
								icon: 'success'
							});
						}
					}
				});
			},
			
			// 获取用户姓名首字母
			getUserInitial() {
				const name = this.userInfo.nickName || this.userInfo.userName || '用户';
				return name.charAt(0).toUpperCase();
			},
			
			// 格式化通话时长
			formatDuration(seconds) {
				if (!seconds || seconds <= 0) return '0秒';
				const hours = Math.floor(seconds / 3600);
				const minutes = Math.floor((seconds % 3600) / 60);
				const secs = seconds % 60;
				
				let result = '';
				if (hours > 0) result += `${hours}时`;
				if (minutes > 0) result += `${minutes}分`;
				if (secs > 0 || result === '') result += `${secs}秒`;
				
				return result;
			},
			
		// 跳转到通话记录
		goToCallHistory() {
			uni.switchTab({
				url: '/pages/callHistory/callHistory'
			});
		},
		
		// 跳转到客户管理
		goToCustomerList() {
			uni.switchTab({
				url: '/pages/crm/crm'
			});
		},
		
		// 跳转到短信记录
		goToSmsHistory() {
			uni.switchTab({
				url: '/pages/smsHistory/smsHistory'
			});
		},
		
		// 获取应用版本号
		getAppVersion() {
			// #ifdef APP-PLUS
			plus.runtime.getProperty(plus.runtime.appid, (widgetInfo) => {
				this.appVersion = widgetInfo.version;
			});
			// #endif
		},
		
		// 检查更新
		async handleCheckUpdate() {
			// 防止重复点击
			if (this.isUpdating) {
				uni.showToast({
					title: '正在更新中，请稍候...',
					icon: 'none'
				});
				return;
			}
			
			console.log('检查更新开始');
			
			// #ifdef APP-PLUS
			try {
				// 设置更新状态
				this.isUpdating = true;
				
				// 显示检查中提示
				uni.showLoading({
					title: '检查更新中...',
					mask: true
				});
				
				// 调用更新函数
				await doUpdate(false); // false 表示非静默，显示"已是最新版本"提示
				
			} catch (error) {
				console.error('更新失败:', error);
				uni.showToast({
					title: '更新失败',
					icon: 'none'
				});
			} finally {
				// 恢复状态
				this.isUpdating = false;
				// 确保关闭加载提示
				uni.hideLoading();
			}
			// #endif
			
			// #ifndef APP-PLUS
			uni.showToast({
				title: '仅支持 APP 更新',
				icon: 'none'
			});
			// #endif
		}
		}
	}
</script>

<style lang="scss">
	/* 容器样式 */
	.container {
		min-height: 100vh;
		position: relative;
		display: flex;
		flex-direction: column;
	}
	
	/* 渐变背景 */
	.gradient-bg {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(135deg, #007aff 0%, #5ac8fa 100%);
		z-index: -1;
	}
	
	/* 主要内容 */
	.content {
		background: rgba(255, 255, 255, 0.97);
		margin: 40rpx 32rpx 40rpx 32rpx;
		border-radius: 24rpx;
		backdrop-filter: blur(20rpx);
		box-shadow: 0 10rpx 40rpx rgba(0, 0, 0, 0.08);
		overflow: hidden;
		flex: 1;
	}
	
	/* 未登录状态 */
	.login-section {
		padding: 120rpx 40rpx 80rpx;
		text-align: center;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		flex: 1;
	}
	
	.login-icon {
		width: 160rpx;
		height: 160rpx;
		background: rgba(0, 122, 255, 0.1);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 40rpx;
	}
	
	.icon {
		font-size: 80rpx;
	}
	
	.welcome-text {
		font-size: 42rpx;
		color: #333;
		font-weight: 600;
		margin-bottom: 24rpx;
	}
	
	.prompt-text {
		font-size: 28rpx;
		color: #666;
		margin-bottom: 60rpx;
		line-height: 1.6;
		padding: 0 40rpx;
	}
	
	.login-btn {
		width: 280rpx;
		height: 96rpx;
		background: linear-gradient(135deg, #007aff 0%, #0056b3 100%);
		color: #ffffff;
		border: none;
		border-radius: 48rpx;
		font-size: 32rpx;
		font-weight: 600;
		box-shadow: 0 8rpx 24rpx rgba(0, 122, 255, 0.3);
		transition: all 0.3s ease;
	}
	
	.login-btn:active {
		transform: translateY(2rpx);
		box-shadow: 0 4rpx 12rpx rgba(0, 122, 255, 0.3);
	}
	
	/* 已登录状态 */
	.user-section {
		padding: 0;
		display: flex;
		flex-direction: column;
		height: 100%;
	}
	
	/* 用户信息区域 */
	.user-header {
		display: flex;
		align-items: center;
		padding: 60rpx 40rpx 40rpx;
		background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
		border-bottom: 1rpx solid #e9ecef;
	}
	
	.avatar {
		width: 120rpx;
		height: 120rpx;
		background: linear-gradient(135deg, #007aff 0%, #5ac8fa 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 32rpx;
		box-shadow: 0 6rpx 20rpx rgba(0, 122, 255, 0.3);
	}
	
	.avatar-text {
		color: white;
		font-size: 48rpx;
		font-weight: bold;
	}
	
	.user-info {
		flex: 1;
	}
	
	.user-name {
		font-size: 36rpx;
		color: #333;
		font-weight: 600;
		display: block;
		margin-bottom: 12rpx;
	}
	
	.user-role {
		font-size: 24rpx;
		color: #666;
		background: rgba(0, 122, 255, 0.1);
		padding: 4rpx 16rpx;
		border-radius: 16rpx;
	}
	
	/* 统计信息卡片 */
	.stats-card {
		background: #ffffff;
		margin: 24rpx 32rpx;
		border-radius: 16rpx;
		padding: 32rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
	}
	
	.card-title {
		font-size: 28rpx;
		color: #333;
		font-weight: 600;
		margin-bottom: 32rpx;
		display: block;
	}
	
	.stats-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 32rpx 24rpx;
	}
	
	.stats-item {
		text-align: center;
		padding: 24rpx 16rpx;
		background: #f8f9fa;
		border-radius: 12rpx;
		transition: all 0.3s ease;
	}
	
	.stats-item:active {
		background: #e9ecef;
		transform: scale(0.98);
	}
	
	.stats-number {
		display: block;
		font-size: 30rpx;
		font-weight: 700;
		color: #007aff;
		margin-bottom: 8rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 122, 255, 0.1);
	}
	
	.stats-number.success {
		color: #07c160;
	}
	
	.stats-number.warning {
		color: #ff9500;
	}
	
	.stats-number.danger {
		color: #ff3b30;
	}
	
	.stats-number.info {
		color: #5ac8fa;
	}
	
	.stats-number.primary {
		color: #007aff;
	}
	
	.stats-label {
		display: block;
		font-size: 24rpx;
		color: #666;
		font-weight: 500;
		line-height: 1.4;
	}
	
	/* 功能菜单 */
	.menu-section {
		margin-top: 24rpx;
		flex: 1;
	}
	
	.menu-list {
		background: #ffffff;
	}
	
	.menu-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 36rpx 32rpx;
		border-bottom: 1rpx solid #f1f3f4;
		transition: all 0.3s ease;
		position: relative;
	}
	
	.menu-item:active {
		background-color: #f8f9fa;
		transform: translateX(4rpx);
	}
	
	.menu-item:last-child {
		border-bottom: none;
		margin-top: 24rpx;
	}
	
	.menu-item.logout {
		justify-content: center;
		color: #ff3b30;
		background: #fff5f5;
		margin: 24rpx 32rpx;
		border-radius: 16rpx;
		border-bottom: none;
	}
	
	.menu-item.logout:active {
		background: #ffe6e6;
		transform: none;
	}
	
	.menu-icon {
		font-size: 36rpx;
		margin-right: 24rpx;
	}
	
	.menu-text {
		font-size: 32rpx;
		color: #333;
		font-weight: 500;
		flex: 1;
	}
	
	.menu-item.logout .menu-text {
		color: #ff3b30;
		font-weight: 600;
	}
	
	.menu-arrow {
		font-size: 28rpx;
		color: #ccc;
		font-weight: 300;
	}
	
	.version-text {
		font-size: 24rpx;
		color: #999;
		margin-left: auto;
		margin-right: 8rpx;
	}
	
	/* 更新状态样式 */
	.menu-item.updating {
		opacity: 0.7;
		pointer-events: none;
	}
	
	/* 旋转动画 */
	.menu-icon.rotating {
		animation: rotate 1.5s linear infinite;
	}
	
	@keyframes rotate {
		from {
			transform: rotate(0deg);
		}
		to {
			transform: rotate(360deg);
		}
	}
</style>