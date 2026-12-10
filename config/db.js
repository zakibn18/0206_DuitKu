const { Pool } = require('pg');
require('dotenv').config();

const isSslEnabled = process.env.DB_SSL === 'true';

const poolConfig = process.env.DATABASE_URL
  ? {
      connectionString: process.env.DATABASE_URL,
      ssl: isSslEnabled ? { rejectUnauthorized: false } : false,
    }
  : {
      host: process.env.DB_HOST || 'localhost',
      port: Number(process.env.DB_PORT) || 5432,
      database: process.env.DB_NAME || 'duitku_db',
      user: process.env.DB_USER || 'postgres',
      password: process.env.DB_PASSWORD || '',
      ssl: isSslEnabled ? { rejectUnauthorized: false } : false,
    };

const pool = new Pool({
  ...poolConfig,
  max: 10,
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 5000,
});

pool.on('error', (err) => {
  console.error('Unexpected PostgreSQL pool error:', err);
});

/**
 * Execute a parameterized SQL query using the shared pool.
 * @param {string} text - SQL query string
 * @param {Array} [params] - Query parameters
 */
const query = (text, params) => pool.query(text, params);

/**
 * Acquire a client from the pool for atomic multi-statement transactions.
 * Caller is responsible for calling client.release().
 */
const getClient = () => pool.connect();

/**
 * Verify database connectivity on server startup.
 */
const testConnection = async () => {
  const client = await pool.connect();
  try {
    await client.query('SELECT 1');
  } finally {
    client.release();
  }
};

module.exports = {
  pool,
  query,
  getClient,
  testConnection,
};
