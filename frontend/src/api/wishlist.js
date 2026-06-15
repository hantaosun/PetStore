import request from './index'

export const wishlistApi = {
  getWishlist(params) {
    return request.get('/wishlist', { params })
  },
  add(productid) {
    return request.post(`/wishlist/${productid}`)
  },
  remove(productid) {
    return request.delete(`/wishlist/${productid}`)
  },
  check(productid) {
    return request.get(`/wishlist/check/${productid}`)
  }
}
