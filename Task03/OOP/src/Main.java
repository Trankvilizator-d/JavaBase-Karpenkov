public class Main {
    public static void main(String[] args) {
        // Создание клиентов
        Client client1 = new Client(1, "Сергей", "Пупкин", 2001);
        Client client2 = new Client(2, "Ирина", "Попова", 1991);

        // Создание абонементов
        RegularMembership regular = new RegularMembership(client1);
        VIPMembership vip = new VIPMembership(client2);

        // Создание фитнес-клуба
        FitnessClub club = new FitnessClub();

        System.out.println("=== Проверка доступа ===");

        // Обычный абонемент в зал
        club.registerInZone(regular, "gym");

        // Обычный абонемент в бассейн (должен отказать)
        club.registerInZone(regular, "pool");

        // VIP абонемент в бассейн
        club.registerInZone(vip, "pool");

        // VIP абонемент в групповые занятия
        club.registerInZone(vip, "group");

        System.out.println("\n=== Закрытие клуба ===");
        club.closeClub();

        System.out.println("\n=== Смена абонемента ===");
        // Смена абонемента для первого клиента
        VIPMembership newVip = (VIPMembership) club.changeMembership(client1, new VIPMembership(client1));

        // Проверка нового абонемента
        System.out.println("\n=== Проверка нового абонемента ===");
        club.registerInZone(newVip, "pool");
    }
}