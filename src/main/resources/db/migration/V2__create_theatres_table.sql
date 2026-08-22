CREATE TABLE theatres (
      id BIGSERIAL PRIMARY KEY,

      name VARCHAR(255) NOT NULL,

      address VARCHAR(500) NOT NULL,

      city VARCHAR(100) NOT NULL,

      state VARCHAR(100) NOT NULL,

      country VARCHAR(100) NOT NULL,

      pincode VARCHAR(10) NOT NULL,

      created_at TIMESTAMP WITH TIME ZONE NOT NULL,

      updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);