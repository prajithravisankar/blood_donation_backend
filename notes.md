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


