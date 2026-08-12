'use strict';

const container = require('../../../container');

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function register(req, res, next) {
  try {
    const { email, password } = req.body;
    const authService = container.resolve('authService');
    const user = await authService.register(email, password);
    res.status(201).json({ data: user.toPublic() });
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function login(req, res, next) {
  try {
    const { email, password } = req.body;
    const authService = container.resolve('authService');
    const token = await authService.login(email, password);
    res.status(200).json({ data: token });
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function refresh(req, res, next) {
  try {
    const { refreshToken } = req.body;
    const authService = container.resolve('authService');
    const token = await authService.refresh(refreshToken);
    res.status(200).json({ data: token });
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function logout(req, res, next) {
  try {
    const authHeader = req.headers.authorization || '';
    const token = authHeader.replace('Bearer ', '');
    const authService = container.resolve('authService');
    await authService.logout(token);
    res.status(204).send();
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function requestPasswordReset(req, res, next) {
  try {
    const { email } = req.body;
    const authService = container.resolve('authService');
    await authService.requestPasswordReset(email);
    res.status(200).json({ message: 'If that email exists, a reset link has been sent.' });
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function resetPassword(req, res, next) {
  try {
    const { newPassword } = req.body;
    const userId = req.user.sub;
    const authService = container.resolve('authService');
    await authService.resetPassword(userId, newPassword);
    res.status(200).json({ message: 'Password updated successfully.' });
  } catch (err) {
    next(err);
  }
}

module.exports = { register, login, refresh, logout, requestPasswordReset, resetPassword };
