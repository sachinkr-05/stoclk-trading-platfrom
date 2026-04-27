import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.*;

public class Main extends Application {

    Map<String, Double> market = new HashMap<>();
    Map<String, Integer> portfolio = new HashMap<>();
    double balance = 100000;

    TextArea output;
    Label balanceLabel;

    @Override
    public void start(Stage stage) {

        // Market Data
        market.put("TCS", 3500.0);
        market.put("INFY", 1500.0);
        market.put("RELIANCE", 2500.0);

        // UI Components
        ComboBox<String> stockBox = new ComboBox<>();
        stockBox.getItems().addAll(market.keySet());
        stockBox.setPromptText("Select Stock");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantity");

        Button buyBtn = new Button("BUY");
        Button sellBtn = new Button("SELL");

        output = new TextArea();
        output.setEditable(false);
        output.setPrefHeight(200);

        balanceLabel = new Label("Balance: ₹" + balance);

        // Image
        ImageView img;
        try {
            img = new ImageView(new Image(getClass().getResource("/trading.png").toExternalForm()));
        } catch (Exception e) {
            img = new ImageView(); // fallback
        }
        img.setFitHeight(150);
        img.setFitWidth(400);

        // Layout
        HBox controls = new HBox(10, stockBox, qtyField, buyBtn, sellBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, img, controls, output, balanceLabel);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        // Actions
        buyBtn.setOnAction(e -> {
            try {
                String stock = stockBox.getValue();
                int qty = Integer.parseInt(qtyField.getText());

                if (stock == null) {
                    output.setText("⚠️ Select a stock!");
                    return;
                }

                double price = market.get(stock);
                double total = price * qty;

                if (balance >= total) {
                    balance -= total;
                    portfolio.put(stock, portfolio.getOrDefault(stock, 0) + qty);
                    output.setText("✅ Bought " + qty + " shares of " + stock);
                } else {
                    output.setText("❌ Insufficient balance");
                }
                updateBalance();

            } catch (Exception ex) {
                output.setText("❌ Enter valid quantity!");
            }
        });

        sellBtn.setOnAction(e -> {
            try {
                String stock = stockBox.getValue();
                int qty = Integer.parseInt(qtyField.getText());

                if (stock == null) {
                    output.setText("⚠️ Select a stock!");
                    return;
                }

                int owned = portfolio.getOrDefault(stock, 0);

                if (owned >= qty) {
                    double price = market.get(stock);
                    balance += price * qty;
                    portfolio.put(stock, owned - qty);

                    if (portfolio.get(stock) == 0) {
                        portfolio.remove(stock);
                    }

                    output.setText("✅ Sold " + qty + " shares of " + stock);
                } else {
                    output.setText("❌ Not enough shares!");
                }

                updateBalance();

            } catch (Exception ex) {
                output.setText("❌ Enter valid quantity!");
            }
        });

        // Scene
        Scene scene = new Scene(root, 500, 500);

        // Load CSS
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("📈 Advanced Trading Platform");
        stage.setScene(scene);
        stage.show();
    }

    void updateBalance() {
        balanceLabel.setText("Balance: ₹" + balance);
    }

    public static void main(String[] args) {
        launch();
    }
}