const router = require('express').Router();
const { body, param } = require('express-validator');
const transactionController = require('../controllers/transaction.controller');
const { authenticate } = require('../middleware/auth.middleware');
const { validate } = require('../middleware/validate.middleware');

// All transaction routes require authentication
router.use(authenticate);

// GET /api/transactions
router.get('/', transactionController.list);

// POST /api/transactions
router.post(
  '/',
  [
    body('category_id')
      .notEmpty().withMessage('category_id is required.')
      .isInt({ min: 1 }).withMessage('category_id must be a positive integer.'),
    body('amount')
      .notEmpty().withMessage('amount is required.')
      .isFloat({ min: 0.01 }).withMessage('amount must be a positive number.'),
    body('type')
      .notEmpty().withMessage('type is required.')
      .isIn(['income', 'expense']).withMessage('type must be "income" or "expense".'),
    body('date')
      .notEmpty().withMessage('date is required.')
      .isISO8601().withMessage('date must be a valid date (YYYY-MM-DD).'),
    body('note').optional().trim().isLength({ max: 500 }),
  ],
  validate,
  transactionController.create,
);

// PUT /api/transactions/:id
router.put(
  '/:id',
  [
    param('id').isInt({ min: 1 }).withMessage('id must be a positive integer.'),
    body('category_id').notEmpty().isInt({ min: 1 }),
    body('amount').notEmpty().isFloat({ min: 0.01 }),
    body('date').notEmpty().isISO8601(),
    body('note').optional().trim().isLength({ max: 500 }),
  ],
  validate,
  transactionController.update,
);

// DELETE /api/transactions/:id
router.delete(
  '/:id',
  [param('id').isInt({ min: 1 }).withMessage('id must be a positive integer.')],
  validate,
  transactionController.remove,
);

module.exports = router;
