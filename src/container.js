'use strict';

const { InMemoryUserRepository } = require('./adapters/persistence/InMemoryUserRepository');
const { JwtTokenService } = require('./adapters/services/JwtTokenService');
const { SesEmailService } = require('./adapters/services/SesEmailService');
const { AuthService } = require('./domain/services/AuthService');
const { UserService } = require('./domain/services/UserService');

/**
 * Simple dependency injection container.
 * Replace adapters here to swap implementations (e.g., PostgreSQL repository).
 */
const _registry = {};

function register(name, instance) {
  _registry[name] = instance;
}

function resolve(name) {
  if (!_registry[name]) {
    throw new Error(`Dependency "${name}" not registered`);
  }
  return _registry[name];
}

// Wire up adapters
const userRepository = new InMemoryUserRepository();
const tokenService = new JwtTokenService();
const emailService = new SesEmailService();

// Wire up domain services
const authService = new AuthService(userRepository, tokenService, emailService);
const userService = new UserService(userRepository);

register('userRepository', userRepository);
register('tokenService', tokenService);
register('emailService', emailService);
register('authService', authService);
register('userService', userService);

module.exports = { register, resolve };
