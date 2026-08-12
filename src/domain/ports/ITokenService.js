'use strict';

/**
 * Port: Token Service Interface
 * @interface
 */
class ITokenService {
  /**
   * @param {Object} payload
   * @returns {Promise<import('../entities/Token').Token>}
   */
  // eslint-disable-next-line no-unused-vars
  async generateTokenPair(payload) { throw new Error('Not implemented'); }

  /**
   * @param {string} token
   * @returns {Promise<Object>}
   */
  // eslint-disable-next-line no-unused-vars
  async verifyAccessToken(token) { throw new Error('Not implemented'); }

  /**
   * @param {string} refreshToken
   * @returns {Promise<import('../entities/Token').Token>}
   */
  // eslint-disable-next-line no-unused-vars
  async refreshTokenPair(refreshToken) { throw new Error('Not implemented'); }

  /**
   * @param {string} token
   * @returns {Promise<void>}
   */
  // eslint-disable-next-line no-unused-vars
  async revokeToken(token) { throw new Error('Not implemented'); }
}

module.exports = { ITokenService };
