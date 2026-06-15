import request from './index'

export const reviewApi = {
  /** 获取商品评价列表 */
  getProductReviews(productid, params = {}) {
    return request.get(`/products/${productid}/reviews`, { params })
  },

  /** 检查当前用户是否可评价该商品 */
  checkCanReview(productid) {
    return request.get(`/reviews/check/${productid}`)
  },

  /** 创建评价 */
  createReview(data) {
    return request.post('/reviews', data)
  },

  /** 删除评价 */
  deleteReview(id) {
    return request.delete(`/reviews/${id}`)
  }
}
