'use strict';

/**
 * validateRequest — Express Middleware Factory
 *
 * Returns an Express middleware function that validates `req.body`
 * against the provided Joi schema. If validation fails, it responds
 * immediately with a 400 Bad Request and a structured error payload.
 * If validation passes, the sanitised (coerced) value is written back
 * to `req.body` before calling `next()`.
 *
 * Usage:
 *   const validateRequest = require('../middleware/validateRequest');
 *   router.post('/verify-email', validateRequest(myJoiSchema), controller.handler);
 *
 * @param {import('joi').ObjectSchema} schema - A Joi object schema to validate against.
 * @returns {import('express').RequestHandler}
 */
function validateRequest(schema) {
  if (!schema || typeof schema.validate !== 'function') {
    throw new TypeError(
      '[validateRequest] A valid Joi schema must be provided'
    );
  }

  return function requestValidationMiddleware(req, res, next) {
    const { error, value } = schema.validate(req.body, {
      // Return all validation errors at once instead of stopping at the first
      abortEarly: false,

      // Strip unknown keys from the validated value (defence-in-depth)
      stripUnknown: true,

      // Allow type coercion (e.g. string → number for numeric fields)
      convert: true,
    });

    if (error) {
      const validationErrors = error.details.map((detail) => ({
        field: detail.path.join('.'),
        message: detail.message.replace(/['"]/g, ''),
      }));

      return res.status(400).json({
        status: 'error',
        message: 'Request validation failed',
        errors: validationErrors,
      });
    }

    // Replace req.body with the sanitised, coerced value
    req.body = value;

    return next();
  };
}

module.exports = validateRequest;
