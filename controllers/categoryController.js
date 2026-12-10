const db = require('../config/db');
const { isValidUuid } = require('../utils/validators');

const ALLOWED_CATEGORY_TYPES = ['income', 'expense'];
const DEFAULT_ICON = 'category';
const DEFAULT_COLOR = '#546E7A';

/**
 * Validate category input fields for create or update.
 * @returns {{ error?: string, data?: { name?: string, type?: string, icon?: string, color?: string } }}
 */
const validateCategoryPayload = ({ name, type, icon, color }, isUpdate = false) => {
  if (!isUpdate || name !== undefined) {
    if (!name || typeof name !== 'string' || name.trim().length === 0) {
      return { error: 'Nama kategori wajib diisi.' };
    }
    if (name.trim().length > 50) {
      return { error: 'Nama kategori maksimal 50 karakter.' };
    }
  }

  let normalizedType;
  if (!isUpdate || type !== undefined) {
    normalizedType = typeof type === 'string' ? type.trim().toLowerCase() : '';
    if (!ALLOWED_CATEGORY_TYPES.includes(normalizedType)) {
      return { error: 'Tipe kategori tidak valid. Pilihan: income atau expense.' };
    }
  }

  let normalizedIcon;
  if (icon !== undefined) {
    if (typeof icon !== 'string' || icon.trim().length === 0 || icon.trim().length > 50) {
      return { error: 'Nama ikon kategori tidak valid (maksimal 50 karakter).' };
    }
    normalizedIcon = icon.trim();
  } else if (!isUpdate) {
    normalizedIcon = DEFAULT_ICON;
  }

  let normalizedColor;
  if (color !== undefined) {
    if (typeof color !== 'string' || color.trim().length === 0 || color.trim().length > 20) {
      return { error: 'Kode warna kategori tidak valid (maksimal 20 karakter).' };
    }
    normalizedColor = color.trim();
  } else if (!isUpdate) {
    normalizedColor = DEFAULT_COLOR;
  }

  return {
    data: {
      name: name !== undefined ? name.trim() : undefined,
      type: normalizedType,
      icon: normalizedIcon,
      color: normalizedColor,
    },
  };
};

/**
 * Verify that a category exists and is owned by the current user (not a global default).
 */
const getMutableUserCategory = async (categoryId, userId) => {
  const result = await db.query(
    'SELECT id, user_id, name, type, icon, color FROM categories WHERE id = $1',
    [categoryId]
  );

  if (result.rows.length === 0) {
    return { status: 404, error: 'Kategori tidak ditemukan.' };
  }

  const category = result.rows[0];
  if (category.user_id === null) {
    return {
      status: 403,
      error: 'Kategori default tidak dapat diubah atau dihapus oleh pengguna.',
    };
  }

  if (category.user_id !== userId) {
    return {
      status: 403,
      error: 'Anda tidak memiliki izin untuk mengelola kategori ini.',
    };
  }

  return { category };
};

/**
 * GET /api/categories
 * List global default categories (user_id IS NULL) + custom categories owned by user.
 * Supports optional ?type=income|expense and ?search= query parameters.
 */
const getCategories = async (req, res) => {
  try {
    const userId = req.user.id;
    const typeFilter = typeof req.query.type === 'string' ? req.query.type.trim().toLowerCase() : '';
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';

    if (typeFilter.length > 0 && !ALLOWED_CATEGORY_TYPES.includes(typeFilter)) {
      return res.status(400).json({
        success: false,
        message: 'Filter tipe kategori tidak valid. Pilihan: income atau expense.',
      });
    }

    const params = [userId];
    let queryText = `
      SELECT
        id,
        user_id,
        (user_id IS NULL) AS is_default,
        name,
        type,
        icon,
        color,
        created_at,
        updated_at
      FROM categories
      WHERE (user_id IS NULL OR user_id = $1)
    `;

    if (typeFilter.length > 0) {
      params.push(typeFilter);
      queryText += ` AND type = $${params.length}`;
    }

    if (search.length > 0) {
      params.push(`%${search}%`);
      queryText += ` AND name ILIKE $${params.length}`;
    }

    queryText += ' ORDER BY (user_id IS NULL) DESC, type ASC, name ASC';

    const result = await db.query(queryText, params);

    return res.status(200).json({
      success: true,
      data: {
        categories: result.rows,
      },
    });
  } catch (err) {
    console.error('getCategories error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil data kategori.',
    });
  }
};

/**
 * GET /api/categories/:id
 * Get a single category if it is a global default or owned by the user.
 */
const getCategoryById = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID kategori tidak valid.',
      });
    }

    const result = await db.query(
      `SELECT
         id,
         user_id,
         (user_id IS NULL) AS is_default,
         name,
         type,
         icon,
         color,
         created_at,
         updated_at
       FROM categories
       WHERE id = $1 AND (user_id IS NULL OR user_id = $2)`,
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: 'Kategori tidak ditemukan.',
      });
    }

    return res.status(200).json({
      success: true,
      data: {
        category: result.rows[0],
      },
    });
  } catch (err) {
    console.error('getCategoryById error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil detail kategori.',
    });
  }
};

/**
 * POST /api/categories
 * Create a custom category owned by the authenticated user.
 */
const createCategory = async (req, res) => {
  try {
    const validation = validateCategoryPayload(req.body, false);
    if (validation.error) {
      return res.status(400).json({
        success: false,
        message: validation.error,
      });
    }

    const { name, type, icon, color } = validation.data;

    const result = await db.query(
      `INSERT INTO categories (user_id, name, type, icon, color)
       VALUES ($1, $2, $3, $4, $5)
       RETURNING id, user_id, (user_id IS NULL) AS is_default, name, type, icon, color, created_at, updated_at`,
      [req.user.id, name, type, icon, color]
    );

    return res.status(201).json({
      success: true,
      message: 'Kategori kustom berhasil ditambahkan.',
      data: {
        category: result.rows[0],
      },
    });
  } catch (err) {
    console.error('createCategory error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat menambahkan kategori.',
    });
  }
};

/**
 * PUT /api/categories/:id
 * Update a custom category owned by the authenticated user.
 * Rejects attempts to modify global default categories (user_id IS NULL) with HTTP 403.
 */
const updateCategory = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID kategori tidak valid.',
      });
    }

    const check = await getMutableUserCategory(id, req.user.id);
    if (check.error) {
      return res.status(check.status).json({
        success: false,
        message: check.error,
      });
    }

    const validation = validateCategoryPayload(req.body, true);
    if (validation.error) {
      return res.status(400).json({
        success: false,
        message: validation.error,
      });
    }

    const current = check.category;
    const nextName = validation.data.name ?? current.name;
    const nextType = validation.data.type ?? current.type;
    const nextIcon = validation.data.icon ?? current.icon;
    const nextColor = validation.data.color ?? current.color;

    const result = await db.query(
      `UPDATE categories
       SET name = $1, type = $2, icon = $3, color = $4
       WHERE id = $5 AND user_id = $6
       RETURNING id, user_id, (user_id IS NULL) AS is_default, name, type, icon, color, created_at, updated_at`,
      [nextName, nextType, nextIcon, nextColor, id, req.user.id]
    );

    return res.status(200).json({
      success: true,
      message: 'Kategori berhasil diperbarui.',
      data: {
        category: result.rows[0],
      },
    });
  } catch (err) {
    console.error('updateCategory error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat memperbarui kategori.',
    });
  }
};

/**
 * DELETE /api/categories/:id
 * Delete a custom category owned by the authenticated user.
 * Rejects attempts to delete global default categories (user_id IS NULL) with HTTP 403.
 */
const deleteCategory = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID kategori tidak valid.',
      });
    }

    const check = await getMutableUserCategory(id, req.user.id);
    if (check.error) {
      return res.status(check.status).json({
        success: false,
        message: check.error,
      });
    }

    await db.query(
      'DELETE FROM categories WHERE id = $1 AND user_id = $2',
      [id, req.user.id]
    );

    return res.status(200).json({
      success: true,
      message: 'Kategori berhasil dihapus.',
    });
  } catch (err) {
    if (err.code === '23503') {
      return res.status(409).json({
        success: false,
        message: 'Kategori tidak dapat dihapus karena masih digunakan oleh transaksi.',
      });
    }

    console.error('deleteCategory error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat menghapus kategori.',
    });
  }
};

module.exports = {
  getCategories,
  getCategoryById,
  createCategory,
  updateCategory,
  deleteCategory,
};
