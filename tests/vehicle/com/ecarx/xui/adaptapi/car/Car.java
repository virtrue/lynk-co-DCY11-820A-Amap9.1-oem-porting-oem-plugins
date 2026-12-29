package com.ecarx.xui.adaptapi.car;
import android.content.Context;
public class Car {
    public static ICar factory;
    public static ICar create(Context context) { return factory; }
}
