package dogwhale65.lifesteal.config;

import java.util.HashMap;
import java.util.Map;

/**
 * Client-side settings manager for the Lifesteal mod
 * Stores settings in memory and provides command-based controls
 */
public class ClientSettingsManager {
    
    private static ClientSettingsManager instance;
    private Map<String, Boolean> settings;
    
    private ClientSettingsManager() {
        settings = new HashMap<>();
        // Initialize with default values
        settings.put("playSounds", true);
        settings.put("showHeartChangeMessages", true);
        settings.put("showReviveNotifications", true);
    }
    
    public static ClientSettingsManager getInstance() {
        if (instance == null) {
            instance = new ClientSettingsManager();
        }
        return instance;
    }
    
    public boolean getSetting(String key) {
        return settings.getOrDefault(key, false);
    }
    
    public void setSetting(String key, boolean value) {
        settings.put(key, value);
    }
    
    public void toggleSetting(String key) {
        boolean currentValue = settings.getOrDefault(key, false);
        settings.put(key, !currentValue);
    }
    
    // Convenience methods
    public boolean shouldPlaySounds() {
        return getSetting("playSounds");
    }
    
    public boolean shouldShowHeartChangeMessages() {
        return getSetting("showHeartChangeMessages");
    }
    
    public boolean shouldShowReviveNotifications() {
        return getSetting("showReviveNotifications");
    }
    
    public void setPlaySounds(boolean value) {
        setSetting("playSounds", value);
    }
    
    public void setShowHeartChangeMessages(boolean value) {
        setSetting("showHeartChangeMessages", value);
    }
    
    public void setShowReviveNotifications(boolean value) {
        setSetting("showReviveNotifications", value);
    }
    
    public Map<String, Boolean> getAllSettings() {
        return new HashMap<>(settings);
    }
}