package ru.itmo.lab3.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class ChangedPoint {

    private int x;
    private double y;

    @Column(name = "hit_b")
    private boolean hitB;

    public boolean isHitA() {
        return !hitB;
    }

    public String getFormattedY(){
        return BigDecimal.valueOf(y).setScale(5, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }


}
