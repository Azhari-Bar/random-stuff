
package com.mycompany.dindukcapil.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class CircleIcon extends StackPane {
    public CircleIcon(String glyph, Color bg, double size){
        setPrefSize(size,size); setMaxSize(size,size);
        setBackground(new Background(new BackgroundFill(bg, new CornerRadii(size), Insets.EMPTY)));
        var l = new Label(glyph); l.setTextFill(Color.WHITE); l.setStyle("-fx-font-size:18px");
        getChildren().add(l);
    }
}
