import request from './index'

export const addressApi = {
  getAll() {
    return request.get('/addresses')
  },
  add(data) {
    return request.post('/addresses', data)
  },
  update(id, data) {
    return request.put(`/addresses/${id}`, data)
  },
  delete(id) {
    return request.delete(`/addresses/${id}`)
  }
}
