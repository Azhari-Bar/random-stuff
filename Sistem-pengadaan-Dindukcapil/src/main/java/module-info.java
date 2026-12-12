module dindukcapil {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires com.h2database;
    requires java.naming;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.poi.scratchpad;
    requires jbcrypt;
    
    exports com.mycompany.dindukcapil;
    exports com.mycompany.dindukcapil.views;
    exports com.mycompany.dindukcapil.models;
    exports com.mycompany.dindukcapil.components;
    exports com.mycompany.dindukcapil.dao;
    exports com.mycompany.dindukcapil.util;
    
    opens com.mycompany.dindukcapil.models to org.hibernate.orm.core;
}