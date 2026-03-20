module com.pfm.baccalaureat {

    /* =======================
       JavaFX
       ======================= */
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    /* =======================
       Java standard
       ======================= */
    requires java.sql;
    requires java.net.http;

    /* =======================
       JSON
       ======================= */
    requires com.google.gson;

    /* =======================
       FXML reflection
       ======================= */
    opens com.pfm.baccalaureat.controller to javafx.fxml;

    /* =======================
       Exports application
       ======================= */
    exports com.pfm.baccalaureat.app;
    exports com.pfm.baccalaureat.controller;

    /* =======================
       Model
       ======================= */
    exports com.pfm.baccalaureat.model.entities;
    exports com.pfm.baccalaureat.model.dao;
    exports com.pfm.baccalaureat.model.services;

    /* =======================
       Utils
       ======================= */
    exports com.pfm.baccalaureat.util;

    /* =======================
       Multijoueur 
       ======================= */
    exports com.pfm.baccalaureat.multiplayer.client;
    exports com.pfm.baccalaureat.multiplayer.server;
    

    exports com.pfm.baccalaureat.multiplayer.protocol;
    exports com.pfm.baccalaureat.multiplayer.net;
}
