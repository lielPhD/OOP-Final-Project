package dbinterfaces;

import equipments.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentRepository extends JsonRepository {
    private final List<Camera> cameras;
    private final List<ExtensionCord> extensionCords;
    private final List<HDMI> hdmis;
    private final List<Keyboard> keyboards;
    private final List<Laptop> laptops;
    private final List<LaptopCharger> laptopChargers;
    private final List<Mouse> mouse;
    private final List<PhoneCharger> phoneChargers;
    private final List<Projector> projectors;
    private final List<Speaker> speakers;
    private final List<VGA> vgas;

    public EquipmentRepository() throws IOException {
        this.cameras = load("cameras.json", Camera.class);
        this.extensionCords = load("extension_cords.json", ExtensionCord.class);
        this.hdmis = load("hdmis.json", HDMI.class);
        this.keyboards = load("keyboards.json", Keyboard.class);
        this.laptops = load("laptops.json", Laptop.class);
        this.laptopChargers = load("laptop_chargers.json", LaptopCharger.class);
        this.mouse = load("mouse.json", Mouse.class);
        this.phoneChargers = load("phone_chargers.json", PhoneCharger.class);
        this.projectors = load("projectors.json", Projector.class);
        this.speakers = load("speakers.json", Speaker.class);
        this.vgas = load("vgas.json", VGA.class);
    }


    // ---------- load ----------
    public List<Camera> loadCameras() throws IOException { return load("cameras.json", Camera.class); }
    public List<ExtensionCord> loadExtensionCords() throws IOException { return load("extension_cords.json", ExtensionCord.class); }
    public List<HDMI> loadHDMIs() throws IOException { return load("hdmis.json", HDMI.class); }
    public List<Keyboard> loadKeyboards() throws IOException { return load("keyboards.json", Keyboard.class); }
    public List<Laptop> loadLaptops() throws IOException { return load("laptops.json", Laptop.class); }
    public List<LaptopCharger> loadLaptopChargers() throws IOException { return load("laptop_chargers.json", LaptopCharger.class); }
    public List<Mouse> loadMouse() throws IOException { return load("mouse.json", Mouse.class); }
    public List<PhoneCharger> loadPhoneChargers() throws IOException { return load("phone_chargers.json", PhoneCharger.class); }
    public List<Projector> loadProjectors() throws IOException { return load("projectors.json", Projector.class); }
    public List<Speaker> loadSpeakers() throws IOException { return load("speakers.json", Speaker.class); }
    public List<VGA> loadVGAs() throws IOException { return load("vgas.json", VGA.class); }

    // ---------- save ----------
    public void saveCameras(List<Camera> items) throws IOException { save("cameras.json", items); }
    public void saveExtensionCords(List<ExtensionCord> items) throws IOException { save("extension_cords.json", items); }
    public void saveHDMIs(List<HDMI> items) throws IOException { save("hdmis.json", items); }
    public void saveKeyboards(List<Keyboard> items) throws IOException { save("keyboards.json", items); }
    public void saveLaptops(List<Laptop> items) throws IOException { save("laptops.json", items); }
    public void saveLaptopChargers(List<LaptopCharger> items) throws IOException { save("laptop_chargers.json", items); }
    public void saveMouse(List<Mouse> items) throws IOException { save("mouse.json", items); }
    public void savePhoneChargers(List<PhoneCharger> items) throws IOException { save("phone_chargers.json", items); }
    public void saveProjectors(List<Projector> items) throws IOException { save("projectors.json", items); }
    public void saveSpeakers(List<Speaker> items) throws IOException { save("speakers.json", items); }
    public void saveVGAs(List<VGA> items) throws IOException { save("vgas.json", items); }

    public void saveCameras() throws IOException { save("cameras.json", cameras); }
    public void saveExtensionCords() throws IOException { save("extension_cords.json", extensionCords); }
    public void saveHDMIs() throws IOException { save("hdmis.json", hdmis); }
    public void saveKeyboards() throws IOException { save("keyboards.json", keyboards); }
    public void saveLaptops() throws IOException { save("laptops.json", laptops); }
    public void saveLaptopChargers() throws IOException { save("laptop_chargers.json", laptopChargers); }
    public void saveMouse() throws IOException { save("mouse.json", mouse); }
    public void savePhoneChargers() throws IOException { save("phone_chargers.json", phoneChargers); }
    public void saveProjectors() throws IOException { save("projectors.json", projectors); }
    public void saveSpeakers() throws IOException { save("speakers.json", speakers); }
    public void saveVGAs() throws IOException { save("vgas.json", vgas); }
}