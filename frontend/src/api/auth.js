import request from './index'

export const authApi = {
  /**
   * POST /api/auth/login
   * @param {{ username: string, password: string }} data
   * @returns {{ token: string, user: object }}
   */
  login(data) {
    return request.post('/auth/login', data)
  },

  /**
   * POST /api/auth/register
   * @param {{ username, password, email, firstname, lastname, addr1, city, state, zip, country, phone }} data
   * @returns {{ token: string, user: object }}
   */
  register(data) {
    return request.post('/auth/register', data)
  },

  /**
   * POST /api/auth/logout
   */
  logout() {
    return request.post('/auth/logout')
  },

  /**
   * GET /api/auth/me - get current user info
   * @returns {object} user
   */
  getCurrentUser() {
    return request.get('/auth/me')
  },

  forgotPassword(data) {
    return request.post('/auth/forgot-password', data)
  },

  resetPassword(data) {
    return request.post('/auth/reset-password', data)
  }
}
