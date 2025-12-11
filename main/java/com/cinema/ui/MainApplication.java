package com.cinema.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class MainApplication extends Application {

    private static final String BASE_URL = "http://localhost:8099/api";
    private final RestTemplate restTemplate = new RestTemplate();
    private Stage primaryStage;
    private String userPhone = "";

    // UI компоненты
    private ListView<String> cinemaListView;
    private ListView<String> scheduleListView;
    private GridPane seatsGrid;
    private ListView<String> selectedSeatsListView;
    private TextArea paymentInfoArea;
    private Label timerLabel;
    private ProgressBar paymentProgress;

    // Данные
    private Map<String, Map<String, Object>> cinemaMap = new HashMap<>();
    private Map<String, Map<String, Object>> scheduleMap = new HashMap<>();
    private Map<String, Map<String, Object>> seatMap = new HashMap<>();
    private Map<String, Button> seatButtons = new HashMap<>();
    private List<Map<String, Object>> selectedBookings = new ArrayList<>();
    private Map<String, Object> selectedCinema = null;
    private Map<String, Object> selectedSchedule = null;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Система бронирования и оплаты билетов в кино");

        showLoginScreen();
    }

    private void showLoginScreen() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a237e, #4a148c);");

        VBox loginBox = new VBox(25);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40));
        loginBox.setMaxWidth(450);
        loginBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.95); " +
                "-fx-background-radius: 20; -fx-border-radius: 20; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 25, 0, 0, 0);");

        // Заголовок
        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER);

        VBox titleText = new VBox(5);
        Label mainTitle = new Label("КИНОТЕАТР");
        mainTitle.setFont(Font.font("Arial", 36));
        mainTitle.setTextFill(Color.web("#1a237e"));

        Label subTitle = new Label("Бронирование → Оплата → Билет");
        subTitle.setFont(Font.font("Arial", 14));
        subTitle.setTextFill(Color.GRAY);

        titleText.getChildren().addAll(mainTitle, subTitle);
        titleBox.getChildren().addAll(titleText);

        // Форма входа
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);

        Label phoneLabel = new Label("Ваш номер телефона:");
        phoneLabel.setFont(Font.font("Arial", 16));

        TextField phoneField = new TextField();
        phoneField.setPromptText("+7 (999) 123-4567");
        phoneField.setMaxWidth(300);
        phoneField.setStyle("-fx-font-size: 16px; -fx-padding: 12px; -fx-background-radius: 8;");

        Button loginButton = new Button("Войти в систему");
        loginButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                "-fx-font-size: 16px; -fx-padding: 12px 40px; -fx-background-radius: 8;");
        loginButton.setPrefWidth(300);

        Button testButton = new Button("Проверить соединение");
        testButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        testButton.setPrefWidth(300);

        formBox.getChildren().addAll(phoneLabel, phoneField, loginButton, testButton);

        // Обработчики событий
        loginButton.setOnAction(e -> {
            String phone = phoneField.getText().trim();
            if (phone.isEmpty()) {
                showAlert("Ошибка", "Пожалуйста, введите номер телефона");
                return;
            }
            userPhone = phone;
            showMainScreen();
        });

        testButton.setOnAction(e -> testConnection());

        loginBox.getChildren().addAll(titleBox, new Separator(), formBox);
        root.setCenter(loginBox);

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showMainScreen() {
        BorderPane root = new BorderPane();

        // Верхняя панель
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #1a237e, #283593);");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("СИСТЕМА БРОНИРОВАНИЯ И ОПЛАТЫ БИЛЕТОВ");
        title.setFont(Font.font("Arial", 20));
        title.setTextFill(Color.WHITE);

        Label userInfo = new Label("Телефон: " + userPhone);
        userInfo.setFont(Font.font("Arial", 14));
        userInfo.setTextFill(Color.LIGHTGRAY);

        Button logoutButton = new Button("Выйти");
        logoutButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-background-radius: 5;");
        logoutButton.setOnAction(e -> showLoginScreen());

        HBox.setHgrow(title, Priority.ALWAYS);
        topBar.getChildren().addAll(title, userInfo, logoutButton);
        root.setTop(topBar);

        // Основной контейнер с вкладками
        TabPane mainTabs = new TabPane();

        // Вкладка 1: Выбор кинотеатра
        Tab cinemaTab = createCinemaTab();
        mainTabs.getTabs().add(cinemaTab);

        // Вкладка 2: Выбор сеанса
        Tab scheduleTab = createScheduleTab();
        scheduleTab.setDisable(true);
        mainTabs.getTabs().add(scheduleTab);

        // Вкладка 3: Выбор мест
        Tab seatsTab = createSeatsTab();
        seatsTab.setDisable(true);
        mainTabs.getTabs().add(seatsTab);

        // Вкладка 4: Бронирование и оплата
        Tab paymentTab = createPaymentTab();
        paymentTab.setDisable(true);
        mainTabs.getTabs().add(paymentTab);

        root.setCenter(mainTabs);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);

        loadCinemas();
    }

    private Tab createCinemaTab() {
        Tab tab = new Tab("Выбор кинотеатра");
        tab.setClosable(false);

        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));

        // Информационная панель
        VBox infoPanel = new VBox(15);
        infoPanel.setPadding(new Insets(20));
        infoPanel.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label instruction = new Label("ШАГ 1: ВЫБЕРИТЕ КИНОТЕАТР");
        instruction.setFont(Font.font("Arial", 18));
        instruction.setTextFill(Color.web("#1a237e"));

        Label infoLabel = new Label("Загрузка списка кинотеатров...");
        infoLabel.setFont(Font.font("Arial", 14));

        infoPanel.getChildren().addAll(instruction, infoLabel);
        content.setTop(infoPanel);

        // Список кинотеатров
        VBox centerPanel = new VBox(10);
        centerPanel.setPadding(new Insets(20));

        cinemaListView = new ListView<>();
        cinemaListView.setPrefHeight(400);
        cinemaListView.setStyle("-fx-font-size: 14px; -fx-border-color: #ddd; -fx-border-radius: 5;");

        Button nextButton = new Button("Далее → Выбор сеанса");
        nextButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 10px 30px;");
        nextButton.setDisable(true);

        centerPanel.getChildren().addAll(cinemaListView, nextButton);
        content.setCenter(centerPanel);

        // Обработчик выбора кинотеатра
        cinemaListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && cinemaMap.containsKey(newVal)) {
                selectedCinema = cinemaMap.get(newVal);
                infoLabel.setText("Выбран: " + selectedCinema.get("name"));
                nextButton.setDisable(false);
            }
        });

        nextButton.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
            if (tabPane != null) {
                tabPane.getSelectionModel().select(1);
                tabPane.getTabs().get(1).setDisable(false);
                loadSchedules();
            }
        });

        tab.setContent(content);
        return tab;
    }

    private Tab createScheduleTab() {
        Tab tab = new Tab("Выбор сеанса");
        tab.setClosable(false);

        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));

        // Верхняя панель
        VBox topPanel = new VBox(15);
        topPanel.setPadding(new Insets(20));
        topPanel.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label instruction = new Label("ШАГ 2: ВЫБЕРИТЕ СЕАНС");
        instruction.setFont(Font.font("Arial", 18));
        instruction.setTextFill(Color.web("#1a237e"));

        Label cinemaLabel = new Label();
        cinemaLabel.setFont(Font.font("Arial", 14));

        // Панель выбора даты
        HBox datePanel = new HBox(10);
        datePanel.setAlignment(Pos.CENTER);

        Button todayButton = new Button("Сегодня");
        Button tomorrowButton = new Button("Завтра");
        Button dayAfterButton = new Button("Послезавтра");

        todayButton.setOnAction(e -> loadSchedules(LocalDateTime.now()));
        tomorrowButton.setOnAction(e -> loadSchedules(LocalDateTime.now().plusDays(1)));
        dayAfterButton.setOnAction(e -> loadSchedules(LocalDateTime.now().plusDays(2)));

        datePanel.getChildren().addAll(todayButton, tomorrowButton, dayAfterButton);

        Label scheduleInfoLabel = new Label("Выберите дату для просмотра сеансов");
        scheduleInfoLabel.setFont(Font.font("Arial", 14));

        topPanel.getChildren().addAll(instruction, cinemaLabel, datePanel, scheduleInfoLabel);
        content.setTop(topPanel);

        // Список сеансов
        VBox centerPanel = new VBox(10);
        centerPanel.setPadding(new Insets(20));

        scheduleListView = new ListView<>();
        scheduleListView.setPrefHeight(400);
        scheduleListView.setStyle("-fx-font-size: 14px;");

        HBox buttonPanel = new HBox(20);
        buttonPanel.setAlignment(Pos.CENTER);

        Button backButton = new Button("Назад");
        backButton.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
            if (tabPane != null) {
                tabPane.getSelectionModel().select(0);
            }
        });

        Button nextButton = new Button("Далее → Выбор мест");
        nextButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 16px;");
        nextButton.setDisable(true);

        buttonPanel.getChildren().addAll(backButton, nextButton);
        centerPanel.getChildren().addAll(scheduleListView, buttonPanel);
        content.setCenter(centerPanel);

        // Обновляем название кинотеатра
        if (selectedCinema != null) {
            cinemaLabel.setText("Кинотеатр: " + selectedCinema.get("name"));
        }

        // Обработчик выбора сеанса
        scheduleListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && scheduleMap.containsKey(newVal)) {
                selectedSchedule = scheduleMap.get(newVal);
                scheduleInfoLabel.setText(getScheduleInfo(selectedSchedule));
                nextButton.setDisable(false);
            }
        });

        nextButton.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
            if (tabPane != null) {
                tabPane.getSelectionModel().select(2);
                tabPane.getTabs().get(2).setDisable(false);
                loadSeats();
            }
        });

        tab.setContent(content);
        return tab;
    }

    private Tab createSeatsTab() {
        Tab tab = new Tab("Выбор мест");
        tab.setClosable(false);

        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));

        // Левая панель - схема зала
        VBox leftPanel = new VBox(20);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(800);

        // Экран
        Label screenLabel = new Label("══════════════════════════════════════ ЭКРАН ══════════════════════════════════════");
        screenLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #555; " +
                "-fx-padding: 15px; -fx-background-color: #e0e0e0; -fx-alignment: center;");
        screenLabel.setMaxWidth(Double.MAX_VALUE);

        // Сетка мест
        ScrollPane seatsScroll = new ScrollPane();
        seatsGrid = new GridPane();
        seatsGrid.setHgap(8);
        seatsGrid.setVgap(8);
        seatsGrid.setAlignment(Pos.CENTER);
        seatsGrid.setPadding(new Insets(20));
        seatsScroll.setContent(seatsGrid);
        seatsScroll.setFitToWidth(true);
        seatsScroll.setPrefHeight(400);

        // Легенда
        HBox legend = createLegend();

        leftPanel.getChildren().addAll(screenLabel, seatsScroll, legend);
        content.setLeft(leftPanel);

        // Правая панель - информация и действия
        VBox rightPanel = new VBox(20);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setStyle("-fx-background-color: #f5f5f5; -fx-border-radius: 10; -fx-background-radius: 10;");
        rightPanel.setPrefWidth(350);

        Label sessionTitle = new Label("Информация о сеансе");
        sessionTitle.setFont(Font.font("Arial", 16));

        TextArea sessionInfo = new TextArea();
        sessionInfo.setEditable(false);
        sessionInfo.setWrapText(true);
        sessionInfo.setPrefHeight(150);
        sessionInfo.setStyle("-fx-font-size: 14px;");

        Label cartTitle = new Label("Выбранные места");
        cartTitle.setFont(Font.font("Arial", 16));

        selectedSeatsListView = new ListView<>();
        selectedSeatsListView.setPrefHeight(150);

        Label totalLabel = new Label("Итого: 0 руб");
        totalLabel.setFont(Font.font("Arial", 18));
        totalLabel.setTextFill(Color.RED);

        Button bookButton = new Button("Забронировать места");
        bookButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px;");
        bookButton.setPrefWidth(300);

        Button clearButton = new Button("Очистить выбор");
        clearButton.setOnAction(e -> clearSeatSelection());

        Button backButton = new Button("Назад к сеансам");
        backButton.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
            if (tabPane != null) {
                tabPane.getSelectionModel().select(1);
                clearSeatSelection();
            }
        });

        // Обновляем информацию о сеансе
        if (selectedSchedule != null) {
            sessionInfo.setText(getDetailedScheduleInfo());
        }

        rightPanel.getChildren().addAll(sessionTitle, sessionInfo, cartTitle,
                selectedSeatsListView, totalLabel,
                bookButton, clearButton, backButton);
        content.setRight(rightPanel);

        // Обработчик кнопки бронирования
        bookButton.setOnAction(e -> bookSelectedSeats());

        tab.setContent(content);
        return tab;
    }

    private Tab createPaymentTab() {
        Tab tab = new Tab("Бронирование и оплата");
        tab.setClosable(false);

        BorderPane content = new BorderPane();
        content.setPadding(new Insets(20));

        // Левая панель - информация
        VBox leftPanel = new VBox(20);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(600);

        Label orderTitle = new Label("Ваши бронирования");
        orderTitle.setFont(Font.font("Arial", 20));
        orderTitle.setTextFill(Color.web("#1a237e"));

        paymentInfoArea = new TextArea();
        paymentInfoArea.setEditable(false);
        paymentInfoArea.setWrapText(true);
        paymentInfoArea.setPrefHeight(300);
        paymentInfoArea.setStyle("-fx-font-size: 14px;");

        timerLabel = new Label("Время на оплату: 15:00");
        timerLabel.setFont(Font.font("Arial", 16));
        timerLabel.setTextFill(Color.RED);

        paymentProgress = new ProgressBar(1.0);
        paymentProgress.setPrefWidth(500);
        paymentProgress.setStyle("-fx-accent: #4CAF50;");

        leftPanel.getChildren().addAll(orderTitle, paymentInfoArea, timerLabel, paymentProgress);
        content.setLeft(leftPanel);

        // Правая панель - действия
        VBox rightPanel = new VBox(20);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 10; -fx-background-radius: 10;");
        rightPanel.setPrefWidth(400);

        Label actionTitle = new Label("Действия");
        actionTitle.setFont(Font.font("Arial", 18));

        Button payNowButton = new Button("Оплатить онлайн сейчас");
        payNowButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 16px;");
        payNowButton.setPrefWidth(300);

        Button payLaterButton = new Button("Оплатить позже (в кассе)");
        payLaterButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        payLaterButton.setPrefWidth(300);

        Button cancelButton = new Button("Отменить бронирования");
        cancelButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button backButton = new Button("Назад к местам");
        backButton.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
            if (tabPane != null) {
                tabPane.getSelectionModel().select(2);
            }
        });

        rightPanel.getChildren().addAll(actionTitle, payNowButton, payLaterButton, cancelButton, backButton);
        content.setRight(rightPanel);

        // Обработчики кнопок
        payNowButton.setOnAction(e -> processOnlinePayment());
        payLaterButton.setOnAction(e -> showReservationSuccess());
        cancelButton.setOnAction(e -> cancelBookings());

        tab.setContent(content);
        return tab;
    }

    private HBox createLegend() {
        HBox legend = new HBox(10);
        legend.setAlignment(Pos.CENTER);

        Label freeLabel = createLegendItem("Свободно", "#4CAF50");
        Label selectedLabel = createLegendItem("Выбрано", "#2196F3");
        Label reservedLabel = createLegendItem("Забронировано", "#FFC107");
        Label soldLabel = createLegendItem("Продано", "#f44336");
        Label vipLabel = createLegendItem("VIP", "#9C27B0");

        legend.getChildren().addAll(freeLabel, selectedLabel, reservedLabel, soldLabel, vipLabel);
        return legend;
    }

    private Label createLegendItem(String text, String color) {
        Label label = new Label(text);
        label.setStyle(String.format(
                "-fx-background-color: %s; -fx-text-fill: white; -fx-padding: 8px 12px; " +
                        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-font-size: 12px;",
                color
        ));
        return label;
    }

    private void loadCinemas() {
        new Thread(() -> {
            try {
                String url = BASE_URL + "/cinemas";
                String response = restTemplate.getForObject(url, String.class);
                List<Map<String, Object>> cinemas = parseJsonList(response);

                javafx.application.Platform.runLater(() -> {
                    cinemaListView.getItems().clear();
                    cinemaMap.clear();

                    for (Map<String, Object> cinema : cinemas) {
                        String display = String.format("%s\nАдрес: %s\nТелефон: %s",
                                cinema.get("name"),
                                cinema.get("address"),
                                cinema.get("phone"));

                        cinemaListView.getItems().add(display);
                        cinemaMap.put(display, cinema);
                    }

                    if (cinemas.isEmpty()) {
                        showAlert("Информация", "Кинотеатры не найдены в базе данных");
                    }
                });

            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert("Ошибка", "Не удалось загрузить кинотеатры: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void loadSchedules() {
        loadSchedules(LocalDateTime.now());
    }

    private void loadSchedules(LocalDateTime date) {
        if (selectedCinema == null) return;

        Long cinemaId = Long.parseLong(selectedCinema.get("id").toString());
        String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);

        new Thread(() -> {
            try {
                String url = BASE_URL + "/cinemas/" + cinemaId + "/schedules?date=" + dateStr + "T00:00:00";
                String response = restTemplate.getForObject(url, String.class);
                List<Map<String, Object>> schedules = parseJsonList(response);

                javafx.application.Platform.runLater(() -> {
                    scheduleListView.getItems().clear();
                    scheduleMap.clear();
                    selectedSchedule = null;

                    if (schedules == null || schedules.isEmpty()) {
                        return;
                    }

                    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

                    for (Map<String, Object> schedule : schedules) {
                        String startTimeStr = (String) schedule.get("startTime");
                        LocalDateTime startTime = LocalDateTime.parse(startTimeStr.replace("Z", ""));

                        String display = String.format("%s\n" +
                                        "Время: %s | Цена: %.0f руб | Зал: %s",
                                schedule.get("movieTitle"),
                                startTime.format(timeFormatter),
                                schedule.get("price"),
                                schedule.get("hallName"));

                        scheduleListView.getItems().add(display);
                        scheduleMap.put(display, schedule);
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadSeats() {
        if (selectedSchedule == null) return;

        Long hallId = Long.parseLong(selectedSchedule.get("hallId").toString());

        new Thread(() -> {
            try {
                String url = BASE_URL + "/cinemas/halls/" + hallId + "/seats";
                String response = restTemplate.getForObject(url, String.class);
                List<Map<String, Object>> seats = parseJsonList(response);

                displaySeats(seats);

            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert("Ошибка", "Не удалось загрузить схему мест: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void displaySeats(List<Map<String, Object>> seats) {
        javafx.application.Platform.runLater(() -> {
            try {
                seatsGrid.getChildren().clear();
                seatButtons.clear();
                seatMap.clear();
                selectedBookings.clear();
                selectedSeatsListView.getItems().clear();

                if (seats == null || seats.isEmpty()) {
                    Label noSeatsLabel = new Label("Схема зала недоступна");
                    noSeatsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: red;");
                    seatsGrid.add(noSeatsLabel, 0, 0);
                    return;
                }

                // Группируем места по рядам
                Map<Integer, List<Map<String, Object>>> seatsByRow = new TreeMap<>();
                for (Map<String, Object> seat : seats) {
                    int row = ((Number) seat.get("rowNumber")).intValue();
                    seatsByRow.computeIfAbsent(row, k -> new ArrayList<>()).add(seat);
                }

                int gridRow = 0;
                for (Map.Entry<Integer, List<Map<String, Object>>> entry : seatsByRow.entrySet()) {
                    int rowNum = entry.getKey();

                    // Номер ряда
                    Label rowLabel = new Label("Ряд " + rowNum);
                    rowLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 5px;");
                    seatsGrid.add(rowLabel, 0, gridRow);

                    List<Map<String, Object>> rowSeats = entry.getValue();
                    rowSeats.sort(Comparator.comparing(s -> ((Number) s.get("seatNumber")).intValue()));

                    for (Map<String, Object> seat : rowSeats) {
                        String seatId = seat.get("id").toString();
                        int seatNum = ((Number) seat.get("seatNumber")).intValue();
                        String seatType = (String) seat.get("seatType");
                        String status = (String) seat.get("status");

                        Button seatButton = new Button(String.valueOf(seatNum));
                        seatButton.setPrefSize(45, 45);

                        // Сохраняем связь
                        seatButtons.put(seatId, seatButton);
                        seatMap.put(seatId, seat);

                        // Определяем стиль
                        String style = "-fx-font-weight: bold; -fx-font-size: 14px; ";

                        // VIP места
                        if ("VIP".equals(seatType)) {
                            style += "-fx-border-color: #9C27B0; -fx-border-width: 2px; ";
                        }

                        // Статус места
                        switch (status) {
                            case "AVAILABLE":
                                style += "-fx-background-color: #4CAF50; -fx-text-fill: white;";
                                seatButton.setStyle(style);

                                seatButton.setOnAction(e -> {
                                    toggleSeatSelection(seatButton, seatId, rowNum, seatNum);
                                });
                                break;

                            case "RESERVED":
                                style += "-fx-background-color: #FFC107;";
                                seatButton.setStyle(style);
                                seatButton.setDisable(true);
                                break;

                            case "SOLD":
                                style += "-fx-background-color: #f44336; -fx-text-fill: white;";
                                seatButton.setStyle(style);
                                seatButton.setDisable(true);
                                break;
                        }

                        seatsGrid.add(seatButton, seatNum, gridRow);
                    }
                    gridRow++;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void toggleSeatSelection(Button seatButton, String seatId, int rowNum, int seatNum) {
        String currentStyle = seatButton.getStyle();

        if (currentStyle.contains("#2196F3")) {
            // Убираем из выбора
            selectedBookings.removeIf(b -> b.get("seatId").toString().equals(seatId));

            Map<String, Object> seat = seatMap.get(seatId);
            String seatType = (String) seat.get("seatType");

            String newStyle = "-fx-font-weight: bold; -fx-font-size: 14px; " +
                    "-fx-background-color: #4CAF50; -fx-text-fill: white; ";
            if ("VIP".equals(seatType)) {
                newStyle += "-fx-border-color: #9C27B0; -fx-border-width: 2px;";
            }

            seatButton.setStyle(newStyle);
            selectedSeatsListView.getItems().remove("Ряд " + rowNum + ", Место " + seatNum);

        } else {
            // Добавляем в выбор
            Map<String, Object> bookingInfo = new HashMap<>();
            bookingInfo.put("seatId", seatId);
            bookingInfo.put("rowNumber", rowNum);
            bookingInfo.put("seatNumber", seatNum);
            bookingInfo.put("seatType", seatMap.get(seatId).get("seatType"));
            bookingInfo.put("movieTitle", selectedSchedule.get("movieTitle"));
            bookingInfo.put("cinemaName", selectedSchedule.get("cinemaName"));
            bookingInfo.put("hallName", selectedSchedule.get("hallName"));
            bookingInfo.put("price", selectedSchedule.get("price"));
            bookingInfo.put("scheduleId", selectedSchedule.get("id"));

            selectedBookings.add(bookingInfo);

            seatButton.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; " +
                    "-fx-background-color: #2196F3; -fx-text-fill: white; " +
                    (seatButton.getStyle().contains("#9C27B0") ?
                            "-fx-border-color: #9C27B0; -fx-border-width: 2px;" : ""));
            selectedSeatsListView.getItems().add("Ряд " + rowNum + ", Место " + seatNum);
        }

        updateTotalPrice();
    }

    private void clearSeatSelection() {
        // Сбрасываем стили всех выбранных мест
        for (Map<String, Object> booking : selectedBookings) {
            String seatId = booking.get("seatId").toString();
            Button seatButton = seatButtons.get(seatId);
            if (seatButton != null) {
                Map<String, Object> seat = seatMap.get(seatId);
                String seatType = (String) seat.get("seatType");

                String style = "-fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-background-color: #4CAF50; -fx-text-fill: white; ";
                if ("VIP".equals(seatType)) {
                    style += "-fx-border-color: #9C27B0; -fx-border-width: 2px;";
                }

                seatButton.setStyle(style);
            }
        }

        selectedBookings.clear();
        selectedSeatsListView.getItems().clear();
        updateTotalPrice();
    }

    private void updateTotalPrice() {
        double total = 0;
        for (Map<String, Object> booking : selectedBookings) {
            total += Double.parseDouble(booking.get("price").toString());
        }

        // Находим и обновляем label
        Tab seatsTab = getTab(2);
        if (seatsTab != null) {
            BorderPane content = (BorderPane) seatsTab.getContent();
            VBox rightPanel = (VBox) content.getRight();

            for (var node : rightPanel.getChildren()) {
                if (node instanceof Label label && label.getText().startsWith("Итого:")) {
                    label.setText(String.format("Итого: %.0f руб", total));
                    break;
                }
            }
        }
    }

    private void bookSelectedSeats() {
        if (selectedSchedule == null) {
            showAlert("Ошибка", "Сначала выберите сеанс");
            return;
        }

        if (selectedBookings.isEmpty()) {
            showAlert("Ошибка", "Выберите хотя бы одно место");
            return;
        }

        new Thread(() -> {
            try {
                List<Map<String, Object>> successfulBookings = new ArrayList<>();
                List<Map<String, Object>> failedBookings = new ArrayList<>();

                for (Map<String, Object> bookingInfo : selectedBookings) {
                    Long scheduleId = Long.parseLong(selectedSchedule.get("id").toString());
                    Long seatId = Long.parseLong(bookingInfo.get("seatId").toString());

                    Map<String, Object> request = new HashMap<>();
                    request.put("scheduleId", scheduleId);
                    request.put("seatId", seatId);
                    request.put("userPhone", userPhone);

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

                    ResponseEntity<Map> response = restTemplate.exchange(
                            BASE_URL + "/bookings/reserve",
                            HttpMethod.POST,
                            entity,
                            Map.class);

                    if (response.getStatusCode() == HttpStatus.OK) {
                        Map<String, Object> responseBody = response.getBody();
                        if (responseBody != null && Boolean.TRUE.equals(responseBody.get("success"))) {
                            Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                            bookingInfo.put("bookingId", data.get("bookingId"));
                            bookingInfo.put("expiresAt", data.get("expiresAt"));
                            successfulBookings.add(bookingInfo);
                        } else {
                            failedBookings.add(bookingInfo);
                        }
                    } else {
                        failedBookings.add(bookingInfo);
                    }
                }

                javafx.application.Platform.runLater(() -> {
                    if (!successfulBookings.isEmpty()) {
                        selectedBookings = successfulBookings;

                        // Переходим на вкладку оплаты
                        TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
                        if (tabPane != null) {
                            tabPane.getSelectionModel().select(3);
                            tabPane.getTabs().get(3).setDisable(false);
                            updatePaymentInfo();
                            startPaymentTimer();
                        }
                    }

                    if (!failedBookings.isEmpty()) {
                        showAlert("Внимание",
                                "Успешно забронировано: " + successfulBookings.size() +
                                        "\nНе удалось забронировать: " + failedBookings.size());
                    }
                });

            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert("Ошибка", "Ошибка при бронировании: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void updatePaymentInfo() {
        if (selectedBookings.isEmpty()) {
            paymentInfoArea.setText("Нет активных бронирований");
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("ВАШИ БРОНИРОВАНИЯ\n\n");

        double totalAmount = 0;
        LocalDateTime earliestExpiry = null;

        for (Map<String, Object> booking : selectedBookings) {
            info.append("Фильм: ").append(booking.get("movieTitle")).append("\n");
            info.append("Кинотеатр: ").append(booking.get("cinemaName")).append("\n");
            info.append("Зал: ").append(booking.get("hallName")).append("\n");
            info.append("Место: Ряд ").append(booking.get("rowNumber"))
                    .append(", Место ").append(booking.get("seatNumber")).append("\n");
            info.append("Цена: ").append(booking.get("price")).append(" руб\n");
            info.append("Бронь #").append(booking.get("bookingId")).append("\n");

            if (booking.get("expiresAt") != null) {
                String expiresStr = booking.get("expiresAt").toString();
                LocalDateTime expires = LocalDateTime.parse(expiresStr.replace("Z", ""));
                info.append("Оплатить до: ").append(expires.format(
                        DateTimeFormatter.ofPattern("HH:mm"))).append("\n");

                if (earliestExpiry == null || expires.isBefore(earliestExpiry)) {
                    earliestExpiry = expires;
                }
            }

            info.append("--------------------\n");

            totalAmount += Double.parseDouble(booking.get("price").toString());
        }

        info.append("\nИТОГО К ОПЛАТЕ: ").append(totalAmount).append(" руб\n");
        info.append("Телефон: ").append(userPhone).append("\n");
        info.append("\nДля завершения покупки оплатите бронирование\n");
        info.append("в течение 15 минут.");

        paymentInfoArea.setText(info.toString());
    }

    private void startPaymentTimer() {
        if (selectedBookings.isEmpty()) return;

        // Находим самое раннее время истечения
        LocalDateTime earliestExpiry = null;
        for (Map<String, Object> booking : selectedBookings) {
            if (booking.get("expiresAt") != null) {
                String expiresStr = booking.get("expiresAt").toString();
                LocalDateTime expires = LocalDateTime.parse(expiresStr.replace("Z", ""));
                if (earliestExpiry == null || expires.isBefore(earliestExpiry)) {
                    earliestExpiry = expires;
                }
            }
        }

        if (earliestExpiry == null) return;

        LocalDateTime finalEarliestExpiry = earliestExpiry;
        new Thread(() -> {
            try {
                while (true) {
                    LocalDateTime now = LocalDateTime.now();
                    if (now.isAfter(finalEarliestExpiry)) {
                        javafx.application.Platform.runLater(() -> {
                            showAlert("Время истекло", "Время на оплату бронирования истекло");
                            showMainScreen();
                        });
                        break;
                    }

                    long secondsLeft = ChronoUnit.SECONDS.between(now, finalEarliestExpiry);
                    long minutes = secondsLeft / 60;
                    long seconds = secondsLeft % 60;

                    double progress = secondsLeft / (15.0 * 60.0); // 15 минут в секундах

                    javafx.application.Platform.runLater(() -> {
                        timerLabel.setText(String.format("Время на оплату: %02d:%02d", minutes, seconds));
                        paymentProgress.setProgress(progress);

                        // Меняем цвет в зависимости от времени
                        if (progress < 0.25) {
                            paymentProgress.setStyle("-fx-accent: #f44336;");
                        } else if (progress < 0.5) {
                            paymentProgress.setStyle("-fx-accent: #FF9800;");
                        } else {
                            paymentProgress.setStyle("-fx-accent: #4CAF50;");
                        }
                    });

                    Thread.sleep(1000); // Обновляем каждую секунду
                }
            } catch (InterruptedException e) {
                // Таймер прерван
            }
        }).start();
    }

    private void processOnlinePayment() {
        showAlert("Онлайн оплата",
                "Для демонстрации:\n\n" +
                        "1. Бронирование создано успешно\n" +
                        "2. В реальном приложении здесь была бы\n" +
                        "   интеграция с платежной системой\n" +
                        "3. Билеты придут по SMS после оплаты\n\n" +
                        "Ваш телефон: " + userPhone);
    }

    private void showReservationSuccess() {
        StringBuilder info = new StringBuilder();
        info.append("БРОНИРОВАНИЕ СОЗДАНО!\n\n");
        info.append("Забронировано мест: ").append(selectedBookings.size()).append("\n\n");

        double totalAmount = 0;
        for (Map<String, Object> booking : selectedBookings) {
            info.append("Место: Ряд ").append(booking.get("rowNumber"))
                    .append(", Место ").append(booking.get("seatNumber")).append("\n");
            info.append("Фильм: ").append(booking.get("movieTitle")).append("\n");
            info.append("Цена: ").append(booking.get("price")).append(" руб\n");
            info.append("--------------------\n");

            totalAmount += Double.parseDouble(booking.get("price").toString());
        }

        info.append("\nИтого к оплате: ").append(totalAmount).append(" руб\n");
        info.append("Время на оплату: 15 минут\n");
        info.append("Ваш телефон: ").append(userPhone).append("\n");
        info.append("\nДля завершения покупки:\n");
        info.append("1. Оплатите в кассе кинотеатра\n");
        info.append("2. Покажите номер брони\n");
        info.append("3. Получите бумажные билеты\n");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Бронирование создано");
        alert.setHeaderText("Оплатите в кассе кинотеатра");

        TextArea textArea = new TextArea(info.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefSize(500, 400);

        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();

        showMainScreen();
    }

    private void cancelBookings() {
        showAlert("Отмена",
                "В реальном приложении здесь была бы\n" +
                        "функция отмены бронирования через API.\n\n" +
                        "Для демонстрации просто вернитесь\n" +
                        "к выбору мест.");

        TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
        if (tabPane != null) {
            tabPane.getSelectionModel().select(2);
        }
    }

    private String getScheduleInfo(Map<String, Object> schedule) {
        String startTimeStr = (String) schedule.get("startTime");
        LocalDateTime startTime = LocalDateTime.parse(startTimeStr.replace("Z", ""));

        return String.format("Выбран сеанс:\nФильм: %s\nВремя: %s | Цена: %.0f руб",
                schedule.get("movieTitle"),
                startTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                schedule.get("price"));
    }

    private String getDetailedScheduleInfo() {
        if (selectedSchedule == null) return "";

        String startTimeStr = (String) selectedSchedule.get("startTime");
        LocalDateTime startTime = LocalDateTime.parse(startTimeStr.replace("Z", ""));

        return String.format(
                "Фильм: %s\n\n" +
                        "Дата: %s\n" +
                        "Время: %s\n" +
                        "Цена: %.0f руб/место\n" +
                        "Кинотеатр: %s\n" +
                        "Зал: %s\n\n" +
                        "Ваш телефон: %s",
                selectedSchedule.get("movieTitle"),
                startTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                selectedSchedule.get("price"),
                selectedSchedule.get("cinemaName"),
                selectedSchedule.get("hallName"),
                userPhone
        );
    }

    private Tab getTab(int index) {
        TabPane tabPane = (TabPane) primaryStage.getScene().getRoot().lookup(".tab-pane");
        if (tabPane != null && tabPane.getTabs().size() > index) {
            return tabPane.getTabs().get(index);
        }
        return null;
    }

    private void testConnection() {
        new Thread(() -> {
            try {
                ResponseEntity<String> response = restTemplate.getForEntity(
                        BASE_URL + "/health", String.class);

                javafx.application.Platform.runLater(() -> {
                    if (response.getStatusCode() == HttpStatus.OK) {
                        showAlert("Соединение установлено",
                                "Сервер работает корректно!");
                    }
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert("Ошибка соединения",
                            "Не удалось подключиться к серверу");
                });
            }
        }).start();
    }

    private List<Map<String, Object>> parseJsonList(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void showAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}