'use strict';

/**
 * Health check controller.
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 */
function healthCheck(req, res) {
  res.status(200).json({
    status: 'ok',
    service: 'iam-service',
    timestamp: new Date().toISOString(),
  });
}

module.exports = { healthCheck };
