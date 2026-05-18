const dashboardService = require('../services/dashboard.service');

/**
 * GET /api/dashboard/summary
 */
async function summary(req, res, next) {
  try {
    const data = await dashboardService.getDashboardSummary(req.user.id);
    return res.status(200).json({
      status:  'success',
      message: 'Summary retrieved.',
      data,
    });
  } catch (err) {
    next(err);
  }
}

module.exports = { summary };
