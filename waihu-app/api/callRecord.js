/**
 * 通话记录相关API
 */

import { get, post, put, del } from '../utils/request.js';

const callRecordApi = {
	// 获取通话记录列表（移动端专用 - 只查询当前用户）
	getCallRecordList(params = {}, options = {}) {
		return get('/system/callRecord/myList', params, options);
	},
	
	// 获取通话记录详情
	getCallRecordDetail(id) {
		return get(`/system/callRecord/${id}`);
	},
	
	// 创建通话记录
	createCallRecord(data) {
		return post('/system/callRecord', data);
	},
	
	// 更新通话记录
	updateCallRecord(data) {
		return put('/system/callRecord', data);
	},
	
	// 删除通话记录
	deleteCallRecord(ids) {
		return del(`/system/callRecord/${ids.join(',')}`);
	},
	
	// 导出通话记录
	exportCallRecord(params = {}) {
		return post('/system/callRecord/export', params);
	},
	
	// 获取通话统计数据（当前用户）
	getCallStatistics(params = {}) {
		return get('/system/callRecord/statistics', params);
	}
};

export default callRecordApi;