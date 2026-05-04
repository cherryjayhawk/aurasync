import { Router } from 'express';
import authRoutes from './auth.routes';
import phq9Routes from './phq9.routes';
import pmq9Routes from './pmq9.routes';
import dashboardRoutes from './dashboard.routes';
import remindersRoutes from './reminders.routes';
import clinicianRoutes from './clinician.routes';
import reportsRoutes from './reports.routes';

const router = Router();

// Mount all route modules under /api/v1 (AGENTS.md §5)
router.use('/auth', authRoutes);
router.use('/phq9', phq9Routes);
router.use('/pmq9', pmq9Routes);
router.use('/dashboard', dashboardRoutes);
router.use('/reminders', remindersRoutes);
router.use('/clinician', clinicianRoutes);
router.use('/reports', reportsRoutes);

export default router;
