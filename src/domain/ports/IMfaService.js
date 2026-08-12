'use strict';

/**
 * Port: MFA Service Interface
 * @interface
 */
class IMfaService {
  /**
   * @param {string} userId
   * @returns {Promise<{secret: string, otpauthUrl: string, qrCodeDataUrl: string}>}
   */
  // eslint-disable-next-line no-unused-vars
  async generateSecret(userId) { throw new Error('Not implemented'); }

  /**
   * @param {string} secret
   * @param {string} token
   * @returns {boolean}
   */
  // eslint-disable-next-line no-unused-vars
  verifyToken(secret, token) { throw new Error('Not implemented'); }
}

module.exports = { IMfaService };
