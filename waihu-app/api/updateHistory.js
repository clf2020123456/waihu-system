import { get, post } from '@/utils/request.js'

/**
 * 查询当前用户最新安装的版本
 */
export function getLatestVersion() {
	return get('/app/updateHistory/latest', {}, { showLoading: false })
}

/**
 * 记录用户安装版本
 * @param {Object} data - 安装信息
 * @param {Integer} data.versionCode - 版本号
 * @param {String} data.versionName - 版本名称
 * @param {String} data.platform - 平台（Android/iOS）
 * @param {String} data.updateType - 更新类型（wgt/full）
 * @param {String} data.deviceInfo - 设备信息（可选）
 */
export function recordInstall(data) {
	return post('/app/updateHistory/record', data, { showLoading: false })
}

