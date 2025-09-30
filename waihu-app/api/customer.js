import { get } from '../utils/request.js';

/**
 * 获取客户列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function getCustomerList(params = {}) {
  return get('/system/customer/list', {
    pageNum: 1,
    pageSize: 10,
    ...params
  });
}

/**
 * 获取单个客户详情
 * @param {string} customerId 客户ID
 * @returns {Promise}
 */
export function getCustomerDetail(customerId) {
  return get(`/system/customer/${customerId}`);
}