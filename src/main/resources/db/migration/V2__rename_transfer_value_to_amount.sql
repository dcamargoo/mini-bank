ALTER TABLE transfer RENAME COLUMN value TO amount;
ALTER TABLE transfer RENAME CONSTRAINT ck_transfer_value_positive TO ck_transfer_amount_positive;