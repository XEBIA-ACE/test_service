'use strict';

const speakeasy = require('speakeasy');
const qrcode = require('qrcode');
const { IMfaService } = require('../../domain/ports/IMfaService');
const { env } = require('../../config/env');

/**
 * TOTP-based MFA service using speakeasy.
 * @implements {IMfaService}
 */
class TotpMfaService extends IMfaService {
  constructor() {
    super();
  }

  /**
   * @param {string} userId
   * @returns {Promise<{secret: string, otpauthUrl: string, qrCodeDataUrl: string}>}
   */
  async generateSecret(userId) {
    const secretObj = speakeasy.generateSecret({
      name: `${env.MFA_ISSUER}:${userId}`,
      issuer: env.MFA_ISSUER,
    });
    const qrCodeDataUrl = await qrcode.toDataURL(secretObj.otpauth_url);
    return {
      secret: secretObj.base32,
      otpauthUrl: secretObj.otpauth_url,
      qrCodeDataUrl,
    };
  }

  /**
   * @param {string} secret
   * @param {string} token
   * @returns {boolean}
   */
  verifyToken(secret, token) {
    return speakeasy.totp.verify({
      secret,
      encoding: 'base32',
      token,
      window: 1,
    });
  }
}

module.exports = { TotpMfaService };
