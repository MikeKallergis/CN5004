module com.example.cn5004_mk_ergasia {

    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.bootstrapfx.core;

    opens ui to javafx.fxml;

    exports ui;
    exports model;
    exports manager;

}