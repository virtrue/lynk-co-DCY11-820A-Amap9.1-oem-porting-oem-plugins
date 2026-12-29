package android.content;
public class Context {
    public int permission;
    public int checkSelfPermission(String name) {
        if (!name.equals("android.car.permission.CAR_VENDOR_EXTENSION")) throw new AssertionError(name);
        return permission;
    }
}
