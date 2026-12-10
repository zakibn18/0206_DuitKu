const db = require('../config/db');
const { isValidUuid } = require('../utils/validators');

const ALLOWED_WALLET_TYPES = ['Tunai', 'Bank', 'E-Wallet', 'Lainnya'];

/**
 * Validate wallet input fields for create or update.
 * @returns {{ error?: string, data?: { name: string, type: string, balance: number } }}
 */
const validateWalletPayload = ({ name, type, balance }, isUpdate = false) => {
  if (!isUpdate || name !== undefined) {
    if (!name || typeof name !== 'string' || name.trim().length === 0) {
      return { error: 'Nama dompet wajib diisi.' };
    }
    if (name.trim().length > 50) {
      return { error: 'Nama dompet maksimal 50 karakter.' };
    }
  }

  if (!isUpdate || type !== undefined) {
    if (!type || !ALLOWED_WALLET_TYPES.includes(type)) {
      return {
        error: `Tipe dompet tidak valid. Pilihan: ${ALLOWED_WALLET_TYPES.join(', ')}.`,
      };
    }
  }

  let parsedBalance;
  if (balance !== undefined && balance !== null && balance !== '') {
    parsedBalance = Number(balance);
    if (!Number.isFinite(parsedBalance) || parsedBalance < 0) {
      return { error: 'Saldo dompet harus berupa angka lebih dari atau sama dengan 0.' };
    }
  } else if (!isUpdate) {
    parsedBalance = 0;
  }

  return {
    data: {
      name: name !== undefined ? name.trim() : undefined,
      type,
      balance: parsedBalance,
    },
  };
};

/**
 * GET /api/wallets
 * List all wallets owned by the authenticated user, with optional ?search= filter.
 */
const getWallets = async (req, res) => {
  try {
    const userId = req.user.id;
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';

    const params = [userId];
    let queryText = `
      SELECT id, user_id, name, type, balance::float8 AS balance, created_at, updated_at
      FROM wallets
      WHERE user_id = $1
    `;

    if (search.length > 0) {
      params.push(`%${search}%`);
      queryText += ` AND name ILIKE $${params.length}`;
    }

    queryText += ' ORDER BY created_at ASC';

    const result = await db.query(queryText, params);
    const totalBalance = result.rows.reduce((sum, wallet) => sum + Number(wallet.balance), 0);

    return res.status(200).json({
      success: true,
      data: {
        wallets: result.rows,
        total_balance: totalBalance,
      },
    });
  } catch (err) {
    console.error('getWallets error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil data dompet.',
    });
  }
};

/**
 * GET /api/wallets/:id
 * Get a single wallet owned by the authenticated user.
 */
const getWalletById = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID dompet tidak valid.',
      });
    }

    const result = await db.query(
      `SELECT id, user_id, name, type, balance::float8 AS balance, created_at, updated_at
       FROM wallets
       WHERE id = $1 AND user_id = $2`,
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: 'Dompet tidak ditemukan.',
      });
    }

    return res.status(200).json({
      success: true,
      data: {
        wallet: result.rows[0],
      },
    });
  } catch (err) {
    console.error('getWalletById error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat mengambil detail dompet.',
    });
  }
};

/**
 * POST /api/wallets
 * Create a new wallet for the authenticated user.
 */
const createWallet = async (req, res) => {
  try {
    const validation = validateWalletPayload(req.body, false);
    if (validation.error) {
      return res.status(400).json({
        success: false,
        message: validation.error,
      });
    }

    const { name, type, balance } = validation.data;

    const result = await db.query(
      `INSERT INTO wallets (user_id, name, type, balance)
       VALUES ($1, $2, $3, $4)
       RETURNING id, user_id, name, type, balance::float8 AS balance, created_at, updated_at`,
      [req.user.id, name, type, balance]
    );

    return res.status(201).json({
      success: true,
      message: 'Dompet berhasil ditambahkan.',
      data: {
        wallet: result.rows[0],
      },
    });
  } catch (err) {
    console.error('createWallet error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat menambahkan dompet.',
    });
  }
};

/**
 * PUT /api/wallets/:id
 * Update an existing wallet owned by the authenticated user.
 */
const updateWallet = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID dompet tidak valid.',
      });
    }

    const existing = await db.query(
      'SELECT id, name, type, balance::float8 AS balance FROM wallets WHERE id = $1 AND user_id = $2',
      [id, req.user.id]
    );

    if (existing.rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: 'Dompet tidak ditemukan.',
      });
    }

    const validation = validateWalletPayload(req.body, true);
    if (validation.error) {
      return res.status(400).json({
        success: false,
        message: validation.error,
      });
    }

    const current = existing.rows[0];
    const nextName = validation.data.name ?? current.name;
    const nextType = validation.data.type ?? current.type;
    const nextBalance = validation.data.balance ?? current.balance;

    const result = await db.query(
      `UPDATE wallets
       SET name = $1, type = $2, balance = $3
       WHERE id = $4 AND user_id = $5
       RETURNING id, user_id, name, type, balance::float8 AS balance, created_at, updated_at`,
      [nextName, nextType, nextBalance, id, req.user.id]
    );

    return res.status(200).json({
      success: true,
      message: 'Dompet berhasil diperbarui.',
      data: {
        wallet: result.rows[0],
      },
    });
  } catch (err) {
    console.error('updateWallet error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat memperbarui dompet.',
    });
  }
};

/**
 * DELETE /api/wallets/:id
 * Delete a wallet owned by the authenticated user.
 */
const deleteWallet = async (req, res) => {
  try {
    const { id } = req.params;
    if (!isValidUuid(id)) {
      return res.status(400).json({
        success: false,
        message: 'Format ID dompet tidak valid.',
      });
    }

    const result = await db.query(
      'DELETE FROM wallets WHERE id = $1 AND user_id = $2 RETURNING id',
      [id, req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: 'Dompet tidak ditemukan.',
      });
    }

    return res.status(200).json({
      success: true,
      message: 'Dompet berhasil dihapus.',
    });
  } catch (err) {
    if (err.code === '23503') {
      return res.status(409).json({
        success: false,
        message: 'Dompet tidak dapat dihapus karena masih memiliki transaksi terkait.',
      });
    }

    console.error('deleteWallet error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat menghapus dompet.',
    });
  }
};

module.exports = {
  getWallets,
  getWalletById,
  createWallet,
  updateWallet,
  deleteWallet,
};
