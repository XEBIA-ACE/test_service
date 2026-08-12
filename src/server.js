'use strict';

const { createApp } = require('./app');
const { env } = require('./config/env');
const logger = require('./config/logger');

const app = createApp();
const PORT = env.PORT || 3000;

app.listen(PORT, () => {
  logger.info(`IAM Service running on port ${PORT} [${env.NODE_ENV}]`);
});

module.exports = app;
