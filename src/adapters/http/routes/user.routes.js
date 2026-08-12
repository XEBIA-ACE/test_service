'use strict';

const { Router } = require('express');
const { getMe, deleteMe } = require('../controllers/user.controller');
const { authenticate } = require('../middleware/authenticate');

const router = Router();

router.get('/me', authenticate, getMe);
router.delete('/me', authenticate, deleteMe);

module.exports = router;
