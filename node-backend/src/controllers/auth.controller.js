const authService = require('../services/auth.service');

/**
 * POST /api/auth/register
 */
async function register(req, res, next) {
  try {
    const { username, email, password } = req.body;
    console.log("➡️ [Register Request] Username:", username, "Email:", email);
    const { user, token } = await authService.register({ username, email, password });

    return res.status(201).json({
      status:  'success',
      message: 'User registered successfully.',
      data:    { id: user.id, username: user.username, email: user.email, token },
    });
  } catch (err) {
    next(err);
  }
}

/**
 * POST /api/auth/login
 */
async function login(req, res, next) {
  try {
    const { email, password } = req.body;
    console.log("➡️ [Login Request] Email:", email);
    const { user, token } = await authService.login({ email, password });

    return res.status(200).json({
      status:  'success',
      message: 'Login successful.',
      data:    { id: user.id, username: user.username, email: user.email, token },
    });
  } catch (err) {
    next(err);
  }
}

/**
 * GET /api/auth/profile  (protected)
 */
async function getProfile(req, res, next) {
  try {
    const user = await authService.getProfile(req.user.id);
    return res.status(200).json({
      status:  'success',
      message: 'Profile retrieved.',
      data:    user,
    });
  } catch (err) {
    next(err);
  }
}

module.exports = { register, login, getProfile };
