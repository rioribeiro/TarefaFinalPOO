//DEPS io.javelit:javelit:0.89.0
//DEPS com.google.code.gson:gson:2.13.2
//SOURCES model/*.java
//SOURCES service/*.java
//SOURCES template/*.java

import io.javelit.core.Server;
import service.Service;
import template.IndexUI;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        Server.builder(() -> {
            Service.inicializar();
            IndexUI.main();
        }, 8080).build().start();
    }
}
