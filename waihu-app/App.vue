<script>
	// #ifdef APP-PLUS
	import { doUpdate } from '@/utils/update.js'
	// #endif
	import { isLoggedIn, goToLogin } from '@/utils/request.js'
	import { userApi } from '@/api/user.js'
	
	export default {
		onLaunch: function() {
			console.log('App Launch')
			
			// #ifdef APP-PLUS
			// 检查是否刚刚更新完成
			const justUpdated = uni.getStorageSync('APP_JUST_UPDATED')
			console.log('检查更新标记:', justUpdated)
			
			if (justUpdated === 'true') {
				console.log('========== 应用刚刚更新，验证登录状态 ==========')
				// 清除更新标记
				uni.removeStorageSync('APP_JUST_UPDATED')
				
				// 延迟验证，确保应用完全启动
				setTimeout(() => {
					this.verifyLoginStatus()
				}, 1000)
			} else {
				console.log('非更新启动，跳过登录验证')
			}
			
			// 启动时检查更新（静默检查）
			setTimeout(() => {
				doUpdate(true) // true 表示静默检查，不提示"已是最新版本"
			}, 2000) // 延迟2秒，避免影响启动速度
			// #endif
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			// 验证登录状态
			async verifyLoginStatus() {
				// 检查是否有 token
				if (!isLoggedIn()) {
					console.log('未登录，直接跳转登录页')
					// 直接跳转到登录页
					uni.reLaunch({
						url: '/pages/login/login'
					})
					return
				}
				
				console.log('验证 token 有效性...')
				
				try {
					// 尝试获取用户信息来验证 token 是否有效
					await userApi.getUserInfo()
					console.log('Token 验证成功，登录状态有效')
					
					uni.showToast({
						title: '更新成功',
						icon: 'success',
						duration: 2000
					})
				} catch (error) {
					console.error('Token 验证失败:', error)
					
					// Token 失效，直接跳转到登录页
					console.log('登录已过期，跳转到登录页')
					uni.reLaunch({
						url: '/pages/login/login'
					})
					
					// 显示提示信息
					setTimeout(() => {
						uni.showToast({
							title: '登录已过期，请重新登录',
							icon: 'none',
							duration: 3000
						})
					}, 500)
				}
			}
		}
	}
</script>

<style>
	/*每个页面公共css */
</style>
