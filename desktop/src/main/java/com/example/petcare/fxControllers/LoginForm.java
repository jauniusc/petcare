package com.example.petcare.fxControllers;

import com.example.petcare.HelloApplication;
import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.Company;
import com.example.petcare.model.User;
import com.example.petcare.utils.FxUtils;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.security.crypto.bcrypt.BCrypt;
import java.io.IOException;

public class LoginForm {
    public TextField usernameField;
    public PasswordField passwordField;
    public void validateAndLogin() throws IOException {
        CustomHibernate customHibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
        User user = customHibernate.getUserByUsername(usernameField.getText().trim());
        if (user == null || !BCrypt.checkpw(passwordField.getText(), user.getPassword())) {
            FxUtils.generateAlert(Alert.AlertType.ERROR, "Prisijungti nepavyko",
                    "Neteisingas prisijungimo vardas arba slaptažodis");
            return;
        }
        if (user.isBlocked()) {
            FxUtils.generateAlert(Alert.AlertType.ERROR, "Prisijungti nepavyko", "Vartotojas užblokuotas");
            return;
        }
        if (!user.isAdmin() && !(user instanceof Company)) {
            FxUtils.generateAlert(Alert.AlertType.ERROR, "Prisijungti nepavyko",
                    "Šis vartotojas naudoja Android programėlę");
            return;
        }
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-form.fxml"));
        Parent parent = fxmlLoader.load();
        MainForm mainForm = fxmlLoader.getController();
        mainForm.setData(HelloApplication.entityManagerFactory, user);
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setTitle("Pet Care - " + user);
        stage.setScene(new Scene(parent));
        stage.show();
    }
}