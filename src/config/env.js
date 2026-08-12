'use strict';

require('dotenv').config();

/**
 * Validated environment configuration.
 * @typedef {Object} Env
 * @property {string} NODE_ENV
 * @property {number} PORT
 * @property {string} DATABASE_URL
 * @property {string} JWT_SECRET
 * @property {string} JWT_EXPIRES_IN
 * @property {string} JWT_REFRESH_SECRET
 * @property {string} JWT_REFRESH_EXPIRES_IN
 * @property {string} AWS_REGION
 * @property {string} AWS_ACCESS_KEY_ID
 * @property {string} AWS_SECRET_ACCESS_KEY
 * @property {string} SES_FROM_EMAIL
 * @property {string} OIDC_ISSUER
 * @property {string} OIDC_CLIENT_ID
 * @property {string} OIDC_CLIENT_SECRET
 * @property {string} MFA_ISSUER
 * @property {string} BCRYPT_ROUNDS
 */

const env = {
  NODE_ENV: process.env.NODE_ENV || 'development',
  PORT: parseInt(process.env.PORT || '3000', 10),
  DATABASE_URL: process.env.DATABASE_URL || '',
  JWT_SECRET: process.env.JWT_SECRET || 'change_me_in_production',
  JWT_EXPIRES_IN: process.env.JWT_EXPIRES_IN || '15m',
  JWT_REFRESH_SECRET: process.env.JWT_REFRESH_SECRET || 'change_refresh_me',
  JWT_REFRESH_EXPIRES_IN: process.env.JWT_REFRESH_EXPIRES_IN || '7d',
  AWS_REGION: process.env.AWS_REGION || 'us-east-1',
  AWS_ACCESS_KEY_ID: process.env.AWS_ACCESS_KEY_ID || '',
  AWS_SECRET_ACCESS_KEY: process.env.AWS_SECRET_ACCESS_KEY || '',
  SES_FROM_EMAIL: process.env.SES_FROM_EMAIL || 'no-reply@example.com',
  OIDC_ISSUER: process.env.OIDC_ISSUER || '',
  OIDC_CLIENT_ID: process.env.OIDC_CLIENT_ID || '',
  OIDC_CLIENT_SECRET: process.env.OIDC_CLIENT_SECRET || '',
  MFA_ISSUER: process.env.MFA_ISSUER || 'IAMService',
  BCRYPT_ROUNDS: parseInt(process.env.BCRYPT_ROUNDS || '12', 10),
};

module.exports = { env };
