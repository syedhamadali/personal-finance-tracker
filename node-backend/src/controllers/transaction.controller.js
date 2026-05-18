const transactionService = require('../services/transaction.service');

/**
 * GET /api/transactions
 * Query params: type, start_date, end_date
 */
async function list(req, res, next) {
  try {
    const { type, start_date, end_date } = req.query;
    const transactions = await transactionService.getTransactions(req.user.id, {
      type,
      start_date,
      end_date,
    });

    return res.status(200).json({
      status:  'success',
      message: transactions.length > 0 ? 'Transactions found.' : 'No transactions found.',
      data:    transactions,
    });
  } catch (err) {
    next(err);
  }
}

/**
 * POST /api/transactions
 */
async function create(req, res, next) {
  try {
    const { category_id, amount, type, note, date } = req.body;
    await transactionService.createTransaction(req.user.id, {
      category_id, amount, type, note, date,
    });

    return res.status(201).json({
      status:  'success',
      message: 'Transaction added successfully.',
    });
  } catch (err) {
    next(err);
  }
}

/**
 * PUT /api/transactions/:id
 */
async function update(req, res, next) {
  try {
    const { id } = req.params;
    const { category_id, amount, note, date } = req.body;
    await transactionService.updateTransaction(req.user.id, id, {
      category_id, amount, note, date,
    });

    return res.status(200).json({
      status:  'success',
      message: 'Transaction updated successfully.',
    });
  } catch (err) {
    next(err);
  }
}

/**
 * DELETE /api/transactions/:id
 */
async function remove(req, res, next) {
  try {
    const { id } = req.params;
    await transactionService.deleteTransaction(req.user.id, id);

    return res.status(200).json({
      status:  'success',
      message: 'Transaction deleted successfully.',
    });
  } catch (err) {
    next(err);
  }
}

module.exports = { list, create, update, remove };
