'use strict';

const { IUserRepository } = require('../../domain/ports/IUserRepository');

/**
 * In-memory user repository (for development / testing).
 * @implements {IUserRepository}
 */
class InMemoryUserRepository extends IUserRepository {
  constructor() {
    super();
    /** @type {Map<string, import('../../domain/entities/User').User>} */
    this._store = new Map();
  }

  /** @param {string} id */
  async findById(id) {
    return this._store.get(id) || null;
  }

  /** @param {string} email */
  async findByEmail(email) {
    for (const user of this._store.values()) {
      if (user.email === email) return user;
    }
    return null;
  }

  /** @param {import('../../domain/entities/User').User} user */
  async save(user) {
    this._store.set(user.id, user);
    return user;
  }

  /** @param {string} id */
  async deleteById(id) {
    this._store.delete(id);
  }
}

module.exports = { InMemoryUserRepository };
