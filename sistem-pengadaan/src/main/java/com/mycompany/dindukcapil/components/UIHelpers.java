
package com.mycompany.dindukcapil.components;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class UIHelpers {
    // Texts - Deep Blue Theme
    public static Text titleText(String t, int size){ var x=new Text(t); x.setFill(Color.web("#1E3A8A")); x.setFont(Font.font("Inter", FontWeight.BOLD, size)); return x; }
    public static Text mutedText(String t){ var x=new Text(t); x.setFill(Color.web("#64748B")); return x; }
    public static Label label(String t){ var l=new Label(t); l.setTextFill(Color.web("#334155")); return l; }
    public static Label h3(String t){ var l=new Label(t); l.setTextFill(Color.web("#1E3A8A")); l.setFont(Font.font("Inter", FontWeight.BOLD, 16)); return l; }

    // Inputs
    public static TextField inputText(String prompt){ var tf=new TextField(); tf.setPromptText(prompt); styleInput(tf); return tf; }
    public static PasswordField inputPassword(String prompt){ var pf=new PasswordField(); pf.setPromptText(prompt); styleInput(pf); return pf; }
    public static TextField numberField(){ var tf=new TextField(); tf.setPromptText("0"); tf.textProperty().addListener((o,a,b)->{ if(!b.matches("\\d*")) tf.setText(b.replaceAll("[^\\d]",""));}); styleInput(tf); return tf; }
    private static void styleInput(Control c){ c.setMaxWidth(Double.MAX_VALUE); c.setStyle("-fx-background-color:#F8FAFC;-fx-border-color:#3B82F6;-fx-border-radius:8;-fx-background-radius:8;-fx-padding:10 12;"); }

    // Buttons - Enhanced Deep Blue Palette
    public static Button primaryButton(String t){ return solid(t, Color.web("#1E40AF")); }
    public static Button successButton(String t){ return solid(t, Color.web("#059669")); }
    public static Button warnButton(String t){ return solid(t, Color.web("#D97706")); }
    public static Button dangerButton(String t){ return solid(t, Color.web("#DC2626")); }
    public static Button secondaryButton(String t){ return solid(t, Color.web("#6366F1")); }
    public static Button ghostDanger(String t){ var b=new Button(t); b.setTextFill(Color.web("#DC2626")); b.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT,new CornerRadii(8),Insets.EMPTY))); return b; }
    private static Button solid(String t, Color c){ var b=new Button(t); b.setTextFill(Color.WHITE); b.setBackground(new Background(new BackgroundFill(c,new CornerRadii(8),Insets.EMPTY))); b.setPadding(new Insets(10,12,10,12)); return b; }

    public static Background selectedBg(){ return new Background(new BackgroundFill(Color.web("#DBEAFE"), new CornerRadii(8), Insets.EMPTY)); }
    public static Background transparentBg(){ return new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(8), Insets.EMPTY)); }

    // Cards & Borders - Modern Blue Theme
    public static Background cardBg(){ return new Background(new BackgroundFill(Color.web("#FFFFFF"), new CornerRadii(16), Insets.EMPTY)); }
    public static Border cardBorder(){ return new Border(new BorderStroke(Color.web("#E2E8F0"), BorderStrokeStyle.SOLID, new CornerRadii(16), new BorderWidths(1))); }
    public static DropShadow cardShadow(){ return new DropShadow(16, Color.rgb(30,58,138,0.15)); }
    public static VBox card(){ var v=new VBox(12); v.setPadding(new Insets(16)); v.setBackground(cardBg()); v.setBorder(cardBorder()); v.setEffect(cardShadow()); return v; }
    public static Border bottomBorder(){ return new Border(new BorderStroke(Color.web("#CBD5E1"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0,0,1,0))); }
    public static Border rightBorder(){ return new Border(new BorderStroke(Color.web("#CBD5E1"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0,1,0,0))); }
    public static Region spacer(){ var r=new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }

    // Pills
    public static HBox pill(String text, Color fg, Color bg) {
        Label l = new Label(text);
        l.setTextFill(fg);
        l.setPadding(new Insets(6,10,6,10));
        l.setBackground(new Background(new BackgroundFill(bg, new CornerRadii(999), Insets.EMPTY)));
        return new HBox(l);
    }

    // Alerts
    public static void info(String title, String content){ var a=new Alert(Alert.AlertType.INFORMATION); a.setTitle(title); a.setHeaderText(null); a.setContentText(content); a.showAndWait(); }
    public static void warning(String title, String content){ var a=new Alert(Alert.AlertType.WARNING); a.setTitle(title); a.setHeaderText(null); a.setContentText(content); a.showAndWait(); }
    public static void error(String title, String content){ var a=new Alert(Alert.AlertType.ERROR); a.setTitle(title); a.setHeaderText(null); a.setContentText(content); a.showAndWait(); }
}
