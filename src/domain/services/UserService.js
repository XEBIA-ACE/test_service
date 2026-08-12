'use strict';

/**
 * User management domain service.
 */
class UserService {
  /**
   * @param {import('../ports/IUserRepository').IUserRepository} userRepository
   */
  constructor(userRepository) {
    this.userRepository = userRepository;
  }

  /**
   * @param {string} id
   * @returns {Promise<import('../entities/User').User>}
   */
  async getById(id) {
    const user = await this.userRepository.findById(id);
    if (!user) {
      const err = new Error('User not found');
      err.statusCode = 404;
      throw err;
    }
    return user;
  }

  /**
   * @param {string} id
   * @returns {Promise<void>}
   */
  async deleteById(id) {
    await this.userRepository.deleteById(id);
  }
}

module.exports = { UserService };
