'use strict';

const { Router } = require('express');
const {
  register,
  login,
  refresh,
  logout,
  requestPasswordReset,
  resetPassword,
} = require('../controllers/auth.controller');
const { authenticate } = require('../middleware/authenticate');
const { validate } = require('../middleware/validate');
const {
  registerSchema,
  loginSchema,
  refreshSchema,
  requestPasswordResetSchema,
  resetPasswordSchema,
} = require('../validators/auth.validators');

const router = Router();

router.post('/register', validate(registerSchema), register);
router.post('/login', validate(loginSchema), login);
router.post('/refresh', validate(refreshSchema), refresh);
router.post('/logout', authenticate, logout);
router.post('/password-reset/request', validate(requestPasswordResetSchema), requestPasswordReset);
router.post('/password-reset/confirm', authenticate, validate(resetPasswordSchema), resetPassword);

module.exports = router;
