'use strict';

/**
 * Port: User Repository Interface
 * Implementations live in adapters/persistence/
 *
 * @interface
 */
class IUserRepository {
  /**
   * @param {string} id
   * @returns {Promise<import('../entities/User').User|null>}
   */
  // eslint-disable-next-line no-unused-vars
  async findById(id) { throw new Error('Not implemented'); }

  /**
   * @param {string} email
   * @returns {Promise<import('../entities/User').User|null>}
   */
  // eslint-disable-next-line no-unused-vars
  async findByEmail(email) { throw new Error('Not implemented'); }

  /**
   * @param {import('../entities/User').User} user
   * @returns {Promise<import('../entities/User').User>}
   */
  // eslint-disable-next-line no-unused-vars
  async save(user) { throw new Error('Not implemented'); }

  /**
   * @param {string} id
   * @returns {Promise<void>}
   */
  // eslint-disable-next-line no-unused-vars
  async deleteById(id) { throw new Error('Not implemented'); }
}

module.exports = { IUserRepository };
