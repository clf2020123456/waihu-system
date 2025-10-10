import { get, post, getToken, BASE_URL } from '../utils/request.js';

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

/**
 * 下载导入模板
 * @returns {Promise}
 */
export function downloadTemplate() {
  return new Promise((resolve, reject) => {
    const token = getToken();
    
    uni.downloadFile({
      url: `${BASE_URL}/system/customer/importTemplate`,
      header: {
        'Authorization': 'Bearer ' + token
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res);
        } else {
          reject(new Error('下载失败'));
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
}

/**
 * 导入客户数据
 * @param {string} filePath 文件路径
 * @returns {Promise}
 */
export function importCustomer(filePath) {
  return new Promise((resolve, reject) => {
    const token = getToken();
    
    uni.uploadFile({
      url: `${BASE_URL}/system/customer/import`,
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = JSON.parse(res.data);
          resolve(data);
        } else {
          reject(new Error('导入失败'));
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
}