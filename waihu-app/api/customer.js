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
 * 下载客户导入模板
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
          reject(new Error(`下载失败，状态码：${res.statusCode}`));
        }
      },
      fail: (err) => {
        reject(new Error(err.errMsg || '下载失败，请检查网络连接'));
      }
    });
  });
}

/**
 * 导入客户Excel文件
 * @param {string|File} filePath 文件路径或File对象(H5端)
 * @returns {Promise}
 */
export function importCustomer(filePath) {
  return new Promise((resolve, reject) => {
    const token = getToken();
    console.log('importCustomer - 开始导入, filePath类型:', typeof filePath, filePath instanceof File ? 'File对象' : '路径字符串');
    
    // #ifdef H5
    // H5端使用原生FormData上传
    if (filePath instanceof File) {
      console.log('H5端上传 - 文件名:', filePath.name, '大小:', filePath.size);
      const formData = new FormData();
      formData.append('file', filePath);
      
      console.log('发送请求到:', `${BASE_URL}/system/customer/import`);
      fetch(`${BASE_URL}/system/customer/import`, {
        method: 'POST',
        headers: {
          'Authorization': 'Bearer ' + token
        },
        body: formData
      })
      .then(response => {
        console.log('收到响应，状态:', response.status);
        return response.json();
      })
      .then(data => {
        console.log('响应数据:', data);
        if (data.code === 200) {
          resolve(data);
        } else {
          reject(new Error(data.msg || '导入失败'));
        }
      })
      .catch(err => {
        console.error('请求失败:', err);
        reject(new Error(err.message || '导入失败，请检查网络连接'));
      });
      return;
    }
    // #endif
    
    // App端和小程序使用uni.uploadFile
    console.log('使用uni.uploadFile上传，文件路径:', filePath);
    uni.uploadFile({
      url: `${BASE_URL}/system/customer/import`,
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success: (res) => {
        console.log('上传成功，状态码:', res.statusCode, '响应:', res.data);
        if (res.statusCode === 200) {
          try {
            const data = JSON.parse(res.data);
            if (data.code === 200) {
              resolve(data);
            } else {
              reject(new Error(data.msg || '导入失败'));
            }
          } catch (e) {
            console.error('解析响应失败:', e);
            reject(new Error('解析响应数据失败'));
          }
        } else {
          reject(new Error(`导入失败，状态码：${res.statusCode}`));
        }
      },
      fail: (err) => {
        console.error('上传失败:', err);
        reject(new Error(err.errMsg || '导入失败，请检查网络连接'));
      }
    });
  });
}