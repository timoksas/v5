package dev.souldialogue;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * In-game editor for characters, dialogue nodes, choices and per-node window layout.
 * All edits are persisted to config/soul-dialogue/dialogues.json.
 */
public class DialogueEditorScreen extends Screen {
    private final List<TextFieldWidget> fields = new ArrayList<>();
    private final List<String> fieldLabels = new ArrayList<>();
    private int selectedChoice = 0;
    private String selectedWindow = "dialogueWindow";
    private String status = "Изменения сохраняются кнопкой «Сохранить»";
    private static final int PURPLE = 0xFFD94CFF;
    private static final int MUTED = 0xFFB7A7C9;

    public DialogueEditorScreen() { super(Text.literal("Soul Dialogue — редактор")); }

    private DialogueData.CharacterData ch() { return DialogueData.character(); }
    private DialogueData.Node node() { return DialogueData.node(); }
    private List<String> characterIds() { return new ArrayList<>(DialogueData.PROJECT.characters.keySet()); }
    private List<String> nodeIds() { return ch() == null ? new ArrayList<>() : new ArrayList<>(ch().nodes.keySet()); }

    @Override
    protected void init() {
        fields.clear(); fieldLabels.clear();
        int left = 12, top = 42, width = Math.min(300, this.width / 2 - 22);
        int right = this.width / 2 + 8, rightWidth = this.width - right - 12;

        addDrawableChild(ButtonWidget.builder(Text.literal("◀ Персонаж"), b -> cycleCharacter(-1))
                .dimensions(left, 18, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Персонаж ▶"), b -> cycleCharacter(1))
                .dimensions(left + 104, 18, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Персонаж"), b -> addCharacter())
                .dimensions(left + 208, 18, 92, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("◀ Сцена"), b -> cycleNode(-1))
                .dimensions(right, 18, 90, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сцена ▶"), b -> cycleNode(1))
                .dimensions(right + 94, 18, 90, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Сцена"), b -> addNode())
                .dimensions(right + 188, 18, 82, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить сцену"), b -> deleteNode())
                .dimensions(right + 274, 18, Math.max(80, rightWidth - 274), 20).build());

        if (ch() == null || node() == null) return;

        addField("ID персонажа", currentCharacterId(), left, top, width);
        addField("Имя персонажа", ch().name, left, top + 36, width);
        addField("Портрет (resource ID)", ch().portrait, left, top + 72, width);
        addField("Стартовая сцена", ch().startNode, left, top + 108, width);
        addField("ID текущей сцены", currentNodeId(), left, top + 144, width);

        addField("Говорящий", node().speaker, left, top + 180, width);
        addField("Текст реплики", node().text, left, top + 216, width);

        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить поля"), b -> saveMainFields())
                .dimensions(left, top + 252, width, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить персонажа"), b -> deleteCharacter())
                .dimensions(left, top + 276, width, 20).build());

        int y = top;
        addDrawableChild(ButtonWidget.builder(Text.literal("◀ Ответ"), b -> cycleChoice(-1))
                .dimensions(right, y, 85, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Ответ ▶"), b -> cycleChoice(1))
                .dimensions(right + 89, y, 85, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Ответ"), b -> addChoice())
                .dimensions(right + 178, y, 85, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить"), b -> deleteChoice())
                .dimensions(right + 267, y, Math.max(60, rightWidth - 267), 20).build());

        DialogueData.Choice choice = selectedChoice < node().choices.size()
                ? node().choices.get(selectedChoice) : null;
        addField("Текст ответа", choice == null ? "" : choice.text, right, y + 36, rightWidth);
        addField("ID следующей сцены", choice == null ? "" : choice.nextNode, right, y + 72, rightWidth);
        addField("Цвет ответа (#RRGGBB)", choice == null ? "#75BFFF" : choice.color, right, y + 108, rightWidth);

        addDrawableChild(ButtonWidget.builder(Text.literal(choice != null && choice.visible ? "Ответ: видимый" : "Ответ: скрытый"),
                b -> { if (choice != null) { choice.visible = !choice.visible; refresh(); } })
                .dimensions(right, y + 144, rightWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить ответ"), b -> saveChoice())
                .dimensions(right, y + 168, rightWidth, 20).build());

        int wy = y + 204;
        String[] windows = {"dialogueWindow", "speakerWindow", "portraitWindow", "choicesWindow"};
        String[] names = {"Диалог", "Имя", "Портрет", "Ответы"};
        for (int i = 0; i < windows.length; i++) {
            final String id = windows[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(names[i]), b -> {
                saveWindowFields();
                selectedWindow = id;
                refresh();
            }).dimensions(right + (i % 2) * (rightWidth / 2), wy + (i / 2) * 24,
                    rightWidth / 2 - 3, 20).build());
        }
        DialogueData.Window win = getWindow();
        int sy = wy + 52;
        addField("X (%)", String.valueOf(win.x), right, sy, rightWidth / 2 - 3);
        addField("Y (%)", String.valueOf(win.y), right + rightWidth / 2 + 3, sy, rightWidth / 2 - 3);
        addField("Ширина (%)", String.valueOf(win.width), right, sy + 25, rightWidth / 2 - 3);
        addField("Высота (%)", String.valueOf(win.height), right + rightWidth / 2 + 3, sy + 25, rightWidth / 2 - 3);
        addField("Фон (#RRGGBB)", win.background, right, sy + 75, rightWidth);
        addField("Рамка (#RRGGBB)", win.border, right, sy + 100, rightWidth);
        addField("Цвет текста (#RRGGBB)", win.textColor, right, sy + 125, rightWidth);
        addField("Отступ (px)", String.valueOf(win.padding), right, sy + 150, rightWidth / 2 - 3);
        addDrawableChild(ButtonWidget.builder(Text.literal(win.visible ? "Окно: видимое" : "Окно: скрыто"),
                b -> { win.visible = !win.visible; status = "Видимость окна изменена"; refresh(); })
                .dimensions(right + rightWidth / 2 + 3, sy + 150, rightWidth / 2 - 3, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить окно"), b -> saveWindowFields())
                .dimensions(right, sy + 184, rightWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить всё и закрыть"), b -> {
            saveMainFields(); saveChoice(); saveWindowFields(); DialogueData.save(); close();
        }).dimensions(this.width / 2 - 105, this.height - 28, 210, 20).build());
    }

    private String currentCharacterId() {
        for (Map.Entry<String, DialogueData.CharacterData> e : DialogueData.PROJECT.characters.entrySet())
            if (e.getValue() == ch()) return e.getKey();
        return "character";
    }
    private String currentNodeId() {
        for (Map.Entry<String, DialogueData.Node> e : ch().nodes.entrySet())
            if (e.getValue() == node()) return e.getKey();
        return "scene";
    }
    private void addField(String label, String value, int x, int y, int w) {
        fieldLabels.add(label);
        TextFieldWidget f = new TextFieldWidget(textRenderer, x, y + 12, Math.max(50, w), 20, Text.literal(label));
        f.setMaxLength(label.contains("Текст реплики") ? 1000 : 256);
        f.setText(value == null ? "" : value);
        fields.add(f);
        addDrawableChild(f);
    }
    private String value(String label) {
        for (int i = 0; i < fieldLabels.size(); i++) if (fieldLabels.get(i).equals(label)) return fields.get(i).getText();
        return "";
    }
    private int number(String s, int fallback) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return fallback; }
    }
    private void saveMainFields() {
        if (ch() == null || node() == null) return;
        String id = value("ID персонажа").trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        if (id.isBlank()) id = "character";
        String oldId = currentCharacterId();
        ch().name = value("Имя персонажа");
        ch().portrait = value("Портрет (resource ID)");
        ch().startNode = value("Стартовая сцена").trim();
        String nodeId = value("ID текущей сцены").trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        node().speaker = value("Говорящий");
        node().text = value("Текст реплики");
        if (!nodeId.isBlank() && !nodeId.equals(currentNodeId())) renameNode(currentNodeId(), nodeId);
        if (!id.equals(oldId)) {
            if (DialogueData.PROJECT.characters.containsKey(id)) status = "Такой ID персонажа уже существует";
            else {
                Map<String, DialogueData.CharacterData> map = new java.util.LinkedHashMap<>();
                for (Map.Entry<String, DialogueData.CharacterData> e : DialogueData.PROJECT.characters.entrySet())
                    map.put(e.getKey().equals(oldId) ? id : e.getKey(), e.getValue());
                DialogueData.PROJECT.characters = map;
            }
        }
        status = "Основные поля сохранены";
        DialogueData.save();
    }
    private void saveChoice() {
        if (node() == null || selectedChoice >= node().choices.size()) return;
        DialogueData.Choice c = node().choices.get(selectedChoice);
        c.text = value("Текст ответа"); c.nextNode = value("ID следующей сцены");
        c.color = value("Цвет ответа (#RRGGBB)");
        DialogueData.save(); status = "Ответ сохранён";
    }
    private DialogueData.Window getWindow() {
        return switch (selectedWindow) {
            case "speakerWindow" -> node().speakerWindow;
            case "portraitWindow" -> node().portraitWindow;
            case "choicesWindow" -> node().choicesWindow;
            default -> node().dialogueWindow;
        };
    }
    private void saveWindowFields() {
        if (node() == null) return;
        DialogueData.Window w = getWindow();
        w.x = Math.max(0, Math.min(100, number(value("X (%)"), w.x)));
        w.y = Math.max(0, Math.min(100, number(value("Y (%)"), w.y)));
        w.width = Math.max(1, Math.min(100, number(value("Ширина (%)"), w.width)));
        w.height = Math.max(1, Math.min(100, number(value("Высота (%)"), w.height)));
        w.background = value("Фон (#RRGGBB)");
        w.border = value("Рамка (#RRGGBB)");
        w.textColor = value("Цвет текста (#RRGGBB)");
        w.padding = Math.max(0, Math.min(80, number(value("Отступ (px)"), w.padding)));
        DialogueData.save(); status = "Параметры окна сохранены";
    }
    private void refresh() { if (client != null) client.setScreen(new DialogueEditorScreen()); }

    private void cycleCharacter(int dir) {
        List<String> ids = characterIds(); if (ids.isEmpty()) return;
        int i = ids.indexOf(DialogueData.currentCharacter);
        DialogueData.openCharacter(ids.get(Math.floorMod(i + dir, ids.size())));
        selectedChoice = 0; refresh();
    }
    private void cycleNode(int dir) {
        List<String> ids = nodeIds(); if (ids.isEmpty()) return;
        int i = ids.indexOf(DialogueData.currentNode);
        DialogueData.go(ids.get(Math.floorMod(i + dir, ids.size())));
        selectedChoice = 0; refresh();
    }
    private void addCharacter() {
        String id = "character_" + (DialogueData.PROJECT.characters.size() + 1);
        while (DialogueData.PROJECT.characters.containsKey(id)) id += "_new";
        DialogueData.CharacterData c = new DialogueData.CharacterData();
        c.name = "Новый персонаж"; c.startNode = "start";
        c.nodes.put("start", new DialogueData.Node());
        DialogueData.PROJECT.characters.put(id, c);
        DialogueData.openCharacter(id); DialogueData.save(); refresh();
    }
    private void deleteCharacter() {
        if (DialogueData.PROJECT.characters.size() <= 1) { status = "Нельзя удалить последнего персонажа"; return; }
        DialogueData.PROJECT.characters.remove(DialogueData.currentCharacter);
        String next = DialogueData.PROJECT.characters.keySet().iterator().next();
        DialogueData.openCharacter(next); selectedChoice = 0; DialogueData.save(); refresh();
    }
    private void addNode() {
        String id = "scene_" + (ch().nodes.size() + 1);
        while (ch().nodes.containsKey(id)) id += "_new";
        ch().nodes.put(id, new DialogueData.Node());
        DialogueData.go(id); selectedChoice = 0; DialogueData.save(); refresh();
    }
    private void deleteNode() {
        if (ch().nodes.size() <= 1) { status = "Нельзя удалить последнюю сцену"; return; }
        ch().nodes.remove(DialogueData.currentNode);
        DialogueData.currentNode = ch().startNode;
        if (!ch().nodes.containsKey(DialogueData.currentNode)) DialogueData.currentNode = ch().nodes.keySet().iterator().next();
        selectedChoice = 0; DialogueData.save(); refresh();
    }
    private void renameNode(String oldId, String newId) {
        if (ch().nodes.containsKey(newId)) { status = "ID сцены уже существует"; return; }
        Map<String, DialogueData.Node> map = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, DialogueData.Node> e : ch().nodes.entrySet())
            map.put(e.getKey().equals(oldId) ? newId : e.getKey(), e.getValue());
        ch().nodes = map;
        if (ch().startNode.equals(oldId)) ch().startNode = newId;
        for (DialogueData.Node n : ch().nodes.values()) {
            if (n.nextNode.equals(oldId)) n.nextNode = newId;
            for (DialogueData.Choice c : n.choices) if (c.nextNode.equals(oldId)) c.nextNode = newId;
        }
        DialogueData.currentNode = newId;
    }
    private void cycleChoice(int dir) {
        if (node().choices.isEmpty()) { selectedChoice = 0; refresh(); return; }
        selectedChoice = Math.floorMod(selectedChoice + dir, node().choices.size());
        refresh();
    }
    private void addChoice() {
        DialogueData.Choice c = new DialogueData.Choice();
        c.text = "Новый ответ"; c.nextNode = ch().startNode;
        node().choices.add(c); selectedChoice = node().choices.size() - 1;
        DialogueData.save(); refresh();
    }
    private void deleteChoice() {
        if (selectedChoice < node().choices.size()) {
            node().choices.remove(selectedChoice);
            selectedChoice = Math.max(0, Math.min(selectedChoice, node().choices.size() - 1));
            DialogueData.save(); refresh();
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 6, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "Персонаж: " + (ch() == null ? "—" : ch().name)
                + "  |  Сцена: " + DialogueData.currentNode + "  |  Окно: " + selectedWindow,
                12, height - 44, MUTED);
        ctx.drawTextWithShadow(textRenderer, status, 12, height - 34, 0xFF9BE66A);
        for (int i = 0; i < fields.size(); i++) {
            TextFieldWidget f = fields.get(i);
            ctx.drawTextWithShadow(textRenderer, fieldLabels.get(i), f.getX(), f.getY() - 11, MUTED);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
