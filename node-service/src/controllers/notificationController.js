'use strict';

/**
 * Notification Controller
 *
 * Handles HTTP requests for notification operations.
 * Uses Nodemailer to dispatch transactional emails and
 * persists every attempt to the NotificationLog collection.
 */

const nodemailer = require('nodemailer');
const NotificationLog = require('../models/notificationLog');

// ─── Transporter Factory ──────────────────────────────────────────────────────

/**
 * Creates and returns a Nodemailer transporter configured from environment
 * variables. The transporter is created lazily so that missing SMTP config
 * only causes an error at send-time, not at module load time.
 *
 * @returns {nodemailer.Transporter}
 */
function createTransporter() {
  return nodemailer.createTransport({
    host: process.env.EMAIL_HOST || 'smtp.example.com',
    port: parseInt(process.env.EMAIL_PORT, 10) || 587,
    secure: parseInt(process.env.EMAIL_PORT, 10) === 465, // true for port 465
    auth: {
      user: process.env.EMAIL_USERNAME,
      pass: process.env.EMAIL_PASSWORD,
    },
    // Gracefully handle self-signed certs in development
    tls: {
      rejectUnauthorized: process.env.APP_ENV === 'production',
    },
  });
}

// ─── Email Templates ──────────────────────────────────────────────────────────

/**
 * Builds the HTML body for an email-verification message.
 *
 * @param {string} verificationToken
 * @param {string} email
 * @returns {string} HTML string
 */
function buildVerificationEmailHtml(verificationToken, email) {
  const verificationUrl = `${
    process.env.SPRING_SERVICE_URL || 'http://localhost:8080'
  }/api/v1/users/verify-email?token=${encodeURIComponent(
    verificationToken
  )}&email=${encodeURIComponent(email)}`;

  return `
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>Verify Your Email</title>
    </head>
    <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
      <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff;
                  border-radius: 8px; padding: 40px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
        <h1 style="color: #333333; font-size: 24px; margin-bottom: 16px;">
          Verify Your Email Address
        </h1>
        <p style="color: #666666; font-size: 16px; line-height: 1.5;">
          Thank you for registering with the E-commerce Platform.
          Please click the button below to verify your email address.
        </p>
        <div style="text-align: center; margin: 32px 0;">
          <a href="${verificationUrl}"
             style="background-color: #4CAF50; color: white; padding: 14px 28px;
                    text-decoration: none; border-radius: 4px; font-size: 16px;
                    font-weight: bold; display: inline-block;">
            Verify Email
          </a>
        </div>
        <p style="color: #999999; font-size: 14px;">
          If you did not create an account, you can safely ignore this email.
        </p>
        <p style="color: #999999; font-size: 12px; margin-top: 24px;">
          This link will expire in 24 hours.
        </p>
      </div>
    </body>
    </html>
  `;
}

/**
 * Builds the HTML body for a password-reset message.
 *
 * @param {string} resetToken
 * @param {string} email
 * @returns {string} HTML string
 */
function buildPasswordResetEmailHtml(resetToken, email) {
  const resetUrl = `${
    process.env.SPRING_SERVICE_URL || 'http://localhost:8080'
  }/api/v1/users/reset-password?token=${encodeURIComponent(
    resetToken
  )}&email=${encodeURIComponent(email)}`;

  return `
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>Reset Your Password</title>
    </head>
    <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
      <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff;
                  border-radius: 8px; padding: 40px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
        <h1 style="color: #333333; font-size: 24px; margin-bottom: 16px;">
          Reset Your Password
        </h1>
        <p style="color: #666666; font-size: 16px; line-height: 1.5;">
          We received a request to reset the password for your account.
          Click the button below to choose a new password.
        </p>
        <div style="text-align: center; margin: 32px 0;">
          <a href="${resetUrl}"
             style="background-color: #2196F3; color: white; padding: 14px 28px;
                    text-decoration: none; border-radius: 4px; font-size: 16px;
                    font-weight: bold; display: inline-block;">
            Reset Password
          </a>
        </div>
        <p style="color: #999999; font-size: 14px;">
          If you did not request a password reset, you can safely ignore this email.
          Your password will not be changed.
        </p>
        <p style="color: #999999; font-size: 12px; margin-top: 24px;">
          This link will expire in 1 hour.
        </p>
      </div>
    </body>
    </html>
  `;
}

// ─── Controller Functions ─────────────────────────────────────────────────────

/**
 * POST /api/v1/notifications/verify-email
 *
 * Sends an email-verification message and logs the attempt.
 *
 * @param {import('express').Request}  req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function sendVerificationEmail(req, res, next) {
  const { userId, email, verificationToken } = req.body;

  // Create a PENDING log entry before attempting to send
  const log = new NotificationLog({
    userId,
    email,
    type: 'EMAIL_VERIFICATION',
    status: 'PENDING',
  });

  try {
    await log.save();

    const transporter = createTransporter();

    const mailOptions = {
      from: `"E-commerce Platform" <${
        process.env.EMAIL_FROM || process.env.EMAIL_USERNAME || 'noreply@example.com'
      }>`,
      to: email,
      subject: 'Verify Your Email Address — E-commerce Platform',
      html: buildVerificationEmailHtml(verificationToken, email),
      text: `Please verify your email by visiting: ${
        process.env.SPRING_SERVICE_URL || 'http://localhost:8080'
      }/api/v1/users/verify-email?token=${verificationToken}&email=${email}`,
    };

    const info = await transporter.sendMail(mailOptions);
    console.log(`[NotificationController] Verification email sent to ${email}. MessageId: ${info.messageId}`);

    // Update log to SENT
    log.status = 'SENT';
    await log.save();

    return res.status(202).json({
      status: 'success',
      message: 'Verification email sent successfully',
      data: {
        logId: log._id,
        userId,
        email,
        messageId: info.messageId,
      },
    });
  } catch (error) {
    console.error('[NotificationController] Failed to send verification email:', error.message);

    // Update log to FAILED
    try {
      log.status = 'FAILED';
      await log.save();
    } catch (logError) {
      console.error('[NotificationController] Failed to update notification log:', logError.message);
    }

    return next(error);
  }
}

/**
 * POST /api/v1/notifications/password-reset
 *
 * Sends a password-reset email and logs the attempt.
 *
 * @param {import('express').Request}  req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function sendPasswordResetEmail(req, res, next) {
  const { userId, email, resetToken } = req.body;

  const log = new NotificationLog({
    userId,
    email,
    type: 'PASSWORD_RESET',
    status: 'PENDING',
  });

  try {
    await log.save();

    const transporter = createTransporter();

    const mailOptions = {
      from: `"E-commerce Platform" <${
        process.env.EMAIL_FROM || process.env.EMAIL_USERNAME || 'noreply@example.com'
      }>`,
      to: email,
      subject: 'Reset Your Password — E-commerce Platform',
      html: buildPasswordResetEmailHtml(resetToken, email),
      text: `Reset your password by visiting: ${
        process.env.SPRING_SERVICE_URL || 'http://localhost:8080'
      }/api/v1/users/reset-password?token=${resetToken}&email=${email}`,
    };

    const info = await transporter.sendMail(mailOptions);
    console.log(`[NotificationController] Password reset email sent to ${email}. MessageId: ${info.messageId}`);

    log.status = 'SENT';
    await log.save();

    return res.status(202).json({
      status: 'success',
      message: 'Password reset email sent successfully',
      data: {
        logId: log._id,
        userId,
        email,
        messageId: info.messageId,
      },
    });
  } catch (error) {
    console.error('[NotificationController] Failed to send password reset email:', error.message);

    try {
      log.status = 'FAILED';
      await log.save();
    } catch (logError) {
      console.error('[NotificationController] Failed to update notification log:', logError.message);
    }

    return next(error);
  }
}

/**
 * GET /api/v1/notifications/logs/:userId
 *
 * Returns the notification history for a given user, sorted newest-first.
 *
 * @param {import('express').Request}  req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function getNotificationLogs(req, res, next) {
  const { userId } = req.params;

  try {
    const logs = await NotificationLog.find({ userId })
      .sort({ createdAt: -1 })
      .limit(100)
      .lean();

    return res.status(200).json({
      status: 'success',
      data: {
        userId,
        count: logs.length,
        logs,
      },
    });
  } catch (error) {
    console.error('[NotificationController] Failed to retrieve notification logs:', error.message);
    return next(error);
  }
}

module.exports = {
  sendVerificationEmail,
  sendPasswordResetEmail,
  getNotificationLogs,
};
