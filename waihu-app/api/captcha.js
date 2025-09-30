/**
 * 验证码相关API接口
 */

import { get } from '@/utils/request.js';

// 验证码相关API
const captchaApi = {
	// 获取验证码
	getCaptcha() {
		return get(`/captchaImage`, {}, { needAuth: false });
	}
};

export { captchaApi };
