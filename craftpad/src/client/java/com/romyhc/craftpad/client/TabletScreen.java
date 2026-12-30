package com.romyhc.craftpad.client;

import com.romyhc.craftpad.block.TabletBlock;
import com.romyhc.craftpad.data.CraftPadStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class TabletScreen extends Screen {
    private enum App { HOME, BANK, CALCULATOR, NOTES, CLOCK, CONTACTS, WEATHER, SHOP, SETTINGS }
    private record Tile(App app, String icon, String name, String sub) {}

    private static final Tile[] TILES = {
        new Tile(App.BANK, "CR", "Банк", "Кошелёк"),
        new Tile(App.CALCULATOR, "∑", "Калькулятор", "Вычисления"),
        new Tile(App.NOTES, "N", "Заметки", "Личные записи"),
        new Tile(App.CLOCK, "◷", "Часы", "Время мира"),
        new Tile(App.CONTACTS, "◎", "Контакты", "Игроки рядом"),
        new Tile(App.WEATHER, "☼", "Погода", "Условия мира"),
        new Tile(App.SHOP, "$", "Магазин", "Темы устройства"),
        new Tile(App.SETTINGS, "⚙", "Настройки", "Персонализация")
    };

    private final String deviceName;
    private final TabletBlock.Style style;
    private App app = App.HOME;
    private String note = CraftPadStore.getNote();
    private String expression = "0";
    private String result = "";
    private String feedback = "";

    public TabletScreen(String deviceName, TabletBlock.Style style) {
        super(Text.literal("CraftPad OS"));
        this.deviceName = deviceName;
        this.style = style;
    }

    @Override public boolean shouldPause() { return false; }

    private int pw() { return Math.min(720, Math.max(300, width - 32)); }
    private int ph() { return Math.min(470, Math.max(250, height - 24)); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }

    private int accent() {
        return switch (CraftPadStore.getTheme()) {
            case "blue" -> 0xFF63A7FF;
            case "mint" -> 0xFF54D6B0;
            default -> 0xFF9A82FF;
        };
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xB900030A);
        int x = px(), y = py(), w = pw(), h = ph();
        c.fill(x - 5, y - 5, x + w + 5, y + h + 5, 0xFF05070D);
        c.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF40495A);
        c.fill(x, y, x + w, y + h, 0xFF101725);
        c.fill(x + 1, y + 1, x + w - 1, y + 4, accent());
        header(c, x, y, w);
        if (app == App.HOME) home(c, x, y, w, h, mx, my);
        else page(c, x, y, w, h, mx, my);
        c.fill(x + 12, y + h - 30, x + w - 12, y + h - 12, 0xFF171F30);
        text(c, "CRAFTPAD OS  /  " + app.name(), x + 22, y + h - 25, 0xFF8390A7);
        right(c, "ESC  ЗАКРЫТЬ", x + w - 22, y + h - 25, 0xFF8390A7);
        super.render(c, mx, my, delta);
    }

    private void header(DrawContext c, int x, int y, int w) {
        c.fill(x + 12, y + 12, x + w - 12, y + 58, 0xFF171F30);
        text(c, "CRAFTPAD", x + 24, y + 20, 0xFFF2F4FF);
        text(c, deviceName.toUpperCase(), x + 24, y + 36, 0xFF8793AA);
        String t = LocalTime.now().format(DateTimeFormatter.ofPattern(CraftPadStore.isTwentyFourHour() ? "HH:mm" : "h:mm a"));
        right(c, t, x + w - 26, y + 20, 0xFFE7E9F1);
        right(c, "●  АКТИВНО", x + w - 26, y + 36, 0xFF69D7A6);
    }

    private void home(DrawContext c, int x, int y, int w, int h, int mx, int my) {
        text(c, "Твоё цифровое пространство", x + 24, y + 72, 0xFFF3F5FC);
        text(c, "Выбери приложение, чтобы начать", x + 24, y + 88, 0xFF8793AA);
        int cols = w >= 600 ? 4 : w >= 430 ? 3 : 2;
        int gap = 10, sx = x + 20, sy = y + 112, tw = (w - 40 - (cols - 1) * gap) / cols, th = 84;
        for (int i = 0; i < TILES.length; i++) {
            Tile a = TILES[i];
            int tx = sx + i % cols * (tw + gap), ty = sy + i / cols * (th + gap);
            boolean hover = inside(mx, my, tx, ty, tw, th);
            c.fill(tx, ty, tx + tw, ty + th, hover ? 0xFF2A3851 : 0xFF1B2639);
            c.fill(tx, ty, tx + 3, ty + th, a.app() == App.BANK ? 0xFF59C7A1 : accent());
            c.fill(tx + 12, ty + 13, tx + 42, ty + 43, 0xFF30294D);
            centered(c, a.icon(), tx + 27, ty + 22, accent());
            text(c, a.name(), tx + 12, ty + 51, 0xFFF0F2F9);
            text(c, a.sub(), tx + 12, ty + 66, 0xFF8793AA);
        }
        int iy = y + h - 66;
        c.fill(x + 20, iy, x + w - 20, iy + 36, 0xFF171F30);
        text(c, "ПОДСКАЗКА", x + 32, iy + 7, accent());
        text(c, "Открывай меню правой кнопкой по устройству.", x + 112, iy + 7, 0xFFB1BBCD);
    }

    private void page(DrawContext c, int x, int y, int w, int h, int mx, int my) {
        button(c, x + 18, y + 70, 76, 24, "‹ НАЗАД", mx, my, false);
        String title = switch (app) {
            case BANK -> "Банк / Кошелёк";
            case CALCULATOR -> "Калькулятор";
            case NOTES -> "Заметки";
            case CLOCK -> "Часы и время мира";
            case CONTACTS -> "Контакты";
            case WEATHER -> "Погода в мире";
            case SHOP -> "Магазин CraftPad";
            case SETTINGS -> "Настройки";
            default -> "Главная";
        };
        text(c, title, x + 110, y + 76, 0xFFF2F4FC);
        int cx = x + 22, cy = y + 110, cw = w - 44;
        switch (app) {
            case BANK -> {
                c.fill(cx, cy, cx + cw, cy + 112, 0xFF1A263A);
                text(c, "ДОСТУПНЫЙ БАЛАНС", cx + 20, cy + 16, 0xFF9AA7BC);
                text(c, String.format("%,d CR", CraftPadStore.getBalance()), cx + 20, cy + 42, 0xFFF3F6FF);
                text(c, "Демо-кредиты • Локальный кошелёк", cx + 20, cy + 78, 0xFF8793AA);
                button(c, cx + 8, cy + 128, 132, 34, "+  Добавить 100", mx, my, true);
                button(c, cx + 150, cy + 128, 132, 34, "−  Потратить 100", mx, my, false);
                text(c, "Баланс хранится локально в config/craftpad.properties.", cx + 8, cy + 184, 0xFF8793AA);
            }
            case CALCULATOR -> {
                c.fill(cx, cy, cx + cw, cy + 66, 0xFF1A263A);
                right(c, expression, cx + cw - 16, cy + 17, 0xFFF2F4FC);
                right(c, result.isEmpty() ? "ВВЕДИ ПРИМЕР • ENTER ДЛЯ ОТВЕТА" : result, cx + cw - 16, cy + 43, 0xFF9BA8BF);
                button(c, cx + 6, cy + 84, 100, 30, "ОЧИСТИТЬ", mx, my, false);
                button(c, cx + 118, cy + 84, 100, 30, "= ОТВЕТ", mx, my, true);
                text(c, "Клавиши: 0–9  +  −  *  /  ( )  .  |  Backspace — стереть", cx + 8, cy + 137, 0xFF8793AA);
            }
            case NOTES -> {
                c.fill(cx, cy, cx + cw, cy + 220, 0xFF182336);
                text(c, "ЛИЧНЫЕ ЗАМЕТКИ", cx + 14, cy + 12, accent());
                String[] lines = note.split("\\n", -1);
                int max = Math.min(9, Math.max(1, (ph() - 180) / 17));
                int start = Math.max(0, lines.length - max);
                for (int i = start; i < lines.length && i < start + max; i++) {
                    String line = lines[i].length() > 84 ? lines[i].substring(0, 84) : lines[i];
                    text(c, line, cx + 14, cy + 38 + (i - start) * 17, 0xFFE0E6F2);
                }
                text(c, "Печатай прямо здесь. ENTER — новая строка.", cx + 8, cy + 232, 0xFF8793AA);
                text(c, "Автосохранение • " + note.length() + "/1200", cx + 8, cy + 250, 0xFF8793AA);
            }
            case CLOCK -> {
                c.fill(cx, cy, cx + cw, cy + 100, 0xFF1A263A);
                String fmt = CraftPadStore.isTwentyFourHour() ? "HH:mm:ss" : "h:mm:ss a";
                centered(c, LocalTime.now().format(DateTimeFormatter.ofPattern(fmt)), cx + cw / 2, cy + 35, 0xFFF2F4FC);
                String worldTime = client != null && client.world != null ? Long.toString(client.world.getTimeOfDay() % 24000L) : "—";
                text(c, "Игровое время: " + worldTime, cx + 12, cy + 125, 0xFFE0E6F2);
            }
            case CONTACTS -> {
                text(c, "ИГРОКИ В ЭТОМ МИРЕ", cx + 8, cy + 8, accent());
                if (client == null || client.world == null || client.world.getPlayers().isEmpty()) {
                    text(c, "Игроки не найдены.", cx + 8, cy + 40, 0xFFB4BED0);
                } else {
                    int row = 0;
                    for (var p : client.world.getPlayers()) {
                        if (row >= 7) break;
                        BlockPos pos = p.getBlockPos();
                        int ry = cy + 35 + row * 28;
                        c.fill(cx + 4, ry, cx + cw - 4, ry + 24, 0xFF182336);
                        text(c, p.getName().getString(), cx + 12, ry + 7, 0xFFE8ECF6);
                        right(c, pos.getX() + " / " + pos.getY() + " / " + pos.getZ(), cx + cw - 12, ry + 7, 0xFF98A5BB);
                        row++;
                    }
                }
            }
            case WEATHER -> {
                boolean ready = client != null && client.world != null && client.player != null;
                String weather = !ready ? "НЕТ ДАННЫХ" : client.world.isThundering() ? "ГРОЗА" : client.world.isRaining() ? "ДОЖДЬ" : "ЯСНО";
                String biome = ready ? client.world.getBiome(client.player.getBlockPos()).getKey().map(k -> k.getValue().toString()).orElse("Неизвестно") : "Нет активного мира";
                c.fill(cx, cy, cx + cw, cy + 100, 0xFF1A263A);
                text(c, "ТЕКУЩИЕ УСЛОВИЯ", cx + 18, cy + 15, 0xFF9BA8BF);
                text(c, weather, cx + 18, cy + 42, 0xFF69D7A6);
                text(c, "Биом: " + biome, cx + 8, cy + 124, 0xFFE0E6F2);
            }
            case SHOP -> {
                text(c, "Выбери цветовую тему интерфейса", cx + 4, cy + 4, 0xFFB9C3D5);
                theme(c, cx + 4, cy + 34, "ФИОЛЕТОВАЯ", 0xFF9A82FF, mx, my);
                theme(c, cx + 166, cy + 34, "ОКЕАН", 0xFF63A7FF, mx, my);
                theme(c, cx + 328, cy + 34, "МЯТА", 0xFF54D6B0, mx, my);
            }
            case SETTINGS -> {
                text(c, "ФОРМАТ ВРЕМЕНИ", cx + 8, cy + 14, 0xFFB9C3D5);
                button(c, cx + 8, cy + 42, 126, 30, CraftPadStore.isTwentyFourHour() ? "24 ЧАСА ✓" : "24 ЧАСА", mx, my, true);
                button(c, cx + 146, cy + 42, 126, 30, !CraftPadStore.isTwentyFourHour() ? "12 ЧАСОВ ✓" : "12 ЧАСОВ", mx, my, false);
                text(c, "Настройки хранятся локально в config/craftpad.properties.", cx + 8, cy + 92, 0xFF8793AA);
                text(c, "Устройство: " + deviceName + " • " + style.name(), cx + 8, cy + 114, 0xFF8793AA);
            }
            default -> { }
        }
        if (!feedback.isBlank()) text(c, feedback, cx + 4, y + h - 84, 0xFF83DDBB);
    }

    private void theme(DrawContext c, int x, int y, String label, int color, int mx, int my) {
        boolean hover = inside(mx, my, x, y, 150, 76);
        c.fill(x, y, x + 150, y + 76, hover ? 0xFF2A3851 : 0xFF1B2639);
        c.fill(x + 12, y + 12, x + 42, y + 42, color);
        text(c, label, x + 54, y + 24, 0xFFE9EDF7);
    }

    private void button(DrawContext c, int x, int y, int w, int h, String label, int mx, int my, boolean primary) {
        boolean hover = inside(mx, my, x, y, w, h);
        int bg = primary ? (hover ? accent() : 0xFF30294D) : (hover ? 0xFF33435E : 0xFF202C40);
        c.fill(x, y, x + w, y + h, bg);
        centered(c, label, x + w / 2, y + h / 2 - 4, 0xFFE9EDF7);
    }

    private void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(textRenderer, Text.literal(s), x, y, color, false);
    }
    private void right(DrawContext c, String s, int r, int y, int color) {
        text(c, s, r - textRenderer.getWidth(s), y, color);
    }
    private void centered(DrawContext c, String s, int x, int y, int color) {
        text(c, s, x - textRenderer.getWidth(s) / 2, y, color);
    }
    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int x = px(), y = py(), w = pw();
        if (app == App.HOME) {
            int cols = w >= 600 ? 4 : w >= 430 ? 3 : 2;
            int gap = 10, sx = x + 20, sy = y + 112, tw = (w - 40 - (cols - 1) * gap) / cols, th = 84;
            for (int i = 0; i < TILES.length; i++) {
                int tx = sx + i % cols * (tw + gap), ty = sy + i / cols * (th + gap);
                if (inside(mx, my, tx, ty, tw, th)) { app = TILES[i].app(); feedback = ""; return true; }
            }
        } else {
            if (inside(mx, my, x + 18, y + 70, 76, 24)) { app = App.HOME; feedback = ""; return true; }
            int cx = x + 22, cy = y + 110;
            switch (app) {
                case BANK -> {
                    if (inside(mx, my, cx + 8, cy + 128, 132, 34)) { CraftPadStore.changeBalance(100); feedback = "Добавлено 100 CR"; return true; }
                    if (inside(mx, my, cx + 150, cy + 128, 132, 34)) {
                        if (CraftPadStore.getBalance() >= 100) { CraftPadStore.changeBalance(-100); feedback = "Потрачено 100 CR"; }
                        else feedback = "Недостаточно кредитов";
                        return true;
                    }
                }
                case CALCULATOR -> {
                    if (inside(mx, my, cx + 6, cy + 84, 100, 30)) { expression = "0"; result = ""; feedback = "Очищено"; return true; }
                    if (inside(mx, my, cx + 118, cy + 84, 100, 30)) { calculate(); return true; }
                }
                case SETTINGS -> {
                    if (inside(mx, my, cx + 8, cy + 42, 126, 30) || inside(mx, my, cx + 146, cy + 42, 126, 30)) {
                        CraftPadStore.toggleClockFormat(); feedback = "Формат времени сохранён"; return true;
                    }
                }
                case SHOP -> {
                    if (inside(mx, my, cx + 4, cy + 34, 150, 76)) { CraftPadStore.setTheme("violet"); feedback = "Фиолетовая тема включена"; return true; }
                    if (inside(mx, my, cx + 166, cy + 34, 150, 76)) { CraftPadStore.setTheme("blue"); feedback = "Тема Океан включена"; return true; }
                    if (inside(mx, my, cx + 328, cy + 34, 150, 76)) { CraftPadStore.setTheme("mint"); feedback = "Мятная тема включена"; return true; }
                }
                default -> { }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void calculate() {
        try {
            double value = new Parser(expression).parse();
            result = "= " + (Math.rint(value * 1000000.0) / 1000000.0);
            feedback = "Вычислено";
        } catch (RuntimeException ex) { result = "Неверное выражение"; feedback = "Проверь выражение"; }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == 256) { close(); return true; }
        if (app == App.NOTES) {
            if (key == 259 && !note.isEmpty()) { note = note.substring(0, note.length() - 1); CraftPadStore.setNote(note); return true; }
            if (key == 257 || key == 335) { if (note.length() < 1199) note += "\n"; CraftPadStore.setNote(note); return true; }
        }
        if (app == App.CALCULATOR) {
            if (key == 259 && !expression.isEmpty()) { expression = expression.length() <= 1 ? "0" : expression.substring(0, expression.length() - 1); return true; }
            if (key == 257 || key == 335) { calculate(); return true; }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        String s = input.asString();
        if (app == App.NOTES && input.isValidChar() && !s.isEmpty() && note.length() < 1200) {
            note += s; CraftPadStore.setNote(note); return true;
        }
        if (app == App.CALCULATOR && input.isValidChar() && s.length() == 1
                && (Character.isDigit(s.charAt(0)) || "+-*/().%".indexOf(s.charAt(0)) >= 0)) {
            if (expression.equals("0")) expression = "";
            if (expression.length() < 48) expression += s;
            result = "";
            return true;
        }
        return super.charTyped(input);
    }

    @Override public void close() { MinecraftClient.getInstance().setScreen(null); }

    private static final class Parser {
        private final String s;
        private int p;
        Parser(String s) { this.s = s.replace(" ", ""); }
        double parse() {
            double v = expr();
            if (p != s.length() || !Double.isFinite(v)) throw new IllegalArgumentException();
            return v;
        }
        double expr() {
            double v = term();
            while (p < s.length() && (s.charAt(p) == '+' || s.charAt(p) == '-')) {
                char op = s.charAt(p++); double r = term(); v = op == '+' ? v + r : v - r;
            }
            return v;
        }
        double term() {
            double v = factor();
            while (p < s.length() && "*/%".indexOf(s.charAt(p)) >= 0) {
                char op = s.charAt(p++); double r = factor();
                v = op == '*' ? v * r : op == '/' ? v / r : v % r;
            }
            return v;
        }
        double factor() {
            if (p >= s.length()) throw new IllegalArgumentException();
            char c = s.charAt(p);
            if (c == '+' || c == '-') { p++; double v = factor(); return c == '-' ? -v : v; }
            if (c == '(') { p++; double v = expr(); if (p >= s.length() || s.charAt(p++) != ')') throw new IllegalArgumentException(); return v; }
            int start = p;
            while (p < s.length() && (Character.isDigit(s.charAt(p)) || s.charAt(p) == '.')) p++;
            if (start == p) throw new IllegalArgumentException();
            return Double.parseDouble(s.substring(start, p));
        }
    }
}
