'use strict';

const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');

const healthRouter = require('./adapters/http/routes/health.routes');
const authRouter = require('./adapters/http/routes/auth.routes');
const userRouter = require('./adapters/http/routes/user.routes');
const errorHandler = require('./adapters/http/middleware/errorHandler');
const notFound = require('./adapters/http/middleware/notFound');

/**
 * @returns {import('express').Application}
 */
function createApp() {
  const app = express();

  // Security & logging
  app.use(helmet());
  app.use(cors());
  app.use(morgan('combined'));

  // Body parsing
  app.use(express.json());
  app.use(express.urlencoded({ extended: true }));

  // Routes
  app.use('/health', healthRouter);
  app.use('/api/v1/auth', authRouter);
  app.use('/api/v1/users', userRouter);

  // Error handling
  app.use(notFound);
  app.use(errorHandler);

  return app;
}

module.exports = { createApp };
