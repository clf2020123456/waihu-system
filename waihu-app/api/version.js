/**
 * 版本更新相关接口
 */
import { get } from '@/utils/request'

/**
 * 检查版本更新
 * @param {Object} data 参数
 * @param {String} data.platform 平台：Android/iOS
 * @param {Number} data.versionCode 当前版本号
 */
export function checkVersion(data) {
  return get('/app/version/check', data, { 
    needAuth: false, // 检查更新不需要认证
    showLoading: false // 不显示加载中
  })
}

/**
 * 获取最新版本信息
 * @param {String} platform 平台：Android/iOS
 */
export function getLatestVersion(platform = 'Android') {
  return get('/app/version/latest', { platform })
}

