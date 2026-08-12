'use strict';

const bcrypt = require('bcryptjs');
const { v4: uuidv4 } = require('uuid');
const { User } = require('../entities/User');
const { env } = require('../../config/env');

/**
 * Core authentication domain service.
 * Depends on ports (injected via constructor).
 */
class AuthService {
  /**
   * @param {import('../ports/IUserRepository').IUserRepository} userRepository
   * @param {import('../ports/ITokenService').ITokenService} tokenService
   * @param {import('../ports/IEmailService').IEmailService} emailService
   */
  constructor(userRepository, tokenService, emailService) {
    this.userRepository = userRepository;
    this.tokenService = tokenService;
    this.emailService = emailService;
  }

  /**
   * Register a new user.
   * @param {string} email
   * @param {string} password
   * @returns {Promise<import('../entities/User').User>}
   */
  async register(email, password) {
    const existing = await this.userRepository.findByEmail(email);
    if (existing) {
      const err = new Error('Email already in use');
      err.statusCode = 409;
      throw err;
    }

    const passwordHash = await bcrypt.hash(password, env.BCRYPT_ROUNDS);
    const user = new User({
      id: uuidv4(),
      email,
      passwordHash,
      emailVerified: false,
      mfaEnabled: false,
      mfaSecret: null,
      role: 'user',
      createdAt: new Date(),
      updatedAt: new Date(),
    });

    await this.userRepository.save(user);

    // Send verification email (fire-and-forget; errors logged externally)
    const verificationToken = uuidv4();
    this.emailService.sendVerificationEmail(email, verificationToken).catch(() => {});

    return user;
  }

  /**
   * Authenticate a user and return a token pair.
   * @param {string} email
   * @param {string} password
   * @returns {Promise<import('../entities/Token').Token>}
   */
  async login(email, password) {
    const user = await this.userRepository.findByEmail(email);
    if (!user) {
      const err = new Error('Invalid credentials');
      err.statusCode = 401;
      throw err;
    }

    const valid = await bcrypt.compare(password, user.passwordHash);
    if (!valid) {
      const err = new Error('Invalid credentials');
      err.statusCode = 401;
      throw err;
    }

    return this.tokenService.generateTokenPair({ sub: user.id, email: user.email, role: user.role });
  }

  /**
   * Refresh an access token using a refresh token.
   * @param {string} refreshToken
   * @returns {Promise<import('../entities/Token').Token>}
   */
  async refresh(refreshToken) {
    return this.tokenService.refreshTokenPair(refreshToken);
  }

  /**
   * Logout — revoke the provided token.
   * @param {string} token
   * @returns {Promise<void>}
   */
  async logout(token) {
    return this.tokenService.revokeToken(token);
  }

  /**
   * Initiate password reset flow.
   * @param {string} email
   * @returns {Promise<void>}
   */
  async requestPasswordReset(email) {
    const user = await this.userRepository.findByEmail(email);
    if (!user) return; // Silently succeed to prevent user enumeration

    const resetToken = uuidv4();
    await this.emailService.sendPasswordResetEmail(email, resetToken);
  }

  /**
   * Complete password reset.
   * @param {string} userId
   * @param {string} newPassword
   * @returns {Promise<void>}
   */
  async resetPassword(userId, newPassword) {
    const user = await this.userRepository.findById(userId);
    if (!user) {
      const err = new Error('User not found');
      err.statusCode = 404;
      throw err;
    }

    user.passwordHash = await bcrypt.hash(newPassword, env.BCRYPT_ROUNDS);
    user.updatedAt = new Date();
    await this.userRepository.save(user);
  }
}

module.exports = { AuthService };
