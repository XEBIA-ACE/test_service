'use strict';

/**
 * @typedef {Object} TokenProps
 * @property {string} userId
 * @property {string} accessToken
 * @property {string} refreshToken
 * @property {Date} accessTokenExpiresAt
 * @property {Date} refreshTokenExpiresAt
 */

class Token {
  /**
   * @param {TokenProps} props
   */
  constructor(props) {
    this.userId = props.userId;
    this.accessToken = props.accessToken;
    this.refreshToken = props.refreshToken;
    this.accessTokenExpiresAt = props.accessTokenExpiresAt;
    this.refreshTokenExpiresAt = props.refreshTokenExpiresAt;
  }
}

module.exports = { Token };
