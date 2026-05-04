import { Pool, PoolConfig } from 'pg';
import config from '../config';

/**
 * PostgreSQL connection pool.
 * Uses pg library with connection pooling for efficient database access.
 */
const poolConfig: PoolConfig = {
  host: config.database.host,
  port: config.database.port,
  database: config.database.name,
  user: config.database.user,
  password: config.database.password,
  max: 20,
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 2000,
};

const pool = new Pool(poolConfig);

// Log connection events in development
pool.on('connect', () => {
  if (config.server.nodeEnv === 'development') {
    console.log('[DB] Client connected to PostgreSQL');
  }
});

pool.on('error', (err: Error) => {
  console.error('[DB] Unexpected error on idle client:', err.message);
});

/**
 * Execute a query against the database.
 */
export const query = async (text: string, params?: unknown[]) => {
  const start = Date.now();
  const result = await pool.query(text, params);
  const duration = Date.now() - start;

  if (config.server.nodeEnv === 'development') {
    console.log(`[DB] Query executed in ${duration}ms — rows: ${result.rowCount}`);
  }

  return result;
};

/**
 * Get a client from the pool for transaction support.
 */
export const getClient = async () => {
  const client = await pool.connect();
  return client;
};

export default pool;
