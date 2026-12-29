const db = require('../config/db');
const { isValidUuid, isValidDateString } = require('../utils/validators');

const ALLOWED_TRANSACTION_TYPES = ['income', 'expense'];

/**
 * Compute wallet balance delta for a transaction.
 * @param {'income' | 'expense'} type
 * @param {number} amount
 * @returns {number}
 */
const getBalanceDelta = (type, amount) => (type === 'income' ? amount : -amount);

/**
 * Validate transaction payload for create or update.
 */
const validateTransactionPayload = (
  { wallet_id, category_id, type, amount, transaction_date, note },
  isUpdate = false
) => {
  if (!isUpdate || wallet_id !== undefined) {
    if (!isValidUuid(wallet_id)) {
      return { error: 'Format ID dompet tidak valid.' };
    }
  }

  if (!isUpdate || category_id !== undefined) {
    if (!isValidUuid(category_id)) {
      return { error: 'Format ID kategori tidak valid.' };
    }
  }

  let normalizedType;
  if (!isUpdate || type !== undefined) {
    normalizedType = typeof type === 'string' ? type.trim().toLowerCase() : '';
    if (!ALLOWED_TRANSACTION_TYPES.includes(normalizedType)) {
      return { error: 'Tipe transaksi tidak valid. Pilihan: income atau expense.' };
    }
  }

  let parsedAmount;
  if (!isUpdate || amount !== undefined) {
    parsedAmount = Number(amount);
    if (!Number.isFinite(parsedAmount) || parsedAmount <= 0) {
      return { error: 'Nominal transaksi harus lebih dari 0.' };
    }
  }

  if (!isUpdate || transaction_date !== undefined) {
    if (!isValidDateString(transaction_date)) {
      return { error: 'Format tanggal transaksi tidak valid. Gunakan format YYYY-MM-DD.' };
    }
  }

  let normalizedNote;
  if (note !== undefined) {
    if (note === null) {
      normalizedNote = null;
    } else if (typeof note === 'string') {
      const trimmed = note.trim();
      normalizedNote = trimmed.length > 0 ? trimmed : null;
    } else {
      return { error: 'Format catatan tidak valid.' };
    }
  } else if (!isUpdate) {
    normalizedNote = null;
  }

  return {
    data: {
      wallet_id,
      category_id,
      type: normalizedType,
      amount: parsedAmount,
      transaction_date,
      note: normalizedNote,
    },
  };
};

/**
 * Fetch a single transaction joined with wallet and category details.
 */
const fetchTransactionById = async (executor, transactionId, userId) => {
  const result = await executor.query(
    `SELECT
       t.id,
       t.user_id,
       t.wallet_id,
       w.name AS wallet_name,
       w.type AS wallet_type,
       t.category_id,
       c.name AS category_name,
       c.icon AS category_icon,
       c.color AS category_color,
       t.type,
       t.amount::float8 AS amount,
       TO_CHAR(t.transaction_date, 'YYYY-MM-DD') AS transaction_date,
       t.note,
       t.created_at,
       t.updated_at
     FROM transactions t
     INNER JOIN wallets w ON w.id = t.wallet_id
     INNER JOIN categories c ON c.id = t.category_id
     WHERE t.id = $1 AND t.user_id = $2`,
    [transactionId, userId]
  );

  return result.rows[0] || null;
};

/**
 * Verify wallet ownership and category accessibility + type compatibility inside a DB transaction.
 */
const verifyWalletAndCategory = async (client, userId, walletId, categoryId, type) => {
  const walletResult = await client.query(
    'SELECT id FROM wallets WHERE id = $1 AND user_id = $2 FOR UPDATE',
    [walletId, userId]
  );

  if (walletResult.rows.length === 0) {
    return { status: 404, error: 'Dompet tidak ditemukan.' };
  }

  const categoryResult = await client.query(
    'SELECT id, type FROM categories WHERE id = $1 AND (user_id IS NULL OR user_id = $2)',
    [categoryId, userId]
  );

  if (categoryResult.rows.length === 0) {
    return { status: 404, error: 'Kategori tidak ditemukan.' };
  }

  if (categoryResult.rows[0].type !== type) {
    return {
      status: 400,
      error: 'Tipe transaksi tidak sesuai dengan tipe kategori yang dipilih.',
    };
  }

  return { ok: true };
};

/**
 * GET /api/transactions
 * List user transactions ordered by newest date, with optional filters:
 * ?month=1..12, ?year=YYYY, ?type=income|expense, ?wallet_id=, ?category_id=, ?search=
 */
const getTransactions = async (req, res) => {
  try {
    const userId = req.user.id;
    const { month, year, type, wallet_id, category_id, search } = req.query;

    const params = [userId];
    let queryText = `
      SELECT
        t.id,
        t.user_id,
        t.wallet_id,
        w.name AS wallet_name,
        w.type AS wallet_type,
        t.category_id,
        c.name AS category_name,
        c.icon AS category_icon,
        c.color AS category_color,
        t.type,
        t.amount::float8 AS amount,
        TO_CHAR(t.transaction_date, 'YYYY-MM-DD') AS transaction_date,
        t.note,
        t.created_at,
        t.updated_at
      FROM transactions t
      INNER JOIN wallets w ON w.id = t.wallet_id
      INNER JOIN categories c ON c.id = t.category_id
      WHERE t.user_id = $1
    `;

    if (month !== undefined && month !== '') {
      const parsedMonth = Number(month);
      if (!Number.isInteger(parsedMonth) || parsedMonth < 1 || parsedMonth > 12) {
        return res.status(400).json({
          success: false,
          message: 'Parameter bulan harus berupa angka 1 sampai 12.',
        });
      }
      params.push(parsedMonth);
      queryText += ` AND EXTRACT(MONTH FROM t.transaction_date) = $${params.length}`;
    }

    if (year !== undefined && year !== '') {
      const parsedYear = Number(year);
      if (!Number.isInteger(parsedYear) || parsedYear < 2000) {
        return res.status(400).json({
          success: false,
          message: 'Parameter tahun tidak valid.',
        });
      }
      params.push(parsedYear);
      queryText += ` AND EXTRACT(YEAR FROM t.transaction_date) = $${params.length}`;
    }

    if (typeof type === 'string' && type.trim().length > 0) {
      const normalizedType = type.trim().toLowerCase();
      if (!ALLOWED_TRANSACTION_TYPES.includes(normalizedType)) {
        return res.status(400).json({
          success: false,
          message: 'Filter tipe transaksi tidak valid. Pilihan: income atau expense.',
        });
      }
      params.push(normalizedType);
      queryText += ` AND t.type = $${params.length}`;
    }

    if (typeof wallet_id === 'string' && wallet_id.trim().length > 0) {
      if (!isValidUuid(wallet_id.trim())) {
        return res.status(400).json({
          success: false,
          message: 'Format ID dompet tidak valid.',
        });
      }
      params.push(wallet_id.trim());
      queryText += ` AND t.wallet_id = $${params.length}`;
    }

    if (typeof category_id === 'string' && category_id.trim().length > 0) {
      if (!isValidUuid(category_id.trim())) {
        return res.status(400).json({
          success: false,
          message: 'Format ID kategori tidak valid.',
        });
      }
      params.push(category_id.trim());
      queryText += ` AND t.category_id = $${params.length}`;
    }

    if (typeof search === 'string' && search.trim().length > 0) {
      params.push(`%${search.trim()}%`);
      queryText += ` AND (COALESCE(t.note, '') ILIKE $${params.length} OR c.name ILIKE $${params.length})`;
    }

    queryText += ' ORDER BY t.transaction_date DESC, t.created_at DESC';

    const result = await db.query(queryText, params);

    return res.status(200).json({
      success: true,
      data: {
        transactions: result.rows,
      },
    });
  } catch (err) {
    console.error('getTransactions error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil data transaksi.',
    });
  }
};

/**
 * GET /api/transactions/:id
 * Get a single transaction owned by the authenticated user.
 */
const getTransactionById = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID transaksi tidak valid.',
      });
    }

    const transaction = await fetchTransactionById(db, id, req.user.id);
    if (!transaction) {
      return res.status(404).json({
        success: false,
        message: 'Transaksi tidak ditemukan.',
      });
    }

    return res.status(200).json({
      success: true,
      data: {
        transaction,
      },
    });
  } catch (err) {
    console.error('getTransactionById error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil detail transaksi.',
    });
  }
};

/**
 * POST /api/transactions
 * Atomically insert a transaction and update the target wallet balance.
 */
const createTransaction = async (req, res) => {
  const validation = validateTransactionPayload(req.body, false);
  if (validation.error) {
    return res.status(400).json({
      success: false,
      message: validation.error,
    });
  }

  const { wallet_id, category_id, type, amount, transaction_date, note } = validation.data;
  const userId = req.user.id;
  const client = await db.getClient();

  try {
    await client.query('BEGIN');

    const relationCheck = await verifyWalletAndCategory(client, userId, wallet_id, category_id, type);
    if (relationCheck.error) {
      await client.query('ROLLBACK');
      return res.status(relationCheck.status).json({
        success: false,
        message: relationCheck.error,
      });
    }

    const balanceResult = type === 'expense'
      ? await client.query(
          `UPDATE wallets SET balance = balance - $1
           WHERE id = $2 AND user_id = $3 AND balance >= $1`,
          [amount, wallet_id, userId]
        )
      : await client.query(
          'UPDATE wallets SET balance = balance + $1 WHERE id = $2 AND user_id = $3',
          [amount, wallet_id, userId]
        );

    if (balanceResult.rowCount === 0) {
      await client.query('ROLLBACK');
      return res.status(409).json({
        success: false,
        message: 'Saldo dompet tidak mencukupi untuk transaksi ini.',
        code: 'INSUFFICIENT_WALLET_BALANCE',
      });
    }

    const insertResult = await client.query(
      `INSERT INTO transactions (user_id, wallet_id, category_id, type, amount, transaction_date, note)
       VALUES ($1, $2, $3, $4, $5, $6, $7)
       RETURNING id`,
      [userId, wallet_id, category_id, type, amount, transaction_date, note]
    );

    const createdTransaction = await fetchTransactionById(client, insertResult.rows[0].id, userId);

    await client.query('COMMIT');

    return res.status(201).json({
      success: true,
      message: 'Transaksi berhasil dicatat.',
      data: {
        transaction: createdTransaction,
      },
    });
  } catch (err) {
    await client.query('ROLLBACK').catch(() => {});
    console.error('createTransaction error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mencatat transaksi.',
    });
  } finally {
    client.release();
  }
};

/**
 * PUT /api/transactions/:id
 * Atomically update a transaction: reverse old wallet balance effect and apply new effect.
 */
const updateTransaction = async (req, res) => {
  const { id } = req.params;
  if (!isValidUuid(id)) {
    return res.status(400).json({
      success: false,
      message: 'Format ID transaksi tidak valid.',
    });
  }

  const validation = validateTransactionPayload(req.body, true);
  if (validation.error) {
    return res.status(400).json({
      success: false,
      message: validation.error,
    });
  }

  const userId = req.user.id;
  const client = await db.getClient();

  try {
    await client.query('BEGIN');

    const existingResult = await client.query(
      `SELECT id, wallet_id, category_id, type, amount::float8 AS amount,
              TO_CHAR(transaction_date, 'YYYY-MM-DD') AS transaction_date, note
       FROM transactions
       WHERE id = $1 AND user_id = $2
       FOR UPDATE`,
      [id, userId]
    );

    if (existingResult.rows.length === 0) {
      await client.query('ROLLBACK');
      return res.status(404).json({
        success: false,
        message: 'Transaksi tidak ditemukan.',
      });
    }

    const oldTrx = existingResult.rows[0];
    const nextWalletId = validation.data.wallet_id ?? oldTrx.wallet_id;
    const nextCategoryId = validation.data.category_id ?? oldTrx.category_id;
    const nextType = validation.data.type ?? oldTrx.type;
    const nextAmount = validation.data.amount ?? oldTrx.amount;
    const nextDate = validation.data.transaction_date ?? oldTrx.transaction_date;
    const nextNote = validation.data.note !== undefined ? validation.data.note : oldTrx.note;

    // Lock old wallet if wallet changed
    if (nextWalletId !== oldTrx.wallet_id) {
      await client.query(
        'SELECT id FROM wallets WHERE id = $1 AND user_id = $2 FOR UPDATE',
        [oldTrx.wallet_id, userId]
      );
    }

    const relationCheck = await verifyWalletAndCategory(
      client,
      userId,
      nextWalletId,
      nextCategoryId,
      nextType
    );
    if (relationCheck.error) {
      await client.query('ROLLBACK');
      return res.status(relationCheck.status).json({
        success: false,
        message: relationCheck.error,
      });
    }

    // Reverse old transaction effect on previous wallet
    const reverseOldDelta = -getBalanceDelta(oldTrx.type, Number(oldTrx.amount));
    await client.query(
      'UPDATE wallets SET balance = balance + $1 WHERE id = $2 AND user_id = $3',
      [reverseOldDelta, oldTrx.wallet_id, userId]
    );

    // Apply the new effect only when the wallet can cover an expense.
    const newBalanceResult = nextType === 'expense'
      ? await client.query(
          `UPDATE wallets SET balance = balance - $1
           WHERE id = $2 AND user_id = $3 AND balance >= $1`,
          [nextAmount, nextWalletId, userId]
        )
      : await client.query(
          'UPDATE wallets SET balance = balance + $1 WHERE id = $2 AND user_id = $3',
          [nextAmount, nextWalletId, userId]
        );

    if (newBalanceResult.rowCount === 0) {
      await client.query('ROLLBACK');
      return res.status(409).json({
        success: false,
        message: 'Saldo dompet tidak mencukupi untuk transaksi ini.',
        code: 'INSUFFICIENT_WALLET_BALANCE',
      });
    }

    await client.query(
      `UPDATE transactions
       SET wallet_id = $1, category_id = $2, type = $3, amount = $4, transaction_date = $5, note = $6
       WHERE id = $7 AND user_id = $8`,
      [nextWalletId, nextCategoryId, nextType, nextAmount, nextDate, nextNote, id, userId]
    );

    const updatedTransaction = await fetchTransactionById(client, id, userId);

    await client.query('COMMIT');

    return res.status(200).json({
      success: true,
      message: 'Transaksi berhasil diperbarui.',
      data: {
        transaction: updatedTransaction,
      },
    });
  } catch (err) {
    await client.query('ROLLBACK').catch(() => {});
    console.error('updateTransaction error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat memperbarui transaksi.',
    });
  } finally {
    client.release();
  }
};

/**
 * DELETE /api/transactions/:id
 * Atomically delete a transaction and restore the associated wallet balance.
 */
const deleteTransaction = async (req, res) => {
  const { id } = req.params;
  if (!isValidUuid(id)) {
    return res.status(400).json({
      success: false,
      message: 'Format ID transaksi tidak valid.',
    });
  }

  const userId = req.user.id;
  const client = await db.getClient();

  try {
    await client.query('BEGIN');

    const existingResult = await client.query(
      'SELECT id, wallet_id, type, amount::float8 AS amount FROM transactions WHERE id = $1 AND user_id = $2 FOR UPDATE',
      [id, userId]
    );

    if (existingResult.rows.length === 0) {
      await client.query('ROLLBACK');
      return res.status(404).json({
        success: false,
        message: 'Transaksi tidak ditemukan.',
      });
    }

    const trx = existingResult.rows[0];
    const reverseDelta = -getBalanceDelta(trx.type, Number(trx.amount));

    await client.query(
      'UPDATE wallets SET balance = balance + $1 WHERE id = $2 AND user_id = $3',
      [reverseDelta, trx.wallet_id, userId]
    );

    await client.query(
      'DELETE FROM transactions WHERE id = $1 AND user_id = $2',
      [id, userId]
    );

    await client.query('COMMIT');

    return res.status(200).json({
      success: true,
      message: 'Transaksi berhasil dihapus dan saldo dompet telah dipulihkan.',
    });
  } catch (err) {
    await client.query('ROLLBACK').catch(() => {});
    console.error('deleteTransaction error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat menghapus transaksi.',
    });
  } finally {
    client.release();
  }
};

module.exports = {
  getTransactions,
  getTransactionById,
  createTransaction,
  updateTransaction,
  deleteTransaction,
};
