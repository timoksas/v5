package dev.souldialogue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** JSON-driven characters, scenes, dialogue text, choices and per-window layout. */
public final class DialogueData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("soul-dialogue");
    public static final Path FILE = DIR.resolve("dialogues.json");
    public static Project PROJECT = new Project();
    public static String currentCharacter = "guide";
    public static String currentNode = "start";

    public static class Project {
        public boolean enabled = true;
        public int uiScale = 100;
        public String activeCharacter = "guide";
        public Map<String, CharacterData> characters = new LinkedHashMap<>();
    }
    public static class CharacterData {
        public String name = "New character";
        /** Texture identifier, e.g. souldialogue:textures/portraits/guide.png */
        public String portrait = "";
        public String startNode = "start";
        public Map<String, Node> nodes = new LinkedHashMap<>();
    }
    public static class Node {
        public String speaker = "???";
        public String text = "...";
        public Window dialogueWindow = Window.dialogueDefault();
        public Window speakerWindow = Window.speakerDefault();
        public Window portraitWindow = Window.portraitDefault();
        public Window choicesWindow = Window.choicesDefault();
        public List<Choice> choices = new ArrayList<>();
        public String nextNode = "";
    }
    public static class Choice {
        public String text = "Continue";
        public String nextNode = "";
        public String color = "#75BFFF";
        public boolean visible = true;
    }
    /** x/y/width/height are percentages of the game screen. */
    public static class Window {
        public boolean visible = true;
        public int x = 2, y = 78, width = 96, height = 20;
        public String background = "#08060D";
        public String border = "#D94CFF";
        public String textColor = "#77CFFF";
        public int padding = 10;
        public boolean pixelBorder = true;
        static Window dialogueDefault() { Window w = new Window(); w.x=2; w.y=78; w.width=96; w.height=20; return w; }
        static Window speakerDefault() { Window w = new Window(); w.x=7; w.y=80; w.width=28; w.height=5; w.background="#08060D"; w.height=6; return w; }
        static Window portraitDefault() { Window w = new Window(); w.x=75; w.y=47; w.width=22; w.height=45; w.background="#171020"; return w; }
        static Window choicesDefault() { Window w = new Window(); w.x=2; w.y=5; w.width=34; w.height=48; return w; }
    }

    public static void load() {
        try {
            Files.createDirectories(DIR);
            if (!Files.exists(FILE)) { PROJECT = example(); save(); return; }
            try (Reader r = Files.newBufferedReader(FILE)) {
                Project loaded = GSON.fromJson(r, Project.class);
                if (loaded != null && loaded.characters != null && !loaded.characters.isEmpty()) PROJECT = loaded;
            }
        } catch (Exception e) { System.err.println("[Soul Dialogue] Config load failed: " + e.getMessage()); if (PROJECT.characters == null || PROJECT.characters.isEmpty()) PROJECT = example(); }
        currentCharacter = PROJECT.activeCharacter;
        normalize();
    }
    public static void save() {
        try {
            Files.createDirectories(DIR);
            try (Writer w = Files.newBufferedWriter(FILE)) { GSON.toJson(PROJECT, w); }
        } catch (Exception e) { System.err.println("[Soul Dialogue] Config save failed: " + e.getMessage()); }
    }
    private static void normalize() {
        if (!PROJECT.characters.containsKey(currentCharacter)) currentCharacter = PROJECT.characters.keySet().iterator().next();
        CharacterData c = character();
        if (!c.nodes.containsKey(currentNode)) currentNode = c.startNode;
        if (!c.nodes.containsKey(currentNode) && !c.nodes.isEmpty()) currentNode = c.nodes.keySet().iterator().next();
    }
    public static CharacterData character() { return PROJECT.characters.get(currentCharacter); }
    public static Node node() { CharacterData c=character(); return c == null ? null : c.nodes.get(currentNode); }
    public static void openCharacter(String id) {
        if (PROJECT.characters.containsKey(id)) { currentCharacter=id; PROJECT.activeCharacter=id; currentNode=character().startNode; save(); }
    }
    public static void cycleCharacter() {
        if (PROJECT.characters.isEmpty()) return;
        List<String> ids = new ArrayList<>(PROJECT.characters.keySet());
        int i = ids.indexOf(currentCharacter);
        openCharacter(ids.get((i + 1) % ids.size()));
    }
    public static void go(String nodeId) {
        CharacterData c=character();
        if (c != null && c.nodes.containsKey(nodeId)) currentNode=nodeId;
    }
    private static Project example() {
        Project p = new Project();
        CharacterData c = new CharacterData(); c.name="Проводник"; c.portrait="souldialogue:textures/portraits/guide.png";
        Node start = new Node(); start.speaker="???"; start.text="Но сейчас... какое счастье ты желаешь сегодня?";
        start.choices.add(choice("Разум", "mind", "#75BFFF"));
        start.choices.add(choice("Тело", "body", "#E05AB8"));
        start.choices.add(choice("Воля", "will", "#9BE66A"));
        c.nodes.put("start", start);
        c.nodes.put("mind", simple("Ты выбираешь путь разума.", "start", "Назад"));
        c.nodes.put("body", simple("Ты выбираешь путь тела.", "start", "Назад"));
        c.nodes.put("will", simple("Ты выбираешь путь воли.", "start", "Назад"));
        p.characters.put("guide", c);
        CharacterData second = new CharacterData(); second.name="Странник"; second.startNode="hello";
        second.nodes.put("hello", simple("У каждого странника своя история.", "", ""));
        p.characters.put("wanderer", second);
        return p;
    }
    private static Choice choice(String text, String target, String color) { Choice c=new Choice(); c.text=text; c.nextNode=target; c.color=color; return c; }
    private static Node simple(String text, String back, String label) { Node n=new Node(); n.text=text; if (!back.isBlank()) n.choices.add(choice(label, back, "#75BFFF")); return n; }
}
