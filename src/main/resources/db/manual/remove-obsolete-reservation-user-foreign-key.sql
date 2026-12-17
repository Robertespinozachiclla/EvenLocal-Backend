-- Keep the reference to tusuario and remove the duplicate reference to the retired usuario table.
SET @legacy_reservation_user_fk = (
    SELECT CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'treserva'
      AND COLUMN_NAME = 'id_usuario'
      AND REFERENCED_TABLE_SCHEMA = DATABASE()
      AND REFERENCED_TABLE_NAME = 'usuario'
    LIMIT 1
);

SET @drop_legacy_reservation_user_fk = IF(
    @legacy_reservation_user_fk IS NOT NULL AND EXISTS (
        SELECT 1
        FROM information_schema.KEY_COLUMN_USAGE
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'treserva'
          AND COLUMN_NAME = 'id_usuario'
          AND REFERENCED_TABLE_SCHEMA = DATABASE()
          AND REFERENCED_TABLE_NAME = 'tusuario'
          AND REFERENCED_COLUMN_NAME = 'id_usuario'
    ),
    CONCAT('ALTER TABLE `treserva` DROP FOREIGN KEY `',
        REPLACE(@legacy_reservation_user_fk, '`', '``'), '`'),
    'SELECT 1'
);

PREPARE drop_legacy_reservation_user_fk FROM @drop_legacy_reservation_user_fk;
EXECUTE drop_legacy_reservation_user_fk;
DEALLOCATE PREPARE drop_legacy_reservation_user_fk;
