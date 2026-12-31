# recordshop

This is a REST API for an online record store that sells vinyl records, CDs and music accessories.
You can browse products, register and log in, manage your profile and shopping cart, and check out.
Made as a capstone project during Learn To Code Academy.

There are two frontends for this API, in separate repos: `capstone-new-ui`, a new AI-generated frontend, and `capstone-client-recordshop`, the originally provided frontend.

# What you can do in this app
- Browse and search products by category, price range and subcategory (genre)
- Register a new account and log in — a profile row is created for you automatically
- View and update your profile (name, phone, email, address)
- Add products to your cart, change quantities and clear the cart
- Check out: your cart becomes an order and the cart is emptied
- View all orders you have placed
- Admins can create, update and delete products and categories

# How checkout works
- `POST /orders` turns the current cart into a new order. No request body is needed.
- The shipping address is taken from the user's profile.
- Shipping costs $7.99, but is free when the cart total is $100 or more.
- Each cart item becomes one order line item.
- Checking out with an empty cart gives a `400` error.

## Example response (`POST /orders`, 201 Created)
```json
{
  "orderId": 42,
  "userId": 1,
  "date": "2026-12-31T01:44:27",
  "address": "789 Oak Avenue",
  "city": "Dallas",
  "state": "TX",
  "zip": "75051",
  "shippingAmount": 0
}
```

# How to run it
You need Java 17+, Maven and MySQL.
1. Create the database by running `database/create_database_recordshop.sql` in MySQL.
   Running it again deletes the old database and creates a new one.
2. Set DB credentials via environment variables `DB_USERNAME` / `DB_PASSWORD` (defaults are in `application.properties`).
3. Run the API: `./mvnw spring-boot:run`, or open the project in IntelliJ and run `ECommerceApplication`.
4. API docs are at `http://localhost:8080/swagger-ui.html`; `capstone-insomnia-collection.yaml` in this repo has ready-made requests.
5. Frontend: open the `capstone-new-ui` or `capstone-client-recordshop` folder next to this project and start it with a local web server, for example Live Server in VS Code.
6. Run the tests with `./mvnw test`.

# Project structure
Following the layered pattern:
- package `controllers` — REST endpoints, status codes, request/response handling
- package `service` — business logic (cart quantity validation, checkout, shipping, profile updates)
- package `repository` — Spring Data JPA repositories
- package `models` — JPA entities grouped by: `product`, `cart`, `order`, `user`, `authentication`
- package `security` — login tokens (JWT) and admin-only access
- `database/` — SQL scripts
- `src/test/` — unit tests for the product, cart, order and profile services

# Future features
1. You cannot change item quantity directly in the cart yet. You can only add the same item again or clear the whole cart. Quantity `+`/`-` buttons and a remove-item button would be helpful.
2. The order API returns only the order, without its line items, so you cannot see full order details yet.
3. Add a saved/favorites section for each user.
