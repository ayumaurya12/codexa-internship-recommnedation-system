package com.codexa;

import org.eclipse.jetty.ee10.webapp.WebAppContext;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.util.resource.ResourceFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CodexaServer {
    private CodexaServer() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("CODEXA_PORT", "8080"));
        Path root = webRoot();
        Server server = new Server(port);
        WebAppContext webapp = new WebAppContext();
        webapp.setContextPath("/");
        webapp.setParentLoaderPriority(true);
        webapp.setBaseResource(ResourceFactory.of(server).newResource(root.toUri()));
        server.setHandler(webapp);
        server.start();
        System.out.println("Codexa is running at http://localhost:" + port);
        server.join();
    }

    static Path webRoot() {
        Path source = Path.of("src", "main", "webapp");
        if (Files.exists(source.resolve("WEB-INF").resolve("web.xml"))) {
            return source.toAbsolutePath();
        }
        Path exploded = Path.of("target", "codexa");
        if (Files.exists(exploded.resolve("WEB-INF").resolve("web.xml"))) {
            return exploded.toAbsolutePath();
        }
        throw new IllegalStateException("Cannot find src/main/webapp. Start the server from the project directory.");
    }
}
