module com.example.petcare {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires mysql.connector.j;
    requires java.sql;
    requires java.naming;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires spring.security.crypto;
    opens com.example.petcare to javafx.fxml;
    exports com.example.petcare;
    opens com.example.petcare.fxControllers to javafx.fxml;
    exports com.example.petcare.fxControllers;
    opens com.example.petcare.model to javafx.base, org.hibernate.orm.core;
    exports com.example.petcare.model;
    exports com.example.petcare.utils;
}