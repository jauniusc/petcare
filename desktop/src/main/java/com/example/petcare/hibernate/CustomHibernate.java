package com.example.petcare.hibernate;

import com.example.petcare.model.*;
import com.example.petcare.utils.CalendarUtils;
import com.example.petcare.utils.FreeSlot;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.criteria.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomHibernate extends GenericHibernate {
    public CustomHibernate(EntityManagerFactory entityManagerFactory) {
        super(entityManagerFactory);
    }
    public <T> List<T> getRecordsByField(Class<T> entityClass, String field, Object value) {
        List<T> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<T> query = cb.createQuery(entityClass);
            Root<T> root = query.from(entityClass);
            String[] parts = field.split("\\.");
            Path<Object> path = root.get(parts[0]);
            for (int i = 1; i < parts.length; i++) {
                path = path.get(parts[i]);
            }
            query.select(root).where(cb.equal(path, value));
            list = entityManager.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }
    public User getUserByUsername(String username) {
        List<User> users = getRecordsByField(User.class, "username", username);
        return users.isEmpty() ? null : users.get(0);
    }
    public List<Employee> getServiceCaregivers(Service service) {
        List<Employee> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Employee> query = cb.createQuery(Employee.class);
            Root<Service> root = query.from(Service.class);
            Join<Service, Employee> caregivers = root.join("assignedCaregivers");
            query.select(caregivers).where(cb.equal(root.get("id"), service.getId()));
            list = entityManager.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }
    public List<Reservation> getCompanyReservations(Company company) {
        return getRecordsByField(Reservation.class, "service.company.id", company.getId());
    }
    public WorkSchedule getScheduleForDay(Employee employee, DayOfWeek day) {
        for (WorkSchedule schedule : getRecordsByField(WorkSchedule.class, "employee.id", employee.getId())) {
            if (schedule.getDayOfWeek() == day) return schedule;
        }
        return null;
    }
    public List<Reservation> getCaregiverReservationsForDay(Employee caregiver, LocalDate date) {
        List<Reservation> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Reservation> query = cb.createQuery(Reservation.class);
            Root<Reservation> root = query.from(Reservation.class);
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("caregiver").get("id"), caregiver.getId()));
            predicates.add(cb.notEqual(root.get("status"), ReservationStatus.CANCELLED));
            predicates.add(cb.lessThan(root.get("startTime"), date.plusDays(1).atStartOfDay()));
            predicates.add(cb.greaterThan(root.get("endTime"), date.atStartOfDay()));
            query.select(root).where(cb.and(predicates.toArray(new Predicate[0])));
            list = entityManager.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }
    public List<FreeSlot> getFreeSlots(Service service, LocalDate date, Reservation ignoreReservation) {
        List<FreeSlot> freeSlots = new ArrayList<>();
        for (Employee caregiver : getServiceCaregivers(service)) {
            List<UnavailablePeriod> periods = new ArrayList<>(getRecordsByField(UnavailablePeriod.class,
                    "service.id", service.getId()));
            periods.addAll(getRecordsByField(UnavailablePeriod.class, "employee.id", caregiver.getId()));
            List<Reservation> reservations = getCaregiverReservationsForDay(caregiver, date);
            if (ignoreReservation != null) {
                reservations.removeIf(r -> r.getId() == ignoreReservation.getId());
            }
            WorkSchedule schedule = getScheduleForDay(caregiver, date.getDayOfWeek());
            freeSlots.addAll(CalendarUtils.getFreeSlots(caregiver, service, date, schedule, periods,
                    reservations));
        }
        return freeSlots;
    }
    public List<Message> getReservationMessages(Reservation reservation) {
        List<Message> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Message> query = cb.createQuery(Message.class);
            Root<Message> root = query.from(Message.class);
            query.select(root)
                    .where(cb.equal(root.get("reservation").get("id"), reservation.getId()))
                    .orderBy(cb.asc(root.get("dateCreated")));
            for (Message message : entityManager.createQuery(query).getResultList()) {
                if (!(message instanceof Review)) list.add(message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }
    public List<String> getReservationPhotos(Reservation reservation) {
        List<String> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<String> query = cb.createQuery(String.class);
            Root<Reservation> root = query.from(Reservation.class);
            Join<Reservation, String> photos = root.join("photos");
            query.select(photos).where(cb.equal(root.get("id"), reservation.getId()));
            list = entityManager.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }
    public boolean petHasReservationAt(Pet pet, LocalDateTime start, LocalDateTime end, Reservation excluded) {
        for (Reservation reservation : getRecordsByField(Reservation.class, "pet.id", pet.getId())) {
            if (reservation.getStatus() == ReservationStatus.CANCELLED) continue;
            if (excluded != null && reservation.getId() == excluded.getId()) continue;
            if (CalendarUtils.overlaps(start, end, reservation.getStartTime(), reservation.getEndTime())) return true;
        }
        return false;
    }
    public long countRecords(Class<?> entityClass, String field, Object value) {
        return getRecordsByField(entityClass, field, value).size();
    }
    public boolean isAssignedToAnyService(Employee employee) {
        for (Service service : getAllRecords(Service.class)) {
            for (Employee caregiver : getServiceCaregivers(service)) {
                if (caregiver.getId() == employee.getId()) return true;
            }
        }
        return false;
    }
}