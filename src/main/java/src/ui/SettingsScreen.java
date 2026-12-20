package src.ui;

import java.awt.*;
import javax.swing.*;
import java.util.Map;
import java.util.function.Consumer;
import src.settings.Settings;
import src.input.*;
import static src.ui.Theme.*;
import static java.awt.event.KeyEvent.*;

public final class SettingsScreen extends Scene {
    private final JTextField[] names={new JTextField(),new JTextField()};
    private int width, fps, music, effects;
    private boolean muted, reduced;
    private Map<Integer,KeyMap> keys;
    private final MenuButton[] options=new MenuButton[7];
    private final MenuButton[][] bindings=new MenuButton[2][InputFrame.Button.values().length];
    private KeyMap capture;
    private String status="Chọn một phím để thay đổi.";

    public SettingsScreen(Settings settings, Consumer<Settings> save, Runnable cancel) {
        super(cancel);
        for(int i=0;i<options.length;i++) {
            int index=i;
            options[i]=button("",55,148+i*57,420,50,()->adjust(index,1));
        }
        for (int n=1;n<=2;n++) for (var b : ControlsScreen.ROWS) {
            int seat=n;
            bindings[n-1][b.ordinal()]=button("",718+(n-1)*258,148+51*ControlsScreen.ROWS.indexOf(b),248,47,()->{
                capture=new KeyMap(seat,b);
                status="Nhấn phím mới cho P"+seat+" · "+ControlsScreen.action(b)+"    (Esc để hủy)";
                repaint();
            });
        }
        button("Mặc định",55,620,290,65,()->load(Settings.DEFAULT));
        button("Hủy",627,620,240,65,cancel);
        var apply=button("Áp dụng",883,620,335,65,()->save.accept(value()));
        for(int i=0;i<2;i++) {
            var field=names[i];
            field.setBackground(PANEL);
            field.setForeground(seat(i+1));
            field.setCaretColor(PAPER);
            field.setHorizontalAlignment(JTextField.CENTER);
            field.setBorder(BorderFactory.createLineBorder(seat(i+1),2));
            field.getAccessibleContext().setAccessibleName("Tên P"+(i+1));
            field.addActionListener(e->focus(apply));
            add(field);
        }
        bind(VK_F2);
        load(settings);
        focus(apply);
    }

    @Override public void doLayout() {
        super.doLayout();
        var vp=Viewport.fit(getWidth(),getHeight());
        for(int i=0;i<2;i++) {
            names[i].setBounds(vp.bounds(718+i*258,38,248,49));
            names[i].setFont(font((int)Math.round(21*vp.scale())));
        }
    }

    private void load(Settings s) {
        names[0].setText(s.names().first());
        names[1].setText(s.names().second());
        width=s.width(); fps=s.fps(); music=s.music(); effects=s.effects();
        muted=s.muted(); reduced=s.reduced(); keys=s.keys(); capture=null;
        refresh();
    }
    public Settings value() { return new Settings(width,fps,music,effects,muted,reduced,keys,new Settings.Names(names[0].getText(),names[1].getText())); }

    private void refresh() {
        options[0].setText("Cửa sổ    "+width+" × "+value().height());
        options[1].setText("Đếm ngược    "+fps+" FPS");
        options[2].setText("Nhạc    "+music+"%");
        options[3].setText("Hiệu ứng    "+effects+"%");
        options[4].setText("Tắt âm thanh    "+(muted?"Có":"Không"));
        options[5].setText("Giảm chuyển động    "+(reduced?"Có":"Không"));
        String preset=keys.equals(KeyMap.DEFAULT)?"Cả hai":keys.equals(Settings.preset(Settings.Preset.LAPTOP))?
                "Laptop":keys.equals(Settings.preset(Settings.Preset.NUMPAD))?"Numpad":"Tùy chỉnh";
        options[6].setText("Bộ phím    "+preset);
        for (int n=1;n<=2;n++) for(var b : InputFrame.Button.values())
            bindings[n-1][b.ordinal()].setText(KeyMap.label(keys,n,b));
        repaint();
    }

    private static int volume(int value,int delta) {
        if (value==100 && delta>0) return 0;
        if (value==0 && delta<0) return 100;
        return Math.clamp(value+10*delta,0,100);
    }

    private void adjust(int index,int delta) {
        switch (index) {
            case 0 -> width=width==800?(delta>0?1280:1920):width==1280?(delta>0?1920:800):(delta>0?800:1280);
            case 1 -> fps=90-fps;
            case 2 -> music=volume(music,delta);
            case 3 -> effects=volume(effects,delta);
            case 4 -> muted=!muted;
            case 5 -> reduced=!reduced;
            case 6 -> {
                var all=Settings.Preset.values();
                int current=0;
                for(int i=0;i<all.length;i++) if(keys.equals(Settings.preset(all[i]))) current=i;
                keys=Settings.preset(all[Math.floorMod(current+delta,all.length)]);
            }
        }
        refresh();
    }

    public boolean capturing() { return capture!=null; }
    public void acceptKey(int key) {
        if (capture==null) return;
        try {
            if (key==VK_ESCAPE) status="Đã hủy gán phím.";
            else {
                keys=value().rebind(capture,key).keys();
                status="Đã đổi phím. Chọn Áp dụng để lưu.";
            }
        } catch (IllegalArgumentException ex) { status=ex.getMessage(); }
        capture=null;
        refresh();
    }
    @Override public void navigate(int key) {
        if (capturing()) { acceptKey(key); return; }
        if(key==VK_F2) {
            var field=names[names[0].isFocusOwner()?1:0];
            field.requestFocusInWindow();
            field.selectAll();
            return;
        }
        if((names[0].isFocusOwner() || names[1].isFocusOwner()) && key!=VK_ESCAPE) return;
        if (key==VK_LEFT || key==VK_RIGHT) {
            for(int i=0;i<options.length;i++) if(options[i].selected()) {
                adjust(i,key==VK_LEFT?-1:1);
                return;
            }
        }
        super.navigate(key);
    }

    @Override protected void paintScene(Graphics2D g) {
        backdrop(g);
        heading(g,"Cài đặt","");
        text(g,"F2 · Tên người chơi",390,55,21,GOLD);
        text(g,"Lưu tối đa 12 ký tự",390,81,18,MUTED);
        text(g,"← →  Điều chỉnh",64,129,23,MUTED);
        center(g,"P1",842,129,26,BLUE);
        center(g,"P2",1100,129,26,ORANGE);
        for(var b:ControlsScreen.ROWS)
            text(g,ControlsScreen.action(b),508,181+51*ControlsScreen.ROWS.indexOf(b),23,PAPER);
        text(g,status,65,589,24,GOLD);
    }
}
