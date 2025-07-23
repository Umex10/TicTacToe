package at.fhj.msd.util.scenemanager;

import javafx.scene.Parent;

/**
 * Represents the data structure used to store information about a scene in the application.
 * <p>
 * This class encapsulates the root node of the scene and its associated controller.
 * It is used by the {@link SceneManager} to cache loaded scenes, enabling efficient
 * scene switching without reloading FXML files
 */
public class SceneData {

    private  Parent root;
    private Object controller;

    public SceneData(Parent root, Object controller) {
        this.root = root;
        this.controller = controller;
    }

    public Parent getRoot() {
        return this.root;
    }

    public Object getController() {
        return this.controller;
    }

}