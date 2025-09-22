package Ui;

import javafx.beans.property.*;

public class Player {
    private final StringProperty name = new SimpleStringProperty();
    private final IntegerProperty hp = new SimpleIntegerProperty(10);
    private final IntegerProperty money = new SimpleIntegerProperty(100);
    private final IntegerProperty med = new SimpleIntegerProperty(2);
    private final IntegerProperty atk = new SimpleIntegerProperty(1);
    private final IntegerProperty pos = new SimpleIntegerProperty(0); // 0..43 on 12x12 edge

    private final StringProperty color = new SimpleStringProperty("#ffffff"); // hex for token

    public Player(String name, String colorHex) {
        setName(name);
        setColor(colorHex);
    }

    // getters/setters (properties)
    public String getName() { return name.get(); }
    public void setName(String v) { name.set(v); }
    public StringProperty nameProperty() { return name; }

    public int getHp() { return hp.get(); }
    public void setHp(int v) { hp.set(v); }
    public IntegerProperty hpProperty() { return hp; }

    public int getMoney() { return money.get(); }
    public void setMoney(int v) { money.set(v); }
    public IntegerProperty moneyProperty() { return money; }

    public int getMed() { return med.get(); }
    public void setMed(int v) { med.set(v); }
    public IntegerProperty medProperty() { return med; }

    public int getAtk() { return atk.get(); }
    public void setAtk(int v) { atk.set(v); }
    public IntegerProperty atkProperty() { return atk; }

    public int getPos() { return pos.get(); }
    public void setPos(int v) { pos.set(v); }
    public IntegerProperty posProperty() { return pos; }

    public String getColor() { return color.get(); }
    public void setColor(String v) { color.set(v); }
    public StringProperty colorProperty() { return color; }
}

