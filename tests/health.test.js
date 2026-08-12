'use strict';

const request = require('supertest');
const { createApp } = require('../src/app');

describe('GET /health', () => {
  let app;

  beforeAll(() => {
    app = createApp();
  });

  it('should return 200 with status ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
    expect(res.body.status).toBe('ok');
    expect(res.body.service).toBe('iam-service');
    expect(res.body.timestamp).toBeDefined();
  });
});
