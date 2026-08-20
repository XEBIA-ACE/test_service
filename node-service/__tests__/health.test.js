'use strict';

/**
 * Health Endpoint — Integration Tests
 *
 * Verifies that GET /health returns the expected shape and status code.
 * Mongoose is mocked so these tests run without a real MongoDB instance.
 */

const request = require('supertest');

// ─── Mock Mongoose ────────────────────────────────────────────────────────────
// We mock mongoose before requiring the app so that the module-level
// mongoose.connect() call in index.js is a no-op during tests.

jest.mock('mongoose', () => {
  const actual = jest.requireActual('mongoose');
  return {
    ...actual,
    connect: jest.fn().mockResolvedValue(undefined),
    connection: {
      ...actual.connection,
      // readyState 1 = connected
      readyState: 1,
      on: jest.fn(),
      close: jest.fn().mockResolvedValue(undefined),
    },
  };
});

// ─── App Under Test ───────────────────────────────────────────────────────────
// Require AFTER mocking so the mock is in place when index.js is evaluated.
const app = require('../src/index');

// ─── Test Suite ───────────────────────────────────────────────────────────────

describe('GET /health', () => {
  it('should return HTTP 200', async () => {
    const response = await request(app).get('/health');
    expect(response.status).toBe(200);
  });

  it('should return status "UP"', async () => {
    const response = await request(app).get('/health');
    expect(response.body.status).toBe('UP');
  });

  it('should identify the service as "notification-service"', async () => {
    const response = await request(app).get('/health');
    expect(response.body.service).toBe('notification-service');
  });

  it('should include a timestamp in ISO 8601 format', async () => {
    const response = await request(app).get('/health');
    expect(response.body.timestamp).toBeDefined();
    expect(() => new Date(response.body.timestamp)).not.toThrow();
    expect(new Date(response.body.timestamp).toISOString()).toBe(
      response.body.timestamp
    );
  });

  it('should report MongoDB dependency status', async () => {
    const response = await request(app).get('/health');
    expect(response.body.dependencies).toBeDefined();
    expect(response.body.dependencies.mongodb).toBe('UP');
  });

  it('should return Content-Type application/json', async () => {
    const response = await request(app).get('/health');
    expect(response.headers['content-type']).toMatch(/application\/json/);
  });

  it('should return the full expected response shape', async () => {
    const response = await request(app).get('/health');
    expect(response.body).toMatchObject({
      status: 'UP',
      service: 'notification-service',
      dependencies: {
        mongodb: 'UP',
      },
    });
  });
});

// ─── 404 Handling ─────────────────────────────────────────────────────────────

describe('Unknown routes', () => {
  it('should return 404 for an unknown GET route', async () => {
    const response = await request(app).get('/unknown-route');
    expect(response.status).toBe(404);
  });

  it('should return a JSON error body for unknown routes', async () => {
    const response = await request(app).get('/api/v1/unknown');
    expect(response.status).toBe(404);
    expect(response.body).toMatchObject({
      status: 'error',
      message: expect.stringContaining('not found'),
    });
  });
});
