package com.ecarx.xui.adaptapi.navigation.dr;

public interface IDrAPInfo {
    IMountAngle getMountAngle();

    interface IMountAngle {
        float getYawMountAngle();

        float getPitchMountAngle();

        float getRollMountAngle();
    }
}
