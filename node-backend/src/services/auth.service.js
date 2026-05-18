const bcrypt = require('bcryptjs');
const { prisma } = require('../config/database');
const { signToken } = require('../config/jwt');

/**
 * Register a new user.
 * @param {{ username: string, email: string, password: string }} data
 * @returns {{ user: object, token: string }}
 */
async function register({ username, email, password }) {
  // Check for duplicates
  const existingEmail = await prisma.user.findUnique({ where: { email } });
  if (existingEmail) {
    const err = new Error('Email is already registered.');
    err.status = 409;
    throw err;
  }

  const existingUsername = await prisma.user.findUnique({ where: { username } });
  if (existingUsername) {
    const err = new Error('Username is already taken.');
    err.status = 409;
    throw err;
  }

  const hashedPassword = await bcrypt.hash(password, 12);

  const user = await prisma.user.create({
    data: { username, email, password: hashedPassword },
    select: { id: true, username: true, email: true, created_at: true },
  });

  const token = signToken({ userId: user.id, email: user.email });

  // Persist token reference on user (optional — for server-side invalidation)
  await prisma.user.update({
    where: { id: user.id },
    data: { token },
  });

  return { user, token };
}

/**
 * Login an existing user.
 * @param {{ email: string, password: string }} data
 * @returns {{ user: object, token: string }}
 */
async function login({ email, password }) {
  const user = await prisma.user.findUnique({ where: { email } });
  if (!user) {
    const err = new Error('Invalid email or password.');
    err.status = 401;
    throw err;
  }

  const passwordMatch = await bcrypt.compare(password, user.password);
  if (!passwordMatch) {
    const err = new Error('Invalid email or password.');
    err.status = 401;
    throw err;
  }

  const token = signToken({ userId: user.id, email: user.email });

  await prisma.user.update({
    where: { id: user.id },
    data: { token },
  });

  return {
    user: { id: user.id, username: user.username, email: user.email },
    token,
  };
}

/**
 * Get profile of the authenticated user.
 * @param {number} userId
 */
async function getProfile(userId) {
  const user = await prisma.user.findUnique({
    where: { id: userId },
    select: { id: true, username: true, email: true, created_at: true },
  });
  if (!user) {
    const err = new Error('User not found.');
    err.status = 404;
    throw err;
  }
  return user;
}

module.exports = { register, login, getProfile };
