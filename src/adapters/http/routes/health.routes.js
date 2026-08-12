'use strict';

const { Router } = require('express');
const { healthCheck } = require('../controllers/health.controller');

const router = Router();

/** GET /health */
router.get('/', healthCheck);

module.exports = router;
