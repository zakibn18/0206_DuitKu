const db = require('../config/db');
const { isValidUuid } = require('../utils/validators');

const getBudgetStatus = (percentage) => {
  if (percentage >= 100) return 'danger';
  if (percentage >= 80) return 'warning';
  return 'safe';
};

const formatBudgetRow = (row) => {
  const limit = Number(row.amount_limit);
  const spent = Number(row.spent);
  const percentage = limit > 0 ? Number(((spent / limit) * 100).toFixed(2)) : 0;
  return {
    ...row,
    amount_limit: limit,
    spent,
    remaining: limit - spent,
    percentage,
    status: getBudgetStatus(percentage),
  };
};

const getBudgets = async (req, res) => {
  try {
    const { month, year, search } = req.query;
    const params = [req.user.id];
    let whereExtra = '';

    if (month !== undefined && month !== '') {
      const m = Number(month);
      if (!Number.isInteger(m) || m < 1 || m > 12) {
        return res.status(400).json({ success: false, message: 'Parameter bulan harus 1 sampai 12.' });
      }
      params.push(m);
      whereExtra += ` AND b.month = $${params.length}`;
    }

    if (year !== undefined && year !== '') {
      const y = Number(year);
      if (!Number.isInteger(y) || y < 2000) {
        return res.status(400).json({ success: false, message: 'Parameter tahun tidak valid.' });
      }
      params.push(y);
      whereExtra += ` AND b.year = $${params.length}`;
    }

    if (typeof search === 'string' && search.trim().length > 0) {
      params.push(`%${search.trim()}%`);
      whereExtra += ` AND c.name ILIKE $${params.length}`;
    }

    const result = await db.query(
      `SELECT
         b.id,
         b.user_id,
         b.category_id,
         c.name AS category_name,
         c.icon AS category_icon,
         c.color AS category_color,
         b.month,
         b.year,
         b.amount_limit::float8 AS amount_limit,
         COALESCE((
           SELECT SUM(t.amount)::float8
           FROM transactions t
           WHERE t.user_id = b.user_id
             AND t.category_id = b.category_id
             AND t.type = 'expense'
             AND EXTRACT(MONTH FROM t.transaction_date) = b.month
             AND EXTRACT(YEAR FROM t.transaction_date) = b.year
         ), 0) AS spent,
         b.created_at,
         b.updated_at
       FROM budgets b
       INNER JOIN categories c ON c.id = b.category_id
       WHERE b.user_id = $1${whereExtra}
       ORDER BY b.year DESC, b.month DESC, c.name ASC`,
      params
    );

    return res.status(200).json({
      success: true,
      data: { budgets: result.rows.map(formatBudgetRow) },
    });
  } catch (err) {
    console.error('getBudgets error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data anggaran.' });
  }
};

const createBudget = async (req, res) => {
  try {
    const { category_id, month, year, amount_limit } = req.body;
    if (!isValidUuid(category_id)) {
      return res.status(400).json({ success: false, message: 'Format ID kategori tidak valid.' });
    }

    const parsedMonth = Number(month);
    const parsedYear = Number(year);
    const parsedLimit = Number(amount_limit);

    if (!Number.isInteger(parsedMonth) || parsedMonth < 1 || parsedMonth > 12) {
      return res.status(400).json({ success: false, message: 'Bulan harus berupa angka 1 sampai 12.' });
    }
    if (!Number.isInteger(parsedYear) || parsedYear < 2000 || parsedYear > 32767) {
      return res.status(400).json({ success: false, message: 'Tahun anggaran tidak valid.' });
    }
    if (!Number.isFinite(parsedLimit) || parsedLimit <= 0) {
      return res.status(400).json({ success: false, message: 'Batas anggaran harus lebih dari 0.' });
    }

    const catResult = await db.query(
      'SELECT id, type FROM categories WHERE id = $1 AND (user_id IS NULL OR user_id = $2)',
      [category_id, req.user.id]
    );
    if (catResult.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Kategori tidak ditemukan.' });
    }
    if (catResult.rows[0].type !== 'expense') {
      return res.status(400).json({ success: false, message: 'Anggaran hanya dapat dibuat untuk kategori pengeluaran (expense).' });
    }

    const insertResult = await db.query(
      `INSERT INTO budgets (user_id, category_id, month, year, amount_limit)
       VALUES ($1, $2, $3, $4, $5)
       RETURNING id`,
      [req.user.id, category_id, parsedMonth, parsedYear, parsedLimit]
    );

    const detail = await db.query(
      `SELECT
         b.id, b.user_id, b.category_id,
         c.name AS category_name, c.icon AS category_icon, c.color AS category_color,
         b.month, b.year, b.amount_limit::float8 AS amount_limit,
         COALESCE((
           SELECT SUM(t.amount)::float8
           FROM transactions t
           WHERE t.user_id = b.user_id
             AND t.category_id = b.category_id
             AND t.type = 'expense'
             AND EXTRACT(MONTH FROM t.transaction_date) = b.month
             AND EXTRACT(YEAR FROM t.transaction_date) = b.year
         ), 0) AS spent,
         b.created_at, b.updated_at
       FROM budgets b
       INNER JOIN categories c ON c.id = b.category_id
       WHERE b.id = $1 AND b.user_id = $2`,
      [insertResult.rows[0].id, req.user.id]
    );

    return res.status(201).json({
      success: true,
      message: 'Anggaran bulanan berhasil ditambahkan.',
      data: { budget: formatBudgetRow(detail.rows[0]) },
    });
  } catch (err) {
    if (err.code === '23505') {
      return res.status(409).json({
        success: false,
        message: 'Anggaran untuk kategori, bulan, dan tahun ini sudah ada.',
      });
    }
    console.error('createBudget error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan anggaran.' });
  }
};

const updateBudget = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID anggaran tidak valid.' });
    }

    const parsedLimit = Number(req.body.amount_limit);
    if (!Number.isFinite(parsedLimit) || parsedLimit <= 0) {
      return res.status(400).json({ success: false, message: 'Batas anggaran harus lebih dari 0.' });
    }

    const result = await db.query(
      `UPDATE budgets SET amount_limit = $1
       WHERE id = $2 AND user_id = $3
       RETURNING id`,
      [parsedLimit, id, req.user.id]
    );
    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Anggaran tidak ditemukan.' });
    }

    const detail = await db.query(
      `SELECT
         b.id, b.user_id, b.category_id,
         c.name AS category_name, c.icon AS category_icon, c.color AS category_color,
         b.month, b.year, b.amount_limit::float8 AS amount_limit,
         COALESCE((
           SELECT SUM(t.amount)::float8
           FROM transactions t
           WHERE t.user_id = b.user_id
             AND t.category_id = b.category_id
             AND t.type = 'expense'
             AND EXTRACT(MONTH FROM t.transaction_date) = b.month
             AND EXTRACT(YEAR FROM t.transaction_date) = b.year
         ), 0) AS spent,
         b.created_at, b.updated_at
       FROM budgets b
       INNER JOIN categories c ON c.id = b.category_id
       WHERE b.id = $1 AND b.user_id = $2`,
      [id, req.user.id]
    );

    return res.status(200).json({
      success: true,
      message: 'Anggaran berhasil diperbarui.',
      data: { budget: formatBudgetRow(detail.rows[0]) },
    });
  } catch (err) {
    console.error('updateBudget error:', err);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui anggaran.' });
  }
};

const deleteBudget = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID anggaran tidak valid.' });
    }

    const result = await db.query(
      'DELETE FROM budgets WHERE id = $1 AND user_id = $2 RETURNING id',
      [id, req.user.id]
    );
    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Anggaran tidak ditemukan.' });
    }

    return res.status(200).json({ success: true, message: 'Anggaran berhasil dihapus.' });
  } catch (err) {
    console.error('deleteBudget error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menghapus anggaran.' });
  }
};

module.exports = {
  getBudgets,
  createBudget,
  updateBudget,
  deleteBudget,
  formatBudgetRow,
};
