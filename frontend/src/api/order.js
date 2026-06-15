import request from './index'

export const orderApi = {
  /**
   * POST /api/orders - create order
   * @param {{
   *   shipaddr1, shipaddr2, shipcity, shipstate, shipzip, shipcountry,
   *   shiptofirstname, shiptolastname,
   *   billaddr1, billaddr2, billcity, billstate, billzip, billcountry,
   *   billtofirstname, billtolastname,
   *   creditcard, exprdate, cardtype,
   *   courier, locale
   * }} data
   * @returns {{ orderid, totalprice, orderdate }}
   */
  createOrder(data) {
    return request.post('/orders', data)
  },

  /**
   * GET /api/orders?page=&size=
   * @returns {{ content: Array, totalElements, totalPages }}
   */
  getOrders(params = {}) {
    return request.get('/orders', { params })
  },

  /**
   * GET /api/orders/:orderid
   * @returns {{ orderid, orderdate, totalprice, courier, status, items: Array, ... }}
   */
  getOrderById(orderid) {
    return request.get(`/orders/${orderid}`)
  },

  cancelOrder(orderid) {
    return request.put(`/orders/${orderid}/cancel`)
  }
}
