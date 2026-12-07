package jp.masa.signalcontrollermod.gui;

import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import jp.masa.signalcontrollermod.gui.parts.GuiScreenCustom;
import jp.masa.signalcontrollermod.gui.signalcontroller.SignalType;
import jp.masa.signalcontrollermod.network.PacketSignalController;
import jp.masa.signalcontrollermod.utils.BlockPos;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.Keyboard;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.Mouse;
import tw.com.c_trec.rtmr.compat.gui.GuiButton;
import tw.com.c_trec.rtmr.compat.gui.GuiCheckBox;
import tw.com.c_trec.rtmr.compat.gui.GuiTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.I18n;
import org.apache.commons.lang3.EnumUtils;

import java.io.IOException;
import java.util.List;

/** 1.7.10 GUISignalController on RealTrainMod:Reborn's 1.12-style GUI layer (tw.com.c_trec.rtmr.compat.gui) (same layout, ids and behaviour) */
@Environment(EnvType.CLIENT)
public class GUISignalController extends GuiScreenCustom {
    private final TileEntitySignalController tile;
    private SignalType signalType;
    private List<BlockPos> nextSignalList;
    private List<BlockPos> displayPosList;
    private boolean above;
    private boolean last;
    private boolean repeat;
    private boolean reducedSpeed;
    private int currentScroll;

    public GUISignalController(TileEntitySignalController tile) {
        this.tile = tile;
        this.signalType = tile.getSignalType();
        this.nextSignalList = tile.getNextSignal();
        this.displayPosList = tile.getDisplayPos();
        this.above = tile.isAbove();
        this.last = tile.isLast();
        this.repeat = tile.isRepeat();
        this.reducedSpeed = tile.isReducedSpeed();
    }

    // 毎tick呼び出される
    // 文字描画だったりボタンの表示非表示の更新だった李をするところ
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        super.drawScreen(mouseX, mouseY, partialTick);
        //文字の描画
        this.fontRenderer.drawString("SignalController", this.width / 2 - 200, 20, 0xffffff);
        this.fontRenderer.drawString("SignalType", this.width / 2 - 120, this.height / 2 - 75 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("Option", this.width / 2 - 120, this.height / 2 - 50 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("last", this.width / 2 - 35, this.height / 2 - 50 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("repeat", this.width / 2 + 15, this.height / 2 - 50 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("Reduced Speed", this.width / 2 + 65, this.height / 2 - 50 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("x", this.width / 2 - 37, this.height / 2 - 25 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("y", this.width / 2 - 2, this.height / 2 - 25 + this.currentScroll, 0xffffff);
        this.fontRenderer.drawString("z", this.width / 2 + 33, this.height / 2 - 25 + this.currentScroll, 0xffffff);

        int nHeight = this.height / 2 - 30 + this.currentScroll;
        for (int i = 0; i < this.nextSignalList.size(); i++) {
            this.fontRenderer.drawString("nextSignal" + i, this.width / 2 - 120, nHeight += 25, 0xffffff);
        }
        for (int i = 0; i < this.displayPosList.size(); i++) {
            this.fontRenderer.drawString("displayPos" + i, this.width / 2 - 120, nHeight += 25, 0xffffff);
        }
        if (this.above) {
            this.fontRenderer.drawString("above", this.width / 2 - 120, nHeight += 25, 0xffffff);
        }

        for (GuiButton button : this.buttonList) {
            if (button.id == 1) {
                button.displayString = I18n.get("SignalControllerMod.gui.signalType." + this.signalType.toString());
            } else if (button.id == 1000) {
                // 1.4.0 (Kai-Z-JP, "aboveの新規設定を不可能に変更", README "aboveを新規登録できなくなった"): "above" is
                // deprecated, not removed: shown only while it is on, so it can be switched off but not on again
                button.visible = this.above;
            }
        }
    }

    //チェックボックスも
    //ボタンはここ
    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.add(new GuiButton(1, this.width / 2 - 40, this.height / 2 - 80 + this.currentScroll, 80, 20, ""));
        this.buttonList.add(new GuiCheckBox(1001, this.width / 2 - 50, this.height / 2 - 51 + this.currentScroll, "", this.last));
        this.buttonList.add(new GuiCheckBox(1002, this.width / 2, this.height / 2 - 51 + this.currentScroll, "", this.repeat));
        this.buttonList.add(new GuiCheckBox(1003, this.width / 2 + 50, this.height / 2 - 51 + this.currentScroll, "", this.reducedSpeed));
        this.buttonList.add(new GuiButton(21, this.width / 2 - 110, this.height - 30, 100, 20, "決定"));
        this.buttonList.add(new GuiButton(20, this.width / 2 + 10, this.height - 30, 100, 20, "キャンセル"));

        int nHeight = this.height / 2 - 10 + this.currentScroll;
        for (int i = 0; i < this.nextSignalList.size(); i++) {
            BlockPos nextSignal = this.nextSignalList.get(i);
            this.addGuiTextField(String.valueOf(nextSignal.X), this.width / 2 - 50, nHeight, Byte.MAX_VALUE, 30);
            this.addGuiTextField(String.valueOf(nextSignal.Y), this.width / 2 - 15, nHeight, Byte.MAX_VALUE, 30);
            this.addGuiTextField(String.valueOf(nextSignal.Z), this.width / 2 + 20, nHeight, Byte.MAX_VALUE, 30);
            this.buttonList.add(new GuiButton(5000 + i, this.width / 2 + 55, nHeight, 20, 20, "+"));
            if (this.nextSignalList.size() > 1) {
                this.buttonList.add(new GuiButton(6000 + i, this.width / 2 + 80, nHeight, 20, 20, "-"));
            }
            nHeight += 25;
        }
        for (int i = 0; i < this.displayPosList.size(); i++) {
            BlockPos displayPos = this.displayPosList.get(i);
            this.addGuiTextField(String.valueOf(displayPos.X), this.width / 2 - 50, nHeight, Byte.MAX_VALUE, 30);
            this.addGuiTextField(String.valueOf(displayPos.Y), this.width / 2 - 15, nHeight, Byte.MAX_VALUE, 30);
            this.addGuiTextField(String.valueOf(displayPos.Z), this.width / 2 + 20, nHeight, Byte.MAX_VALUE, 30);
            this.buttonList.add(new GuiButton(7000 + i, this.width / 2 + 55, nHeight, 20, 20, "+"));
            if (this.displayPosList.size() > 1) {
                this.buttonList.add(new GuiButton(8000 + i, this.width / 2 + 80, nHeight, 20, 20, "-"));
            }
            nHeight += 25;
        }
        this.buttonList.add(new GuiCheckBox(1000, this.width / 2 - 6, nHeight + 5, "", this.above));
    }

    // キーボード入力時のevent
    @Override
    public void keyTyped(char par1, int par2) throws IOException {
        super.keyTyped(par1, par2);
        this.textFieldList.forEach(textField -> textField.textboxKeyTyped(par1, par2));
        if (par2 == Keyboard.KEY_RETURN) {
            this.sendPacket();
            this.mc.setScreen(null);
        }
    }

    // button押したときのevent
    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 20) {  //キャンセル
            this.mc.setScreen(null);
        } else if (button.id == 21) {    //決定
            this.sendPacket();
            this.mc.setScreen(null);
        } else if (button.id == 1) { //signalTypeボタン
            this.signalType = (SignalType) this.getNextEnum(this.signalType);
        } else if (button.id >= 8000) {
            this.saveValue();
            this.displayPosList.remove(button.id - 8000);
            this.initGui();
        } else if (button.id >= 7000) {
            this.saveValue();
            this.displayPosList.add(button.id - 7000 + 1, new BlockPos());
            this.initGui();
        } else if (button.id >= 6000) {
            this.saveValue();
            this.nextSignalList.remove(button.id - 6000);
            this.initGui();
        } else if (button.id >= 5000) {
            this.saveValue();
            this.nextSignalList.add(button.id - 5000 + 1, new BlockPos());
            this.initGui();
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int i0 = Mouse.getEventDWheel();
        if (i0 != 0) {
            i0 = (i0 > 0) ? 25 : -25;
            this.scroll(i0);
        }
    }

    private void scroll(int par1) {
        this.currentScroll = Math.min(Math.max(this.currentScroll + par1, -this.width), 0);
        this.saveValue();
        this.initGui();
    }

    private void sendPacket() {
        this.saveValue();
        SignalControllerCore.NETWORK_WRAPPER.sendToServer(new PacketSignalController(
                this.tile,
                this.signalType,
                this.last,
                this.repeat,
                this.reducedSpeed,
                this.nextSignalList,
                this.displayPosList,
                this.above
        ));
    }

    private void saveValue() {
        this.last = ((GuiCheckBox) this.buttonList.get(1)).isChecked();
        this.repeat = ((GuiCheckBox) this.buttonList.get(2)).isChecked();
        this.reducedSpeed = ((GuiCheckBox) this.buttonList.get(3)).isChecked();
        int nextSignalSize = this.nextSignalList.size();
        for (int i = 0; i < nextSignalSize; i++) {
            this.nextSignalList.set(i, new BlockPos(
                    this.getIntGuiTextFieldText(3 * i),
                    this.getIntGuiTextFieldText(3 * i + 1),
                    this.getIntGuiTextFieldText(3 * i + 2)));
        }
        int displayPosSize = this.displayPosList.size();
        for (int i = 0; i < displayPosSize; i++) {
            this.displayPosList.set(i, new BlockPos(
                    this.getIntGuiTextFieldText(nextSignalSize * 3 + 3 * i),
                    this.getIntGuiTextFieldText(nextSignalSize * 3 + 3 * i + 1),
                    this.getIntGuiTextFieldText(nextSignalSize * 3 + 3 * i + 2)));
        }
        this.above = ((GuiCheckBox) this.buttonList.get(this.buttonList.size() - 1)).isChecked();
    }

    private int getIntGuiTextFieldText(int number) {
        String str = this.textFieldList.get(number).getText();
        int i = 0;
        if (str == null || str.isEmpty()) {
            return i;
        }

        try {
            i = Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return i;
        }
        return i;
    }

    private void addGuiTextField(String str, int xPosition, int yPosition, int maxLength, int width) {
        GuiTextField text = new GuiTextField(0, this.fontRenderer, xPosition, yPosition, width, 20);
        text.setFocused(false);
        text.setMaxStringLength(maxLength);
        text.setText(str);
        this.textFieldList.add(text);
    }

    public Enum getNextEnum(Enum e) {
        List enumList = EnumUtils.getEnumList(e.getDeclaringClass());
        int index = enumList.indexOf(e);
        return (Enum) enumList.get(enumList.size() > index + 1 ? index + 1 : 0);
    }

}
