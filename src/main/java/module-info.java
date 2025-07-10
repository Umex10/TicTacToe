module at.fhj.msd {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires javafx.web;
    requires com.google.gson;

    opens at.fhj.msd to javafx.fxml;
    opens at.fhj.msd.controller to javafx.fxml;


    exports at.fhj.msd;
}
