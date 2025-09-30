<template>
	<view class="container">
		<!-- 背景装饰 -->
		<view class="bg-decoration">
			<view class="circle circle-1"></view>
			<view class="circle circle-2"></view>
			<view class="circle circle-3"></view>
		</view>
		
		<view class="content">
			<!-- 未登录状态 -->
			<view v-if="!isLoggedIn" class="login-section">
				<view class="login-icon">
					<view class="icon-wrapper">
						<text class="icon">👤</text>
					</view>
				</view>
				<view class="login-prompt">
					<text class="prompt-title">欢迎使用外呼系统</text>
					<text class="prompt-text">请先登录以查看个人信息和工作统计</text>
					<button @click="goToLogin" class="login-btn">
						<text class="btn-text">立即登录</text>
					</button>
				</view>
			</view>
			
			<!-- 已登录状态 -->
			<view v-else class="user-section">
				<!-- 用户信息区域 -->
				<view class="user-header">
					<view class="user-info">
						<text class="user-name">{{ userInfo.nickName || userInfo.userName }}</text>
					</view>
				</view>
				
				<!-- 统计信息 -->
				<view class="stats-section">
					<view class="section-header">
						<text class="section-title">工作统计</text>
					</view>
					<view class="stats-grid">
						<view class="stats-item">
							<view class="stats-icon-wrapper">
								<text class="stats-icon">📞</text>
							</view>
							<text class="stats-number">{{ callStats.totalDuration || '0' }}</text>
							<text class="stats-label">通话时长(分钟)</text>
						</view>
						<view class="stats-item">
							<view class="stats-icon-wrapper">
								<text class="stats-icon">📱</text>
							</view>
							<text class="stats-number">{{ callStats.totalCalls || '0' }}</text>
							<text class="stats-label">拨号总数</text>
						</view>
						<view class="stats-item">
							<view class="stats-icon-wrapper">
								<text class="stats-icon">✅</text>
							</view>
							<text class="stats-number">{{ callStats.answeredCalls || '0' }}</text>
							<text class="stats-label">接听数</text>
						</view>
						<view class="stats-item">
							<view class="stats-icon-wrapper">
								<text class="stats-icon">❌</text>
							</view>
							<text class="stats-number">{{ callStats.rejectedCalls || '0' }}</text>
							<text class="stats-label">拒绝数</text>
						</view>
					</view>
				</view>
				
				<!-- 功能菜单 -->
				<view class="menu-section">
					<view class="section-header">
						<text class="section-title">账户管理</text>
					</view>
					<view class="menu-list">
						<view class="menu-item logout" @click="handleLogout">
							<view class="menu-icon">🚪</view>
							<text class="menu-text">退出登录</text>
							<view class="menu-arrow">›</view>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { userApi } from '@/api/user.js';
	import { setToken, clearToken, isLoggedIn } from '@/utils/request.js';
	
	export default {
		data() {
			return {
				// 登录状态
				isLoggedIn: false,
				
				// 用户信息
				userInfo: {},
				
				// 通话统计信息
				callStats: {
					totalDuration: 0,    // 通话总时长(分钟)
					totalCalls: 0,       // 拨号总数
					answeredCalls: 0,    // 接听数
					rejectedCalls: 0     // 拒绝数
				}
			}
		},
		onLoad() {
			this.checkLoginStatus();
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
					// 这里可以调用相应的API获取统计信息
					// 暂时使用模拟数据
					this.callStats = {
						totalDuration: 1250,    // 通话总时长(分钟)
						totalCalls: 156,        // 拨号总数
						answeredCalls: 98,      // 接听数
						rejectedCalls: 58       // 拒绝数
					};
				} catch (error) {
					console.error('获取统计信息失败:', error);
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
			
			// 跳转到个人信息页面
			goToUserInfo() {
				uni.navigateTo({
					url: '/pages/userInfo/userInfo'
				});
			},
			
			// 跳转到设置页面
			goToSettings() {
				uni.navigateTo({
					url: '/pages/settings/settings'
				});
			},
			
			// 获取用户姓名首字母
			getUserInitial() {
				const name = this.userInfo.nickName || this.userInfo.userName || '用户';
				return name.charAt(0).toUpperCase();
			}
		}
	}
</script>

<style>
	/* 容器样式 */
	.container {
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		min-height: 100vh;
		position: relative;
	}
	
	/* 状态栏占位 */
	.status-bar {
		height: var(--status-bar-height, 44rpx);
		background: rgba(255, 255, 255, 0.1);
	}
	
	
	/* 主要内容 */
	.content {
		background: rgba(255, 255, 255, 0.95);
		margin: 60rpx 32rpx 40rpx 32rpx;
		border-radius: 24rpx;
		backdrop-filter: blur(20rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.1);
		overflow: hidden;
	}
	
	/* 未登录状态 */
	.login-section {
		padding: 80rpx 40rpx;
		text-align: center;
	}
	
	.login-prompt {
		display: flex;
		flex-direction: column;
		align-items: center;
	}
	
	.prompt-text {
		font-size: 36rpx;
		color: #6c757d;
		margin-bottom: 40rpx;
		font-weight: 500;
	}
	
	.login-btn {
		width: 280rpx;
		height: 88rpx;
		background: linear-gradient(135deg, #007aff 0%, #0056b3 100%);
		color: #ffffff;
		border: none;
		border-radius: 20rpx;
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
	}
	
	.user-info {
		background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
		padding: 60rpx 40rpx;
		text-align: center;
		border-bottom: 1rpx solid #e9ecef;
	}
	
	.welcome {
		font-size: 40rpx;
		color: #212529;
		font-weight: 700;
		letter-spacing: 1rpx;
	}
	
	/* 统计信息样式 */
	.stats-section {
		background: #ffffff;
		padding: 40rpx 32rpx;
		border-bottom: 1rpx solid #f1f3f4;
	}
	
	.stats-title {
		margin-bottom: 32rpx;
		text-align: center;
	}
	
	.stats-title-text {
		font-size: 32rpx;
		color: #495057;
		font-weight: 600;
		letter-spacing: 1rpx;
	}
	
	.stats-grid {
		display: grid;
		grid-template-columns: 1fr 1fr;
		gap: 24rpx;
	}
	
	.stats-item {
		background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
		padding: 32rpx 24rpx;
		border-radius: 16rpx;
		text-align: center;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
		transition: all 0.3s ease;
	}
	
	.stats-item:active {
		transform: translateY(2rpx);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
	}
	
	.stats-number {
		display: block;
		font-size: 48rpx;
		font-weight: 700;
		color: #007aff;
		margin-bottom: 8rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 122, 255, 0.1);
	}
	
	.stats-label {
		display: block;
		font-size: 24rpx;
		color: #6c757d;
		font-weight: 500;
		line-height: 1.4;
	}
	
	.menu-list {
		background: #ffffff;
	}
	
	.menu-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 40rpx 32rpx;
		border-bottom: 1rpx solid #f1f3f4;
		transition: background-color 0.2s ease;
		position: relative;
	}
	
	.menu-item:active {
		background-color: #f8f9fa;
	}
	
	.menu-item:last-child {
		border-bottom: none;
	}
	
	.menu-item.logout {
		justify-content: center;
		color: #ff3b30;
		background: #fff5f5;
	}
	
	.menu-item.logout:active {
		background: #ffe6e6;
	}
	
	.menu-text {
		font-size: 32rpx;
		color: #212529;
		font-weight: 500;
	}
	
	.menu-item.logout .menu-text {
		color: #ff3b30;
		font-weight: 600;
	}
	
	.menu-arrow {
		font-size: 28rpx;
		color: #6c757d;
		font-weight: 300;
	}
</style>