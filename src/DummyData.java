import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DummyData {
    public static final List<Speaker> speakers = new ArrayList<>();
    private static boolean initialized = false;

    public static void addSmartSpeakers(List<Speaker> targetList) {
        targetList.add(new SmartSpeaker(101, "EchoPulse Mini", 59.99, "EP-M2", 25, true, true));
        targetList.add(new SmartSpeaker(102, "AuraHub Studio", 199.99, "AH-S4", 12, true, true));
        targetList.add(new SmartSpeaker(103, "BreezePod Desk", 79.99, "BP-D1", 18, false, true));
    }

    public static void addPartySpeakers(List<Speaker> targetList) {
        targetList.add(new PartySpeaker(201, "BoomBlast 800", 349.99, "BB-800", 8, true, true));
        targetList.add(new PartySpeaker(202, "NightRave Pro", 499.99, "NR-P9", 5, true, false));
        targetList.add(new PartySpeaker(203, "StreetBeat Go", 179.99, "SB-G3", 15, false, true));
    }

    public static List<CustomPreference> getSmartSpeakerPreferences() {
        List<CustomPreference> preferences = new ArrayList<>();
        preferences.add(new CustomPreference(1, "Wall Mount Bracket", 19.99));
        preferences.add(new CustomPreference(2, "Matte Wood Accent Sleeve", 24.50));
        preferences.add(new CustomPreference(3, "3-Year Extended Care Plan", 29.00));
        return preferences;
    }

    public static List<CustomPreference> getPartySpeakerPreferences() {
        List<CustomPreference> preferences = new ArrayList<>();
        preferences.add(new CustomPreference(4, "Wireless Dual Microphone Kit", 69.99));
        preferences.add(new CustomPreference(5, "Heavy-Duty Rolling Carry Case", 54.00));
        preferences.add(new CustomPreference(6, "Extra Swappable Battery Pack", 89.50));
        return preferences;
    }

    public static List<Speaker> initSpeakers() {
        if (!initialized) {
            addSmartSpeakers(speakers);
            addPartySpeakers(speakers);
            initialized = true;
        }
        return speakers;
    }

    public static List<Speaker> getSpeakers() {
        initSpeakers();
        return Collections.unmodifiableList(speakers);
    }
}