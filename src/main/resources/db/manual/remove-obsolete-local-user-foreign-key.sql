-- Remove the stale local-user reference to the retired `usuario` table.
SET @legacy_local_user_fk = (
    SELECT CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'tlocal'
      AND COLUMN_NAME = 'id_usuario'
      AND REFERENCED_TABLE_NAME = 'usuario'
    LIMIT 1
);

SET @drop_legacy_local_user_fk = IF(
    @legacy_local_user_fk IS NULL,
    'SELECT 1',
    CONCAT(
        'ALTER TABLE `tlocal` DROP FOREIGN KEY `',
        REPLACE(@legacy_local_user_fk, '`', '``'),
        '`'
    )
);

PREPARE drop_legacy_local_user_fk FROM @drop_legacy_local_user_fk;
EXECUTE drop_legacy_local_user_fk;
DEALLOCATE PREPARE drop_legacy_local_user_fk;
