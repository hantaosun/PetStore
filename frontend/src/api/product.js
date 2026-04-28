import request from './index'

export const productApi = {
  /**
   * GET /api/products?keyword=&category=&page=&size=
   * @returns {{ content: Array, totalElements, totalPages, number }}
   */
  getList(params = {}) {
    return request.get('/products', { params })
  },

  /**
   * GET /api/products/:productid
   * @returns {{ productid, category, name, descn, items: Array }}
   */
  getById(productid) {
    return request.get(`/products/${productid}`)
  },

  /**
   * GET /api/products/category/:catid?page=&size=
   */
  getByCategory(catid, params = {}) {
    return request.get(`/products/category/${catid}`, { params })
  },

  /**
   * GET /api/products/search?keyword=&page=&size=
   */
  search(keyword, params = {}) {
    return request.get('/products/search', { params: { keyword, ...params } })
  }
}

export const itemApi = {
  /**
   * GET /api/items/:itemid
   * @returns {{ itemid, productid, listprice, unitcost, status, attr1, inventory }}
   */
  getById(itemid) {
    return request.get(`/items/${itemid}`)
  },

  /**
   * GET /api/items/:itemid/inventory
   * @returns {{ itemid, qty }}
   */
  getInventory(itemid) {
    return request.get(`/items/${itemid}/inventory`)
  }
}
