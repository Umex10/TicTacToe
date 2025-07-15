package at.fhj.msd.util;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.Session;
import at.fhj.msd.model.Player;
import javafx.scene.Parent;

public interface InitializableWithData {

    void initData(Client client, Player player, Session session, SceneManager sceneManager);
} 