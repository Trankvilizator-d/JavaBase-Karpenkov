import java.util.Calendar;
import java.util.Date;

public class FitnessClub {
    private static final int CLUB_OPEN = 6;
    private static final int CLUB_CLOSE = 24;

    private final Membership[] gymMembers = new Membership[100];
    private final Membership[] poolMembers = new Membership[100];
    private final Membership[] groupMembers = new Membership[100];
    private final Membership[] spaMembers = new Membership[100];
    private int gymCount = 0;
    private int poolCount = 0;
    private int groupCount = 0;
    private int spaCount = 0;

    public boolean registerInZone(Membership membership, String zone) {
        // Защищаемся от пустых аргументов
        if (membership == null || zone == null) {
            return false;
        }

        Calendar cal = Calendar.getInstance();
        int currentHour = cal.get(Calendar.HOUR_OF_DAY);

        // Часы работы клуба
        if (currentHour < CLUB_OPEN || currentHour >= CLUB_CLOSE) {
            System.out.println("Клуб закрыт для " + membership.getOwner().getFirstName());
            return false;
        }

        // Проверяем срок действия абонемента
        if (new Date().after(membership.getExpirationDate())) {
            System.out.println("Абонемент истек у " + membership.getOwner().getFirstName());
            return false;
        }

        int accessFrom;
        int accessTo;
        boolean hasAccess;

        if (membership instanceof RegularMembership) {
            RegularMembership rm = (RegularMembership) membership;
            accessFrom = rm.getAccessFrom();
            accessTo = rm.getAccessTo();
            hasAccess = rm.hasAccessTo(zone);
        } else if (membership instanceof VIPMembership) {
            VIPMembership vm = (VIPMembership) membership;
            accessFrom = vm.getAccessFrom();
            accessTo = vm.getAccessTo();
            hasAccess = vm.hasAccessTo(zone);
        } else {
            return false;
        }

        // Проверяем, разрешена ли зона абонементом
        if (!hasAccess) {
            System.out.println("Абонемент не дает доступ в " + zone);
            return false;
        }

        // Проверяем часы доступа конкретного типа абонемента
        if (currentHour < accessFrom || currentHour >= accessTo) {
            System.out.println("Клуб закрыт для " + membership.getOwner().getFirstName());
            return false;
        }

        Membership[] targetArray;
        int count;

        switch (zone) {
            case "gym":
                targetArray = gymMembers;
                count = gymCount;
                break;
            case "pool":
                targetArray = poolMembers;
                count = poolCount;
                break;
            case "group":
                targetArray = groupMembers;
                count = groupCount;
                break;
            case "spa":
                targetArray = spaMembers;
                count = spaCount;
                break;
            default:
                return false;
        }

        // Ищем дубликат клиента в зоне
        for (int i = 0; i < count; i++) {
            if (targetArray[i] != null &&
                    targetArray[i].getOwner().getId() == membership.getOwner().getId()) {
                System.out.println(membership.getOwner().getFirstName() + " уже в " + zone);
                return true;
            }
        }

        // Проверяем, есть ли свободные места
        if (count >= targetArray.length) {
            System.out.println("Нет свободных мест в " + zone);
            return false;
        }

        // Добавляем клиента в выбранную зону
        targetArray[count] = membership;
        if (zone.equals("gym")) {
            gymCount++;
        } else if (zone.equals("pool")) {
            poolCount++;
        } else if (zone.equals("group")) {
            groupCount++;
        } else if (zone.equals("spa")) {
            spaCount++;
        }

        System.out.println(membership.getOwner().getFirstName() + " вошел в " + zone);
        return true;
    }

    public void leaveZone(Membership membership, String zone) {
        // Удаляем клиента из указанной зоны
        Membership[] targetArray;
        int count;

        switch (zone) {
            case "gym":
                targetArray = gymMembers;
                count = gymCount;
                break;
            case "pool":
                targetArray = poolMembers;
                count = poolCount;
                break;
            case "group":
                targetArray = groupMembers;
                count = groupCount;
                break;
            case "spa":
                targetArray = spaMembers;
                count = spaCount;
                break;
            default:
                return;
        }

        for (int i = 0; i < count; i++) {
            if (targetArray[i] == membership) {
                for (int j = i; j < count - 1; j++) {
                    targetArray[j] = targetArray[j + 1];
                }
                targetArray[count - 1] = null;

                if (zone.equals("gym")) {
                    gymCount--;
                } else if (zone.equals("pool")) {
                    poolCount--;
                } else if (zone.equals("group")) {
                    groupCount--;
                } else if (zone.equals("spa")) {
                    spaCount--;
                }

                System.out.println(membership.getOwner().getFirstName() + " вышел из " + zone);
                break;
            }
        }
    }

    public void closeClub() {
        // Полностью очищаем все зоны и счетчики
        clearArray(gymMembers, gymCount);
        clearArray(poolMembers, poolCount);
        clearArray(groupMembers, groupCount);
        clearArray(spaMembers, spaCount);
        gymCount = 0;
        poolCount = 0;
        groupCount = 0;
        spaCount = 0;
        System.out.println("Клуб закрыт, все клиенты покинули залы");
    }

    public Membership changeMembership(Client client, Membership newMembership) {
        // Снимаем клиента со всех зон и возвращаем новый абонемент
        if (client == null || newMembership == null) {
            return null;
        }

        removeClientFromArray(gymMembers, gymCount, client);
        removeClientFromArray(poolMembers, poolCount, client);
        removeClientFromArray(groupMembers, groupCount, client);
        removeClientFromArray(spaMembers, spaCount, client);

        System.out.println("Клиент " + client.getFirstName() +
                " сменил абонемент на " +
                (newMembership instanceof VIPMembership ? "VIP" : "Обычный"));
        return newMembership;
    }

    private void clearArray(Membership[] array, int count) {
        // Очищаем только заполненную часть массива
        for (int i = 0; i < count; i++) {
            array[i] = null;
        }
    }

    private void removeClientFromArray(Membership[] array, int count, Client client) {
        // Удаляем клиента с последующим сдвигом элементов
        for (int i = 0; i < count; i++) {
            if (array[i] != null && array[i].getOwner().getId() == client.getId()) {
                for (int j = i; j < count - 1; j++) {
                    array[j] = array[j + 1];
                }
                array[count - 1] = null;
                count--;
                i--;
            }
        }
    }
}