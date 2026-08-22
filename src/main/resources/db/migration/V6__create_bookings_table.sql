CREATE TABLE bookings (
      id BIGSERIAL PRIMARY KEY,

      user_id BIGINT NOT NULL,
      show_id BIGINT NOT NULL,

      ticket_count INTEGER NOT NULL,
      total_amount NUMERIC(10, 2) NOT NULL,

      status VARCHAR(20) NOT NULL,

      created_at TIMESTAMP WITH TIME ZONE NOT NULL,
      updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

      CONSTRAINT fk_bookings_show
          FOREIGN KEY (show_id)
              REFERENCES shows(id),

      CONSTRAINT chk_bookings_ticket_count
          CHECK (ticket_count > 0),

      CONSTRAINT chk_bookings_total_amount
          CHECK (total_amount >= 0),

      CONSTRAINT chk_bookings_status
          CHECK (status IN ('CONFIRMED', 'CANCELLED'))
);

CREATE INDEX idx_bookings_user_id
    ON bookings(user_id);

CREATE INDEX idx_bookings_show_id
    ON bookings(show_id);

CREATE INDEX idx_bookings_show_status
    ON bookings(show_id, status);


-- 120-200 | 150-300 => 600,700,1000, 1500

-- 30*300 => 10000 => 3,00,000

-- 20k-25k