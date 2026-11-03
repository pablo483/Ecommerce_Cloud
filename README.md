# Ecommerce Cloud — Multi-Vendor E-Commerce Backend API

A multi-role RESTful backend API built with **Java 17** and **Spring Boot 3.4** for managing vendors, products, categories, cloud media uploads, caching, and automated low-stock email alerts.

## Key Features

- **Role-Based Access Control (RBAC):** Supports `ADMIN`, `VENDOR`, and `USER` roles secured via **Spring Security** and stateless **JWT** authentication.
- **Vendor Product Management:** Vendors create, update, and delete products with multi-image uploads stored on **Cloudinary**.
- **Admin Moderation Workflow:** Admins review pending vendor products and approve or reject listings (`/admin/{productId}/approve`, `/admin/{productId}/reject`).
- **Search, Filtering & Pagination:** Paginated product browsing with category, price range (`minPrice`/`maxPrice`), stock status, and keyword search.
- **Redis Caching:** Integrated with **Redis** (`Spring Data Redis`) to reduce database load on frequent reads.
- **Automated Low-Stock Alerts:** Daily `@Scheduled` cron job (`LowStockScheduler` at 09:00 AM) detects approved products with stock `< 10` and emails the respective vendor via **Spring Mail (SMTP)**.

## Tech Stack

- **Language & Framework:** Java 17, Spring Boot 3.4.12
- **Security:** Spring Security, JJWT (`0.12.5`), BCrypt
- **Database & Caching:** MongoDB (`Spring Data MongoDB`), Redis (`Spring Data Redis`)
- **Cloud Storage & Email:** Cloudinary SDK, Spring Boot Starter Mail (Gmail SMTP)
- **Build Tool:** Maven (`mvnw` wrapper included), Lombok

## API Endpoints Overview

### Public & Authentication (`/public`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/public/signup` | Public | Register customer account |
| `POST` | `/public/vendor` | Public | Register vendor account |
| `POST` | `/public/admin` | Public | Register admin account |
| `POST` | `/public/login` | Public | Authenticate & receive JWT |
| `PUT` | `/public` | Authenticated | Update current user profile |
| `GET` | `/public` | `ADMIN` | List all registered users |
| `DELETE` | `/public/{username}` | `ADMIN` | Delete user by username |

### Products (`/vendor/product`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/vendor/product` | `VENDOR` | Create product (`multipart/form-data`: `data` JSON + `images` files) |
| `POST` | `/vendor/product/{productId}` | `VENDOR` | Update product details |
| `DELETE` | `/vendor/product/{productId}` | `VENDOR` | Delete vendor's own product |
| `GET` | `/vendor/product/product` | `VENDOR` | List authenticated vendor's products (paginated) |
| `GET` | `/vendor/product` | Authenticated | List approved products (`page`, `size`, `category`, `minPrice`, `maxPrice`, `inStock`) |
| `GET` | `/vendor/product/search` | Authenticated | Keyword search (`keyWord`, `page`, `size`) |
| `GET` | `/vendor/product/details/{productId}` | Authenticated | Fetch single product details |

### Admin Moderation (`/admin`) & Categories (`/category`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/admin/all` | `ADMIN` | View all pending products awaiting review |
| `POST` | `/admin/{productId}/approve` | `ADMIN` | Approve a pending vendor product |
| `POST` | `/admin/{productId}/reject` | `ADMIN` | Reject a pending vendor product |
| `POST` | `/category` | `ADMIN` | Create product category |
| `GET` | `/category` | `ADMIN` | List all categories |
| `DELETE` | `/category/{category}` | `ADMIN` | Delete category |

## Getting Started Locally

### Prerequisites
- **Java 17+**
- **MongoDB** (local on `localhost:27017` or MongoDB Atlas)
- **Redis** (local or Redis Cloud)
- **Cloudinary** account (for product image uploads)
- **SMTP credentials** (e.g., Gmail App Password for low-stock alert emails)

### Setup & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/pablo483/Ecommerce_Cloud.git
   cd Ecommerce_Cloud
   ```

2. **Configure application properties**
   Copy the example configuration file and populate your local/cloud credentials:
   ```bash
   cp src/main/resources/application-example.properties src/main/resources/application.properties
   ```
   Fill in your MongoDB host/URI, Redis host/password, Cloudinary keys (`cloudinary.cloud-name`, `cloudinary.api-key`, `cloudinary.api-secret`), and SMTP mail credentials.

3. **Run the server**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

## Author

**Sudarshan GC** — [GitHub](https://github.com/pablo483) • [sudarshangc580@gmail.com](mailto:sudarshangc580@gmail.com)
