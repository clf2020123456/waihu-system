/**
 * 通话记录相关API
 */

const request = require('../utils/request.js');

const callRecordApi = {
	// 获取通话记录列表
	getCallRecordList(params = {}, options = {}) {
		return request.get('/system/callRecord/list', params, options);
	},
	
	// 获取通话记录详情
	getCallRecordDetail(id) {
		return request.get(`/system/callRecord/${id}`);
	},
	
	// 创建通话记录
	createCallRecord(data) {
		return request.post('/system/callRecord', data);
	},
	
	// 更新通话记录
	updateCallRecord(data) {
		return request.put('/system/callRecord', data);
	},
	
	// 删除通话记录
	deleteCallRecord(ids) {
		return request.del(`/system/callRecord/${ids.join(',')}`);
	},
	
	// 导出通话记录
	exportCallRecord(params = {}) {
		return request.post('/system/callRecord/export', params);
	}
};

module.exports = callRecordApi;