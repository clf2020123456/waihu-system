<template>
	<view class="container">
		<!-- 状态栏占位 -->
		<view class="status-bar"></view>
		
		<!-- 导航栏 -->
		<view class="nav-bar">
			<view class="nav-left" @click="goBack">
				<text class="nav-icon">‹</text>
			</view>
			<text class="nav-title">登录</text>
			<view class="nav-right"></view>
		</view>
		
		<!-- 主要内容 -->
		<view class="main-content">
			<!-- Logo区域 -->
			<view class="logo-section">
				<view class="logo-container">
					<text class="logo-text">手机智拨号系统</text>
					<text class="logo-subtitle">欢迎回来</text>
				</view>
			</view>
			
			<!-- 登录表单 -->
			<view class="form-section">
				<view class="form-container">
					<view class="input-group">
						<view class="input-wrapper">
							<text class="input-icon">👤</text>
							<input 
								v-model="loginForm.username" 
								placeholder="用户名" 
								class="input-field"
								placeholder-class="input-placeholder"
								@focus="onUsernameFocus"
							/>
						</view>
					</view>
					
					<view class="input-group">
						<view class="input-wrapper">
							<text class="input-icon">🔒</text>
							<input 
								v-model="loginForm.password" 
								placeholder="密码" 
								password 
								class="input-field"
								placeholder-class="input-placeholder"
							/>
						</view>
					</view>
					
					<view class="input-group">
						<view class="input-wrapper captcha-wrapper">
							<text class="input-icon">🔢</text>
							<input 
								v-model="loginForm.code" 
								placeholder="验证码" 
								class="input-field captcha-input"
								placeholder-class="input-placeholder"
							/>
							<view class="captcha-container" @click="refreshCaptcha">
								<image :src="captchaUrl" class="captcha-image"></image>
								<text class="captcha-refresh">点击刷新</text>
							</view>
						</view>
					</view>
					
					<button 
						@click="handleLogin" 
						class="login-button" 
						:class="{ 'login-button-disabled': loading }"
						:disabled="loading"
					>
						<text class="button-text">{{ loading ? '登录中...' : '登录' }}</text>
					</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { userApi } from '@/api/user.js';
	import { captchaApi } from '@/api/captcha.js';
	import { setToken, clearToken, isLoggedIn } from '@/utils/request.js';
	
	export default {
		data() {
			return {
				loading: false,
				
				// 登录表单
				loginForm: {
					username: '',
					password: '',
					code: '',
					uuid: ''
				},
				
				// 验证码
				captchaUrl: '',
				
				// 定时器引用
				loginTimer: null
			}
		},
		onLoad() {
			// 页面加载时不自动获取验证码，等用户开始输入时再获取
		},
		onHide() {
			// 页面隐藏时清理定时器
			this.clearLoginTimer();
		},
		onUnload() {
			// 页面卸载时清理定时器
			this.clearLoginTimer();
		},
		methods: {
			// 清理登录定时器
			clearLoginTimer() {
				try {
					if (this.loginTimer) {
						clearTimeout(this.loginTimer);
						this.loginTimer = null;
						
						// App端额外清理
						// #ifdef APP-PLUS
						console.log('App端清理登录定时器完成');
						// #endif
					}
				} catch (error) {
					console.error('清理登录定时器时出错:', error);
				}
			},
			
			// 返回上一页
			goBack() {
				uni.navigateBack();
			},
			
			// 用户名输入框聚焦时获取验证码
			onUsernameFocus() {
				if (!this.captchaUrl) {
					this.refreshCaptcha();
				}
			},
			
			// 刷新验证码
			async refreshCaptcha() {
				try {
					// 先获取验证码，使用后端返回的UUID
					const result = await captchaApi.getCaptcha();
					if (result.code === 200) {
						// 使用后端返回的UUID
						this.loginForm.uuid = result.uuid;
						// 将base64图片数据转换为URL
						this.captchaUrl = `data:image/png;base64,${result.img}`;
						console.log('获取验证码成功，UUID:', result.uuid);
					}
				} catch (error) {
					console.error('获取验证码失败:', error);
					// 如果API失败，生成UUID并使用直接URL方式
					this.loginForm.uuid = this.generateUUID();
					this.captchaUrl = `http://localhost/dev-api/captchaImage?uuid=${this.loginForm.uuid}`;
				}
			},
			
			// 生成UUID
			generateUUID() {
				const uuid = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
					const r = Math.random() * 16 | 0;
					const v = c === 'x' ? r : (r & 0x3 | 0x8);
					return v.toString(16);
				});
				console.log('生成的UUID:', uuid);
				return uuid;
			},
			
			// 处理登录
			async handleLogin() {
				// 表单验证
				if (!this.loginForm.username) {
					uni.showToast({
						title: '请输入用户名',
						icon: 'none'
					});
					return;
				}
				if (!this.loginForm.password) {
					uni.showToast({
						title: '请输入密码',
						icon: 'none'
					});
					return;
				}
				if (!this.loginForm.code) {
					uni.showToast({
						title: '请输入验证码',
						icon: 'none'
					});
					return;
				}
				
				// 如果没有验证码，先获取一个
				if (!this.captchaUrl) {
					await this.refreshCaptcha();
				}
				
				this.loading = true;
				
				try {
					const result = await userApi.login(this.loginForm);
					if (result.code === 200) {
						// 保存token
						setToken(result.token);
						
						uni.showToast({
							title: '登录成功',
							icon: 'success'
						});
						
						// 登录成功后跳转到我的页面
						this.loginTimer = setTimeout(() => {
							try {
								// App端检查页面实例是否仍然有效
								// #ifdef APP-PLUS
								if (!this || !this.$el) {
									console.warn('页面实例已销毁，取消跳转');
									return;
								}
								// #endif
								
								uni.switchTab({
									url: '/pages/profile/profile'
								});
							} catch (error) {
								console.error('跳转页面时出错:', error);
							}
						}, 1500);
					} else {
						// 显示服务器返回的错误信息
						uni.showModal({
							title: '登录失败',
							content: result.msg || '登录失败，请重试',
							showCancel: false,
							confirmText: '确定'
						});
						// 刷新验证码
						this.refreshCaptcha();
					}
				} catch (error) {
					console.error('登录失败:', error);
					
					// 显示错误信息
					let errorMsg = '登录失败，请重试';
					if (error.message) {
						errorMsg = error.message;
					} else if (error.msg) {
						errorMsg = error.msg;
					}
					
					uni.showModal({
						title: '登录失败',
						content: errorMsg,
						showCancel: false,
						confirmText: '确定'
					});
					
					// 刷新验证码
					this.refreshCaptcha();
				} finally {
					this.loading = false;
				}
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
	
	/* 导航栏 */
	.nav-bar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		height: 88rpx;
		padding: 0 32rpx;
		background: rgba(255, 255, 255, 0.1);
		backdrop-filter: blur(20rpx);
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.1);
	}
	
	.nav-left, .nav-right {
		width: 80rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.nav-icon {
		font-size: 48rpx;
		color: #ffffff;
		font-weight: 300;
	}
	
	.nav-title {
		font-size: 36rpx;
		font-weight: 600;
		color: #ffffff;
		letter-spacing: 0.5rpx;
	}
	
	/* 主要内容 */
	.main-content {
		flex: 1;
		padding: 60rpx 40rpx 40rpx;
	}
	
	/* Logo区域 */
	.logo-section {
		text-align: center;
		margin-bottom: 80rpx;
	}
	
	.logo-container {
		display: flex;
		flex-direction: column;
		align-items: center;
	}
	
	.logo-text {
		font-size: 56rpx;
		font-weight: 700;
		color: #ffffff;
		margin-bottom: 16rpx;
		letter-spacing: 2rpx;
		text-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.3);
	}
	
	.logo-subtitle {
		font-size: 28rpx;
		color: rgba(255, 255, 255, 0.8);
		font-weight: 400;
		letter-spacing: 1rpx;
	}
	
	/* 表单区域 */
	.form-section {
		background: rgba(255, 255, 255, 0.95);
		border-radius: 24rpx;
		padding: 60rpx 40rpx;
		backdrop-filter: blur(20rpx);
		box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.1);
	}
	
	.form-container {
		width: 100%;
	}
	
	/* 输入框组 */
	.input-group {
		margin-bottom: 32rpx;
	}
	
	.input-wrapper {
		display: flex;
		align-items: center;
		background: #f8f9fa;
		border-radius: 16rpx;
		border: 2rpx solid #e9ecef;
		transition: all 0.3s ease;
		height: 96rpx;
		padding: 0 24rpx;
	}
	
	.input-wrapper:focus-within {
		border-color: #007aff;
		background: #ffffff;
		box-shadow: 0 0 0 6rpx rgba(0, 122, 255, 0.1);
	}
	
	.input-icon {
		font-size: 32rpx;
		color: #6c757d;
		margin-right: 16rpx;
		flex-shrink: 0;
		width: 40rpx;
		text-align: center;
	}
	
	.input-field {
		flex: 1;
		height: 100%;
		font-size: 32rpx;
		color: #212529;
		background: transparent !important;
		border: none;
	}
	
	.input-placeholder {
		color: #adb5bd;
		font-size: 32rpx;
	}
	
	/* 验证码特殊样式 */
	.captcha-wrapper {
		display: flex;
		align-items: center;
		padding: 0;
		background: transparent;
		border: none;
		position: relative;
	}
	
	.captcha-wrapper .input-icon {
		z-index: 10;
	}
	
	.captcha-input {
		flex: 1;
		background: #f8f9fa;
		border: 2rpx solid #e9ecef;
		border-radius: 16rpx 0 0 16rpx;
		border-right: none;
		margin: 0;
		position: relative;
		z-index: 1;
	}
	
	.captcha-container {
		width: 200rpx;
		height: 96rpx;
		background: #f8f9fa;
		border: 2rpx solid #e9ecef;
		border-left: none;
		border-radius: 0 16rpx 16rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		position: relative;
		overflow: hidden;
	}
	
	.captcha-image {
		width: 160rpx;
		height: 60rpx;
		border-radius: 8rpx;
	}
	
	.captcha-refresh {
		font-size: 20rpx;
		color: #6c757d;
		margin-top: 4rpx;
	}
	
	/* 登录按钮 */
	.login-button {
		width: 100%;
		height: 96rpx;
		background: linear-gradient(135deg, #007aff 0%, #0056b3 100%);
		border: none;
		border-radius: 16rpx;
		margin-top: 40rpx;
		position: relative;
		overflow: hidden;
		box-shadow: 0 8rpx 24rpx rgba(0, 122, 255, 0.3);
		transition: all 0.3s ease;
	}
	
	.login-button::before {
		content: '';
		position: absolute;
		top: 0;
		left: -100%;
		width: 100%;
		height: 100%;
		background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
		transition: left 0.5s;
	}
	
	.login-button:active::before {
		left: 100%;
	}
	
	.login-button:active {
		transform: translateY(2rpx);
		box-shadow: 0 4rpx 12rpx rgba(0, 122, 255, 0.3);
	}
	
	.login-button-disabled {
		background: #e9ecef;
		box-shadow: none;
	}
	
	.login-button-disabled::before {
		display: none;
	}
	
	.button-text {
		font-size: 36rpx;
		font-weight: 600;
		color: #ffffff;
		letter-spacing: 1rpx;
	}
	
	.login-button-disabled .button-text {
		color: #adb5bd;
	}
</style>
