-- Theatre
ALTER TABLE theatres
    ADD CONSTRAINT uq_theatres_name_address_city
        UNIQUE (name, address, city);


-- Movie
-- No unique constraint on title:
-- Different movies can have the same title.


-- Show
ALTER TABLE shows
    ADD CONSTRAINT uq_shows_theatre_date_time
        UNIQUE (theatre_id, show_date, start_time);

ALTER TABLE shows
    ADD CONSTRAINT chk_shows_ticket_price
        CHECK (ticket_price >= 0);


-- Show indexes
CREATE INDEX idx_shows_movie_id
    ON shows(movie_id);

CREATE INDEX idx_shows_theatre_date
    ON shows(theatre_id, show_date);

CREATE INDEX idx_shows_show_date
    ON shows(show_date);