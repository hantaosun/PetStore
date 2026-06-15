import request from './index'

export const accountApi = {
  /**
   * GET /api/account - get current user's account info
   * @returns {{ id, username, email, firstname, lastname, addr1, addr2, city, state, zip, country, phone }}
   */
  getAccount() {
    return request.get('/account')
  },

  /**
   * PUT /api/account - update account info
   * @param {{ email, firstname, lastname, addr1, addr2, city, state, zip, country, phone }} data
   */
  updateAccount(data) {
    return request.put('/account', data)
  },

  /**
   * GET /api/account/profile - get user profile preferences
   * @returns {{ accountId, langpref, favcategory, mylistopt, banneropt }}
   */
  getProfile() {
    return request.get('/account/profile')
  },

  /**
   * PUT /api/account/profile - update profile preferences
   * @param {{ langpref, favcategory, mylistopt, banneropt }} data
   */
  updateProfile(data) {
    return request.put('/account/profile', data)
  },

  /**
   * PUT /api/account/password - change password
   * @param {{ oldPassword, newPassword }} data
   */
  changePassword(data) {
    return request.put('/account/password', data)
  }
}
