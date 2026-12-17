-- PetCare database schema (MySQL 8).
-- Generated from the JPA entities in api/src/main/java/com/example/petcareweb/model
-- with Hibernate's schema export, so table and column names match what the
-- Spring Boot API and the JavaFX desktop app expect.

CREATE DATABASE IF NOT EXISTS pet_care CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pet_care;

create table Comment (
        author_id integer,
        company_id integer,
        edited bit not null,
        id integer not null auto_increment,
        parent_id integer,
        dateCreated datetime(6),
        text varchar(255),
        primary key (id)
    ) engine=InnoDB;

    create table Incident (
        id integer not null auto_increment,
        reservation_id integer,
        regDate datetime(6),
        incidentMessage varchar(255),
        primary key (id)
    ) engine=InnoDB;

    create table Message (
        active bit,
        edited bit not null,
        id integer not null auto_increment,
        rating integer,
        reservation_id integer,
        sender_id integer,
        targetUser_id integer,
        dateCreated datetime(6),
        readAt datetime(6),
        DTYPE varchar(31) not null,
        messageBody varchar(255),
        primary key (id),
        check ((DTYPE in ('Message','Review'))),
        check (DTYPE <> 'Review' or (active is not null and rating is not null))
    ) engine=InnoDB;

    create table Pet (
        id integer not null auto_increment,
        owner_id integer,
        name varchar(255),
        size enum ('LARGE','MEDIUM','SMALL'),
        species enum ('BIRD','CAT','DOG','RODENT'),
        primary key (id)
    ) engine=InnoDB;

    create table Reservation (
        caregiver_id integer,
        client_id integer,
        distanceKm float(53),
        fed bit not null,
        id integer not null auto_increment,
        pet_id integer,
        service_id integer,
        actualEnd datetime(6),
        actualStart datetime(6),
        endTime datetime(6),
        startTime datetime(6),
        performedActions varchar(255),
        status enum ('CANCELLED','COMPLETED','CONFIRMED','CREATED','IN_PROGRESS'),
        primary key (id)
    ) engine=InnoDB;

    create table Reservation_photos (
        Reservation_id integer not null,
        photos LONGTEXT
    ) engine=InnoDB;

    create table Service (
        active bit not null,
        company_id integer,
        durationMinutes integer not null,
        id integer not null auto_increment,
        price float(53) not null,
        temporarilyUnavailable bit not null,
        description varchar(255),
        title varchar(255),
        maxPetSize enum ('LARGE','MEDIUM','SMALL'),
        serviceLocation enum ('AT_CLIENT','AT_PROVIDER'),
        serviceType enum ('GROOMING','PET_SITTING','VETERINARY','WALKING'),
        primary key (id)
    ) engine=InnoDB;

    create table Service_allowedSpecies (
        Service_id integer not null,
        allowedSpecies enum ('BIRD','CAT','DOG','RODENT')
    ) engine=InnoDB;

    create table Service_User (
        Service_id integer not null,
        assignedCaregivers_id integer not null
    ) engine=InnoDB;

    create table UnavailablePeriod (
        employee_id integer,
        id integer not null auto_increment,
        service_id integer,
        dateFrom datetime(6),
        dateTo datetime(6),
        type enum ('SERVICE_NOT_PROVIDED','VACATION'),
        primary key (id)
    ) engine=InnoDB;

    create table User (
        blocked bit not null,
        company_id integer,
        id integer not null auto_increment,
        isAdmin bit not null,
        DTYPE varchar(31) not null,
        city varchar(255),
        name varchar(255),
        password varchar(255),
        surname varchar(255),
        username varchar(255),
        primary key (id),
        check ((DTYPE in ('User','Client','Company','Employee')))
    ) engine=InnoDB;

    create table WorkBreak (
        breakEnd time(0),
        breakStart time(0),
        id integer not null auto_increment,
        workSchedule_id integer,
        primary key (id)
    ) engine=InnoDB;

    create table WorkSchedule (
        employee_id integer,
        endTime time(0),
        id integer not null auto_increment,
        maxPets integer not null,
        startTime time(0),
        dayOfWeek enum ('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY'),
        primary key (id)
    ) engine=InnoDB;

    alter table User 
       add constraint UKjreodf78a7pl5qidfh43axdfb unique (username);

    alter table Comment 
       add constraint FKmve6jmvinowvmroe9om9bake1 
       foreign key (author_id) 
       references User (id);

    alter table Comment 
       add constraint FK3wyy8s7to647dc1o7355fwrt1 
       foreign key (company_id) 
       references User (id);

    alter table Comment 
       add constraint FK6kduoq1qgemmbt8ls3x37di8n 
       foreign key (parent_id) 
       references Comment (id);

    alter table Incident 
       add constraint FKrx4kn4jjvmdclr6qonhalw7pm 
       foreign key (reservation_id) 
       references Reservation (id);

    alter table Message 
       add constraint FKigtk1fyrb6785ktu62yhhqf1c 
       foreign key (reservation_id) 
       references Reservation (id);

    alter table Message 
       add constraint FKcrnfc5k5lxdfurq3b97o52dnv 
       foreign key (sender_id) 
       references User (id);

    alter table Message 
       add constraint FK2w9unpx5k5qlh7hnk5mmwv6ul 
       foreign key (targetUser_id) 
       references User (id);

    alter table Pet 
       add constraint FKfk4syeo66thh4jp13i8dlhp0k 
       foreign key (owner_id) 
       references User (id);

    alter table Reservation 
       add constraint FKfa8j590plvnlt810gnk6agtvd 
       foreign key (caregiver_id) 
       references User (id);

    alter table Reservation 
       add constraint FKem79yg16xvg4n1enxkkpu5ttk 
       foreign key (client_id) 
       references User (id);

    alter table Reservation 
       add constraint FK8yd69qakyljtnpemob34b2o47 
       foreign key (pet_id) 
       references Pet (id);

    alter table Reservation 
       add constraint FKi9kf3t6nufufjut0qyhylk7qh 
       foreign key (service_id) 
       references Service (id);

    alter table Reservation_photos 
       add constraint FK20ct9lut7yntawb81n12vmw1s 
       foreign key (Reservation_id) 
       references Reservation (id);

    alter table Service 
       add constraint FKkn1px2tqm6mfxxo4kys6l0a2y 
       foreign key (company_id) 
       references User (id);

    alter table Service_allowedSpecies 
       add constraint FKnaunx9ulwurdquysa1m3cdnlg 
       foreign key (Service_id) 
       references Service (id);

    alter table Service_User 
       add constraint FKb5ug9ijytm9ikidkf8q5gsaba 
       foreign key (assignedCaregivers_id) 
       references User (id);

    alter table Service_User 
       add constraint FK2mtu04c5f3gexyhfumynaeg2w 
       foreign key (Service_id) 
       references Service (id);

    alter table UnavailablePeriod 
       add constraint FKhrv6wae19hi2xd5k6tur6pnw9 
       foreign key (employee_id) 
       references User (id);

    alter table UnavailablePeriod 
       add constraint FKsqvwxjxuvs2ywaxv62qwadgnf 
       foreign key (service_id) 
       references Service (id);

    alter table User 
       add constraint FKnrqf7961e9atko1stl6mwkdgw 
       foreign key (company_id) 
       references User (id);

    alter table WorkBreak 
       add constraint FK127nf055tjqagis2m6rutlemr 
       foreign key (workSchedule_id) 
       references WorkSchedule (id);

    alter table WorkSchedule 
       add constraint FKoawuafa8pyin7ti23ymyvj2h9 
       foreign key (employee_id) 
       references User (id);
