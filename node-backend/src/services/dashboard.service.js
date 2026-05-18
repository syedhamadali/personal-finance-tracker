const { prisma } = require('../config/database');

/**
 * Get a financial summary for a user.
 * Replicates PHP dashboard/summary.php logic.
 *
 * @param {number} userId
 * @returns {Promise<object>} { total_income, total_expense, balance, monthly_summary }
 */
async function getDashboardSummary(userId) {
  // Aggregate totals
  const [incomeAgg, expenseAgg] = await Promise.all([
    prisma.transaction.aggregate({
      where:  { user_id: userId, type: 'income' },
      _sum:   { amount: true },
    }),
    prisma.transaction.aggregate({
      where:  { user_id: userId, type: 'expense' },
      _sum:   { amount: true },
    }),
  ]);

  const totalIncome  = parseFloat(incomeAgg._sum.amount  ?? 0);
  const totalExpense = parseFloat(expenseAgg._sum.amount ?? 0);
  const balance      = totalIncome - totalExpense;

  // Monthly summary — last 6 months
  // Use raw SQL to replicate the DATE_FORMAT + GROUP BY behaviour from PHP
  const monthlySummary = await prisma.$queryRaw`
    SELECT
      DATE_FORMAT(date, '%Y-%m')                                              AS month,
      SUM(CASE WHEN type = 'income'  THEN amount ELSE 0 END)                 AS income,
      SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END)                 AS expense
    FROM transactions
    WHERE user_id = ${userId}
    GROUP BY month
    ORDER BY month DESC
    LIMIT 6
  `;

  // Cast BigInt / Decimal values returned by Prisma raw queries to plain numbers
  const monthlySummaryClean = monthlySummary.map((row) => ({
    month:   row.month,
    income:  parseFloat(row.income  ?? 0),
    expense: parseFloat(row.expense ?? 0),
  }));

  // Category breakdown (bonus — not in PHP but useful for analytics)
  const categoryBreakdown = await prisma.transaction.groupBy({
    by:      ['category_id', 'type'],
    where:   { user_id: userId },
    _sum:    { amount: true },
    orderBy: { _sum: { amount: 'desc' } },
    take:    10,
  });

  return {
    total_income:     totalIncome,
    total_expense:    totalExpense,
    balance,
    monthly_summary:  monthlySummaryClean,
    category_summary: categoryBreakdown.map((c) => ({
      category_id: c.category_id,
      type:        c.type,
      total:       parseFloat(c._sum.amount ?? 0),
    })),
  };
}

module.exports = { getDashboardSummary };
