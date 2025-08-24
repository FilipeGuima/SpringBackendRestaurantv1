## NOTE!!!

The repository named 'Client' actually contains the Spring Boot backend, and the repository named 'Backend' contains the new JavaScript client. This was due to an initial setup mistake

# Programming 5

- **Name:** Filipe Kososki Guimarães
- **KdG Email:** filipe.kososkiguimaraes@student.kdg.be
- **Student ID:** 0159206-29
- **Academic Year:** 2024-2025 ( resit )
- **Group:** ACS201

## Domain Entities

* **Customer:** Represents a customer with details like name, email, and creation date.
* **Order:** Represents an order made by a customer. It is linked to multiple menu items via the `OrderMenuItem` join entity.
* **MenuItem:** Represents an item available on the restaurant's menu, such as food or drinks.
* **OrderMenuItem:** A join entity that bridges the many-to-many relationship between `Order` and `MenuItem`.

## Build and Run Instructions

**Start the Database**

Ensure you have Docker Desktop running. Navigate to the project's root directory in your terminal and run:
```bash
docker-compose up -d
```

## Run the program

```bash
./gradlew bootRun
```

## Week 2: REST API

### Fetching Orders for a Customer - OK

**Request**
```http

GET http://localhost:8080/api/customers/1/orders
Accept: application/json
The application will be available at http://localhost:8080.


Testing started at 22:41 ...
GET http://localhost:8080/api/customers/1/orders
Accept: application/json

###

HTTP/1.1 200
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 22 Aug 2025 20:41:51 GMT


Response file saved.
> 2025-08-22T224151.200.json

Response code: 200; Time: 267ms (267 ms); Content length: 349 bytes (349 B)


GET http://localhost:8080/api/customers/999/orders
Accept: application/json

###

HTTP/1.1 404
Content-Length: 0
Date: Fri, 22 Aug 2025 20:41:51 GMT


<Response body is empty>

Response code: 404; Time: 14ms (14 ms); Content length: 0 bytes (0 B)


GET http://localhost:8080/api/orders/1
Accept: application/json

###

HTTP/1.1 200
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 22 Aug 2025 20:41:51 GMT


Response file saved.
> 2025-08-22T224151-1.200.json

Response code: 200; Time: 19ms (19 ms); Content length: 171 bytes (171 B)


DELETE http://localhost:8080/api/orders/4

###

HTTP/1.1 204
Date: Fri, 22 Aug 2025 20:41:51 GMT


<Response body is empty>

Response code: 204; Time: 64ms (64 ms); Content length: 0 bytes (0 B)


DELETE http://localhost:8080/api/orders/999

###

HTTP/1.1 404
Content-Length: 0
Date: Fri, 22 Aug 2025 20:41:51 GMT


<Response body is empty>

Response code: 404; Time: 9ms (9 ms); Content length: 0 bytes (0 B)


GET http://localhost:8080/api/customers/abc/orders
Accept: application/json

###

HTTP/1.1 400
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 22 Aug 2025 20:41:51 GMT
Connection: close


Response file saved.
> 2025-08-22T224151.400.json

Response code: 400; Time: 25ms (25 ms); Content length: 6746 bytes (6,75 kB)


GET http://localhost:8080/api/customers/1/orders
Accept: text/csv

###

HTTP/1.1 406
Accept: application/json, application/*+json
Content-Length: 0
Date: Fri, 22 Aug 2025 20:41:51 GMT


<Response body is empty>

Response code: 406; Time: 16ms (16 ms); Content length: 0 bytes (0 B)
```
##  Security and Access Control

This application implements **Spring Security** to manage user authentication and authorization with two distinct roles: **USER** and **ADMIN**.

---

##  Seeded Users

The application is seeded with the following users for testing purposes.  
_All passwords are stored pre-hashed in the database._

| Username (Email)     | Password   | Role  |
|-----------------------|------------|-------|
| `admin@app.com`      | `admin123` | ADMIN |
| `john@gmail.com`     | `user123`  | USER  |
| `jane@gmail.com`     | `user123`  | USER  |
| `jasmine@gmail.com`  | `user123`  | USER  |

---

##  Role Overview and Permissions

Access to application features is determined by the user's role.

###  Unauthenticated Users 
- **Can access:** Home page, Login page, Register page  
- **Cannot access:** Any other page (`/orders`, `/customers`, etc.)  
- **Behavior:** Attempting to access a restricted page redirects to Login  
- **Hidden Information:**  
  - Navigation bar is hidden  
  - Actions like viewing/placing orders and managing customers are completely inaccessible  

---

###  Standard Users (Role: USER)
- **View Orders:** Can view only their own orders 
- **Place Orders:** Can create new orders for themselves  
  - Customer info on "Add Order" is pre-filled and cannot be changed  
- **View Order Details:** Can view details of only their own orders  
  - Backend checks ensure users cannot access others' orders via URL  
- **Cannot Access:**  
  - "All Customers" page  
  - "Add Customer" page  

---

###  Administrators (Role: ADMIN)
- **Full Order Access:** Can view, filter, and delete **all orders**  
- **Full Customer Management:** Can view, add, edit, and delete customers  
- **Place Orders for Others:** Can create new orders on behalf of any customer (dropdown on "Add Order" form)  

---

##  User and Entity Relationships

The security model is based on a **direct link** between login credentials (**User** entity) and customer information (**Customer** entity).

- **Structure:**  
  - `User` entity has a `@OneToOne` relationship with `Customer` entity  
  - Each user account is uniquely tied to one customer profile  

- **Record Ownership:**  
  - Orders are linked to the **Customer** profile, not the **User** profile  
  - This creates a clear chain of ownership  

- **Access Control:**  
  - Backend checks ensure that the logged-in user’s `User ID` matches the `Customer ID` linked to the order  
  - Prevents users from accessing another user's data  

---


# Week 6: Integration Testing

## Implemented Features
- Used Spring Profiles to create a separate testing environment that doesn't interfere with development data.
- Implemented test-specific setups using the `@BeforeEach` annotation to ensure your tests are consistent and reliable.
- Written two integration tests for the repository layer, correctly testing both cascading deletes and a uniqueness constraint.
- Written three integration tests for the service layer, covering one complex method with success and failure scenarios.

---

## Build, Run, and Test Instructions

### Start the Databases
This project uses Docker to run separate databases for development and testing. Ensure you have Docker Desktop running. Navigate to the project's root directory and run:

```bash
docker-compose up -d

```

### This will start two PostgreSQL containers:

- Development DB: On port 5432 for regular application use.

- Test DB: On port 5433 for running integration tests.

### Run the Program (Development Profile)
- To run the application for manual use and development:
```
bash
Copy
Edit


./gradlew bootRun
The application will be available at:
http://localhost:8080
```


### Run the Tests (Test Profile)
- To execute all integration tests against the clean test database:
```
bash
Copy
Edit
./gradlew test
Spring Profiles
This project uses Spring Profiles to manage different configurations for development and testing environments.
```

### development (default):

- Active when you run ./gradlew bootRun.

- Connects to the main PostgreSQL database on port 5432.

- Uses data.sql to seed it with initial data.

### test:

- Automatically activated when running tests via ./gradlew test or from an IDE.

- Connects to an isolated PostgreSQL database on port 5433.
- Disables the data.sql seeder (spring.sql.init.mode=never).

## Test Reports

You can view the latest successful test report here:  
[View Test Report on GitLab](https://gitlab.com/kdg-ti/programming-5/projects-24-25/acs201/filipe.kososkiguimaraes/Client/-/jobs/11120021068)
