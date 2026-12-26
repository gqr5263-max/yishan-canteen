import request from './request'

// 认证
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  profile: () => request.get('/auth/profile')
}

//长者档案
export const elderApi = {
  page: (params) => request.get('/elders', { params }),
  create: (data) => request.post('/elders', data),
  update: (id, data) => request.put(`/elders/${id}`, data)
}

// 助餐套餐
export const packageApi = {
  list: (params) => request.get('/packages', { params }),
  create: (data) => request.post('/packages', data),
  changeStatus: (id, status) => request.put(`/packages/${id}/status`, { status })
}

// 预约订单
export const orderApi = {
  create: (data) => request.post('/orders', data),
  page: (params) => request.get('/orders', { params }),
  cancel: (id) => request.put(`/orders/${id}/cancel`),
  confirm: (id) => request.put(`/orders/${id}/confirm`)
}

// 配送核销
export const deliveryApi = {
  todo: () => request.get('/deliveries/todo'),
  complete: (orderId, remark) =>
    request.put(`/deliveries/${orderId}/complete`, null, { params: { remark } })
}

// 服务评价
export const reviewApi = {
  create: (data) => request.post('/reviews', data),
  page: (params) => request.get('/reviews', { params })
}

// 运营看板
export const statsApi = {
  overview: () => request.get('/stats/overview')
}
