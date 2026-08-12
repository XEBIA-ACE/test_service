'use strict';

/**
 * Port: Email Service Interface
 * @interface
 */
class IEmailService {
  /**
   * @param {string} to
   * @param {string} verificationToken
   * @returns {Promise<void>}
   */
  // eslint-disable-next-line no-unused-vars
  async sendVerificationEmail(to, verificationToken) { throw new Error('Not implemented'); }

  /**
   * @param {string} to
   * @param {string} resetToken
   * @returns {Promise<void>}
   */
  // eslint-disable-next-line no-unused-vars
  async sendPasswordResetEmail(to, resetToken) { throw new Error('Not implemented'); }
}

module.exports = { IEmailService };
