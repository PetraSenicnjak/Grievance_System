module hr.java.fx.grievancesystemjavafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires jbcrypt;
    requires ch.qos.logback.classic;
    requires org.slf4j;


    opens hr.java.fx to javafx.fxml;
    exports hr.java.fx;
    exports hr.java.fx.controller;
    opens hr.java.fx.controller to javafx.fxml;
    opens hr.java.fx.controller.admin to javafx.fxml;
    opens hr.java.fx.controller.user to javafx.fxml;
    exports hr.java.fx.controller.admin;
    exports hr.java.fx.controller.user;
    exports hr.java.fx.company.model;
    exports hr.java.fx.company.enumeration;

}