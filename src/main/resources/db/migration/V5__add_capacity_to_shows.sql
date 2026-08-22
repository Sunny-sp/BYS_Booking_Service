ALTER TABLE shows
    ADD COLUMN capacity INTEGER NOT NULL DEFAULT 0;

ALTER TABLE shows
    ADD CONSTRAINT chk_shows_capacity
        CHECK (capacity > 0);

ALTER TABLE shows
    ALTER COLUMN capacity DROP DEFAULT;