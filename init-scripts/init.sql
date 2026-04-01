SELECT 'CREATE DATABASE fcm_identity'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_identity')
\gexec

SELECT 'CREATE DATABASE fcm_notification'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_notification')
\gexec

SELECT 'CREATE DATABASE fcm_club'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_club')
\gexec

SELECT 'CREATE DATABASE fcm_event'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_event')
\gexec

SELECT 'CREATE DATABASE fcm_post'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_post')
\gexec

SELECT 'CREATE DATABASE fcm_application'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_application')
\gexec

SELECT 'CREATE DATABASE fcm_conversation'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'fcm_conversation')
\gexec
