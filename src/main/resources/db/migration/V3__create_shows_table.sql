CREATE TABLE shows (
       id BIGSERIAL PRIMARY KEY,

       movie_id BIGINT NOT NULL,
       theatre_id BIGINT NOT NULL,

       show_date DATE NOT NULL,
       start_time TIME NOT NULL,

       ticket_price NUMERIC(10, 2) NOT NULL,

       created_at TIMESTAMP WITH TIME ZONE NOT NULL,
       updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

       CONSTRAINT fk_shows_movie
           FOREIGN KEY (movie_id)
               REFERENCES movies(id),

       CONSTRAINT fk_shows_theatre
           FOREIGN KEY (theatre_id)
               REFERENCES theatres(id)
);