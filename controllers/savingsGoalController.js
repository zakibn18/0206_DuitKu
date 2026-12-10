const db = require('../config/db');
const { isValidUuid, isValidDateString } = require('../utils/validators');

const formatGoalRow = (row) => {
  const target = Number(row.target_amount);
  const current = Number(row.current_amount);
  const percentage = target > 0 ? Number(((current / target) * 100).toFixed(2)) : 0;
  return {
    ...row,
    target_amount: target,
    current_amount: current,
    remaining: Math.max(0, target - current),
    percentage,
  };
};

const GOAL_SELECT_COLS = `
  id, user_id, name,
  target_amount::float8 AS target_amount,
  current_amount::float8 AS current_amount,
  TO_CHAR(deadline, 'YYYY-MM-DD') AS deadline,
  created_at, updated_at
`;

const getSavingsGoals = async (req, res) => {
  try {
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';
    const params = [req.user.id];
    let queryText = `SELECT ${GOAL_SELECT_COLS} FROM savings_goals WHERE user_id = $1`;

    if (search.length > 0) {
      params.push(`%${search}%`);
      queryText += ` AND name ILIKE $${params.length}`;
    }

    queryText += ' ORDER BY deadline ASC, created_at DESC';

    const result = await db.query(queryText, params);
    return res.status(200).json({
      success: true,
      data: { savings_goals: result.rows.map(formatGoalRow) },
    });
  } catch (err) {
    console.error('getSavingsGoals error:', err);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data target tabungan.' });
  }
};

const createSavingsGoal = async (req, res) => {
  try {
    const { name, target_amount, current_amount = 0, deadline } = req.body;

    if (!name || typeof name !== 'string' || name.trim().length === 0 || name.trim().length > 100) {
      return res.status(400).json({ success: false, message: 'Nama target tabungan wajib diisi (maks. 100 karakter).' });
    }

    const parsedTarget = Number(target_amount);
    const parsedCurrent = Number(current_amount);

    if (!Number.isFinite(parsedTarget) || parsedTarget <= 0) {
      return res.status(400).json({ success: false, message: 'Nominal target tabungan harus lebih dari 0.' });
    }
    if (!Number.isFinite(parsedCurrent) || parsedCurrent < 0) {
      return res.status(400).json({ success: false, message: 'Nominal awal tabungan tidak boleh negatif.' });
    }
    if (!isValidDateString(deadline)) {
      return res.status(400).json({ success: false, message: 'Format tanggal tenggat tidak valid (YYYY-MM-DD).' });
    }

    const result = await db.query(
      `INSERT INTO savings_goals (user_id, name, target_amount, current_amount, deadline)
       VALUES ($1, $2, $3, $4, $5)
       RETURNING ${GOAL_SELECT_COLS}`,
      [req.user.id, name.trim(), parsedTarget, parsedCurrent, deadline]
    );

    return res.status(201).json({
      success: true,
      message: 'Target tabungan berhasil ditambahkan.',
      data: { savings_goal: formatGoalRow(result.rows[0]) },
    });
  } catch (err) {
    console.error('createSavingsGoal error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan target tabungan.' });
  }
};

const updateSavingsGoal = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID target tabungan tidak valid.' });
    }

    const existing = await db.query(
      `SELECT ${GOAL_SELECT_COLS} FROM savings_goals WHERE id = $1 AND user_id = $2`,
      [id, req.user.id]
    );
    if (existing.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Target tabungan tidak ditemukan.' });
    }

    const curr = existing.rows[0];
    const { name, target_amount, current_amount, deadline } = req.body;

    const nextName = name !== undefined ? (typeof name === 'string' ? name.trim() : '') : curr.name;
    if (!nextName || nextName.length > 100) {
      return res.status(400).json({ success: false, message: 'Nama target tabungan wajib diisi (maks. 100 karakter).' });
    }

    const nextTarget = target_amount !== undefined ? Number(target_amount) : Number(curr.target_amount);
    if (!Number.isFinite(nextTarget) || nextTarget <= 0) {
      return res.status(400).json({ success: false, message: 'Nominal target tabungan harus lebih dari 0.' });
    }

    const nextCurrent = current_amount !== undefined ? Number(current_amount) : Number(curr.current_amount);
    if (!Number.isFinite(nextCurrent) || nextCurrent < 0) {
      return res.status(400).json({ success: false, message: 'Nominal terkumpul tidak boleh negatif.' });
    }

    const nextDeadline = deadline !== undefined ? deadline : curr.deadline;
    if (!isValidDateString(nextDeadline)) {
      return res.status(400).json({ success: false, message: 'Format tanggal tenggat tidak valid (YYYY-MM-DD).' });
    }

    const result = await db.query(
      `UPDATE savings_goals
       SET name = $1, target_amount = $2, current_amount = $3, deadline = $4
       WHERE id = $5 AND user_id = $6
       RETURNING ${GOAL_SELECT_COLS}`,
      [nextName, nextTarget, nextCurrent, nextDeadline, id, req.user.id]
    );

    return res.status(200).json({
      success: true,
      message: 'Target tabungan berhasil diperbarui.',
      data: { savings_goal: formatGoalRow(result.rows[0]) },
    });
  } catch (err) {
    console.error('updateSavingsGoal error:', err);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui target tabungan.' });
  }
};

/**
 * PATCH /api/savings-goals/:id/deposit
 * Increment current_amount independently without modifying any wallet balance.
 */
const depositSavingsGoal = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID target tabungan tidak valid.' });
    }

    const amount = Number(req.body.amount);
    if (!Number.isFinite(amount) || amount <= 0) {
      return res.status(400).json({ success: false, message: 'Nominal setoran harus lebih dari 0.' });
    }

    const result = await db.query(
      `UPDATE savings_goals
       SET current_amount = current_amount + $1
       WHERE id = $2 AND user_id = $3
       RETURNING ${GOAL_SELECT_COLS}`,
      [amount, id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Target tabungan tidak ditemukan.' });
    }

    return res.status(200).json({
      success: true,
      message: 'Setoran progres tabungan berhasil ditambahkan.',
      data: { savings_goal: formatGoalRow(result.rows[0]) },
    });
  } catch (err) {
    console.error('depositSavingsGoal error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan setoran tabungan.' });
  }
};

const deleteSavingsGoal = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({ success: false, message: 'Format ID target tabungan tidak valid.' });
    }

    const result = await db.query(
      'DELETE FROM savings_goals WHERE id = $1 AND user_id = $2 RETURNING id',
      [id, req.user.id]
    );
    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, message: 'Target tabungan tidak ditemukan.' });
    }

    return res.status(200).json({ success: true, message: 'Target tabungan berhasil dihapus.' });
  } catch (err) {
    console.error('deleteSavingsGoal error:', err);
    return res.status(500).json({ success: false, message: 'Gagal menghapus target tabungan.' });
  }
};

module.exports = {
  getSavingsGoals,
  createSavingsGoal,
  updateSavingsGoal,
  depositSavingsGoal,
  deleteSavingsGoal,
  formatGoalRow,
};
