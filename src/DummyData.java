import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** In-memory catalogue: speakers and their available preferences. */
public class DummyData {
    private static final List<Speaker> speakers = new ArrayList<>();
    private static boolean initialized = false;

    /** Fills the catalogue once; repeated calls do nothing. */
    public static void initSpeakers() {
        if (initialized) {
            return;
        }
        addSmartSpeakers();
        addPartySpeakers();
        initialized = true;
    }

    // Read-only view: the list itself cannot be changed from outside.
    public static List<Speaker> getSpeakers() {
        return Collections.unmodifiableList(speakers);
    }

    private static void addSmartSpeakers() {
        speakers.add(new SmartSpeaker(101, "EchoPulse Mini", 79.99, "EP-M2", 25, true, true));
        speakers.add(new SmartSpeaker(102, "AuraHome Studio", 199.99, "AH-S4", 12, true, false));
        speakers.add(new SmartSpeaker(103, "BreezeCast Air", 129.99, "BC-A1", 18, false, true));
    }

    private static void addPartySpeakers() {
        speakers.add(new PartySpeaker(201, "BoomBox Titan", 399.99, "BB-T800", 8, true, true));
        speakers.add(new PartySpeaker(202, "PulseBeat Max", 279.99, "PB-M500", 15, true, false));
        speakers.add(new PartySpeaker(203, "ClubWave Pro", 549.99, "CW-P1000", 5, true, true));
    }

    public static List<CustomPreference> getSmartSpeakerPreferences() {
        List<CustomPreference> preferences = new ArrayList<>();
        preferences.add(new CustomPreference(1, "Wall-Mount Bracket", 19.99));
        preferences.add(new CustomPreference(2, "Multi-Room Stereo Pairing", 29.99));
        preferences.add(new CustomPreference(3, "2-Year Extended Warranty", 24.99));
        preferences.add(new CustomPreference(4, "Custom Engraved Front Grille", 14.99));
        return preferences;
    }

    public static List<CustomPreference> getPartySpeakerPreferences() {
        List<CustomPreference> preferences = new ArrayList<>();
        preferences.add(new CustomPreference(1, "Wireless Karaoke Microphone", 49.99));
        preferences.add(new CustomPreference(2, "Heavy-Duty Rolling Carry Case", 69.99));
        preferences.add(new CustomPreference(3, "Extra Rechargeable Battery Pack", 89.99));
        preferences.add(new CustomPreference(4, "LED Strobe Light Sync Kit", 34.99));
        return preferences;
    }
}
