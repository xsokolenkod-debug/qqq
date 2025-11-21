package com.example.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionStage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ClientApplication extends Application {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final TextArea notifications = new TextArea();
    private String currentUser;

    @Override
    public void start(Stage stage) {
        stage.setTitle("TeamBoard Desktop");
        showLogin(stage);
        connectWebSocket();
    }

    private void showLogin(Stage stage) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField username = new TextField();
        PasswordField password = new PasswordField();
        TextField displayName = new TextField();

        Button loginBtn = new Button("Prihlásiť");
        Button registerBtn = new Button("Registrovať");
        Label status = new Label();

        grid.add(new Label("Používateľ"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Heslo"), 0, 1);
        grid.add(password, 1, 1);
        grid.add(new Label("Meno"), 0, 2);
        grid.add(displayName, 1, 2);
        grid.add(new HBox(10, loginBtn, registerBtn), 1, 3);
        grid.add(status, 1, 4);

        loginBtn.setOnAction(e -> {
            if (authenticate("login", username.getText(), password.getText())) {
                currentUser = username.getText();
                showDashboard(stage);
            } else {
                status.setText("Nesprávne údaje");
            }
        });

        registerBtn.setOnAction(e -> {
            if (authenticate("register", username.getText(), password.getText(), displayName.getText())) {
                status.setText("Úspešná registrácia, prihláste sa");
            } else {
                status.setText("Registrácia zlyhala");
            }
        });

        stage.setScene(new Scene(grid, 400, 250));
        stage.show();
    }

    private boolean authenticate(String path, String username, String password) {
        return authenticate(path, username, password, null);
    }

    private boolean authenticate(String path, String username, String password, String displayName) {
        try {
            Map<String, String> payload = Map.of(
                    "username", username,
                    "password", password,
                    "displayName", displayName == null ? "" : displayName
            );
            String body = mapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/auth/" + path))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private void showDashboard(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(buildGroupsTab());
        tabPane.getTabs().add(buildTasksTab());
        tabPane.getTabs().add(buildResourcesTab());
        tabPane.getTabs().add(buildStatsTab());
        tabPane.getTabs().add(buildNotificationsTab());

        Label userLabel = new Label("Prihlásený: " + currentUser);
        root.setTop(userLabel);
        root.setCenter(tabPane);
        stage.setScene(new Scene(root, 800, 600));
    }

    private Tab buildNotificationsTab() {
        notifications.setEditable(false);
        Tab tab = new Tab("Notifikácie", notifications);
        tab.setClosable(false);
        return tab;
    }

    private Tab buildGroupsTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        ListView<String> listView = new ListView<>();
        TextField name = new TextField();
        TextField description = new TextField();
        Button refresh = new Button("Načítať skupiny");
        Button create = new Button("Pridať");

        refresh.setOnAction(e -> listView.getItems().setAll(fetchList("groups")));
        create.setOnAction(e -> {
            sendJson("groups", Map.of("name", name.getText(), "description", description.getText()));
            refresh.fire();
        });

        box.getChildren().addAll(new Label("Skupiny"), refresh, listView, new Label("Názov"), name, new Label("Popis"), description, create);
        Tab tab = new Tab("Skupiny", box);
        tab.setClosable(false);
        return tab;
    }

    private Tab buildTasksTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        ListView<String> listView = new ListView<>();
        TextField title = new TextField();
        TextField description = new TextField();
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("OPEN", "IN_PROGRESS", "DONE");
        status.getSelectionModel().selectFirst();

        Button refresh = new Button("Načítať úlohy");
        Button create = new Button("Pridať");

        refresh.setOnAction(e -> listView.getItems().setAll(fetchList("tasks")));
        create.setOnAction(e -> {
            sendJson("tasks", Map.of(
                    "title", title.getText(),
                    "description", description.getText(),
                    "status", status.getValue()
            ));
            refresh.fire();
        });

        box.getChildren().addAll(new Label("Úlohy"), refresh, listView, new Label("Názov"), title, new Label("Popis"), description, new Label("Stav"), status, create);
        Tab tab = new Tab("Úlohy", box);
        tab.setClosable(false);
        return tab;
    }

    private Tab buildResourcesTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        ListView<String> listView = new ListView<>();
        TextField name = new TextField();
        TextField url = new TextField();
        Button refresh = new Button("Načítať materiály");
        Button create = new Button("Pridať");

        refresh.setOnAction(e -> listView.getItems().setAll(fetchList("resources")));
        create.setOnAction(e -> {
            sendJson("resources", Map.of(
                    "name", name.getText(),
                    "url", url.getText()
            ));
            refresh.fire();
        });

        box.getChildren().addAll(new Label("Zdroje"), refresh, listView, new Label("Názov"), name, new Label("URL"), url, create);
        Tab tab = new Tab("Materiály", box);
        tab.setClosable(false);
        return tab;
    }

    private Tab buildStatsTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        TextArea area = new TextArea();
        area.setEditable(false);
        Button load = new Button("Načítať štatistiky");
        load.setOnAction(e -> area.setText(fetchStats()));
        box.getChildren().addAll(load, area);
        Tab tab = new Tab("Štatistiky", box);
        tab.setClosable(false);
        return tab;
    }

    private List<String> fetchList(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/" + path))
                    .timeout(Duration.ofSeconds(5))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 200) {
                List<Map<String, Object>> raw = mapper.readValue(response.body(), new TypeReference<>() {});
                return raw.stream().map(item -> mapper.convertValue(item, Map.class).toString()).toList();
            }
        } catch (Exception ignored) {
        }
        return List.of();
    }

    private void sendJson(String path, Map<String, ?> data) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/" + path))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(data)))
                    .build();
            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ignored) {
        }
    }

    private String fetchStats() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/stats"))
                    .timeout(Duration.ofSeconds(5))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 200) {
                Map<String, Object> stats = mapper.readValue(response.body(), new TypeReference<>() {});
                return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(stats);
            }
        } catch (Exception ignored) {
        }
        return "Nie je dostupné";
    }

    private void connectWebSocket() {
        httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create("ws://localhost:8080/ws/notifications"), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket webSocket) {
                        webSocket.request(1);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        Platform.runLater(() -> notifications.appendText(data + "\n"));
                        webSocket.request(1);
                        return null;
                    }

                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        Platform.runLater(() -> notifications.appendText("Chyba spojenia: " + error.getMessage() + "\n"));
                    }
                });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
