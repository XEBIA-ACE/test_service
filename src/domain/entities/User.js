'use strict';

/**
 * @typedef {Object} UserProps
 * @property {string} id
 * @property {string} email
 * @property {string} passwordHash
 * @property {boolean} emailVerified
 * @property {boolean} mfaEnabled
 * @property {string|null} mfaSecret
 * @property {string} role
 * @property {Date} createdAt
 * @property {Date} updatedAt
 */

class User {
  /**
   * @param {UserProps} props
   */
  constructor(props) {
    this.id = props.id;
    this.email = props.email;
    this.passwordHash = props.passwordHash;
    this.emailVerified = props.emailVerified ?? false;
    this.mfaEnabled = props.mfaEnabled ?? false;
    this.mfaSecret = props.mfaSecret ?? null;
    this.role = props.role ?? 'user';
    this.createdAt = props.createdAt ?? new Date();
    this.updatedAt = props.updatedAt ?? new Date();
  }

  /**
   * Returns a safe public representation (no sensitive fields).
   * @returns {Object}
   */
  toPublic() {
    return {
      id: this.id,
      email: this.email,
      emailVerified: this.emailVerified,
      mfaEnabled: this.mfaEnabled,
      role: this.role,
      createdAt: this.createdAt,
      updatedAt: this.updatedAt,
    };
  }
}

module.exports = { User };
