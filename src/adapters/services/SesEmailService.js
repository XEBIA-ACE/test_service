'use strict';

const { SESClient, SendEmailCommand } = require('@aws-sdk/client-ses');
const { IEmailService } = require('../../domain/ports/IEmailService');
const { env } = require('../../config/env');
const logger = require('../../config/logger');

/**
 * AWS SES email service adapter.
 * @implements {IEmailService}
 */
class SesEmailService extends IEmailService {
  constructor() {
    super();
    this._client = new SESClient({
      region: env.AWS_REGION,
      credentials: {
        accessKeyId: env.AWS_ACCESS_KEY_ID,
        secretAccessKey: env.AWS_SECRET_ACCESS_KEY,
      },
    });
  }

  /**
   * @param {string} to
   * @param {string} verificationToken
   */
  async sendVerificationEmail(to, verificationToken) {
    const command = new SendEmailCommand({
      Source: env.SES_FROM_EMAIL,
      Destination: { ToAddresses: [to] },
      Message: {
        Subject: { Data: 'Verify your email address' },
        Body: {
          Text: {
            Data: `Please verify your email by using this token: ${verificationToken}`,
          },
        },
      },
    });
    try {
      await this._client.send(command);
      logger.info(`Verification email sent to ${to}`);
    } catch (err) {
      logger.error(`Failed to send verification email to ${to}`, err);
      throw err;
    }
  }

  /**
   * @param {string} to
   * @param {string} resetToken
   */
  async sendPasswordResetEmail(to, resetToken) {
    const command = new SendEmailCommand({
      Source: env.SES_FROM_EMAIL,
      Destination: { ToAddresses: [to] },
      Message: {
        Subject: { Data: 'Password Reset Request' },
        Body: {
          Text: {
            Data: `Use this token to reset your password: ${resetToken}`,
          },
        },
      },
    });
    try {
      await this._client.send(command);
      logger.info(`Password reset email sent to ${to}`);
    } catch (err) {
      logger.error(`Failed to send password reset email to ${to}`, err);
      throw err;
    }
  }
}

module.exports = { SesEmailService };
