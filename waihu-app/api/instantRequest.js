import { get, put } from '@/utils/request.js'

// 查询当前用户的待处理请求列表
export function getPendingRequests() {
  return get('/system/instantRequest/pending', {}, {
    showLoading: false
  })
}

// 查询一键请求列表
export function getInstantRequestList(params) {
  return get('/system/instantRequest/list', params, {
    showLoading: false
  })
}

// 更新请求状态
export function updateRequestStatus(id, data) {
  return put('/system/instantRequest/updateStatus/' + id, data, {
    showLoading: false
  })
}

