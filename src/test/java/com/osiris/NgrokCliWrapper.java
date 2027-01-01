package com.osiris;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A Java wrapper for the Ngrok Command Line Interface (CLI).
 * This class allows for programmatic execution and management of ngrok commands and tunnels.
 */

/**
 * A Java wrapper for the Ngrok Command Line Interface (CLI).
 * This class allows for programmatic execution and management of ngrok commands and tunnels.
 */
public class NgrokCliWrapper {

    private final String ngrokPath;
    private static final int STARTUP_TIMEOUT_MS = 10000; // 10 seconds

    /**
     * Represents an active ngrok tunnel.
     * This object holds the details of the tunnel and provides a method to close it.
     */
    public static class Tunnel {
        private final String publicUrl;
        private final String localUrl;
        private final String name;
        private final Process process;

        Tunnel(String publicUrl, String localUrl, String name, Process process) {
            this.publicUrl = publicUrl;
            this.localUrl = localUrl;
            this.name = name;
            this.process = process;
        }

        /**
         * Gets the public URL of the tunnel.
         * This is the internet-accessible URL that forwards to your local service.
         * e.g., "https://1a2b-3c4d.ngrok-free.app" or "tcp://0.tcp.ngrok.io:12345"
         * @return The public URL as a String.
         */
        public String getPublicUrl() {
            return publicUrl;
        }

        /**
         * Gets the local URL the tunnel is forwarding to.
         * e.g., "http://localhost:8080"
         * @return The local URL as a String.
         */
        public String getLocalUrl() {
            return localUrl;
        }

        /**
         * Gets the name of the tunnel session.
         * @return The name of the tunnel.
         */
        public String getName() {
            return name;
        }

        /**
         * Closes the tunnel by terminating the underlying ngrok process.
         */
        public void close() {
            if (process.isAlive()) {
                process.destroy();
            }
        }

        @Override
        public String toString() {
            return "Tunnel{" +
                    "name='" + name + '\'' +
                    ", publicUrl='" + publicUrl + '\'' +
                    ", localUrl='" + localUrl + '\'' +
                    '}';
        }
    }


    /**
     * Constructs an NgrokCliWrapper with the default ngrok path ("ngrok").
     * Assumes "ngrok" is in the system's PATH.
     */
    public NgrokCliWrapper() {
        this.ngrokPath = "ngrok";
    }

    /**
     * Constructs an NgrokCliWrapper with a specified path to the ngrok executable.
     *
     * @param ngrokPath The full path to the ngrok executable.
     */
    public NgrokCliWrapper(String ngrokPath) {
        this.ngrokPath = ngrokPath;
    }

    /**
     * Executes a short-lived ngrok command and returns the output.
     *
     * @param command The ngrok command and its arguments.
     * @return The output from the command execution.
     */
    private String executeCommandAndWait(List<String> command) throws IOException, InterruptedException {
        List<String> commandWithNgrok = new ArrayList<>();
        commandWithNgrok.add(ngrokPath);
        commandWithNgrok.addAll(command);

        ProcessBuilder processBuilder = new ProcessBuilder(commandWithNgrok);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }

        process.waitFor();
        return output.toString();
    }

    /**
     * Prints author and licensing information.
     *
     * @return The credits and license information.
     */
    public String credits() throws IOException, InterruptedException {
        return executeCommandAndWait(ListUtils.of("credits"));
    }

    /**
     * Prints the version string.
     *
     * @return The ngrok version string.
     */
    public String version() throws IOException, InterruptedException {
        return executeCommandAndWait(ListUtils.of("version"));
    }

    /**
     * Updates ngrok to the latest version.
     *
     * @return The output of the update command.
     */
    public String update() throws IOException, InterruptedException {
        return executeCommandAndWait(ListUtils.of("update"));
    }

    /**
     * Provides access to configuration commands.
     *
     * @return A {@link Config} object for chaining config commands.
     */
    public Config config() {
        return new Config();
    }

    /**
     * Provides access to the http command builder.
     *
     * @param port The port to expose.
     * @return An {@link HttpTunnelBuilder} for creating an HTTP tunnel.
     */
    public HttpTunnelBuilder http(int port) {
        return new HttpTunnelBuilder("http://localhost:" + port);
    }

    /**
     * Provides access to the http command builder.
     *
     * @param address The address (e.g., "host:port") to expose.
     * @return An {@link HttpTunnelBuilder} for creating an HTTP tunnel.
     */
    public HttpTunnelBuilder http(String address) {
        return new HttpTunnelBuilder(address);
    }

    /**
     * Provides access to the tcp command builder.
     *
     * @param port The port for the TCP tunnel.
     * @return A {@link TcpTunnelBuilder} for creating a TCP tunnel.
     */
    public TcpTunnelBuilder tcp(int port) {
        return new TcpTunnelBuilder(String.valueOf(port));
    }

    /**
     * Provides access to the tls command builder.
     *
     * @param port The port for the TLS tunnel.
     * @return A {@link TlsTunnelBuilder} for creating a TLS tunnel.
     */
    public TlsTunnelBuilder tls(int port) {
        return new TlsTunnelBuilder(String.valueOf(port));
    }

    /**
     * Starts tunnels by name from the configuration file.
     * Note: This method is not yet implemented to return individual Tunnel objects.
     * @param tunnelNames The names of the tunnels to start.
     * @return The raw output of the start command.
     */
    public String start(String... tunnelNames) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add("start");
        command.addAll(Arrays.asList(tunnelNames));
        // This would need to be updated to manage multiple processes and parse multiple URLs
        // to return a List<Tunnel>. For now, it executes and waits.
        return executeCommandAndWait(command);
    }

    /**
     * Inner class for handling 'config' subcommands.
     */
    public class Config {
        public String addApiKey(String apiKey) throws IOException, InterruptedException {
            return executeCommandAndWait(Arrays.asList("config", "add-api-key", apiKey));
        }

        public String addAuthToken(String authToken) throws IOException, InterruptedException {
            return executeCommandAndWait(Arrays.asList("config", "add-authtoken", authToken));
        }

        public String check() throws IOException, InterruptedException {
            return executeCommandAndWait(ListUtils.of("config", "check"));
        }

        public String edit() throws IOException, InterruptedException {
            return executeCommandAndWait(ListUtils.of("config", "edit"));
        }
    }

    /**
     * Abstract base builder for tunnel commands.
     */
    public abstract class TunnelBuilder<T extends TunnelBuilder<T>> {
        protected final List<String> command = new ArrayList<>();
        protected String localAddress;

        protected TunnelBuilder(String commandName, String address) {
            this.command.add(commandName);
            this.command.add("--log=stdout"); // Force log output to stdout for parsing
            this.command.add(address);
            this.localAddress = address;
        }

        public T withConfig(String configPath) {
            command.add("--config");
            command.add(configPath);
            return self();
        }

        /**
         * Starts the tunnel and returns a management object.
         *
         * @return A {@link Tunnel} object representing the active tunnel.
         * @throws IOException if the ngrok process fails to start or the URL is not found.
         */
        public Tunnel start() throws IOException {
            List<String> finalCommand = new ArrayList<>();
            finalCommand.add(ngrokPath);
            finalCommand.addAll(this.command);

            ProcessBuilder processBuilder = new ProcessBuilder(finalCommand);
            Process process = processBuilder.start();

            // Patterns to find the tunnel details in ngrok's output
            Pattern urlPattern = Pattern.compile("url=(https?://[\\w.-]+|tcp://[\\w.:-]+)");
            Pattern namePattern = Pattern.compile("name=([\\w-]+)");

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String publicUrl = null;
                String name = "default";
                String line;
                long startTime = System.currentTimeMillis();

                while ((line = reader.readLine()) != null) {
                    Matcher urlMatcher = urlPattern.matcher(line);
                    if (urlMatcher.find()) {
                        publicUrl = urlMatcher.group(1);
                    }

                    Matcher nameMatcher = namePattern.matcher(line);
                    if (nameMatcher.find()) {
                        name = nameMatcher.group(1);
                    }

                    // If we have the URL, we have what we need. Break and return.
                    if (publicUrl != null) {
                        return new Tunnel(publicUrl, this.localAddress, name, process);
                    }

                    // Timeout if ngrok doesn't start properly
                    if (System.currentTimeMillis() - startTime > STARTUP_TIMEOUT_MS) {
                        process.destroy();
                        throw new IOException("Ngrok tunnel startup timed out.");
                    }
                }
            } catch (IOException e) {
                process.destroy();
                throw e;
            }

            // If the loop finishes without finding the URL
            process.destroy();
            throw new IOException("Could not retrieve tunnel URL from ngrok. Is it installed and authenticated?");
        }


        @SuppressWarnings("unchecked")
        protected T self() {
            return (T) this;
        }
    }

    /**
     * Builder for 'ngrok http' commands.
     */
    public class HttpTunnelBuilder extends TunnelBuilder<HttpTunnelBuilder> {
        private HttpTunnelBuilder(String address) {
            super("http", address);
        }

        public HttpTunnelBuilder withAuthToken(String credentials) {
            command.add("--authtoken=" + credentials);
            return this;
        }

        public HttpTunnelBuilder withBasicAuth(String credentials) {
            command.add("--basic-auth=" + credentials);
            return this;
        }

        public HttpTunnelBuilder withHostHeader(String hostHeader) {
            command.add("--host-header=" + hostHeader);
            return this;
        }

        public HttpTunnelBuilder withDomain(String domain) {
            command.add("--domain=" + domain);
            return this;
        }
    }

    /**
     * Builder for 'ngrok tcp' commands.
     */
    public class TcpTunnelBuilder extends TunnelBuilder<TcpTunnelBuilder> {
        private TcpTunnelBuilder(String port) {
            super("tcp", port);
        }
        public TcpTunnelBuilder withRemoteAddr(String remoteAddr) {
            command.add("--remote-addr=" + remoteAddr);
            return this;
        }
    }

    /**
     * Builder for 'ngrok tls' commands.
     */
    public class TlsTunnelBuilder extends TunnelBuilder<TlsTunnelBuilder> {
        private TlsTunnelBuilder(String port) {
            super("tls", port);
        }
    }


    public static void main(String[] args) {
        NgrokCliWrapper ngrok = new NgrokCliWrapper();
        Tunnel tunnel = null;
        try {
            System.out.println("Ngrok Version: " + ngrok.version().trim());

            // Start an HTTP tunnel on port 8080
            System.out.println("Starting HTTP tunnel on port 8080...");
            tunnel = ngrok.http(8080).start();

            System.out.println("Tunnel started successfully!");
            System.out.println(" >> " + tunnel);
            System.out.println(" >> Public URL: " + tunnel.getPublicUrl());

            // The tunnel is now active. Your application can proceed.
            // For example, you could pass tunnel.getPublicUrl() to a webhook registration service.
            System.out.println("\nTunnel will remain open for 20 seconds...");
            Thread.sleep(20000); // Keep the application running

        } catch (IOException e) {
            System.err.println("Error starting ngrok tunnel: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (tunnel != null) {
                System.out.println("\nClosing tunnel...");
                tunnel.close();
                System.out.println("Tunnel closed.");
            }
        }
    }
}