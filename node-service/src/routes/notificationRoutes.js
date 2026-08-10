'use strict';

/**
 * Notification Routes
 *
 * Mounts all notification-related endpoints under the prefix
 * defined in index.js (/api/v1/notifications).
 */

const { Router } = require('express');
const notificationController = require('../controllers/notificationController');
const validateRequest = require('../middleware/validateRequest');
const Joi = require('joi');

const router = Router();

// ─── Validation Schemas ───────────────────────────────────────────────────────

/**
 * Schema for POST /verify-email
 * Requires a valid userId, a well-formed email address, and a non-empty token.
 */
const verifyEmailSchema = Joi.object({
  userId: Joi.string().trim().min(1).required().messages({
    'string.empty': '"userId" must not be empty',
    'any.required': '"userId" is required',
  }),
  email: Joi.string().email({ tlds: { allow: false } }).required().messages({
    'string.email': '"email" must be a valid email address',
    'any.required': '"email" is required',
  }),
  verificationToken: Joi.string().trim().min(8).required().messages({
    'string.min': '"verificationToken" must be at least 8 characters',
    'any.required': '"verificationToken" is required',
  }),
});

/**
 * Schema for POST /password-reset
 */
const passwordResetSchema = Joi.object({
  userId: Joi.string().trim().min(1).required().messages({
    'string.empty': '"userId" must not be empty',
    'any.required': '"userId" is required',
  }),
  email: Joi.string().email({ tlds: { allow: false } }).required().messages({
    'string.email': '"email" must be a valid email address',
    'any.required': '"email" is required',
  }),
  resetToken: Joi.string().trim().min(8).required().messages({
    'string.min': '"resetToken" must be at least 8 characters',
    'any.required': '"resetToken" is required',
  }),
});

// ─── Routes ───────────────────────────────────────────────────────────────────

/**
 * POST /api/v1/notifications/verify-email
 *
 * Sends an email-verification message to the specified address.
 *
 * Request body:
 *   { userId, email, verificationToken }
 *
 * Responses:
 *   202 — Email queued / sent successfully
 *   400 — Validation error
 *   500 — Internal server error
 */
router.post(
  '/verify-email',
  validateRequest(verifyEmailSchema),
  notificationController.sendVerificationEmail
);

/**
 * POST /api/v1/notifications/password-reset
 *
 * Sends a password-reset email to the specified address.
 *
 * Request body:
 *   { userId, email, resetToken }
 *
 * Responses:
 *   202 — Email queued / sent successfully
 *   400 — Validation error
 *   500 — Internal server error
 */
router.post(
  '/password-reset',
  validateRequest(passwordResetSchema),
  notificationController.sendPasswordResetEmail
);

/**
 * GET /api/v1/notifications/logs/:userId
 *
 * Retrieves the notification history for a given user.
 *
 * Responses:
 *   200 — Array of NotificationLog documents
 *   500 — Internal server error
 */
router.get('/logs/:userId', notificationController.getNotificationLogs);

module.exports = router;
