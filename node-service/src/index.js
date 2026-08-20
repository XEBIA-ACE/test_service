'use strict';

/**
 * E-commerce Notification Service — Application Entry Point
 *
 * Bootstraps the Express application, connects to MongoDB,
 * registers all routes, and starts the HTTP server.
 */

require('dotenv').config();

const express = require('express');
const mongoose = require('mongoose');

const notificationRoutes = require('./routes/notificationRoutes');

// ─── App Setup ────────────────────────────────────────────────────────────────

const app = express();

// Parse incoming JSON bodies
app.use(express.json());

// Parse URL-encoded bodies (form submissions)
app.use(express.urlencoded({ extended: true }));

// ─── Request Logging (lightweight, no extra dependency) ───────────────────────

app.use((req, _res, next) => {
  const timestamp = new Date().toISOString();
  console.log(`[${timestamp}] ${req.method} ${req.originalUrl}`);
  next();
});

// ─── Health Check ─────────────────────────────────────────────────────────────

/**
 * GET /health
 * Returns the operational status of this service and its MongoDB connection.
 */
app.get('/health', (_req, res) => {
  const mongoState = mongoose.connection.readyState;
  // 0 = disconnected, 1 = connected, 2 = connecting, 3 = disconnecting
  const mongoStatus = mongoState === 1 ? 'UP' : 'DOWN';

  const status = mongoStatus === 'UP' ? 'UP' : 'DEGRADED';
  const httpStatus = status === 'UP' ? 200 : 503;

  return res.status(httpStatus).json({
    status,
    service: 'notification-service',
    version: process.env.npm_package_version || '1.0.0',
    timestamp: new Date().toISOString(),
    dependencies: {
      mongodb: mongoStatus,
    },
  });
});

// ─── API Routes ───────────────────────────────────────────────────────────────

app.use('/api/v1/notifications', notificationRoutes);

// ─── 404 Handler ──────────────────────────────────────────────────────────────

app.use((req, res) => {
  return res.status(404).json({
    status: 'error',
    message: `Route ${req.method} ${req.originalUrl} not found`,
  });
});

// ─── Global Error Handler ─────────────────────────────────────────────────────

// eslint-disable-next-line no-unused-vars
app.use((err, _req, res, _next) => {
  console.error('[GlobalErrorHandler]', err);

  const statusCode = err.statusCode || err.status || 500;
  const message =
    process.env.APP_ENV === 'production' && statusCode === 500
      ? 'Internal Server Error'
      : err.message || 'Internal Server Error';

  return res.status(statusCode).json({
    status: 'error',
    message,
    ...(process.env.APP_ENV !== 'production' && { stack: err.stack }),
  });
});

// ─── MongoDB Connection ───────────────────────────────────────────────────────

const MONGODB_URI =
  process.env.MONGODB_URI ||
  'mongodb://localhost:27017/ecommerce_notifications';

async function connectToMongoDB() {
  try {
    await mongoose.connect(MONGODB_URI, {
      serverSelectionTimeoutMS: 5000,
      socketTimeoutMS: 45000,
    });
    console.log('[MongoDB] Connected successfully');
  } catch (error) {
    console.error('[MongoDB] Connection failed:', error.message);
    // Do not crash the process — health endpoint will report DEGRADED
  }
}

mongoose.connection.on('disconnected', () => {
  console.warn('[MongoDB] Disconnected. Attempting to reconnect…');
});

mongoose.connection.on('reconnected', () => {
  console.log('[MongoDB] Reconnected successfully');
});

// ─── Server Start ─────────────────────────────────────────────────────────────

const PORT = parseInt(process.env.PORT, 10) || 3001;

async function startServer() {
  await connectToMongoDB();

  const server = app.listen(PORT, () => {
    console.log(
      `[Server] E-commerce Notification Service running on port ${PORT}`
    );
    console.log(`[Server] Health check: http://localhost:${PORT}/health`);
    console.log(
      `[Server] Notifications API: http://localhost:${PORT}/api/v1/notifications`
    );
  });

  // Graceful shutdown
  const shutdown = async (signal) => {
    console.log(`\n[Server] Received ${signal}. Shutting down gracefully…`);
    server.close(async () => {
      console.log('[Server] HTTP server closed');
      await mongoose.connection.close();
      console.log('[MongoDB] Connection closed');
      process.exit(0);
    });

    // Force exit after 10 s if graceful shutdown hangs
    setTimeout(() => {
      console.error('[Server] Forced shutdown after timeout');
      process.exit(1);
    }, 10_000);
  };

  process.on('SIGTERM', () => shutdown('SIGTERM'));
  process.on('SIGINT', () => shutdown('SIGINT'));
}

startServer().catch((err) => {
  console.error('[Server] Fatal startup error:', err);
  process.exit(1);
});

// Export app for testing (without starting the server)
module.exports = app;
