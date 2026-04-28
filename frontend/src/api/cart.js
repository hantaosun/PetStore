import request from './index'

export const cartApi = {
  /**
   * GET /api/cart
   * @returns {{ items: Array, totalPrice }}
   */
  getCart() {
    return request.get('/cart')
  },

  /**
   * POST /api/cart/add
   * @param {{ itemid: string, quantity: number }} data
   */
  addItem(data) {
    return request.post('/cart/add', data)
  },

  /**
   * PUT /api/cart/update
   * @param {{ itemid: string, quantity: number }} data
   */
  updateItem(data) {
    return request.put('/cart/update', data)
  },

  /**
   * DELETE /api/cart/remove/:itemid
   */
  removeItem(itemid) {
    return request.delete(`/cart/remove/${itemid}`)
  },

  /**
   * DELETE /api/cart/clear
   */
  clearCart() {
    return request.delete('/cart/clear')
  }
}
