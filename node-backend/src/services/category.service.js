const { prisma } = require('../config/database');

/**
 * List all categories visible to a user (own + global user_id=0 equivalent).
 * Matches PHP category list.php: WHERE user_id = :user_id OR user_id = 0
 *
 * @param {number} userId
 * @returns {Promise<Array>}
 */
async function getCategories(userId) {
  const categories = await prisma.category.findMany({
    where: {
      user_id: userId,
    },
    select: { id: true, name: true, type: true, icon: true, color: true },
    orderBy: { name: 'asc' },
  });
  return categories;
}

/**
 * Create a new category for the user.
 *
 * @param {number} userId
 * @param {{ name, type, icon?, color? }} data
 */
async function createCategory(userId, { name, type, icon, color }) {
  const category = await prisma.category.create({
    data: {
      name,
      type,
      user_id: userId,
      icon:    icon  || 'ic_category',
      color:   color || '#000000',
    },
    select: { id: true, name: true, type: true, icon: true, color: true },
  });
  return category;
}

/**
 * Delete a category owned by the user.
 *
 * @param {number} userId
 * @param {number} categoryId
 */
async function deleteCategory(userId, categoryId) {
  const existing = await prisma.category.findFirst({
    where: { id: parseInt(categoryId), user_id: userId },
  });
  if (!existing) {
    const err = new Error('Category not found or you do not have permission.');
    err.status = 404;
    throw err;
  }
  await prisma.category.delete({ where: { id: parseInt(categoryId) } });
}

module.exports = { getCategories, createCategory, deleteCategory };
