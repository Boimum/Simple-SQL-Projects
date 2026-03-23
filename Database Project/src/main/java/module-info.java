module com.example.data_proje {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;



    opens com.example.data_proje to javafx.fxml;
    exports com.example.data_proje;
    exports model;
    opens model to javafx.fxml;
}