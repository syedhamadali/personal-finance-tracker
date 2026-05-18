const { verifyToken } = require('../config/jwt');
const { prisma } = require('../config/database');

/**
 * Authentication middleware.
 * Reads `Authorization: Bearer <token>` header, verifies JWT,
 * looks up the user in the DB, and attaches `req.user` to the request.
 */
async function authenticate(req, res, next) {
  try {
    const authHeader = req.headers['authorization'] || req.headers['Authorization'];

    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return res.status(401).json({
        status: 'error',
        message: 'Authorization token missing. Please log in.',
      });
    }

    const token = authHeader.split(' ')[1];

    let decoded;
    try {
      decoded = verifyToken(token);
    } catch (err) {
      const message = err.name === 'TokenExpiredError'
        ? 'Session expired. Please log in again.'
        : 'Invalid token. Please log in.';
      return res.status(401).json({ status: 'error', message });
    }

    // Fetch user from DB to ensure they still exist
    const user = await prisma.user.findUnique({
      where: { id: decoded.userId },
      select: { id: true, email: true, username: true },
    });

    if (!user) {
      return res.status(401).json({
        status: 'error',
        message: 'User no longer exists. Please log in again.',
      });
    }

    req.user = user;
    next();
  } catch (err) {
    next(err);
  }
}

module.exports = { authenticate };
