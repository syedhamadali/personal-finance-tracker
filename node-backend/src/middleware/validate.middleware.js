const { validationResult } = require('express-validator');

/**
 * Run after express-validator rules.
 * If any validation errors exist, return 400 with full error details.
 */
function validate(req, res, next) {
  const errors = validationResult(req);
  if (!errors.isEmpty()) {
    console.error("❌ [Validation Error] Body:", req.body, "Errors:", errors.array());
    return res.status(400).json({
      status: 'error',
      message: 'Validation failed.',
      errors: errors.array().map((e) => ({
        field: e.path,
        message: e.msg,
      })),
    });
  }
  next();
}

module.exports = { validate };
