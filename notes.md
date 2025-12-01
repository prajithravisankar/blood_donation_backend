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





