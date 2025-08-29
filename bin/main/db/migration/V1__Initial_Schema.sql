CREATE TYPE user_role AS ENUM ('BUYER', 'SUPPLIER', 'ADMIN');
CREATE TYPE order_status AS ENUM ('PENDING', 'APPROVED', 'FULFILLED', 'CANCELLED');


CREATE TABLE users (
                       id SERIAL PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL, 
                       email VARCHAR(100) UNIQUE NOT NULL,
                       role user_role NOT NULL
);


CREATE TABLE products (
                          id SERIAL PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          description TEXT,
                          supplier_id INTEGER NOT NULL,
                          CONSTRAINT fk_supplier
                              FOREIGN KEY(supplier_id)
                                  REFERENCES users(id)
);


CREATE TABLE inventory (
                           id SERIAL PRIMARY KEY,
                           product_id INTEGER UNIQUE NOT NULL, 
                           quantity INTEGER NOT NULL CHECK (quantity >= 0),
                           CONSTRAINT fk_product_inventory
                               FOREIGN KEY(product_id)
                                   REFERENCES products(id)
                                   ON DELETE CASCADE
);


CREATE TABLE orders (
                        id SERIAL PRIMARY KEY,
                        buyer_id INTEGER NOT NULL,
                        status order_status NOT NULL DEFAULT 'PENDING',
                        total_price DECIMAL(10, 2) NOT NULL,
                        created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                        updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                        CONSTRAINT fk_buyer
                            FOREIGN KEY(buyer_id)
                                REFERENCES users(id)
);


CREATE TABLE order_items (
                             id SERIAL PRIMARY KEY,
                             order_id INTEGER NOT NULL,
                             product_id INTEGER NOT NULL,
                             quantity_ordered INTEGER NOT NULL CHECK (quantity_ordered > 0),
                             price_per_unit DECIMAL(10, 2) NOT NULL,
                             CONSTRAINT fk_order
                                 FOREIGN KEY(order_id)
                                     REFERENCES orders(id),
                             CONSTRAINT fk_product_order_item
                                 FOREIGN KEY(product_id)
                                     REFERENCES products(id)
);


CREATE TABLE order_status_history (
                                      id SERIAL PRIMARY KEY,
                                      order_id INTEGER NOT NULL,
                                      status order_status NOT NULL,
                                      "timestamp" TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                      CONSTRAINT fk_order_history
                                          FOREIGN KEY(order_id)
                                              REFERENCES orders(id)
);


CREATE INDEX ON products (supplier_id);
CREATE INDEX ON orders (buyer_id);
CREATE INDEX ON order_items (order_id);
CREATE INDEX ON order_items (product_id);