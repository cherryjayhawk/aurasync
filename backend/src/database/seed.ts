import bcrypt from 'bcryptjs';
import { query } from './pool';

/**
 * Database seed script for development.
 * Creates sample users (patient + clinician) for testing.
 * Run: npm run db:seed
 */
async function seed(): Promise<void> {
  console.log('[Seed] Starting database seeding...');

  try {
    const salt = await bcrypt.genSalt(12);

    // Create sample patient
    const patientHash = await bcrypt.hash('Patient123', salt);
    await query(
      `INSERT INTO users (email, password_hash, full_name, date_of_birth, role, emergency_contact_name, emergency_contact_phone)
       VALUES ($1, $2, $3, $4, $5, $6, $7)
       ON CONFLICT (email) DO NOTHING`,
      ['patient@aurasync.test', patientHash, 'Budi Santoso', '1990-05-15', 'patient', 'Siti Rahayu', '08123456789']
    );
    console.log('[Seed] Sample patient created: patient@aurasync.test / Patient123');

    // Create sample clinician
    const clinicianHash = await bcrypt.hash('Clinician123', salt);
    await query(
      `INSERT INTO users (email, password_hash, full_name, date_of_birth, role)
       VALUES ($1, $2, $3, $4, $5)
       ON CONFLICT (email) DO NOTHING`,
      ['clinician@aurasync.test', clinicianHash, 'Dr. Andi Wijaya', '1985-01-20', 'clinician']
    );
    console.log('[Seed] Sample clinician created: clinician@aurasync.test / Clinician123');

    console.log('[Seed] ✅ Seeding completed!');
  } catch (error) {
    console.error('[Seed] ❌ Seeding failed:', error);
    throw error;
  }

  process.exit(0);
}

seed();
