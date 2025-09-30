import { get } from '../utils/request.js';

/**
 * 获取任务详情
 * @param {string} taskId 任务ID
 * @returns {Promise}
 */
export function getTaskDetail(taskId) {
  return get(`/system/task/${taskId}`);
}

/**
 * 获取任务关联的客户列表
 * @param {string} taskId 任务ID
 * @param {Object} params 其他查询参数
 * @returns {Promise}
 */
export function getTaskCustomerList(taskId, params = {}) {
  return get('/system/taskCustomerRelation/list', {
    taskId,
    ...params
  });
}

/**
 * 获取任务列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function getTaskList(params = {}) {
  return get('/system/task/list', params);
}