package pg1_task2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;



public class Main {
    private static void trigger(CanvasAll canvas, String actionKey) {
        Action a = canvas.getActionMap().get(actionKey);
        if (a != null) {
            a.actionPerformed(new ActionEvent(canvas, ActionEvent.ACTION_PERFORMED, actionKey));
        } else {
            System.out.println("Nenalezena akce: " + actionKey);
        }
        canvas.requestFocusInWindow();
    }
    private static void triggerEnterClose(CanvasAll canvas) {
        Action a = canvas.getActionMap().get("closePoly");
        if (a != null) {
            a.actionPerformed(new ActionEvent(canvas, ActionEvent.ACTION_PERFORMED, "closePoly"));
        }
        canvas.requestFocusInWindow();
    }
    private static JSeparator sep() {
        JSeparator s = new JSeparator(SwingConstants.HORIZONTAL);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        return s;
    }
    private static JLabel section(String title) {
        JLabel l = new JLabel(title);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private static JButton button(String text, Runnable onClick) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.addActionListener(e -> onClick.run());
        return b;
    }
    private static JToggleButton toggle(String text, Runnable onClick) {
        JToggleButton b = new JToggleButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.addActionListener(e -> onClick.run());
        return b;
    }

    private static JLabel hint(String html) {
        JLabel l = new JLabel("<html><div style='width:240px;'>" + html + "</div></html>");
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
        return l;
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            int w = 900, h = 650;
            JFrame frame = new JFrame("PG1 Task2");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            CanvasAll canvas = new CanvasAll(w, h);
            JLabel status = new JLabel(" ");
            status.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));


            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            left.setPreferredSize(new Dimension(280, h));

            final JToggleButton[] tFillPolysRef = new JToggleButton[1];
            final JToggleButton[] tShowClipRef  = new JToggleButton[1];
            final JToggleButton[] tFillClipRef  = new JToggleButton[1];
            Runnable refresh = () -> {
                if (tFillPolysRef[0] != null) tFillPolysRef[0].setSelected(canvas.isFillStoredPolygons());
                if (tShowClipRef[0] != null)  tShowClipRef[0].setSelected(canvas.isShowClip());
                if (tFillClipRef[0] != null)  tFillClipRef[0].setSelected(canvas.isFillClipped());

                status.setText(
                        "Režim: " + canvas.getModeName()
                                + " | Seed: " + canvas.getSeedMode()
                                + " | Clip: " + (canvas.isShowClip() ? "zobrazen" : "skryt")
                                + " | Vyplň. polygony: " + (canvas.isFillStoredPolygons() ? "ON" : "OFF")
                                + " | Vyplň. ořez: " + (canvas.isFillClipped() ? "ON" : "OFF")
                );
            };

            java.util.function.BiFunction<String, Runnable, JButton> mkBtn = (text, run) -> button(text, () -> {
                run.run();
                refresh.run();
                canvas.requestFocusInWindow();
            });
            java.util.function.BiFunction<String, Runnable, JToggleButton> mkTgl = (text, run) -> toggle(text, () -> {
                run.run();
                refresh.run();
                canvas.requestFocusInWindow();
            });









            left.add(section("KRESLENÍ"));
            left.add(Box.createVerticalStrut(6));
            left.add(mkBtn.apply("Režim: Čára (L)", () -> trigger(canvas, "key_L")));
            left.add(mkTgl.apply("Přechod barev (G)", () -> trigger(canvas, "key_G")));
            left.add(mkTgl.apply("Čárkovaná (D)", () -> trigger(canvas, "key_D")));
            left.add(Box.createVerticalStrut(10));
            left.add(sep());
            left.add(Box.createVerticalStrut(10));
            left.add(section("POLYGON"));
            left.add(Box.createVerticalStrut(6));
            left.add(mkBtn.apply("Režim: Polygon (P)", () -> trigger(canvas, "key_P")));
            left.add(mkBtn.apply("Nový polygon (N)", () -> trigger(canvas, "key_N")));
            left.add(mkBtn.apply("Uzavřít polygon (Enter)", () -> triggerEnterClose(canvas)));
            JToggleButton tFillPolys = mkTgl.apply("Vyplnit polygony ScanLine (V)", () -> trigger(canvas, "key_V"));
            tFillPolysRef[0] = tFillPolys;
            left.add(tFillPolys);
            left.add(Box.createVerticalStrut(10));
            left.add(sep());
            left.add(Box.createVerticalStrut(10));
            left.add(section("VYPLNĚNÍ"));
            left.add(Box.createVerticalStrut(6));
            left.add(mkBtn.apply("Režim: SeedFill (F)", () -> trigger(canvas, "key_F")));
            left.add(mkBtn.apply("Přepnout podmínku (M)", () -> trigger(canvas, "key_M")));
            left.add(Box.createVerticalStrut(10));
            left.add(sep());
            left.add(Box.createVerticalStrut(10));
            left.add(section("OBDÉLNÍK"));
            left.add(Box.createVerticalStrut(6));
            left.add(mkBtn.apply("Zadat obdélník", canvas::armRectangleFromPanel));
            left.add(Box.createVerticalStrut(10));
            left.add(sep());
            left.add(Box.createVerticalStrut(10));
            left.add(section("OŘEZ"));
            left.add(Box.createVerticalStrut(6));
            JToggleButton tShowClip = mkTgl.apply("Zobrazit ořezový polygon (K)", () -> trigger(canvas, "key_K"));
            tShowClipRef[0] = tShowClip;
            left.add(tShowClip);
            left.add(mkBtn.apply("Editovat vrcholy ořezu (E)", () -> trigger(canvas, "key_E")));
            left.add(mkBtn.apply("Oříznout poslední polygon (O)", () -> trigger(canvas, "key_O")));
            JToggleButton tFillClip = mkTgl.apply("Vyplnit výsledek ořezu (S)", () -> trigger(canvas, "key_S"));
            tFillClipRef[0] = tFillClip;
            left.add(tFillClip);
            left.add(mkBtn.apply("Obrátit orientaci ořezu (I)", () -> trigger(canvas, "key_I")));
            left.add(Box.createVerticalStrut(10));
            left.add(sep());
            left.add(Box.createVerticalStrut(10));
            left.add(section("MAZÁNÍ"));
            left.add(Box.createVerticalStrut(6));
            left.add(mkBtn.apply("Vymazat vše (C)", () -> trigger(canvas, "key_C")));
            frame.add(left, BorderLayout.WEST);
            frame.add(canvas, BorderLayout.CENTER);
            frame.add(status, BorderLayout.SOUTH);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            refresh.run();
            canvas.requestFocusInWindow();
        });
    }
}
