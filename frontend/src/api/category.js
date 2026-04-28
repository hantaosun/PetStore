import request from './index'

export const categoryApi = {
  /**
   * GET /api/categories - get all categories
   * @returns {Array<{ catid, name, descn, bannername }>}
   */
  getAll() {
    return request.get('/categories')
  },

  /**
   * GET /api/categories/:catid - get single category
   * @param {string} catid
   */
  getById(catid) {
    return request.get(`/categories/${catid}`)
  }
}
