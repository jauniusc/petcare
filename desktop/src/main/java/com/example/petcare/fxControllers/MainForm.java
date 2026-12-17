package com.example.petcare.fxControllers;

import com.example.petcare.HelloApplication;
import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.*;
import com.example.petcare.utils.FreeSlot;
import com.example.petcare.utils.FxUtils;
import jakarta.persistence.EntityManagerFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class MainForm implements Initializable {
    public TabPane tabPane;
    public Tab usersTab;
    public Tab petsTab;
    public Tab servicesTab;
    public Tab reservationsTab;
    public Tab messagesTab;
    public Tab incidentsTab;
    public Tab reviewsTab;
    public Tab commentsTab;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private User currentUser;

    public TableView<User> usersTable;
    public TableColumn<User, String> usernameCol;
    public TableColumn<User, String> nameCol;
    public TableColumn<User, String> surnameCol;
    public TableColumn<User, String> userTypeCol;
    public TableColumn<User, Boolean> blockedCol;
    public RadioButton adminRadio;
    public RadioButton clientRadio;
    public RadioButton companyRadio;
    public RadioButton employeeRadio;
    public TextField usernameField;
    public PasswordField passwordField;
    public TextField nameField;
    public TextField surnameField;
    public CheckBox blockedCheck;
    public Pane companyPane;
    public TextField cityField;
    public Pane employeePane;
    public ComboBox<Company> employeeCompanyField;

    public TableView<Pet> petsTable;
    public TableColumn<Pet, String> petNameCol;
    public TableColumn<Pet, PetSpecies> petSpeciesCol;
    public TableColumn<Pet, PetSize> petSizeCol;
    public TableColumn<Pet, Client> petOwnerCol;
    public TextField petNameField;
    public ComboBox<PetSpecies> petSpeciesField;
    public ComboBox<PetSize> petSizeField;
    public ComboBox<Client> petOwnerField;

    public ListView<Service> servicesList;
    public TextField serviceTitleField;
    public TextArea serviceDescriptionField;
    public ComboBox<ServiceType> serviceTypeField;
    public TextField servicePriceField;
    public TextField serviceDurationField;
    public ComboBox<ServiceLocation> serviceLocationField;
    public ComboBox<PetSize> serviceMaxPetSizeField;
    public ListView<PetSpecies> serviceAllowedSpeciesList;
    public CheckBox serviceUnavailableCheck;
    public ComboBox<Company> serviceCompanyField;
    public ListView<Employee> companyEmployeesList;
    public ListView<Employee> assignedCaregiversList;
    public ListView<Reservation> serviceHistoryList;
    public ListView<UnavailablePeriod> servicePeriodsList;
    public DatePicker periodFromDate;
    public TextField periodFromTime;
    public DatePicker periodToDate;
    public TextField periodToTime;

    public TableView<Reservation> reservationsTable;
    public TableColumn<Reservation, Client> reservationClientCol;
    public TableColumn<Reservation, Pet> reservationPetCol;
    public TableColumn<Reservation, Service> reservationServiceCol;
    public TableColumn<Reservation, Employee> reservationCaregiverCol;
    public TableColumn<Reservation, LocalDateTime> reservationStartCol;
    public TableColumn<Reservation, ReservationStatus> reservationStatusCol;
    public DatePicker slotDateField;
    public ListView<FreeSlot> freeSlotsList;
    public Pane newReservationPane;
    public ComboBox<Client> reservationClientField;
    public ComboBox<Pet> reservationPetField;
    public ComboBox<Service> reservationServiceField;

    public ListView<Message> allMessagesList;
    public ComboBox<Reservation> messageReservationField;
    public TextArea messageEditField;
    public ListView<Incident> incidentsList;
    public ComboBox<Reservation> incidentReservationField;
    public TextArea incidentEditField;
    public ListView<Review> reviewsList;
    public ComboBox<Reservation> reviewReservationField;
    public ComboBox<String> reviewTypeField;
    public TextField reviewRatingField;
    public TextArea reviewTextField;
    public CheckBox reviewActiveCheck;
    private static final String CLIENT_TO_CAREGIVER = "Klientas vertina prižiūrėtoją";
    private static final String CLIENT_TO_COMPANY = "Klientas vertina įmonę";
    private static final String CAREGIVER_TO_CLIENT = "Prižiūrėtojas vertina klientą ir gyvūno elgesį";

    public ComboBox<Company> commentsCompanyField;
    public TreeView<Comment> commentsTree;
    public TextArea commentTextField;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        userTypeCol.setCellValueFactory(cell -> new SimpleStringProperty(getUserType(cell.getValue())));
        blockedCol.setCellValueFactory(new PropertyValueFactory<>("blocked"));

        petNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        petSpeciesCol.setCellValueFactory(new PropertyValueFactory<>("species"));
        petSizeCol.setCellValueFactory(new PropertyValueFactory<>("size"));
        petOwnerCol.setCellValueFactory(new PropertyValueFactory<>("owner"));
        petSpeciesField.getItems().addAll(PetSpecies.values());
        petSizeField.getItems().addAll(PetSize.values());

        serviceTypeField.getItems().addAll(ServiceType.values());
        serviceLocationField.getItems().addAll(ServiceLocation.values());
        serviceMaxPetSizeField.getItems().addAll(PetSize.values());
        serviceAllowedSpeciesList.getItems().addAll(PetSpecies.values());
        serviceAllowedSpeciesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        reservationClientCol.setCellValueFactory(new PropertyValueFactory<>("client"));
        reservationPetCol.setCellValueFactory(new PropertyValueFactory<>("pet"));
        reservationServiceCol.setCellValueFactory(new PropertyValueFactory<>("service"));
        reservationCaregiverCol.setCellValueFactory(new PropertyValueFactory<>("caregiver"));
        reservationStartCol.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        reservationStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        reservationClientField.valueProperty().addListener((obs, oldClient, client) -> {
            reservationPetField.getItems().clear();
            if (client != null) {
                reservationPetField.getItems().addAll(customHibernate.getRecordsByField(Pet.class, "owner.id", client.getId()));
            }
        });
        commentsTree.setShowRoot(false);
        reviewTypeField.getItems().addAll(CLIENT_TO_CAREGIVER, CLIENT_TO_COMPANY, CAREGIVER_TO_CLIENT);
    }

    public void setData(EntityManagerFactory entityManagerFactory, User user) {
        this.entityManagerFactory = entityManagerFactory;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.currentUser = user;

        if (!currentUser.isAdmin()) {
            tabPane.getTabs().removeAll(petsTab, messagesTab, incidentsTab, reviewsTab);
            usersTab.setText("Darbuotojai");
            adminRadio.setDisable(true);
            clientRadio.setDisable(true);
            companyRadio.setDisable(true);
            employeeRadio.setSelected(true);
            employeeCompanyField.setDisable(true);
            serviceCompanyField.setDisable(true);
            commentsCompanyField.setDisable(true);
            newReservationPane.setVisible(false);
        }
        showRelatedFields();
        loadInfo();
    }

    private boolean isAdmin() {
        return currentUser.isAdmin();
    }

    private Company getCurrentCompany() {
        return (Company) currentUser;
    }

    public void loadInfo() {
        if (customHibernate == null) return;
        if (usersTab.isSelected()) {
            loadUsers();
        } else if (petsTab.isSelected()) {
            loadPets();
        } else if (servicesTab.isSelected()) {
            loadServices();
        } else if (reservationsTab.isSelected()) {
            loadReservations();
        } else if (messagesTab.isSelected()) {
            messageReservationField.getItems().setAll(customHibernate.getAllRecords(Reservation.class));
            allMessagesList.getItems().clear();
            for (Message message : customHibernate.getAllRecords(Message.class)) {
                if (!(message instanceof Review)) allMessagesList.getItems().add(message);
            }
        } else if (incidentsTab.isSelected()) {
            incidentReservationField.getItems().setAll(customHibernate.getAllRecords(Reservation.class));
            incidentsList.getItems().setAll(customHibernate.getAllRecords(Incident.class));
        } else if (reviewsTab.isSelected()) {
            reviewReservationField.getItems().setAll(customHibernate.getRecordsByField(Reservation.class, "status", ReservationStatus.COMPLETED));
            reviewsList.getItems().setAll(customHibernate.getAllRecords(Review.class));
        } else if (commentsTab.isSelected()) {
            loadCompaniesForComments();
        }
    }

    private String getUserType(User user) {
        if (user instanceof Client) return "Klientas";
        if (user instanceof Employee) return "Prižiūrėtojas";
        if (user instanceof Company) return "Įmonė";
        return user.isAdmin() ? "Administratorius" : "Vartotojas";
    }

    private void loadUsers() {
        usersTable.getItems().clear();
        employeeCompanyField.getItems().clear();
        if (isAdmin()) {
            usersTable.getItems().addAll(customHibernate.getAllRecords(User.class));
            employeeCompanyField.getItems().addAll(customHibernate.getAllRecords(Company.class));
        } else {
            usersTable.getItems().addAll(customHibernate.getRecordsByField(Employee.class, "company.id", currentUser.getId()));
            employeeCompanyField.getItems().add(getCurrentCompany());
            employeeCompanyField.setValue(getCurrentCompany());
        }
    }

    public void showRelatedFields() {
        companyPane.setVisible(companyRadio.isSelected());
        employeePane.setVisible(employeeRadio.isSelected());
    }

    public void setUserForUpdate() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user == null) return;
        usernameField.setText(user.getUsername());
        passwordField.clear();
        nameField.setText(user.getName());
        surnameField.setText(user.getSurname());
        blockedCheck.setSelected(user.isBlocked());
        if (user instanceof Client) {
            clientRadio.setSelected(true);
        } else if (user instanceof Employee) {
            employeeRadio.setSelected(true);
            employeeCompanyField.setValue(((Employee) user).getCompany());
        } else if (user instanceof Company) {
            companyRadio.setSelected(true);
            cityField.setText(((Company) user).getCity());
        } else {
            adminRadio.setSelected(true);
        }
        showRelatedFields();
    }

    private boolean checkUserFields(boolean isNew) {
        if (usernameField.getText().isBlank() || nameField.getText().isBlank()
                || (isNew && passwordField.getText().isBlank())) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Užpildykite prisijungimo vardą, slaptažodį ir vardą");
            return false;
        }
        if (employeeRadio.isSelected() && employeeCompanyField.getValue() == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite prižiūrėtojo įmonę");
            return false;
        }
        if (companyRadio.isSelected() && cityField.getText().isBlank()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Įveskite įmonės miestą");
            return false;
        }
        return true;
    }

    private void setUserValues(User user) {
        user.setUsername(usernameField.getText().trim());
        if (!passwordField.getText().isBlank()) {
            user.setPassword(BCrypt.hashpw(passwordField.getText(), BCrypt.gensalt()));
        }
        user.setName(nameField.getText());
        user.setSurname(surnameField.getText());
        user.setBlocked(blockedCheck.isSelected());
        if (user instanceof Employee) {
            ((Employee) user).setCompany(employeeCompanyField.getValue());
        } else if (user instanceof Company) {
            ((Company) user).setCity(cityField.getText());
        }
    }

    public void createNewUser() {
        if (!checkUserFields(true)) return;
        if (customHibernate.getUserByUsername(usernameField.getText().trim()) != null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Toks prisijungimo vardas jau yra");
            return;
        }
        User user;
        if (clientRadio.isSelected()) {
            user = new Client();
        } else if (employeeRadio.isSelected()) {
            user = new Employee();
        } else if (companyRadio.isSelected()) {
            user = new Company();
        } else {
            user = new User();
            user.setAdmin(true);
        }
        setUserValues(user);
        customHibernate.create(user);
        loadUsers();
        clearUserFields();
    }

    public void updateUser() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pasirinkite vartotoją lentelėje");
            return;
        }
        if (!checkUserFields(false)) return;
        setUserValues(user);
        customHibernate.update(user);
        loadUsers();
    }

    public void deleteUser() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user == null) return;
        if (user.getId() == currentUser.getId()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Negalima ištrinti savęs");
            return;
        }
        int id = user.getId();
        long related = customHibernate.countRecords(Reservation.class, "client.id", id)
                + customHibernate.countRecords(Reservation.class, "caregiver.id", id)
                + customHibernate.countRecords(Message.class, "sender.id", id)
                + customHibernate.countRecords(Review.class, "targetUser.id", id)
                + customHibernate.countRecords(Comment.class, "author.id", id)
                + customHibernate.countRecords(Service.class, "company.id", id)
                + customHibernate.countRecords(Employee.class, "company.id", id);
        if (user instanceof Employee && customHibernate.isAssignedToAnyService((Employee) user)) {
            related++;
        }
        if (related > 0) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Negalima ištrinti",
                    "Vartotojas turi susijusių įrašų. Vietoj trynimo pažymėkite \"Užblokuotas\".");
            return;
        }
        customHibernate.delete(User.class, id);
        loadUsers();
        clearUserFields();
    }

    public void clearUserFields() {
        usersTable.getSelectionModel().clearSelection();
        usernameField.clear();
        passwordField.clear();
        nameField.clear();
        surnameField.clear();
        cityField.clear();
        blockedCheck.setSelected(false);
    }

    public void openSchedule() throws IOException {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user instanceof Employee) {
            openScheduleForm((Employee) user);
        } else {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pasirinkite prižiūrėtoją");
        }
    }

    private void loadPets() {
        petsTable.getItems().setAll(customHibernate.getAllRecords(Pet.class));
        petOwnerField.getItems().setAll(customHibernate.getAllRecords(Client.class));
    }

    public void setPetForUpdate() {
        Pet pet = petsTable.getSelectionModel().getSelectedItem();
        if (pet == null) return;
        petNameField.setText(pet.getName());
        petSpeciesField.setValue(pet.getSpecies());
        petSizeField.setValue(pet.getSize());
        petOwnerField.setValue(pet.getOwner());
    }

    private boolean checkPetFields() {
        if (petNameField.getText().isBlank() || petSpeciesField.getValue() == null
                || petSizeField.getValue() == null || petOwnerField.getValue() == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Užpildykite visus gyvūno laukus");
            return false;
        }
        return true;
    }

    private void setPetValues(Pet pet) {
        pet.setName(petNameField.getText());
        pet.setSpecies(petSpeciesField.getValue());
        pet.setSize(petSizeField.getValue());
        pet.setOwner(petOwnerField.getValue());
    }

    public void clearPetFields() {
        petsTable.getSelectionModel().clearSelection();
        petNameField.clear();
        petSpeciesField.setValue(null);
        petSizeField.setValue(null);
        petOwnerField.setValue(null);
    }

    public void createPet() {
        if (!checkPetFields()) return;
        Pet pet = new Pet();
        setPetValues(pet);
        customHibernate.create(pet);
        loadPets();
    }

    public void updatePet() {
        Pet pet = petsTable.getSelectionModel().getSelectedItem();
        if (pet == null || !checkPetFields()) return;
        setPetValues(pet);
        customHibernate.update(pet);
        loadPets();
    }

    public void deletePet() {
        Pet pet = petsTable.getSelectionModel().getSelectedItem();
        if (pet == null) return;
        if (customHibernate.countRecords(Reservation.class, "pet.id", pet.getId()) > 0) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Negalima ištrinti", "Gyvūnas turi rezervacijų");
            return;
        }
        customHibernate.delete(Pet.class, pet.getId());
        loadPets();
    }

    private void loadServices() {
        servicesList.getItems().clear();
        serviceCompanyField.getItems().clear();
        if (isAdmin()) {
            servicesList.getItems().addAll(customHibernate.getAllRecords(Service.class));
            serviceCompanyField.getItems().addAll(customHibernate.getAllRecords(Company.class));
        } else {
            servicesList.getItems().addAll(customHibernate.getRecordsByField(Service.class, "company.id", currentUser.getId()));
            serviceCompanyField.getItems().add(getCurrentCompany());
            serviceCompanyField.setValue(getCurrentCompany());
        }
    }

    public void setServiceForUpdate() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        if (service == null) return;
        serviceTitleField.setText(service.getTitle());
        serviceDescriptionField.setText(service.getDescription());
        serviceTypeField.setValue(service.getServiceType());
        servicePriceField.setText(String.valueOf(service.getPrice()));
        serviceDurationField.setText(String.valueOf(service.getDurationMinutes()));
        serviceLocationField.setValue(service.getServiceLocation());
        serviceMaxPetSizeField.setValue(service.getMaxPetSize());
        serviceUnavailableCheck.setSelected(service.isTemporarilyUnavailable());
        serviceCompanyField.setValue(service.getCompany());
        serviceAllowedSpeciesList.getSelectionModel().clearSelection();
        for (PetSpecies species : service.getAllowedSpecies()) {
            serviceAllowedSpeciesList.getSelectionModel().select(species);
        }
        companyEmployeesList.getItems().setAll(customHibernate.getRecordsByField(Employee.class, "company.id", service.getCompany().getId()));
        assignedCaregiversList.getItems().setAll(customHibernate.getServiceCaregivers(service));
        serviceHistoryList.getItems().setAll(customHibernate.getRecordsByField(Reservation.class, "service.id", service.getId()));
        servicePeriodsList.getItems().setAll(customHibernate.getRecordsByField(UnavailablePeriod.class, "service.id", service.getId()));
    }

    private boolean setServiceValues(Service service) {
        try {
            service.setPrice(Double.parseDouble(servicePriceField.getText().trim()));
            service.setDurationMinutes(Integer.parseInt(serviceDurationField.getText().trim()));
        } catch (NumberFormatException e) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Kaina ir trukmė turi būti skaičiai");
            return false;
        }
        if (serviceTitleField.getText().isBlank() || serviceTypeField.getValue() == null
                || serviceLocationField.getValue() == null || serviceMaxPetSizeField.getValue() == null
                || serviceAllowedSpeciesList.getSelectionModel().getSelectedItems().isEmpty()
                || serviceCompanyField.getValue() == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Užpildykite paslaugos laukus ir pasirinkite gyvūnų rūšis");
            return false;
        }
        service.setTitle(serviceTitleField.getText());
        service.setDescription(serviceDescriptionField.getText());
        service.setServiceType(serviceTypeField.getValue());
        service.setServiceLocation(serviceLocationField.getValue());
        service.setMaxPetSize(serviceMaxPetSizeField.getValue());
        service.setAllowedSpecies(new ArrayList<>(serviceAllowedSpeciesList.getSelectionModel().getSelectedItems()));
        service.setTemporarilyUnavailable(serviceUnavailableCheck.isSelected());
        service.setCompany(serviceCompanyField.getValue());
        return true;
    }

    public void createService() {
        Service service = new Service();
        if (!setServiceValues(service)) return;
        customHibernate.create(service);
        loadServices();
    }

    public void updateService() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        if (service == null || !setServiceValues(service)) return;
        service.setAssignedCaregivers(new ArrayList<>(assignedCaregiversList.getItems()));
        customHibernate.update(service);
        loadServices();
    }

    public void deleteService() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        if (service == null) return;
        if (customHibernate.countRecords(Reservation.class, "service.id", service.getId()) > 0) {
            service.setActive(false);
            service.setAssignedCaregivers(customHibernate.getServiceCaregivers(service));
            customHibernate.update(service);
            FxUtils.generateAlert(Alert.AlertType.INFORMATION, "Paslauga neištrinta",
                    "Paslauga turi rezervacijų, todėl ji pažymėta kaip neaktyvi");
        } else {
            for (UnavailablePeriod period : customHibernate.getRecordsByField(UnavailablePeriod.class, "service.id", service.getId())) {
                customHibernate.delete(UnavailablePeriod.class, period.getId());
            }
            customHibernate.delete(Service.class, service.getId());
        }
        loadServices();
    }

    public void assignCaregiver() {
        Employee employee = companyEmployeesList.getSelectionModel().getSelectedItem();
        if (employee == null) return;
        for (Employee assigned : assignedCaregiversList.getItems()) {
            if (assigned.getId() == employee.getId()) return;
        }
        assignedCaregiversList.getItems().add(employee);
    }

    public void removeCaregiver() {
        Employee employee = assignedCaregiversList.getSelectionModel().getSelectedItem();
        if (employee != null) assignedCaregiversList.getItems().remove(employee);
    }

    public void addServicePeriod() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        LocalDate dateFrom = FxUtils.getDate(periodFromDate);
        LocalDate dateTo = FxUtils.getDate(periodToDate);
        if (service == null || dateFrom == null || dateTo == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite paslaugą ir abi datas");
            return;
        }
        try {
            UnavailablePeriod period = new UnavailablePeriod();
            period.setService(service);
            period.setType(UnavailabilityType.SERVICE_NOT_PROVIDED);
            period.setDateFrom(dateFrom.atTime(LocalTime.parse(periodFromTime.getText().trim())));
            period.setDateTo(dateTo.atTime(LocalTime.parse(periodToTime.getText().trim())));
            if (!period.getDateFrom().isBefore(period.getDateTo())) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pradžia turi būti anksčiau nei pabaiga");
                return;
            }
            customHibernate.create(period);
            setServiceForUpdate();
            clearServicePeriodFields();
        } catch (Exception e) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Laikas įvedamas formatu HH:mm, pvz. 09:00");
        }
    }

    public void clearServicePeriodFields() {
        servicePeriodsList.getSelectionModel().clearSelection();
        periodFromDate.setValue(null);
        periodFromDate.getEditor().clear();
        periodFromTime.clear();
        periodToDate.setValue(null);
        periodToDate.getEditor().clear();
        periodToTime.clear();
    }

    public void clearServiceFields() {
        servicesList.getSelectionModel().clearSelection();
        serviceTitleField.clear();
        serviceDescriptionField.clear();
        serviceTypeField.setValue(null);
        servicePriceField.clear();
        serviceDurationField.clear();
        serviceLocationField.setValue(null);
        serviceMaxPetSizeField.setValue(null);
        serviceUnavailableCheck.setSelected(false);
        serviceCompanyField.setValue(isAdmin() ? null : getCurrentCompany());
        serviceAllowedSpeciesList.getSelectionModel().clearSelection();
        companyEmployeesList.getItems().clear();
        assignedCaregiversList.getItems().clear();
        serviceHistoryList.getItems().clear();
        servicePeriodsList.getItems().clear();
        clearServicePeriodFields();
    }

    public void removeServicePeriod() {
        UnavailablePeriod period = servicePeriodsList.getSelectionModel().getSelectedItem();
        if (period == null) return;
        customHibernate.delete(UnavailablePeriod.class, period.getId());
        setServiceForUpdate();
    }

    public void openCaregiverSchedule() throws IOException {
        Employee employee = assignedCaregiversList.getSelectionModel().getSelectedItem();
        if (employee == null) employee = companyEmployeesList.getSelectionModel().getSelectedItem();
        if (employee != null) openScheduleForm(employee);
    }

    public void openCalendar() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("calendar-form.fxml"));
        Parent parent = loader.load();
        CalendarForm calendarForm = loader.getController();
        calendarForm.setData(entityManagerFactory, new ArrayList<>(servicesList.getItems()));
        showModal(parent, "Kalendorius - laisvi laikai");
    }

    private void loadReservations() {
        reservationsTable.getItems().clear();
        if (isAdmin()) {
            reservationsTable.getItems().addAll(customHibernate.getAllRecords(Reservation.class));
            reservationClientField.getItems().setAll(customHibernate.getAllRecords(Client.class));
            reservationServiceField.getItems().setAll(customHibernate.getAllRecords(Service.class));
        } else {
            reservationsTable.getItems().addAll(customHibernate.getCompanyReservations(getCurrentCompany()));
        }
    }

    public void confirmReservation() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) return;
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Patvirtinti galima tik CREATED rezervaciją");
            return;
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        customHibernate.update(reservation);
        loadReservations();
    }

    public void cancelReservation() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) return;
        if (reservation.getStatus() != ReservationStatus.CREATED && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Atšaukti galima tik CREATED arba CONFIRMED rezervaciją");
            return;
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        customHibernate.update(reservation);
        loadReservations();
    }

    public void showSlotsForSelected() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        LocalDate date = FxUtils.getDate(slotDateField);
        if (reservation == null || date == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite rezervaciją ir datą");
            return;
        }
        freeSlotsList.getItems().setAll(customHibernate.getFreeSlots(reservation.getService(), date, reservation));
    }

    public void changeTimeOrCaregiver() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        FreeSlot slot = freeSlotsList.getSelectionModel().getSelectedItem();
        if (reservation == null || slot == null) return;
        if (reservation.getStatus() != ReservationStatus.CREATED && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Keisti galima tik CREATED arba CONFIRMED rezervaciją");
            return;
        }
        if (!checkSlot(reservation.getService(), reservation.getPet(), slot, reservation)) return;
        reservation.setCaregiver(slot.getCaregiver());
        reservation.setStartTime(slot.getStart());
        reservation.setEndTime(slot.getEnd());
        customHibernate.update(reservation);
        freeSlotsList.getItems().clear();
        loadReservations();
    }

    public void showSlotsForNew() {
        Service service = reservationServiceField.getValue();
        LocalDate date = FxUtils.getDate(slotDateField);
        if (service == null || date == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite paslaugą ir datą");
            return;
        }
        freeSlotsList.getItems().setAll(customHibernate.getFreeSlots(service, date, null));
    }

    public void createReservation() {
        Client client = reservationClientField.getValue();
        Pet pet = reservationPetField.getValue();
        Service service = reservationServiceField.getValue();
        FreeSlot slot = freeSlotsList.getSelectionModel().getSelectedItem();
        if (client == null || pet == null || service == null || slot == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite klientą, gyvūną, paslaugą ir laiką");
            return;
        }
        if (!service.getAllowedSpecies().contains(pet.getSpecies())
                || pet.getSize().ordinal() > service.getMaxPetSize().ordinal()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Paslauga neteikiama šiam gyvūnui");
            return;
        }
        if (!checkSlot(service, pet, slot, null)) return;
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setPet(pet);
        reservation.setService(service);
        reservation.setCaregiver(slot.getCaregiver());
        reservation.setStartTime(slot.getStart());
        reservation.setEndTime(slot.getEnd());
        customHibernate.create(reservation);
        freeSlotsList.getItems().clear();
        loadReservations();
    }

    private boolean checkSlot(Service service, Pet pet, FreeSlot slot, Reservation excluded) {
        boolean stillFree = false;
        for (FreeSlot freeSlot : customHibernate.getFreeSlots(service, slot.getStart().toLocalDate(), excluded)) {
            if (freeSlot.getCaregiver().getId() == slot.getCaregiver().getId() && freeSlot.getStart().equals(slot.getStart())) {
                stillFree = true;
            }
        }
        if (!stillFree) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Šis laikas jau užimtas. Parodykite laisvus laikus iš naujo");
            return false;
        }
        if (customHibernate.petHasReservationAt(pet, slot.getStart(), slot.getEnd(), excluded)) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Šis gyvūnas tuo metu jau turi rezervaciją");
            return false;
        }
        return true;
    }

    public void clearReservationFields() {
        reservationsTable.getSelectionModel().clearSelection();
        reservationClientField.setValue(null);
        reservationPetField.setValue(null);
        reservationServiceField.setValue(null);
        slotDateField.setValue(null);
        slotDateField.getEditor().clear();
        freeSlotsList.getItems().clear();
    }

    public void deleteReservation() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null || !isAdmin()) return;
        customHibernate.delete(Reservation.class, reservation.getId());
        loadReservations();
    }

    public void openMessages() throws IOException {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) return;
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("messages-form.fxml"));
        Parent parent = loader.load();
        MessagesForm messagesForm = loader.getController();
        messagesForm.setData(entityManagerFactory, currentUser, reservation);
        showModal(parent, "Žinutės");
    }
    public void openReservationInfo() throws IOException {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) return;
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("reservation-info-form.fxml"));
        Parent parent = loader.load();
        ReservationInfoForm reservationInfoForm = loader.getController();
        reservationInfoForm.setData(entityManagerFactory, reservation);
        showModal(parent, "Rezervacijos informacija");
    }

    public void setMessageForUpdate() {
        Message message = allMessagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        messageReservationField.setValue(message.getReservation());
        messageEditField.setText(message.getMessageBody());
    }

    public void createMessage() {
        Reservation reservation = messageReservationField.getValue();
        if (reservation == null || messageEditField.getText().isBlank()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite rezervaciją ir įveskite žinutės tekstą");
            return;
        }
        Message message = new Message();
        message.setSender(currentUser);
        message.setReservation(reservation);
        message.setMessageBody(messageEditField.getText());
        message.setDateCreated(LocalDateTime.now());
        customHibernate.create(message);
        messageEditField.clear();
        loadInfo();
    }

    public void updateMessage() {
        Message message = allMessagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        message.setMessageBody(messageEditField.getText());
        message.setEdited(true);
        customHibernate.update(message);
        loadInfo();
    }

    public void deleteMessage() {
        Message message = allMessagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        customHibernate.delete(Message.class, message.getId());
        loadInfo();
    }

    public void setIncidentForUpdate() {
        Incident incident = incidentsList.getSelectionModel().getSelectedItem();
        if (incident == null) return;
        incidentReservationField.setValue(incident.getReservation());
        incidentEditField.setText(incident.getIncidentMessage());
    }

    public void createIncident() {
        Reservation reservation = incidentReservationField.getValue();
        if (reservation == null || incidentEditField.getText().isBlank()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite rezervaciją ir įveskite incidento aprašymą");
            return;
        }
        Incident incident = new Incident();
        incident.setReservation(reservation);
        incident.setIncidentMessage(incidentEditField.getText());
        incident.setRegDate(LocalDateTime.now());
        customHibernate.create(incident);
        incidentEditField.clear();
        loadInfo();
    }

    public void updateIncident() {
        Incident incident = incidentsList.getSelectionModel().getSelectedItem();
        if (incident == null) return;
        incident.setIncidentMessage(incidentEditField.getText());
        customHibernate.update(incident);
        loadInfo();
    }

    public void deleteIncident() {
        Incident incident = incidentsList.getSelectionModel().getSelectedItem();
        if (incident == null) return;
        customHibernate.delete(Incident.class, incident.getId());
        loadInfo();
    }

    public void setReviewForUpdate() {
        Review review = reviewsList.getSelectionModel().getSelectedItem();
        if (review == null) return;
        Reservation reservation = review.getReservation();
        reviewReservationField.setValue(reservation);
        if (review.getSender().getId() == reservation.getCaregiver().getId()) {
            reviewTypeField.setValue(CAREGIVER_TO_CLIENT);
        } else if (review.getTargetUser() instanceof Company) {
            reviewTypeField.setValue(CLIENT_TO_COMPANY);
        } else {
            reviewTypeField.setValue(CLIENT_TO_CAREGIVER);
        }
        reviewRatingField.setText(String.valueOf(review.getRating()));
        reviewTextField.setText(review.getMessageBody());
        reviewActiveCheck.setSelected(review.isActive());
    }

    private Integer getReviewRating() {
        try {
            int rating = Integer.parseInt(reviewRatingField.getText().trim());
            if (rating >= 1 && rating <= 5) return rating;
        } catch (NumberFormatException e) {
        }
        FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Įvertinimas turi būti nuo 1 iki 5");
        return null;
    }

    public void createReview() {
        Reservation reservation = reviewReservationField.getValue();
        String type = reviewTypeField.getValue();
        if (reservation == null || type == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite rezervaciją ir kas ką vertina");
            return;
        }
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Atsiliepimą galima pateikti tik užbaigtai rezervacijai");
            return;
        }
        Integer rating = getReviewRating();
        if (rating == null) return;

        User sender;
        User target;
        if (type.equals(CLIENT_TO_CAREGIVER)) {
            sender = reservation.getClient();
            target = reservation.getCaregiver();
        } else if (type.equals(CLIENT_TO_COMPANY)) {
            sender = reservation.getClient();
            target = reservation.getService().getCompany();
        } else {
            sender = reservation.getCaregiver();
            target = reservation.getClient();
        }
        for (Review existing : customHibernate.getRecordsByField(Review.class, "reservation.id", reservation.getId())) {
            if (existing.getSender().getId() == sender.getId()) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Šis dalyvis jau paliko atsiliepimą šiai rezervacijai");
                return;
            }
        }
        Review review = new Review();
        review.setReservation(reservation);
        review.setSender(sender);
        review.setTargetUser(target);
        review.setRating(rating);
        review.setMessageBody(reviewTextField.getText());
        review.setDateCreated(LocalDateTime.now());
        review.setActive(reviewActiveCheck.isSelected());
        customHibernate.create(review);
        reviewRatingField.clear();
        reviewTextField.clear();
        loadInfo();
    }

    public void updateReview() {
        Review review = reviewsList.getSelectionModel().getSelectedItem();
        if (review == null) return;
        Integer rating = getReviewRating();
        if (rating == null) return;
        review.setRating(rating);
        review.setMessageBody(reviewTextField.getText());
        review.setActive(reviewActiveCheck.isSelected());
        customHibernate.update(review);
        loadInfo();
    }

    public void deleteReview() {
        Review review = reviewsList.getSelectionModel().getSelectedItem();
        if (review == null) return;
        customHibernate.delete(Review.class, review.getId());
        loadInfo();
    }

    private void loadCompaniesForComments() {
        if (isAdmin()) {
            commentsCompanyField.getItems().setAll(customHibernate.getAllRecords(Company.class));
        } else {
            commentsCompanyField.getItems().setAll(getCurrentCompany());
            commentsCompanyField.setValue(getCurrentCompany());
        }
        loadComments();
    }

    public void loadComments() {
        TreeItem<Comment> root = new TreeItem<>();
        Company company = commentsCompanyField.getValue();
        if (company != null) {
            List<Comment> comments = customHibernate.getRecordsByField(Comment.class, "company.id", company.getId());
            comments.sort(Comparator.comparing(Comment::getId));
            Map<Integer, TreeItem<Comment>> items = new HashMap<>();
            for (Comment comment : comments) {
                TreeItem<Comment> item = new TreeItem<>(comment);
                item.setExpanded(true);
                items.put(comment.getId(), item);
                if (comment.getParent() == null) {
                    root.getChildren().add(item);
                } else {
                    items.get(comment.getParent().getId()).getChildren().add(item);
                }
            }
        }
        commentsTree.setRoot(root);
    }

    public void clearCommentField() {
        commentsTree.getSelectionModel().clearSelection();
        commentTextField.clear();
    }

    public void replyComment() {
        TreeItem<Comment> selected = commentsTree.getSelectionModel().getSelectedItem();
        if (selected == null || commentTextField.getText().isBlank()) return;
        Comment reply = new Comment();
        reply.setText(commentTextField.getText());
        reply.setDateCreated(LocalDateTime.now());
        reply.setAuthor(currentUser);
        reply.setCompany(selected.getValue().getCompany());
        reply.setParent(selected.getValue());
        customHibernate.create(reply);
        commentTextField.clear();
        loadComments();
    }

    public void editComment() {
        TreeItem<Comment> selected = commentsTree.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Comment comment = selected.getValue();
        if (comment.getAuthor().getId() != currentUser.getId()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Redaguoti galima tik savo komentarą");
            return;
        }
        comment.setText(commentTextField.getText());
        comment.setEdited(true);
        customHibernate.update(comment);
        loadComments();
    }

    public void deleteComment() {
        TreeItem<Comment> selected = commentsTree.getSelectionModel().getSelectedItem();
        if (selected == null || !isAdmin()) return;
        customHibernate.delete(Comment.class, selected.getValue().getId());
        loadComments();
    }

    private void openScheduleForm(Employee employee) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("schedule-form.fxml"));
        Parent parent = loader.load();
        ScheduleForm scheduleForm = loader.getController();
        scheduleForm.setData(entityManagerFactory, employee);
        showModal(parent, "Darbo laikas - " + employee);
    }

    private void showModal(Parent parent, String title) {
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(parent));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        loadInfo();
    }
}
