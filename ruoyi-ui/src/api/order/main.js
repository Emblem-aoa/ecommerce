import request from '@/utils/request'

// 查询管理订单列表
export function listMain(query) {
  return request({
    url: '/order/main/list',
    method: 'get',
    params: query
  })
}

// 查询管理订单详细
export function getMain(orderId) {
  return request({
    url: '/order/main/' + orderId,
    method: 'get'
  })
}

// 新增管理订单
export function addMain(data) {
  return request({
    url: '/order/main',
    method: 'post',
    data: data
  })
}

// 修改管理订单
export function updateMain(data) {
  return request({
    url: '/order/main',
    method: 'put',
    data: data
  })
}

// 删除管理订单
export function delMain(orderId) {
  return request({
    url: '/order/main/' + orderId,
    method: 'delete'
  })
}
