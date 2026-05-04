import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import morgan from 'morgan';
import rateLimit from 'express-rate-limit';
import config from './config';
import routes from './routes';
import { errorHandler, notFoundHandler } from './middleware/errorHandler';

const app = express();

// ─── Security Middleware ───
// Helmet: sets various HTTP headers for security (AGENTS.md §8.2)
app.use(helmet());

// CORS configuration
app.use(cors({ origin: config.cors.origin, credentials: true }));

// Rate limiting (AGENTS.md §8)
const limiter = rateLimit({
  windowMs: config.rateLimit.windowMs,
  max: config.rateLimit.max,
  message: {
    success: false,
    error: { code: 'RATE_LIMIT', message: 'Terlalu banyak permintaan. Silakan coba lagi nanti.' },
    timestamp: new Date().toISOString(),
  },
});
app.use(limiter);

// ─── Body Parsing ───
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// ─── Logging ───
if (config.server.nodeEnv === 'development') {
  app.use(morgan('dev'));
} else {
  app.use(morgan('combined'));
}

// ─── Trust proxy (for rate limiting behind reverse proxy) ───
app.set('trust proxy', 1);

// ─── Health Check ───
app.get('/health', (_req, res) => {
  res.json({
    success: true,
    message: 'AuraSync API is running',
    data: {
      version: '1.0.0',
      environment: config.server.nodeEnv,
      uptime: process.uptime(),
    },
    timestamp: new Date().toISOString(),
  });
});

// ─── API Routes (AGENTS.md §5) ───
app.use('/api/v1', routes);

// ─── Error Handling ───
app.use(notFoundHandler);
app.use(errorHandler);

// ─── Start Server ───
const PORT = config.server.port;
app.listen(PORT, () => {
  console.log('═══════════════════════════════════════════');
  console.log(`  🧠 AuraSync API Server`);
  console.log(`  📡 Running on http://localhost:${PORT}`);
  console.log(`  🌍 Environment: ${config.server.nodeEnv}`);
  console.log(`  ❤️  Health: http://localhost:${PORT}/health`);
  console.log('═══════════════════════════════════════════');
});

export default app;
