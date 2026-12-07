CREATE TABLE IF NOT EXISTS users (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          name varchar(100),
          email varchar(100)
        );

CREATE TABLE IF NOT EXISTS items (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          name varchar(100),
          description varchar(400),
          available boolean,
          owner_id BIGINT,
          request_id BIGINT,
          CONSTRAINT fk_items_to_users FOREIGN KEY(owner_id) REFERENCES users(id),
          CONSTRAINT fk_items_to_requests FOREIGN KEY(request_id) REFERENCES requests(id)
        );

CREATE TABLE IF NOT EXISTS requests (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          description varchar(400),
          requestor_id BIGINT,
          registration_date TIMESTAMP,
          CONSTRAINT fk_requests_to_users FOREIGN KEY(requestor_id) REFERENCES users(id)
        );

CREATE TABLE IF NOT EXISTS bookings (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          start_date_time TIMESTAMP,
          end_date_time TIMESTAMP,
          item_id BIGINT,
          booker_id BIGINT,
          booking_status varchar,
          review varchar(400),
          CONSTRAINT fk_bookings_to_items FOREIGN KEY(item_id) REFERENCES items(id),
          CONSTRAINT fk_bookings_to_users FOREIGN KEY(booker_id) REFERENCES users(id)
        );