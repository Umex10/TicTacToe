package at.fhj.msd.util;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.scenemanager.SceneManager;

/**
 * Allows controllers to receive additional data during initialization.
 * 
 * This interface is used by the {@code SceneManager} to pass imortant shared
 * objects such as {@code Client}, {@code Player}, {@code Session}, and
 * {@code SceneManager} itself to a controller when switching scenes.
 * 
 * This enables controllers to access the required context directly without
 * needing to load or manage global state themselves.
 */
public interface InitializableWithData {

    /**
     * Called by the {@code SceneManager} during a scene change to provide
     * the controller with all relevant application data.
     * 
     * @param client       the client instance used for server communication
     * @param player       the currently logged-in player
     * @param session      the active game session
     * @param sceneManager the scene manager responsible for scene transitions
     */
    void initData(Client client, Player player, Session session, SceneManager sceneManager);
}