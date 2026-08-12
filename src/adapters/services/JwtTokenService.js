'use strict';

const jwt = require('jsonwebtoken');
const { ITokenService } = require('../../domain/ports/ITokenService');
const { Token } = require('../../domain/entities/Token');
const { env } = require('../../config/env');

/**
 * JWT-based token service.
 * @implements {ITokenService}
 */
class JwtTokenService extends ITokenService {
  constructor() {
    super();
    /** @type {Set<string>} */
    this._revokedTokens = new Set();
  }

  /**
   * @param {Object} payload
   * @returns {Promise<Token>}
   */
  async generateTokenPair(payload) {
    const accessToken = jwt.sign(payload, env.JWT_SECRET, { expiresIn: env.JWT_EXPIRES_IN });
    const refreshToken = jwt.sign(payload, env.JWT_REFRESH_SECRET, {
      expiresIn: env.JWT_REFRESH_EXPIRES_IN,
    });

    const accessDecoded = jwt.decode(accessToken);
    const refreshDecoded = jwt.decode(refreshToken);

    return new Token({
      userId: payload.sub,
      accessToken,
      refreshToken,
      accessTokenExpiresAt: new Date(accessDecoded.exp * 1000),
      refreshTokenExpiresAt: new Date(refreshDecoded.exp * 1000),
    });
  }

  /**
   * @param {string} token
   * @returns {Promise<Object>}
   */
  async verifyAccessToken(token) {
    if (this._revokedTokens.has(token)) {
      throw new Error('Token has been revoked');
    }
    return jwt.verify(token, env.JWT_SECRET);
  }

  /**
   * @param {string} refreshToken
   * @returns {Promise<Token>}
   */
  async refreshTokenPair(refreshToken) {
    const payload = jwt.verify(refreshToken, env.JWT_REFRESH_SECRET);
    return this.generateTokenPair({ sub: payload.sub, email: payload.email, role: payload.role });
  }

  /**
   * @param {string} token
   * @returns {Promise<void>}
   */
  async revokeToken(token) {
    this._revokedTokens.add(token);
  }
}

module.exports = { JwtTokenService };
