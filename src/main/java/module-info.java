module cl.duoc.gamezone.gamezone {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.gamezone.gamezone.utils to javafx.fxml;
    opens cl.duoc.gamezone.gamezone.controller to javafx.fxml;
    opens cl.duoc.gamezone.gamezone.model to javafx.base, javafx.fxml;

    exports cl.duoc.gamezone.gamezone.utils;
}