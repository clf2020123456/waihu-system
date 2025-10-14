/**
 * App 热更新工具
 * 支持 wgt 增量更新和整包更新
 */

import { checkVersion } from '@/api/version.js'
import { getLatestVersion, recordInstall } from '@/api/updateHistory.js'
import { BASE_URL } from '@/utils/request.js'

/**
 * 检查更新
 * 后端已处理用户安装历史，避免WGT热更新后重复提示
 */
export function checkUpdate() {
	// #ifdef APP-PLUS
	return new Promise((resolve, reject) => {
		// 获取当前应用信息
		const appInfo = plus.runtime.getProperty(plus.runtime.appid, (widgetInfo) => {
			const currentVersion = widgetInfo.version
			const currentVersionCode = widgetInfo.versionCode
			const platform = plus.os.name
			
			console.log('========== 开始检查更新 ==========')
			console.log('当前版本:', currentVersion, '版本号:', currentVersionCode)
			console.log('设备平台:', platform)
			console.log('应用ID:', plus.runtime.appid)
			
			const requestParams = {
				platform: platform, // 平台: Android/iOS
				versionCode: currentVersionCode
			}
			console.log('请求参数:', JSON.stringify(requestParams))
			console.log('请求地址: /app/version/check')
			
			// 调用后端接口检查更新
			// 后端会自动检查用户的安装历史记录，返回准确的更新信息
			checkVersion(requestParams).then(res => {
				console.log('检查更新响应成功:', JSON.stringify(res))
				
				// 如果后端返回code=200但没有data，说明已是最新版本
				if (res.code === 200 && !res.data) {
					console.log('后端返回：已是最新版本（无更新数据）')
					resolve({
						needUpdate: false,
						message: res.msg || '已是最新版本'
					})
					return
				}
				
				// 后端返回了更新信息，说明有新版本
				if (res.code === 200 && res.data) {
					const updateInfo = res.data
					console.log('发现新版本:', JSON.stringify(updateInfo))
					console.log('服务器版本:', updateInfo.versionName, '(', updateInfo.versionCode, ')')
					
					resolve({
						needUpdate: true,
						...updateInfo
					})
				} else {
					console.error('响应格式错误:', JSON.stringify(res))
					reject(new Error('检查更新失败: ' + (res.msg || '响应格式错误')))
				}
			}).catch(err => {
				console.error('========== 检查更新异常 ==========')
				console.error('错误类型:', err.constructor.name)
				console.error('错误消息:', err.message)
				console.error('请求地址:', BASE_URL + '/app/version/check')
				console.error('请求参数:', JSON.stringify(requestParams))
				
				// 提供更友好的错误提示
				if (err.message.includes('404')) {
					console.error('可能的原因: 1) 后端服务未启动 2) 接口路径不存在 3) 网络连接失败')
					console.error('请检查后端服务是否正常运行')
				} else if (err.message.includes('网络') || err.message.includes('timeout')) {
					console.error('可能的原因: 网络连接失败')
					console.error('请检查: 1) 手机是否连接网络 2) 服务器地址是否正确 3) 服务器是否可访问')
				}
				
				reject(err)
			})
		})
	})
	// #endif
	
	// #ifndef APP-PLUS
	return Promise.resolve({
		needUpdate: false,
		message: '仅支持 APP 更新'
	})
	// #endif
}

/**
 * wgt 热更新
 * @param {Object} updateInfo 更新信息
 * @param {Function} onProgress 下载进度回调
 */
export function updateWgt(updateInfo, onProgress) {
	// #ifdef APP-PLUS
	return new Promise((resolve, reject) => {
		console.log('========== 开始 WGT 热更新 ==========')
		console.log('更新信息:', JSON.stringify(updateInfo))
		
		if (!updateInfo.wgtUrl) {
			console.error('wgt 下载地址不存在')
			reject(new Error('wgt 下载地址不存在'))
			return
		}
		
		console.log('wgt 下载地址:', updateInfo.wgtUrl)
		
		uni.showLoading({
			title: '准备下载...',
			mask: true
		})
		
		// 创建下载任务
		const downloadTask = plus.downloader.createDownload(updateInfo.wgtUrl, {
			filename: '_doc/update/'
		}, (download, status) => {
			console.log('下载任务完成，状态码:', status)
			console.log('下载文件路径:', download.filename)
			
			if (status === 200) {
				console.log('下载成功:', download.filename)
				
				// 显示安装中提示
				uni.showLoading({
					title: '正在安装...',
					mask: true
				})
				
				// 安装 wgt 包
				plus.runtime.install(download.filename, {
					force: true // 是否强制安装，true 可以跳过版本检查
				}, () => {
					console.log('========== WGT 安装成功 ==========')
					console.log('重要提示：WGT 热更新只更新代码和资源')
					console.log('应用版本号不会改变（版本号属于 APK 基座）')
					console.log('如需更改版本号，请使用整包更新（APK）')
					
					// 隐藏安装中提示
					uni.hideLoading()
					
					// 先标记应用已更新，确保在重启前保存
					try {
						uni.setStorageSync('APP_JUST_UPDATED', 'true')
						console.log('已设置更新标记')
						
						// 记录已安装的版本号到数据库（重要：避免WGT更新后重复提示）
						recordInstall({
							versionCode: updateInfo.versionCode,
							versionName: updateInfo.versionName,
							platform: plus.os.name,
							updateType: 'wgt',
							deviceInfo: plus.os.name + ' ' + plus.os.version
						}).then(() => {
							console.log('已记录安装版本到数据库:', updateInfo.versionCode)
						}).catch(err => {
							console.error('记录安装版本失败:', err)
						})
					} catch (e) {
						console.error('设置更新标记失败:', e)
					}
					
					uni.showModal({
						title: '更新成功',
						content: '应用将重启以完成更新\n\n温馨提示：\n1. 热更新不改变版本号\n2. 重启后可能需要重新登录',
						showCancel: false,
						confirmText: '立即重启',
						success: () => {
							// 延迟一下确保 storage 写入完成
							setTimeout(() => {
								console.log('准备重启应用...')
								// 重启应用
								plus.runtime.restart()
							}, 100)
						}
					})
					
					resolve()
				}, (error) => {
					console.error('========== WGT 安装失败 ==========')
					console.error('错误代码:', error.code)
					console.error('错误消息:', error.message)
					console.error('下载文件:', download.filename)
					console.error('更新包URL:', updateInfo.wgtUrl)
					console.error('目标版本:', updateInfo.versionName, '(', updateInfo.versionCode, ')')
					
					// 隐藏安装中提示
					uni.hideLoading()
					
					let errorMsg = '安装失败'
					if (error.code === -1205) {
						errorMsg = 'WGT版本不匹配，请尝试整包更新'
					}
					
					uni.showToast({
						title: errorMsg,
						icon: 'none',
						duration: 3000
					})
					reject(error)
				})
			} else {
				console.error('下载失败，状态码:', status)
				
				// 隐藏下载中提示
				uni.hideLoading()
				
				uni.showToast({
					title: '下载失败，请检查网络后重试',
					icon: 'none',
					duration: 3000
				})
				reject(new Error('下载失败'))
			}
		})
		
		// 监听下载进度
		let lastProgress = -1 // 记录上次进度，避免重复更新
		let downloadCompleted = false // 标记下载是否已完成
		let lastUpdateTime = Date.now() // 记录上次更新时间，用于计算下载速度
		let lastDownloadedSize = 0 // 记录上次下载大小
		
		downloadTask.addEventListener('statechanged', (task, status) => {
			switch (task.state) {
				case 1: // 开始下载
					console.log('开始下载')
					uni.showLoading({
						title: '正在连接服务器...',
						mask: true
					})
					break
				case 2: // 下载中
					// 修复 NaN 问题：确保 totalSize 有效
					if (task.totalSize && task.totalSize > 0) {
						const progress = parseInt(task.downloadedSize / task.totalSize * 100)
						const downloadedMB = (task.downloadedSize / 1024 / 1024).toFixed(2)
						const totalMB = (task.totalSize / 1024 / 1024).toFixed(2)
						
						// 计算下载速度
						const now = Date.now()
						const timeDiff = (now - lastUpdateTime) / 1000 // 秒
						const sizeDiff = task.downloadedSize - lastDownloadedSize // 字节
						
						// 只有进度变化时才更新，避免频繁更新（每秒或每5%更新一次）
						if (progress !== lastProgress && (progress - lastProgress >= 5 || timeDiff >= 1)) {
							console.log('下载进度:', progress + '%', downloadedMB + 'MB/' + totalMB + 'MB')
							
							let speed = ''
							if (timeDiff > 0 && sizeDiff > 0) {
								const speedKB = (sizeDiff / 1024 / timeDiff).toFixed(0)
								if (speedKB > 1024) {
									speed = ` (${(speedKB / 1024).toFixed(1)}MB/s)`
								} else {
									speed = ` (${speedKB}KB/s)`
								}
							}
							
							lastProgress = progress
							lastUpdateTime = now
							lastDownloadedSize = task.downloadedSize
							
							uni.showLoading({
								title: `下载中 ${progress}%${speed}\n${downloadedMB}MB/${totalMB}MB`,
								mask: true
							})
							
							if (onProgress) {
								onProgress(progress)
							}
						}
					} else {
						// totalSize 未知时，显示已下载大小
						const downloadedMB = (task.downloadedSize / 1024 / 1024).toFixed(2)
						
						// 节流：每500ms更新一次
						const now = Date.now()
						if (now - lastUpdateTime > 500) {
							console.log('已下载:', downloadedMB + 'MB')
							lastUpdateTime = now
							
							uni.showLoading({
								title: `下载中 ${downloadedMB}MB`,
								mask: true
							})
						}
					}
					break
				case 3: // 下载完成
					if (!downloadCompleted) {
						console.log('下载完成，准备安装...')
						uni.showLoading({
							title: '下载完成，准备安装...',
							mask: true
						})
						downloadCompleted = true
					}
					break
				case 4: // 下载失败
					// 不在这里处理失败，交给完成回调统一处理
					// 避免重复 reject 导致的问题
					if (!downloadCompleted) {
						console.error('下载状态异常')
						downloadCompleted = true
					}
					break
			}
		})
		
		// 开始下载
		downloadTask.start()
	})
	// #endif
	
	// #ifndef APP-PLUS
	return Promise.reject(new Error('仅支持 APP 更新'))
	// #endif
}

/**
 * 整包更新（下载安装包）
 * @param {Object} updateInfo 更新信息
 * @param {Function} onProgress 下载进度回调
 */
export function updateFull(updateInfo, onProgress) {
	// #ifdef APP-PLUS
	return new Promise((resolve, reject) => {
		if (!updateInfo.downloadUrl) {
			reject(new Error('安装包下载地址不存在'))
			return
		}
		
		uni.showLoading({
			title: '准备下载安装包...',
			mask: true
		})
		
		// 创建下载任务
		const downloadTask = plus.downloader.createDownload(updateInfo.downloadUrl, {
			filename: '_downloads/update.apk' // iOS 为 .ipa
		}, (download, status) => {
			
			if (status === 200) {
				console.log('下载成功:', download.filename)
				
				// 显示安装提示
				uni.showLoading({
					title: '正在安装...',
					mask: true
				})
				
				// 安装应用
				plus.runtime.install(download.filename, {}, () => {
					console.log('========== 整包安装成功 ==========')
					
					// 隐藏安装中提示
					uni.hideLoading()
					
					// 记录已安装的版本号到数据库
					recordInstall({
						versionCode: updateInfo.versionCode,
						versionName: updateInfo.versionName,
						platform: plus.os.name,
						updateType: 'full',
						deviceInfo: plus.os.name + ' ' + plus.os.version
					}).then(() => {
						console.log('已记录整包安装版本到数据库:', updateInfo.versionCode)
					}).catch(err => {
						console.error('记录安装版本失败:', err)
					})
					
					uni.showToast({
						title: '安装成功，请重新打开应用',
						icon: 'success',
						duration: 3000
					})
					
					resolve()
				}, (error) => {
					console.error('========== 整包安装失败 ==========')
					console.error('错误代码:', error.code)
					console.error('错误消息:', error.message)
					console.error('下载文件:', download.filename)
					console.error('安装包URL:', updateInfo.downloadUrl)
					
					// 隐藏安装中提示
					uni.hideLoading()
					
					uni.showToast({
						title: '安装失败',
						icon: 'none',
						duration: 3000
					})
					reject(error)
				})
			} else {
				console.error('下载失败，状态码:', status)
				
				// 隐藏下载中提示
				uni.hideLoading()
				
				uni.showToast({
					title: '下载失败，请检查网络后重试',
					icon: 'none',
					duration: 3000
				})
				reject(new Error('下载失败'))
			}
		})
		
		// 监听下载进度
		let lastProgressFull = -1 // 记录上次进度，避免重复更新
		let downloadCompletedFull = false // 标记下载是否已完成
		
		downloadTask.addEventListener('statechanged', (task, status) => {
			switch (task.state) {
				case 1: // 开始下载
					console.log('开始下载安装包')
					break
				case 2: // 下载中
					// 修复 NaN 问题：确保 totalSize 有效
					if (task.totalSize && task.totalSize > 0) {
						const progress = parseInt(task.downloadedSize / task.totalSize * 100)
						// 只有进度变化时才更新，避免频繁更新
						if (progress !== lastProgressFull) {
							console.log('下载进度:', progress + '%')
							lastProgressFull = progress
							
							uni.showLoading({
								title: `下载中 ${progress}%`,
								mask: true
							})
							
							if (onProgress) {
								onProgress(progress)
							}
						}
					} else {
						// totalSize 未知时，显示已下载大小
						const downloadedMB = (task.downloadedSize / 1024 / 1024).toFixed(2)
						console.log('已下载:', downloadedMB + 'MB')
						
						uni.showLoading({
							title: `下载中 ${downloadedMB}MB`,
							mask: true
						})
					}
					break
				case 3: // 下载完成
					if (!downloadCompletedFull) {
						console.log('安装包下载完成')
						downloadCompletedFull = true
					}
					break
				case 4: // 下载失败
					// 不在这里处理失败，交给完成回调统一处理
					// 避免重复 reject 导致的问题
					if (!downloadCompletedFull) {
						console.error('下载状态异常')
						downloadCompletedFull = true
					}
					break
			}
		})
		
		// 开始下载
		downloadTask.start()
	})
	// #endif
	
	// #ifndef APP-PLUS
	return Promise.reject(new Error('仅支持 APP 更新'))
	// #endif
}

/**
 * 显示更新对话框
 * @param {Object} updateInfo 更新信息
 */
export function showUpdateDialog(updateInfo) {
	return new Promise((resolve, reject) => {
		const content = `发现新版本 ${updateInfo.versionName}\n\n${updateInfo.updateDesc || '修复已知问题，优化用户体验'}`
		
		uni.showModal({
			title: '版本更新',
			content: content,
			confirmText: '立即更新',
			cancelText: updateInfo.forceUpdate ? '' : '暂不更新',
			showCancel: !updateInfo.forceUpdate, // 强制更新时不显示取消按钮
			success: (res) => {
				if (res.confirm) {
					resolve(true)
				} else {
					resolve(false)
				}
			},
			fail: () => {
				reject(new Error('对话框显示失败'))
			}
		})
	})
}

/**
 * 执行更新流程
 * @param {Boolean} silent 是否静默检查（不显示"已是最新版本"提示）
 */
export async function doUpdate(silent = true) {
	try {
		console.log('========== 执行更新流程 ==========')
		console.log('静默检查:', silent)
		
		// 检查更新
		const result = await checkUpdate()
		console.log('检查更新结果:', JSON.stringify(result))
		
		// 隐藏检查中的加载提示
		uni.hideLoading()
		
		if (!result.needUpdate) {
			console.log('无需更新')
			if (!silent) {
				uni.showToast({
					title: '已是最新版本',
					icon: 'success',
					duration: 2000
				})
			}
			return
		}
		
		console.log('需要更新，版本信息:', result.versionName || result.versionCode)
		
		// 显示更新对话框
		const shouldUpdate = await showUpdateDialog(result)
		console.log('用户选择是否更新:', shouldUpdate)
		
		if (!shouldUpdate) {
			console.log('用户取消更新')
			return
		}
		
		// 优先使用整包更新，如果不支持则使用 wgt 热更新
		if (result.downloadUrl) {
			console.log('使用整包更新方式')
			// 整包更新
			await updateFull(result, (progress) => {
				console.log('整包更新进度:', progress)
			})
		} else if (result.wgtUrl) {
			console.log('使用 WGT 热更新方式')
			// wgt 热更新
			await updateWgt(result, (progress) => {
				console.log('wgt 更新进度:', progress)
			})
		} else {
			console.error('无可用的更新包，downloadUrl:', result.downloadUrl, 'wgtUrl:', result.wgtUrl)
			throw new Error('无可用的更新包')
		}
		
		console.log('========== 更新流程完成 ==========')
		
	} catch (error) {
		console.error('========== 更新流程失败 ==========')
		console.error('错误类型:', error.constructor.name)
		console.error('错误消息:', error.message)
		console.error('错误堆栈:', error.stack)
		
		// 隐藏所有加载提示
		uni.hideLoading()
		
		if (!silent) {
			let errorMsg = '更新失败'
			if (error.message.includes('网络') || error.message.includes('timeout')) {
				errorMsg = '网络连接失败，请检查网络后重试'
			} else if (error.message.includes('下载')) {
				errorMsg = '下载失败，请稍后重试'
			}
			
			uni.showToast({
				title: errorMsg,
				icon: 'none',
				duration: 3000
			})
		}
	}
}

export default {
	checkUpdate,
	updateWgt,
	updateFull,
	showUpdateDialog,
	doUpdate
}

