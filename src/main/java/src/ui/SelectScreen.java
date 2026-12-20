package src.ui;

import java.awt.*;
import src.render.DeviceImages;
import java.util.Map;
import src.app.SelectionModel;
import src.assets.*;
import src.combat.FighterDef;
import src.input.*;
import static java.awt.event.KeyEvent.*;
import static src.ui.Theme.*;

public final class SelectScreen extends Scene {
    private final transient DeviceImages previews=new DeviceImages(4);
    private final transient DeviceImages avatars=new DeviceImages(FighterCatalog.ROSTER.size());
    private final SelectionModel model;
    private final Map<Integer,KeyMap> keys;
    private final MenuButton lock;
    private final MenuButton[] portraits=new MenuButton[FighterCatalog.ROSTER.size()];
    private final int[] index={0,2};
    private int seat=1;
    private boolean keyboardActivation;
    private boolean info;
    private final MenuButton toggle;
    private final transient Map<FighterDef,FighterInfo> details=new java.util.EnumMap<>(FighterDef.class);

    public SelectScreen(SelectionModel model, Map<Integer,KeyMap> keys, Runnable next, Runnable back) {
        super(back);
        this.model=model;
        this.keys=keys;
        for (int i=0;i<portraits.length;i++) {
            int slot=i;
            var b=new MenuButton(FighterCatalog.ROSTER.get(i).name(),()->portrait(slot)) {
                @Override protected void paintComponent(Graphics original) {
                    var g=(Graphics2D)original.create();
                    quality(g);
                    g.scale(getWidth()/150.0,getHeight()/154.0);
                    g.setColor(PANEL);
                    g.fillRect(0,0,150,154);
                    g.setColor(selected() ? GOLD : getModel().isRollover() ? BLUE : LINE);
                    g.setStroke(new BasicStroke(selected()?6:2));
                    g.drawRect(3,3,144,148);
                    if (isEnabled()) {
                        var id=FighterCatalog.PLAYABLE.get(slot);
                        avatars.draw(g,AssetStore.image(FighterCatalog.avatar(id)),25,12,100,100);
                        center(g,FighterCatalog.ROSTER.get(slot).name(),75,137,slot==3?19:23,PAPER);
                        for (int s=1;s<=2;s++) if (index[s-1]==slot) {
                            int x=s==1?5:104;
                            g.setColor(seat(s));
                            g.fillRect(x,6,41,31);
                            center(g,"P"+s,x+20,29,21,INK);
                        }
                    } else {
                        g.setColor(MUTED);
                        g.setStroke(new BasicStroke(5));
                        g.drawArc(61,33,28,38,0,180);
                        g.fillRoundRect(52,50,46,34,6,6);
                        center(g,FighterCatalog.ROSTER.get(slot).name(),75,121,18,MUTED);
                    }
                    g.dispose();
                }
            };
            b.setEnabled(FighterCatalog.PLAYABLE.containsKey(i));
            if (!b.isEnabled()) b.setToolTipText("Ô dự phòng");
            portraits[i]=place(b,326+(i%4)*158,94+(i/4)*162,150,154);
        }
        for(int n=1;n<=2;n++) {
            int side=n;
            var id=chosen(n);
            if(id!=null) for(int slot=0;slot<portraits.length;slot++)
                if(FighterCatalog.PLAYABLE.get(slot)==id) index[n-1]=slot;
            button("Chọn P"+n,n==1?48:988,478,244,54,()->{
                if (keyboardActivation || chosen(side)!=null) undo(side);
                else pick(side,index[side-1]);
            });
        }
        lock=button("Vào chọn sân",445,586,390,64,next);
        button("Quay lại",50,580,230,54,back);
        toggle=button("F4 · Thông tin",971,580,278,54,this::toggleInfo);
        bind(VK_F4);
        keys.keySet().forEach(this::bind);
        refresh();
    }

    private FighterDef chosen(int side) { return side==1 ? model.first() : model.second(); }

    private void refresh() {
        lock.setEnabled(model.ready());
        focus(model.ready()?lock:portraits[index[seat-1]]);
        repaint();
    }
    private void portrait(int slot) {
        if (keyboardActivation) {
            pick(seat,slot);
            return;
        }
        if (model.ready()) return;
        seat=model.first()==null?1:2;
        index[seat-1]=slot;
        refresh();
    }

    private void undo(int side) {
        seat=side;
        model.clear(side);
        refresh();
    }
    private void pick(int side,int slot) {
        if(!model.pick(side,slot)) return;
        index[side-1]=slot;
        seat=3-side;
        refresh();
    }

    private void toggleInfo() {
        info=!info;
        toggle.setText(info?"F4 · Xem dáng":"F4 · Thông tin");
        refresh();
    }

    @Override public void navigate(int code) {
        if(code==VK_F4) { toggleInfo(); return; }
        var binding=keys.get(code);
        if (binding!=null) {
            int side=binding.seat();
            switch (binding.button()) {
                case LEFT,RIGHT -> {
                    if (chosen(side)==null) {
                        seat=side;
                        int delta=binding.button()==InputFrame.Button.LEFT?-1:1;
                        do {
                            index[side-1]=Math.floorMod(index[side-1]+delta,portraits.length);
                        } while(!portraits[index[side-1]].isEnabled());
                        refresh();
                    }
                    return;
                }
                case PUNCH -> { pick(side,index[side-1]); return; }
                case KICK -> { undo(side); return; }
                default -> {}
            }
        }
        // Scene activates the focused button via doClick for Enter and Space.
        keyboardActivation=true;
        try { super.navigate(code); }
        finally { keyboardActivation=false; }
    }

    @Override protected void paintScene(Graphics2D g) {
        backdrop(g);
        heading(g,"Chọn võ sĩ","Di chuyển để chọn    •    Đấm để khóa    •    Đá để hủy    •    Enter tiếp tục    •    Esc quay lại");
        if (portraits.length>FighterCatalog.PLAYABLE.size()) center(g,(portraits.length-FighterCatalog.PLAYABLE.size())+" ô dự phòng",880,70,22,MUTED);
        for(int s=1;s<=2;s++) {
            int x=s==1?170:1110;
            var fighter=chosen(s);
            Color color=seat(s);
            var preview=FighterCatalog.PLAYABLE.get(index[s-1]);
            if(info) {
                var data=details.computeIfAbsent(preview,FighterInfo::of);
                g.setColor(PANEL);
                g.fillRoundRect(x-149,94,298,375,18,18);
                String title="P"+s+" · "+preview.displayName()+(fighter!=null?" ✓":"");
                center(g,title,x,126,fit(g,title,23,278),color);
                center(g,data.stats(),x,155,19,PAPER);
                center(g,data.damage(),x,181,18,PAPER);
                center(g,"Sát thương gốc × "+data.multiplier(),x,204,16,MUTED);
                center(g,data.trait(),x,231,fit(g,data.trait(),17,278),color);
                skill(g,x,264,data.skill(),data.first());
                skill(g,x,346,data.ultimate(),data.second());
                String weak="Yếu · "+data.weakness();
                center(g,weak,x,449,fit(g,weak,17,276),ORANGE);
            } else {
                center(g,"P"+s+(fighter!=null?"  •  Đã khóa":seat==s?"  •  Đang chọn":"  •  Chờ"),x,165,26,color);
                String pose=s==2?"ridle":preview==FighterDef.VEGETA?"vegetaIdle":"idle";
                previews.draw(g,AssetStore.image("/res/hd/"+preview.id+"/"+pose+".png"),x-128,188,256,240);
                center(g,FighterCatalog.ROSTER.get(index[s-1]).name(),x,451,30,PAPER);
            }
            center(g,KeyMap.label(keys,s,InputFrame.Button.PUNCH)+"  /  "+KeyMap.label(keys,s,InputFrame.Button.KICK),x,566,21,color);
        }
    }

    private static void skill(Graphics2D g,int x,int y,String title,String description) {
        center(g,title,x,y,fit(g,title,18,278),GOLD);
        int split=description.lastIndexOf(' ',description.length()/2);
        String a=description.substring(0,split),b=description.substring(split+1);
        int size=fit(g,a,fit(g,b,17,276),276);
        center(g,a,x,y+24,size,PAPER);
        center(g,b,x,y+46,size,PAPER);
    }
}
