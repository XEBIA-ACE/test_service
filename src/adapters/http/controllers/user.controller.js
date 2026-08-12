'use strict';

const container = require('../../../container');

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function getMe(req, res, next) {
  try {
    const userService = container.resolve('userService');
    const user = await userService.getById(req.user.sub);
    res.status(200).json({ data: user.toPublic() });
  } catch (err) {
    next(err);
  }
}

/**
 * @param {import('express').Request} req
 * @param {import('express').Response} res
 * @param {import('express').NextFunction} next
 */
async function deleteMe(req, res, next) {
  try {
    const userService = container.resolve('userService');
    await userService.deleteById(req.user.sub);
    res.status(204).send();
  } catch (err) {
    next(err);
  }
}

module.exports = { getMe, deleteMe };
