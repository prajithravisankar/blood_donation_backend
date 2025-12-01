domain packages structure:
```text
src/main/java/com/prajith/blooddonation
├── donor/
│    ├── DonorEntity.java
│    ├── DonorRepository.java
│    ├── DonorService.java
│    └── DonorController.java
│
├── hospital/
│    ├── HospitalEntity.java
│    ├── HospitalRepository.java
│    ├── HospitalService.java
│    └── HospitalController.java
│
├── request/
│    ├── BloodRequestEntity.java
│    ├── BloodRequestRepository.java
│    ├── RequestStatus.java
│    ├── BloodRequestService.java
│    └── BloodRequestController.java
│
├── matching/
│    ├── MatchingService.java
│    └── MatchingController.java
│
├── notification/
│    ├── NotificationService.java
│    └── NotificationController.java
│
├── appointment/
│    ├── AppointmentEntity.java
│    ├── AppointmentRepository.java
│    ├── AppointmentService.java
│    └── AppointmentController.java
│
├── config/
│    └── AppConfig.java
│
└── BloodDonationApplication.java

```

---
# setting up the database: 

### 1. Pull a recent Postgres image (do this once)
docker pull postgres:16

### 2. Create a named volume so your data survives container restarts
docker volume create blood_donation_pgdata

### 3. Run the Postgres container
docker run -d \
--name blood-donation-postgres \
-e POSTGRES_DB=blood_donation \
-e POSTGRES_USER=blood_user \
-e POSTGRES_PASSWORD=blood_password \
-p 5432:5432 \
-v blood_donation_pgdata:/var/lib/postgresql/data \
postgres:16

POSTGRES_DB=blood_donation → DB name we’ll connect to
POSTGRES_USER=blood_user → username
POSTGRES_PASSWORD=blood_password → password
-p 5432:5432 → expose DB on localhost:5432
blood_donation_pgdata volume → keeps data even if container stops

---

# vertical slice 1: Donor Registration + Listing


## Layer 1: Domain + DB mapping
- I want to make our application know what a Donor is and be able to store Donors in the database.
- right now springboot and hibernate are running, and they are connected to our Postgres database in docker.
- When we create a Donor entity, and annotate with JPA (JPA means Java Persistence API, which is a standard for mapping Java objects to database tables), Hibernate will automatically create the corresponding table in the database for us.)
- In [application.properties](src/main/resources/application.properties), we have `spring.jpa.hibernate.ddl-auto=update`, which tells Hibernate to automatically update the database schema based on our entity classes.
  - Hibernate will look at DonorEntity and auto-create or auto-update the donors table in the DB.
- Refer [DonorEntity.java](src/main/java/com/prajith/blooddonation/donor/DonorEntity.java) to understand how Entinty and Database creation are related using annotations.
- Now when we do `./gradlew bootRun`, Hibernate will create the donors table in the Postgres DB if it doesn't already exist.
  - ![img.png](img.png)

## Layer 2 – Repository (data access to donors table)
- refer [DonorRepository](src/main/java/com/prajith/blooddonation/donor/DonorRepository.java)
- DonorEntity = What the data looks like (columns & structure), and DonorRepository = How we talk to the database about donors.
  - The repository is an interface that hides raw SQL.
- Spring Data JPA generates the implementation for us at runtime.
- `extends JpaRepository<DonorEntity, Long>` gives us built in methods like save(), findById(), findAll(), deleteById() etc.
- Now when we do `./gradlew bootRun`,  we can see ` 1 JPA repository interface.` in the console logs, meaning Spring Data JPA has created the implementation for DonorRepository.
- Spring Data parses the method names like this: 
  - `List<DonorEntity> findByBloodType(String bloodType);` → generates SQL like `SELECT * FROM donors WHERE blood_type = ?`
  - `List<DonorEntity> findByCityAndBloodType(String city, String bloodType);` → generates SQL like `SELECT * FROM donors WHERE city = ? AND blood_type = ?`
- If needed, you can still write custom queries with @Query: 
  - ```java
    @Query("SELECT d FROM DonorEntity d WHERE d.lastDonationDate < :date")
    List<DonorEntity> findInactiveDonors(@Param("date") LocalDate date);
    ```
    
## Layer 3 - Service (business logic for donors)
- refer [DonorService.java](src/main/java/com/prajith/blooddonation/donor/DonorService.java)
- here we take care of this: Given a request to register/list donors, what should actually happen according to our rules?
- This service layer sits between the controller (which handles HTTP requests) and the repository (which talks to the DB).
- Contains business logic, not HTTP stuff and not SQL stuff
- Controller parses JSON → turns it into some Java object (DTO or DonorEntity)
- Service: 
  - validates / enforces rules (e.g., required fields, maybe uniqueness)
  - calls DonorRepository to save/query data
- Repository talks to PostgreSQL
- Service returns the result back to Controller
- Controller returns JSON to the client (Postman/frontend)
- Service does not know how DB works; it just trusts the repository.
- Repository does not know about HTTP; it just trusts the service.
- This separation keeps our code clean and maintainable.
- Lombok generates a constructor like: 
  - ```java
    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }
    ```
- Spring Boot automatically injects the DonorRepository instance when it creates DonorService. Dependency Injection (DI) is a design pattern that allows a class to receive its dependencies from an external source rather than creating them itself. This promotes loose coupling and easier testing.

## Layer 4 - Controller + DTOs
- refer [DonorCreateRequest](src/main/java/com/prajith/blooddonation/donor/dto/DonorCreateRequest.java) to understand dto. 
- how HTTP requests from clients turn into service calls
- DTO - shapes of the JSON we accept/return
  - We don’t expose our entity directly to the outside world
- Postman / client → HTTP request → DonorController → DonorService → DonorRepository → PostgreSQL
- DTO: 
  - DonorCreateRequest = what the JSON request to create a donor looks like
    - @Data (Lombok) → generates getters/setters/toString/etc.
    - Validation annotations (@NotBlank, @Email) integrate with Spring, later when we use @Valid in the controller, Spring will reject bad requests automatically with 400 Bad Request. 
    - This class doesn’t know about the database — it’s “what JSON looks like”.
  - DonorResponse = what the JSON response for a donor looks like
    - We use immutable DTO here (@Value) so response objects can’t be mutated accidentally.
    - @Builder is convenient when converting from DonorEntity to DonorResponse.
- DonorController (HTTP API)
  - @RestController → Spring knows this class handles HTTP requests and returns JSON responses.
  - @RequestMapping("/api/donors") → all endpoints in this controller start with /api/donors
  - @PostMapping → handles POST requests to /api/donors
  - @GetMapping → handles GET requests to /api/donors
  - @RequestBody → Spring converts incoming JSON to DonorCreateRequest object
  - @Valid → triggers validation based on annotations in DonorCreateRequest

## Layer 5: Testing the API with Postman
- Because you added Spring Security, Spring protects all endpoints by default. It does this by requiring authentication for every request.
- Internally spring security adds a filter that intercepts all incoming requests and checks for valid authentication credentials by default.
- We create a temporary file in config [SecurityConfig](src/main/java/com/prajith/blooddonation/config/SecurityConfig.java)
  - This file disables security for now so we can focus on building the API without worrying about authentication.
- results: 
  - POST /api/donors
    - ![img_1.png](img_1.png)
    - Postman sent JSON → DonorCreateRequest
    - Validation ran (@Valid + @NotBlank, @Email)
      - if something missing → Spring would return 400.
      - ![img_2.png](img_2.png)
    - Controller converted DTO → DonorEntity.
    - donorService.registerDonor():
      - normalized bloodType/city
      - called donorRepository.save(entity).
    - Hibernate generated SQL like:
      - `insert into donors (name, blood_type, email, phone, city) values (...);`
    - Postgres stored row; returned generated id
    - Controller converted DonorEntity → DonorResponse and returned 201.
- GET /api/donors
  - ![img_3.png](img_3.png)
  - Controller calls donorService.getDonors(null, null)
  - Service calls donorRepository.findAll()
  - Hibernate runs SELECT * FROM donors;
  - Controller maps List<DonorEntity> → List<DonorResponse>
- GET /api/donors with filters
  - During testing, learned that blood types with + must be URL-encoded as %2B in query parameters (e.g., O%2B). Otherwise Spring decodes + as a space, so the filter query doesn’t match DB values.
  - ![img_5.png](img_5.png)
  - ![img_6.png](img_6.png)
- Verifying in Postgres
  - we can connect to the Postgres container and run SQL queries directly to verify data.
  - ```bash
    docker exec -it blood-donation-postgres psql -U blood_user -d blood_donation
    ```
  - Then run SQL commands like:
    - `SELECT * FROM donors;`
    - `DELETE FROM donors WHERE id = 1;`
  - ![img_4.png](img_4.png)