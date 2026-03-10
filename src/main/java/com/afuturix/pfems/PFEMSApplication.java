package com.afuturix.pfems;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Slf4j
@SpringBootApplication
public class PFEMSApplication {

    @Value("${server.port:9653}")
    private int serverPort;

    public static void main(String[] args) {
        killProcessOnPort(9653);
        SpringApplication.run(PFEMSApplication.class, args);
    }

    //    @EventListener(ApplicationReadyEvent.class)
    public void openSwaggerUI() {
        String swaggerUrl = "http://localhost:" + serverPort + "/swagger-ui.html";
        log.info("🚀 Application started! Opening Swagger UI: {}", swaggerUrl);
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", swaggerUrl).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", swaggerUrl).start();
            } else {
                new ProcessBuilder("xdg-open", swaggerUrl).start();
            }
        } catch (Exception e) {
            log.warn("Could not open Swagger UI in browser: {}", e.getMessage());
        }
    }

    private static void killProcessOnPort(int port) {
        try {
            // Command to find the PID on the specified port (Windows)
            Process process = new ProcessBuilder("cmd", "/c", "netstat -ano | findstr :" + port)
                    .redirectErrorStream(true).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line = reader.readLine();
            if (line != null && line.contains("LISTENING")) {
                // Extract the PID (usually the last part of the netstat output)
                String[] parts = line.split("\\s+");
                String pid = parts[parts.length - 1];

                log.info("Port {} is occupied by PID: {}. Killing it now...", port, pid);

                // Kill the process forcefully
                new ProcessBuilder("taskkill", "/F", "/PID", pid).start().waitFor();

                // Small delay to ensure the OS releases the port
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            log.info("No existing process found on port {} or failed to kill: {}", port, e.getMessage());
        }
    }
}

