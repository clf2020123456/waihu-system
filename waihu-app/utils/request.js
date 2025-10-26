/**
 * 公共请求方法
 * 包含token处理和错误处理
 */

// 基础配置
// const BASE_URL = 'https://xcx.longkangjk.com:8081/dev-api';
const BASE_URL = 'http://111.23.151.15:81/dev-api';
const TOKEN_KEY = 'token';

// 跳转登录页标志位
let isGoingToLogin = false;

/**
 * 获取token
 */
function getToken() {
	return uni.getStorageSync(TOKEN_KEY) || '';
}

/**
 * 设置token
 */
function setToken(token) {
	uni.setStorageSync(TOKEN_KEY, token);
	// 设置token时重置跳转标志位
	isGoingToLogin = false;
}

/**
 * 清除token
 */
function clearToken() {
	uni.removeStorageSync(TOKEN_KEY);
}

/**
 * 检查是否已登录
 */
function isLoggedIn() {
	return !!getToken();
}

/**
 * 跳转到登录页
 * @param {String} reason 跳转原因，用于提示用户
 */
function goToLogin(reason = '请先登录') {
	// 防止重复跳转
	if (isGoingToLogin) {
		return;
	}
	
	isGoingToLogin = true;
	
	// 清除可能已失效的 token
	clearToken();
	
	uni.showModal({
		title: '提示',
		content: reason,
		showCancel: false,
		confirmText: '去登录',
		success: () => {
			uni.navigateTo({
				url: '/pages/login/login',
				success: () => {
					// 跳转成功后重置标志位
					setTimeout(() => {
						isGoingToLogin = false;
					}, 1000);
				},
				fail: () => {
					// 跳转失败也要重置标志位
					isGoingToLogin = false;
				}
			});
		},
		fail: () => {
			// 取消弹窗也要重置标志位
			isGoingToLogin = false;
		}
	});
}

/**
 * 处理响应错误
 */
function handleResponseError(error, response) {
	console.error('请求错误:', error);
	
	if (response && response.statusCode) {
		console.error('响应状态码:', response.statusCode);
		console.error('请求URL:', response.errMsg || '未知');
		
		switch (response.statusCode) {
			case 401:
				clearToken();
				goToLogin();
				break;
			case 403:
				uni.showToast({
					title: '权限不足',
					icon: 'none'
				});
				break;
			case 404:
				console.error('接口不存在 - 请检查:');
				console.error('1. 后端服务是否正常启动');
				console.error('2. 接口路径是否正确');
				console.error('3. BASE_URL 配置:', BASE_URL);
				uni.showToast({
					title: '接口不存在',
					icon: 'none'
				});
				break;
			case 500:
				uni.showToast({
					title: '服务器错误',
					icon: 'none'
				});
				break;
			default:
				uni.showToast({
					title: '请求失败',
					icon: 'none'
				});
		}
	} else {
		console.error('网络错误 - 无响应对象');
		console.error('可能原因: 1) 网络未连接 2) 服务器无法访问 3) 请求超时');
		console.error('BASE_URL:', BASE_URL);
		uni.showToast({
			title: '网络错误',
			icon: 'none'
		});
	}
}

/**
 * 通用请求方法
 * @param {Object} options 请求配置
 * @param {string} options.url 请求地址
 * @param {string} options.method 请求方法 GET/POST/PUT/DELETE
 * @param {Object} options.data 请求数据
 * @param {Object} options.header 请求头
 * @param {boolean} options.needAuth 是否需要认证，默认true
 * @param {boolean} options.showLoading 是否显示加载中，默认true
 * @param {string} options.loadingText 加载中文字，默认'请求中...'
 */
function request(options = {}) {
	const {
		url,
		method = 'GET',
		data = {},
		header = {},
		needAuth = true,
		showLoading = true,
		loadingText = '请求中...'
	} = options;

	// 检查是否需要认证
	if (needAuth && !isLoggedIn()) {
		goToLogin();
		return Promise.reject(new Error('未登录'));
	}

	// 显示加载中
	if (showLoading) {
		uni.showLoading({
			title: loadingText,
			mask: true
		});
	}

	// 构建完整URL
	const fullUrl = url.startsWith('http') ? url : BASE_URL + url;

	// 构建请求头
	const requestHeader = {
		'Content-Type': 'application/json',
		...header
	};

	// 添加token
	if (needAuth) {
		requestHeader['Authorization'] = 'Bearer ' + getToken();
	}

	return new Promise((resolve, reject) => {
		uni.request({
			url: fullUrl,
			method: method,
			data: data,
			header: requestHeader,
			success: (response) => {
				// 隐藏加载中
				if (showLoading) {
					uni.hideLoading();
				}

				// 检查响应状态
				if (response.statusCode === 200) {
					const result = response.data;
					if (result.code === 200) {
						resolve(result);
					} else {
						// 业务错误 - 不显示toast，让调用方处理
						reject(new Error(result.msg || '请求失败'));
					}
				} else {
					// HTTP错误
					handleResponseError(null, response);
					reject(new Error('HTTP错误: ' + response.statusCode));
				}
			},
			fail: (error) => {
				// 隐藏加载中
				if (showLoading) {
					uni.hideLoading();
				}
				
				// 处理错误
				handleResponseError(error);
				reject(error);
			}
		});
	});
}

/**
 * GET请求
 */
function get(url, data = {}, options = {}) {

	return request({
		url,
		method: 'GET',
		data,
		...options
	});
}

/**
 * POST请求
 */
function post(url, data = {}, options = {}) {
	return request({
		url,
		method: 'POST',
		data,
		...options
	});
}

/**
 * PUT请求
 */
function put(url, data = {}, options = {}) {
	return request({
		url,
		method: 'PUT',
		data,
		...options
	});
}

/**
 * DELETE请求
 */
function del(url, data = {}, options = {}) {
	return request({
		url,
		method: 'DELETE',
		data,
		...options
	});
}

export {
	request,
	get,
	post,
	put,
	del,
	getToken,
	setToken,
	clearToken,
	isLoggedIn,
	goToLogin,
	BASE_URL
};
