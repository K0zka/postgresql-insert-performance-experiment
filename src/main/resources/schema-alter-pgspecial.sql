ALTER TABLE employees ALTER COLUMN id TYPE uuid;

ALTER TABLE employees
    ALTER COLUMN flags TYPE bit(128) USING flags::bit(128);

ALTER TABLE employees
    ALTER COLUMN status TYPE status USING status::status;
