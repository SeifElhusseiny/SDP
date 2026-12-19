package shelter;

import java.io.IOException;

import shelter.patterns.facade.ShelterFacade;
import shelter.web.WebServer;

public class Main {
    public static void main(String[] args) throws IOException {
        // FACADE: one object sets up the database, factories and services.
        ShelterFacade shelter = new ShelterFacade();
        shelter.start();

        // Web application: REST API + built frontend on http://localhost:8080
        WebServer.start(shelter);
    }
}
