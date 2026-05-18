const router = require('express').Router();
const { prisma } = require('../config/database');

// GET /api/health
router.get('/', async (req, res) => {
  try {
    // Lightweight DB ping
    await prisma.$queryRaw`SELECT 1`;
    return res.status(200).json({
      status:  'success',
      message: 'Backend and Database are connected correctly!',
      version: '2.0.0 (Node.js)',
      uptime:  `${Math.round(process.uptime())}s`,
    });
  } catch {
    return res.status(500).json({
      status:  'error',
      message: 'Backend is running, but Database connection failed.',
    });
  }
});

// Backward-compatible alias (Android app calls /api/health_check.php)
router.get('/check', async (req, res) => {
  res.redirect(307, '/api/health');
});

module.exports = router;
