const categoryService = require('../services/category.service');

/**
 * GET /api/categories
 */
async function list(req, res, next) {
  try {
    const categories = await categoryService.getCategories(req.user.id);
    return res.status(200).json({
      status:  'success',
      message: categories.length > 0 ? 'Categories found.' : 'No categories found.',
      data:    categories,
    });
  } catch (err) {
    next(err);
  }
}

/**
 * POST /api/categories
 */
async function create(req, res, next) {
  try {
    const { name, type, icon, color } = req.body;
    const category = await categoryService.createCategory(req.user.id, { name, type, icon, color });
    return res.status(201).json({
      status:  'success',
      message: 'Category created successfully.',
      data:    category,
    });
  } catch (err) {
    next(err);
  }
}

/**
 * DELETE /api/categories/:id
 */
async function remove(req, res, next) {
  try {
    const { id } = req.params;
    await categoryService.deleteCategory(req.user.id, id);
    return res.status(200).json({
      status:  'success',
      message: 'Category deleted successfully.',
    });
  } catch (err) {
    next(err);
  }
}

module.exports = { list, create, remove };
