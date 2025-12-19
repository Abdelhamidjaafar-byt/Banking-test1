package com.bank;

import com.bank.service.ApiConsole;
import com.bank.service.RealDateProvider;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class BankServer {
    private static Account account;
    private static ApiConsole apiConsole;

    public static void main(String[] args) throws IOException {
        apiConsole = new ApiConsole();
        // Using RealDateProvider so dates are current. 
        // For strictly testing the prompt scenario, one would use MockDateProvider, 
        // but for a live API, real dates make more sense.
        account = new Account(new RealDateProvider(), apiConsole);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/deposit", new DepositHandler());
        server.createContext("/withdraw", new WithdrawHandler());
        server.createContext("/statement", new StatementHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Server started on port 8080");
        System.out.println("Endpoints:");
        System.out.println("  POST /deposit?amount=X");
        System.out.println("  POST /withdraw?amount=X");
        System.out.println("  GET  /statement");
    }

    static class DepositHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("OPTIONS".equals(t.getRequestMethod())) {
                sendResponse(t, 204, "");
                return;
            }
            if ("POST".equals(t.getRequestMethod())) {
                try {
                    Map<String, String> params =  queryToMap(t.getRequestURI().getQuery());
                    if (params.containsKey("amount")) {
                        int amount = Integer.parseInt(params.get("amount"));
                        account.deposit(amount);
                        String response = "Deposited: " + amount;
                        sendResponse(t, 200, response);
                    } else {
                        sendResponse(t, 400, "Missing 'amount' query parameter");
                    }
                } catch (Exception e) {
                   e.printStackTrace();
                   sendResponse(t, 500, "Internal Error: " + e.getMessage());
                }
            } else {
                sendResponse(t, 405, "Method Not Allowed");
            }
        }
    }

    static class WithdrawHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("OPTIONS".equals(t.getRequestMethod())) {
                sendResponse(t, 204, "");
                return;
            }
             if ("POST".equals(t.getRequestMethod())) {
                try {
                    Map<String, String> params =  queryToMap(t.getRequestURI().getQuery());
                    if (params.containsKey("amount")) {
                        int amount = Integer.parseInt(params.get("amount"));
                        account.withdraw(amount);
                        String response = "Withdrawn: " + amount;
                        sendResponse(t, 200, response);
                    } else {
                        sendResponse(t, 400, "Missing 'amount' query parameter");
                    }
                } catch (Exception e) {
                   e.printStackTrace();
                   sendResponse(t, 500, "Internal Error: " + e.getMessage());
                }
            } else {
                sendResponse(t, 405, "Method Not Allowed");
            }
        }
    }

    static class StatementHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("OPTIONS".equals(t.getRequestMethod())) {
                sendResponse(t, 204, "");
                return;
            }
            // We want to capture the output of printStatement
            // Since account uses apiConsole, calling it will populate the buffer
            // We need to synchronize since this is single global state
            synchronized (apiConsole) {
                // Clear any previous garbage (though logic should keep it clean)
                apiConsole.readAndClear(); 
                
                account.printStatement();
                
                String response = apiConsole.readAndClear();
                sendResponse(t, 200, response);
            }
        }
    }

    private static void sendResponse(HttpExchange t, int statusCode, String response) throws IOException {
        t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        t.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS, PUT, DELETE");
        t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
        t.sendResponseHeaders(statusCode, response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static Map<String, String> queryToMap(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null) return result;
        for (String param : query.split("&")) {
            String[] entry = param.split("=");
            if (entry.length > 1) {
                result.put(entry[0], entry[1]);
            } else {
                result.put(entry[0], "");
            }
        }
        return result;
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if ("/".equals(path)) {
                path = "/index.html";
            }
            
            // Security check to prevent directory traversal
            if (path.contains("..")) {
                sendResponse(t, 403, "Forbidden");
                return;
            }

            // Simple mime type detection
            String mimeType = "text/plain";
            if (path.endsWith(".html")) mimeType = "text/html";
            else if (path.endsWith(".css")) mimeType = "text/css";
            else if (path.endsWith(".js")) mimeType = "application/javascript";

            // Try to load from local file system (dev mode)
            java.nio.file.Path file = java.nio.file.Paths.get("src/main/resources/web" + path);
            if (java.nio.file.Files.exists(file) && !java.nio.file.Files.isDirectory(file)) {
                 byte[] bytes = java.nio.file.Files.readAllBytes(file);
                 t.getResponseHeaders().set("Content-Type", mimeType);
                 t.sendResponseHeaders(200, bytes.length);
                 OutputStream os = t.getResponseBody();
                 os.write(bytes);
                 os.close();
            } else {
                String response = "404 (Not Found)\n";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }
}
