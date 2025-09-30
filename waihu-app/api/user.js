/**
 * 用户相关API接口
 */

import { get, post } from '@/utils/request.js';

// 用户相关API
const userApi = {
	// 登录
	login(data) {
		return post('/login', data, { needAuth: false });
	},
	
	// 登出
	logout() {
		return post('/logout');
	},
	
	// 获取用户信息
	getUserInfo() {
		return get('/getInfo');
	}
};

export { userApi };
