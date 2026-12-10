const db = require('../config/db');
const { isValidUuid } = require('../utils/validators');

const ALLOWED_CATEGORY_TYPES = ['income', 'expense'];

const getStats = async (req, res) => {
  try {
    const [usersRes, catsRes] = await Promise.all([
      db.query(
        `SELECT
           COUNT(*)::int AS total_users,
           COUNT(*) FILTER (WHERE is_active = TRUE)::int AS active_users,
           COUNT(*) FILTER (WHERE is_active = FALSE)::int AS inactive_users
         FROM users
         WHERE role = 'user'`
      ),
      db.query(
        'SELECT COUNT(*)::int AS total_default_categories FROM categories WHERE user_id IS NULL'
      ),
    ]);

    return res.status(200).json({
      success: true,
      data: {
        ...usersRes.rows[0],
        ...catsRes.rows[0],
      },
    });
  } catch (err) {
    console.error('getStats error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengambil statistik sistem.' });
  }
};

const getDefaultCategories = async (req, res) => {
  try {
    const typeFilter = typeof req.query.type === 'string' ? req.query.type.trim().toLowerCase() : '';
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';

    if (typeFilter.length > 0 && !ALLOWED_CATEGORY_TYPES.includes(typeFilter)) {
      return res.status(400).json({ success: false, message: 'Filter tipe kategori harus income atau expense.' });
    }

    const params = [];
    let queryText = `
      SELECT id, user_id, name, type, icon, color, created_at, updated_at
      FROM categories
      WHERE user_id IS NULL
    `;

    if (typeFilter.length > 0) {
      params.push(typeFilter);
      queryText += ` AND type = $${params.length}`;
    }

    if (search.length > 0) {
      params.push(`%${search}%`);
      queryText += ` AND name ILIKE $${params.length}`;
    }

    queryText += ' ORDER BY type ASC, name ASC';

    const result = await db.query(queryText, params);
    return res.status(200).json({
      success: true,
      data: { categories: result.rows },
    });
  } catch (err) {
    console.error('getDefaultCategories error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengambil kategori default.' });
  }
};

const createDefaultCategory = async (req, res) => {
  try {
    const { name, type, icon = 'category', color = '#546E7A' } = req.body;

    if (!name || typeof name !== 'string' || name.trim().length === 0 || name.trim().length > 50) {
      return res.status(400).json({ success: false, message: 'Nama kategori wajib diisi (maks. 50 karakter).' });
    }

    const normalizedType = typeof type === 'string' ? type.trim().toLowerCase() : '';
    if (!ALLOWED_CATEGORY_TYPES.includes(normalizedType)) {
      return res.status(400).json({ success: false, message: 'Tipe kategori harus income atau expense.' });
    }

    const normalizedIcon = typeof icon === 'string' && icon.trim().length > 0 ? icon.trim().slice(0, 50) : 'category';
    const normalizedColor = typeof color === 'string' && color.trim().length > 0 ? color.trim().slice(0, 20) : '#546E7A';

    const result = await db.query(
      `INSERT INTO categories (user_id, name, type, icon, color)
       VALUES (NULL, $1, $2, $3, $4)
       RETURNING id, user_id, name, type, icon, color, created_at, updated_at`,
      [name.trim(), normalizedType, normalizedIcon, normalizedColor]
    );

    return res.status(201).json({
      success: true,
      message: 'Kategori default berhasil ditambahkan.',
      data: { category: result.rows[0] },
    });
  } catch (err) {
    if (err.code === '23505') {
      return res.status(409).json({ success: false, message: 'Kategori default dengan nama dan tipe tersebut sudah ada.' });
    }
    console.error('createDefaultCategory error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan kategori default.' });
  }
};

const updateDefaultCategory = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID kategori tidak valid.' });
    }

    const existing = await db.query(
      'SELECT id, name, type, icon, color FROM categories WHERE id = $1 AND user_id IS NULL',
      [id]
    );
    if (existing.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Kategori default tidak ditemukan.' });
    }

    const curr = existing.rows[0];
    const { name, type, icon, color } = req.body;

    const nextName = name !== undefined ? (typeof name === 'string' ? name.trim() : '') : curr.name;
    if (!nextName || nextName.length > 50) {
      return res.status(400).json({ success: false, message: 'Nama kategori wajib diisi (maks. 50 karakter).' });
    }

    const nextType = type !== undefined ? (typeof type === 'string' ? type.trim().toLowerCase() : '') : curr.type;
    if (!ALLOWED_CATEGORY_TYPES.includes(nextType)) {
      return res.status(400).json({ success: false, message: 'Tipe kategori harus income atau expense.' });
    }

    const nextIcon = icon !== undefined && typeof icon === 'string' && icon.trim().length > 0
      ? icon.trim().slice(0, 50)
      : curr.icon;
    const nextColor = color !== undefined && typeof color === 'string' && color.trim().length > 0
      ? color.trim().slice(0, 20)
      : curr.color;

    const result = await db.query(
      `UPDATE categories
       SET name = $1, type = $2, icon = $3, color = $4
       WHERE id = $5 AND user_id IS NULL
       RETURNING id, user_id, name, type, icon, color, created_at, updated_at`,
      [nextName, nextType, nextIcon, nextColor, id]
    );

    return res.status(200).json({
      success: true,
      message: 'Kategori default berhasil diperbarui.',
      data: { category: result.rows[0] },
    });
  } catch (err) {
    if (err.code === '23505') {
      return res.status(409).json({ success: false, message: 'Kategori default dengan nama dan tipe tersebut sudah ada.' });
    }
    console.error('updateDefaultCategory error:', err);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui kategori default.' });
  }
};

const deleteDefaultCategory = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID kategori tidak valid.' });
    }

    const result = await db.query(
      'DELETE FROM categories WHERE id = $1 AND user_id IS NULL RETURNING id',
      [id]
    );
    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Kategori default tidak ditemukan.' });
    }

    return res.status(200).json({ success: true, message: 'Kategori default berhasil dihapus.' });
  } catch (err) {
    if (err.code === '23503') {
      return res.status(409).json({
        success: false,
        message: 'Kategori default tidak dapat dihapus karena masih digunakan oleh transaksi pengguna.',
      });
    }
    console.error('deleteDefaultCategory error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menghapus kategori default.' });
  }
};

const getUsers = async (req, res) => {
  try {
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';
    const params = [];
    let queryText = `
      SELECT id, name, email, role, is_active, created_at, updated_at
      FROM users
      WHERE role = 'user'
    `;

    if (search.length > 0) {
      params.push(`%${search}%`);
      queryText += ` AND (name ILIKE $${params.length} OR email ILIKE $${params.length})`;
    }

    queryText += ' ORDER BY created_at DESC';

    const result = await db.query(queryText, params);
    return res.status(200).json({
      success: true,
      data: { users: result.rows },
    });
  } catch (err) {
    console.error('getUsers error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengambil daftar pengguna.' });
  }
};

const updateUserStatus = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID pengguna tidak valid.' });
    }

    const { is_active } = req.body;
    if (typeof is_active !== 'boolean') {
      return res.status(400).json({ success: false, message: 'Field is_active wajib bertipe boolean.' });
    }

    const result = await db.query(
      `UPDATE users
       SET is_active = $1
       WHERE id = $2 AND role = 'user'
       RETURNING id, name, email, role, is_active, updated_at`,
      [is_active, id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Pengguna tidak ditemukan.' });
    }

    return res.status(200).json({
      success: true,
      message: `Status akun pengguna berhasil ${is_active ? 'diaktifkan' : 'dinonaktifkan'}.`,
      data: { user: result.rows[0] },
    });
  } catch (err) {
    console.error('updateUserStatus error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengubah status pengguna.' });
  }
};

module.exports = {
  getStats,
  getDefaultCategories,
  createDefaultCategory,
  updateDefaultCategory,
  deleteDefaultCategory,
  getUsers,
  updateUserStatus,
};
