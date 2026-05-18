const router = require('express').Router();
const { body, param } = require('express-validator');
const categoryController = require('../controllers/category.controller');
const { authenticate } = require('../middleware/auth.middleware');
const { validate } = require('../middleware/validate.middleware');

router.use(authenticate);

// GET /api/categories
router.get('/', categoryController.list);

// POST /api/categories
router.post(
  '/',
  [
    body('name')
      .trim().notEmpty().withMessage('name is required.')
      .isLength({ max: 50 }).withMessage('name cannot exceed 50 characters.'),
    body('type')
      .notEmpty().withMessage('type is required.')
      .isIn(['income', 'expense']).withMessage('type must be "income" or "expense".'),
    body('icon').optional().trim().isLength({ max: 50 }),
    body('color').optional().trim().matches(/^#[0-9A-Fa-f]{3,6}$/).withMessage('color must be a valid hex color.'),
  ],
  validate,
  categoryController.create,
);

// DELETE /api/categories/:id
router.delete(
  '/:id',
  [param('id').isInt({ min: 1 }).withMessage('id must be a positive integer.')],
  validate,
  categoryController.remove,
);

module.exports = router;
