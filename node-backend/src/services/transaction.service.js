const { prisma } = require('../config/database');

/**
 * Get all transactions for a user, with optional filters.
 * Matches the PHP list.php behaviour exactly.
 *
 * @param {number} userId
 * @param {{ type?: string, start_date?: string, end_date?: string }} filters
 * @returns {Promise<Array>}
 */
async function getTransactions(userId, filters = {}) {
  const where = { user_id: userId };

  if (filters.type && ['income', 'expense'].includes(filters.type)) {
    where.type = filters.type;
  }

  if (filters.start_date && filters.end_date) {
    where.date = {
      gte: new Date(filters.start_date),
      lte: new Date(filters.end_date),
    };
  }

  const transactions = await prisma.transaction.findMany({
    where,
    include: {
      category: {
        select: { id: true, name: true, icon: true, color: true },
      },
    },
    orderBy: [{ date: 'desc' }, { created_at: 'desc' }],
  });

  // Shape to match the existing Android app's TransactionApi model
  return transactions.map((t) => ({
    id: t.id,
    amount: parseFloat(t.amount),
    type: t.type,
    note: t.note || '',
    date: t.date.toISOString().split('T')[0],
    category: {
      id:    t.category.id,
      name:  t.category.name,
      icon:  t.category.icon,
      color: t.category.color,
    },
  }));
}

/**
 * Create a new transaction.
 *
 * @param {number} userId
 * @param {{ category_id, amount, type, note, date }} data
 */
async function createTransaction(userId, { category_id, amount, type, note, date }) {
  // Verify category exists (in a real app, you'd check ownership or global status)
  const category = await prisma.category.findFirst({
    where: {
      id: parseInt(category_id),
      OR: [
        { user_id: userId },
        { user_id: 0 },
        { user_id: 2 } // Allow the demo user's categories as global for now
      ]
    },
  });
  if (!category) {
    const err = new Error('Category not found or does not belong to you.');
    err.status = 404;
    throw err;
  }

  const transaction = await prisma.transaction.create({
    data: {
      user_id:     userId,
      category_id: parseInt(category_id),
      amount:      parseFloat(amount),
      type,
      note:        note || '',
      date:        new Date(date),
    },
  });

  return transaction;
}

/**
 * Update an existing transaction (owned by user).
 *
 * @param {number} userId
 * @param {number} transactionId
 * @param {{ category_id, amount, note, date }} data
 */
async function updateTransaction(userId, transactionId, { category_id, amount, note, date }) {
  // Verify ownership
  const existing = await prisma.transaction.findFirst({
    where: { id: parseInt(transactionId), user_id: userId },
  });
  if (!existing) {
    const err = new Error('Transaction not found or you do not have permission.');
    err.status = 404;
    throw err;
  }

  const updated = await prisma.transaction.update({
    where: { id: parseInt(transactionId) },
    data: {
      category_id: parseInt(category_id),
      amount:      parseFloat(amount),
      note:        note || '',
      date:        new Date(date),
    },
  });

  return updated;
}

/**
 * Delete a transaction owned by the user.
 *
 * @param {number} userId
 * @param {number} transactionId
 */
async function deleteTransaction(userId, transactionId) {
  const existing = await prisma.transaction.findFirst({
    where: { id: parseInt(transactionId), user_id: userId },
  });
  if (!existing) {
    const err = new Error('Transaction not found or you do not have permission.');
    err.status = 404;
    throw err;
  }

  await prisma.transaction.delete({ where: { id: parseInt(transactionId) } });
}

module.exports = { getTransactions, createTransaction, updateTransaction, deleteTransaction };
