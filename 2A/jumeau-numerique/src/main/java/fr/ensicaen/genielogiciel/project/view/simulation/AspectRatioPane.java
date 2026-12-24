package fr.ensicaen.genielogiciel.project.view.simulation;

import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

/** Affiche un contenu de taille fixe, mis à l'échelle et centré (proportions conservées). */
public class AspectRatioPane extends Region {
    private final double _width;
    private final double _height;
    private final Region _content;
    private final Scale _scale = new Scale(1, 1, 0, 0);

    public AspectRatioPane( Region content, double width, double height ) {
        _content = content;
        _width = width;
        _height = height;
        content.getTransforms().add(_scale);
        getChildren().add(content);
        setStyle("-fx-background-color: #1f2937;");
    }

    @Override
    protected void layoutChildren() {
        double s = Math.min(getWidth() / _width, getHeight() / _height);
        _scale.setX(s);
        _scale.setY(s);
        _content.resizeRelocate((getWidth() - _width * s) / 2, (getHeight() - _height * s) / 2, _width, _height);
    }
}
