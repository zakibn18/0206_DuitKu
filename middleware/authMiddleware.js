const jwt = require('jsonwebtoken');
const db = require('../config/db');

/**
 * Middleware to verify JWT Access Token from Authorization Bearer header.
 * Attaches authenticated user info ({ id, name, email, role }) to req.user.
 */
const verifyToken = async (req, res, next) => {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return res.status(401).json({
        success: false,
        message: 'Token tidak ditemukan atau format header tidak valid.',
      });
    }

    const token = authHeader.split(' ')[1];
    if (!token) {
      return res.status(401).json({
        success: false,
        message: 'Token tidak ditemukan.',
      });
    }

    const decoded = jwt.verify(token, process.env.JWT_ACCESS_SECRET);

    const result = await db.query(
      'SELECT id, name, email, role, is_active FROM users WHERE id = $1',
      [decoded.id]
    );

    if (result.rows.length === 0) {
      return res.status(401).json({
        success: false,
        message: 'Pengguna tidak ditemukan.',
      });
    }

    const user = result.rows[0];
    if (!user.is_active) {
      return res.status(403).json({
        success: false,
        message: 'Akun Anda telah dinonaktifkan. Hubungi administrator.',
      });
    }

    req.user = {
      id: user.id,
      name: user.name,
      email: user.email,
      role: user.role,
    };

    return next();
  } catch (err) {
    if (err.name === 'TokenExpiredError' || err.name === 'JsonWebTokenError') {
      return res.status(401).json({
        success: false,
        message: 'Access token tidak valid atau telah kedaluwarsa.',
      });
    }

    console.error('verifyToken error:', err);
    return res.status(500).json({
      success: false,
      message: 'Terjadi kesalahan pada server saat memverifikasi token.',
    });
  }
};

/**
 * Middleware to restrict access to Admin users (role === 'admin').
 * Must be placed after verifyToken.
 */
const isAdmin = (req, res, next) => {
  if (!req.user || req.user.role !== 'admin') {
    return res.status(403).json({
      success: false,
      message: 'Akses ditolak. Endpoint ini hanya untuk administrator.',
    });
  }

  return next();
};

module.exports = {
  verifyToken,
  isAdmin,
};
