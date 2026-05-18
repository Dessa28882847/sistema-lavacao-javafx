module module.Main {
    requires javafx.controls;
    requires javafx.fxml;
    requires atlantafx.base;
    requires java.sql;
    requires java.desktop;
    requires java.logging;
    opens br.edu.ifsc.fln to javafx.fxml;
    opens br.edu.ifsc.fln.controller to javafx.fxml;
    opens br.edu.ifsc.fln.model.domain to javafx.base;
    exports br.edu.ifsc.fln;

    // Adicione estas linhas para JasperReports
//    requires net.sf.jasperreports.engine;
//    requires net.sf.jasperreports.view; // Necessário para JasperViewer
    // Se tiver outras dependências como iText, Apache POI que também foram modularizadas:
//    requires com.itextpdf; // ou o nome correto do módulo para iText
//    requires net.sf.jasperreports.view;

    requires org.apache.poi.poi; // ou o nome correto do módulo para POI
    requires org.apache.poi.ooxml;
    requires jasperreports; // ou o nome correto do módulo para POI OOXML
    // Adicione quaisquer outros módulos que correspondam às dependências do seu pom.xml

    // Exportar seus pacotes onde estão os controllers, modelos, etc.
    exports br.edu.ifsc.fln.controller;
    exports br.edu.ifsc.fln.model.domain;
    exports br.edu.ifsc.fln.model.dao;
    // E quaisquer outros pacotes que você expõe para o JavaFX ou outras partes do sistema
}