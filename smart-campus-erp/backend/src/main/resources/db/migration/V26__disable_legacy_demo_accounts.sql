-- Legacy migration-seeded credentials must not be valid outside explicit dev seeding.
UPDATE users
SET enabled = FALSE, updated_at = NOW()
WHERE (username, email, password_hash) IN (
    ('admin', 'admin@campus.edu', '$2a$10$2SmaxRXjtuI5Q/HGQLV./.Pd.tbbSrFM26MLxV6QygIGFPN1XpMV6'),
    ('faculty1', 'faculty1@campus.edu', '$2a$10$xtHgAI387jMd/R22MJNgDucBwzFVxtNJV2ZK53ecR6oV5yacR2o6y'),
    ('student1', 'student1@campus.edu', '$2a$10$Vu9zvGLsQKL6DjZOtBcbS.qxFGdzvE9sJCXnpgllbOMRwSHO6Bfmu')
);
