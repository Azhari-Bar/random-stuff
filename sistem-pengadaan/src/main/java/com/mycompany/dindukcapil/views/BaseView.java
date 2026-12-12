
package com.mycompany.dindukcapil.views;

import com.mycompany.dindukcapil.components.UIHelpers;
import javafx.scene.layout.VBox;

class BaseView {
    protected final VBox root = new VBox(12);
    public VBox getRoot(){ return root; }
    protected void title(String main, String sub){
        root.getChildren().addAll(UIHelpers.titleText(main,22), UIHelpers.mutedText(sub));
    }
}
