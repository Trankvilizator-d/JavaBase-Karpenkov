public class VIPMembership extends Membership {
    private final String type = "vip";
    private final String[] allowedZones = {"gym", "pool", "group", "spa"};
    private final int accessFrom = 6;
    private final int accessTo = 24;

    public VIPMembership(Client owner) {
        // Передаем владельца в базовый абонемент
        super(owner);
    }

    public String getType() { return type; }
    public String[] getAllowedZones() { return allowedZones; }
    public int getAccessFrom() { return accessFrom; }
    public int getAccessTo() { return accessTo; }

    public boolean hasAccessTo(String zone) {
        // Проверяем, доступна ли зона для VIP
        for (String z : allowedZones) {
            if (z.equals(zone)) return true;
        }
        return false;
    }
}

