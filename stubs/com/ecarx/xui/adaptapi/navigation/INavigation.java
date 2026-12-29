package com.ecarx.xui.adaptapi.navigation;

import com.ecarx.xui.adaptapi.navigation.dr.IDrAutoByFwk;
import com.ecarx.xui.adaptapi.navigation.dr.IDrAutoByMap;
import com.ecarx.xui.adaptapi.navigation.speed.ISpeed;

public interface INavigation {
    ISpeed getSpeedInfo();

    IDrAutoByFwk getDrAutoByFwk();

    IDrAutoByMap getDrAutoByMap();
}
