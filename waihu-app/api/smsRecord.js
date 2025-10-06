/**
 * 短信记录相关API
 */

import { get, post, put, del } from '../utils/request.js';

const smsRecordApi = {
	// 获取短信记录列表
	getSmsRecordList(params = {}, options = {}) {
		return get('/system/smsRecord/list', params, options);
	},
	
	// 获取短信记录详情
	getSmsRecordDetail(id) {
		return get(`/system/smsRecord/${id}`);
	},
	
	// 创建短信记录
	createSmsRecord(data) {
		return post('/system/smsRecord', data);
	},
	
	// 更新短信记录
	updateSmsRecord(data) {
		return put('/system/smsRecord', data);
	},
	
	// 删除短信记录
	deleteSmsRecord(ids) {
		return del(`/system/smsRecord/${ids.join(',')}`);
	},
	
	// 导出短信记录
	exportSmsRecord(params = {}) {
		return post('/system/smsRecord/export', params);
	},
	
	// 发送短信并保存记录
	sendSms(data) {
		return post('/system/smsRecord/send', data);
	}
};

export default smsRecordApi;

