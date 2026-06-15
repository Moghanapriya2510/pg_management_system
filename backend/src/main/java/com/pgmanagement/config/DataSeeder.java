package com.pgmanagement.config;

import com.pgmanagement.entity.*;
import com.pgmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demo data loader. Only runs under the `h2` (dev/demo) profile — the default
 * `mysql` profile starts with an EMPTY database (no demo users, PGs, etc.).
 */
@Component
@Profile("h2")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PGRepository pgRepo;
    private final RoomRepository roomRepo;
    private final RoomAssignmentRepository assignmentRepo;
    private final RentRecordRepository rentRepo;
    private final ComplaintRepository complaintRepo;
    private final MaintenanceRequestRepository maintenanceRepo;
    private final AnnouncementRepository announcementRepo;
    private final NotificationRepository notifRepo;
    private final FoodMenuRepository foodMenuRepo;
    private final ForumPostRepository forumPostRepo;
    private final ForumReplyRepository forumReplyRepo;
    private final RoomRequestRepository roomRequestRepo;
    private final PGReviewRepository pgReviewRepo;
    private final ElectricityBillRepository electricityBillRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepo.existsByEmail("owner@demo.com")) {
            log.info("Demo data already seeded — skipping.");
            return;
        }

        log.info("Seeding Nest Hub demo data...");

        // ═══════════════════════════════════════════════════════════════════
        // USERS — Owner + Active Tenants + One Applicant
        // ═══════════════════════════════════════════════════════════════════
        User owner = userRepo.save(User.builder()
                .name("Rajesh Kumar")
                .email("owner@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.OWNER)
                .phone("+91 98765 43210")
                .build());

        // Active tenant — assigned, primary demo tenant
        User aarav = userRepo.save(User.builder()
                .name("Aarav Patel")
                .email("aarav@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.TENANT)
                .phone("+91 99840 11223")
                .build());

        // Active tenant — assigned, partial-occupancy room
        User priya = userRepo.save(User.builder()
                .name("Priya Iyer")
                .email("priya@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.TENANT)
                .phone("+91 98456 78901")
                .build());

        // Active tenant — assigned
        User rohan = userRepo.save(User.builder()
                .name("Rohan Krishnan")
                .email("rohan@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.TENANT)
                .phone("+91 90123 45678")
                .build());

        // Pending applicant — submitted Room Request, NOT yet assigned (for GA demo)
        User ananya = userRepo.save(User.builder()
                .name("Ananya Reddy")
                .email("ananya@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.TENANT)
                .phone("+91 91234 56712")
                .build());

        // Generic demo login (keeps backward compat with any old hard-coded creds)
        User tenantGeneric = userRepo.save(User.builder()
                .name("Karthik Menon")
                .email("tenant@demo.com")
                .password(passwordEncoder.encode("demo123"))
                .role(User.Role.TENANT)
                .phone("+91 99887 76655")
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // PG PROPERTIES
        // ═══════════════════════════════════════════════════════════════════
        PG pg1 = pgRepo.save(PG.builder()
                .owner(owner)
                .name("Sunrise Boys PG")
                .address("12, MG Road, Koramangala 4th Block, Bengaluru - 560034")
                .city("Bengaluru")
                .locality("Koramangala")
                .rules("No smoking indoors. Visitors allowed till 9 PM. Common area must be kept clean. Quiet hours after 10:30 PM.")
                .amenities("WiFi, AC (selected rooms), Hot Water, Meals (Breakfast & Dinner), Laundry, 2-wheeler Parking, CCTV")
                .phone("+91 98765 43210")
                .totalRooms("10")
                .build());

        PG pg2 = pgRepo.save(PG.builder()
                .owner(owner)
                .name("Lotus Heights Co-living")
                .address("45, HSR Layout Sector 2, Bengaluru - 560102")
                .city("Bengaluru")
                .locality("HSR Layout")
                .rules("Quiet hours after 11 PM. No pets. Monthly rent due by 5th. Guests must register at reception.")
                .amenities("WiFi 200 Mbps, Geyser, TV in common area, 24/7 Security, Power Backup, Gym Access")
                .phone("+91 98765 43220")
                .totalRooms("6")
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // ROOMS — Mix of occupied, partial, and vacant
        // ═══════════════════════════════════════════════════════════════════
        Room r101 = roomRepo.save(Room.builder().pg(pg1).roomNumber("101").capacity(1)
                .rentAmount(new BigDecimal("8500")).type(Room.RoomType.SINGLE)
                .floor(1).hasAc(true).isOccupied(true).build());
        // 102 — DOUBLE with only 1 tenant (showcases partial occupancy)
        Room r102 = roomRepo.save(Room.builder().pg(pg1).roomNumber("102").capacity(2)
                .rentAmount(new BigDecimal("6000")).type(Room.RoomType.DOUBLE)
                .floor(1).hasAc(false).isOccupied(false).build());
        Room r103 = roomRepo.save(Room.builder().pg(pg1).roomNumber("103").capacity(1)
                .rentAmount(new BigDecimal("9000")).type(Room.RoomType.SINGLE)
                .floor(2).hasAc(true).isOccupied(true).build());
        Room r104 = roomRepo.save(Room.builder().pg(pg1).roomNumber("104").capacity(3)
                .rentAmount(new BigDecimal("4500")).type(Room.RoomType.TRIPLE)
                .floor(2).hasAc(false).isOccupied(false).build());
        // 105 — VACANT, AC, floor 1, SINGLE → matches Ananya's pending request perfectly (GA demo!)
        Room r105 = roomRepo.save(Room.builder().pg(pg1).roomNumber("105").capacity(1)
                .rentAmount(new BigDecimal("8000")).type(Room.RoomType.SINGLE)
                .floor(1).hasAc(true).isOccupied(false).build());

        Room r201 = roomRepo.save(Room.builder().pg(pg2).roomNumber("201").capacity(2)
                .rentAmount(new BigDecimal("5500")).type(Room.RoomType.DOUBLE)
                .floor(1).hasAc(false).isOccupied(false).build());
        Room r202 = roomRepo.save(Room.builder().pg(pg2).roomNumber("202").capacity(1)
                .rentAmount(new BigDecimal("7500")).type(Room.RoomType.SINGLE)
                .floor(2).hasAc(true).isOccupied(false).build());

        // ═══════════════════════════════════════════════════════════════════
        // ROOM ASSIGNMENTS — Active tenancies
        // ═══════════════════════════════════════════════════════════════════
        assignmentRepo.save(RoomAssignment.builder()
                .tenant(aarav).room(r101).joinDate(LocalDate.now().minusMonths(3)).isActive(true).build());
        assignmentRepo.save(RoomAssignment.builder()
                .tenant(priya).room(r102).joinDate(LocalDate.now().minusMonths(1)).isActive(true).build());
        assignmentRepo.save(RoomAssignment.builder()
                .tenant(rohan).room(r103).joinDate(LocalDate.now().minusMonths(2)).isActive(true).build());

        // ═══════════════════════════════════════════════════════════════════
        // RENT RECORDS — Mix of paid, pending, overdue
        // ═══════════════════════════════════════════════════════════════════
        String currentMonth = LocalDate.now().toString().substring(0, 7);
        String lastMonth    = LocalDate.now().minusMonths(1).toString().substring(0, 7);
        String prevMonth    = LocalDate.now().minusMonths(2).toString().substring(0, 7);

        // Aarav — paid history, current pending
        rentRepo.save(RentRecord.builder().tenant(aarav).room(r101).month(prevMonth)
                .amount(new BigDecimal("8500")).status(RentRecord.RentStatus.PAID)
                .dueDate(LocalDate.now().minusMonths(2).withDayOfMonth(5))
                .paidDate(LocalDate.now().minusMonths(2).withDayOfMonth(3)).build());
        rentRepo.save(RentRecord.builder().tenant(aarav).room(r101).month(lastMonth)
                .amount(new BigDecimal("8500")).status(RentRecord.RentStatus.PAID)
                .dueDate(LocalDate.now().minusMonths(1).withDayOfMonth(5))
                .paidDate(LocalDate.now().minusMonths(1).withDayOfMonth(4)).build());
        rentRepo.save(RentRecord.builder().tenant(aarav).room(r101).month(currentMonth)
                .amount(new BigDecimal("8500")).status(RentRecord.RentStatus.PENDING)
                .dueDate(LocalDate.now().withDayOfMonth(5)).build());

        // Priya — pending
        rentRepo.save(RentRecord.builder().tenant(priya).room(r102).month(currentMonth)
                .amount(new BigDecimal("6000")).status(RentRecord.RentStatus.PENDING)
                .dueDate(LocalDate.now().withDayOfMonth(5)).build());

        // Rohan — last month paid, current pending (good demo: owner can chat with this one)
        rentRepo.save(RentRecord.builder().tenant(rohan).room(r103).month(lastMonth)
                .amount(new BigDecimal("9000")).status(RentRecord.RentStatus.PAID)
                .dueDate(LocalDate.now().minusMonths(1).withDayOfMonth(5))
                .paidDate(LocalDate.now().minusMonths(1).withDayOfMonth(2)).build());
        rentRepo.save(RentRecord.builder().tenant(rohan).room(r103).month(currentMonth)
                .amount(new BigDecimal("9000")).status(RentRecord.RentStatus.PENDING)
                .dueDate(LocalDate.now().withDayOfMonth(5)).build());

        // ═══════════════════════════════════════════════════════════════════
        // COMPLAINTS
        // ═══════════════════════════════════════════════════════════════════
        complaintRepo.save(Complaint.builder()
                .tenant(aarav).pg(pg1)
                .title("Water leakage in bathroom")
                .description("There is a water leakage near the shower area. The floor gets wet and is causing a slipping hazard. Needs urgent attention.")
                .status(Complaint.ComplaintStatus.IN_PROGRESS)
                .ownerNote("Plumber has been informed, will fix by tomorrow.")
                .createdAt(LocalDateTime.now().minusDays(3))
                .build());

        complaintRepo.save(Complaint.builder()
                .tenant(priya).pg(pg1)
                .title("WiFi not reaching room 102")
                .description("The WiFi signal is very weak in room 102. Other rooms seem fine. Please check the router placement or add an extender.")
                .status(Complaint.ComplaintStatus.OPEN)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build());

        complaintRepo.save(Complaint.builder()
                .tenant(rohan).pg(pg1)
                .title("AC making noise")
                .description("The AC unit in my room makes a loud rattling sound every night. It is disturbing my sleep. Please get it serviced.")
                .status(Complaint.ComplaintStatus.RESOLVED)
                .ownerNote("AC has been serviced and the issue is resolved.")
                .createdAt(LocalDateTime.now().minusDays(10))
                .resolvedAt(LocalDateTime.now().minusDays(7))
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // MAINTENANCE REQUESTS
        // ═══════════════════════════════════════════════════════════════════
        maintenanceRepo.save(MaintenanceRequest.builder()
                .tenant(aarav).room(r101)
                .title("Replace tube light")
                .issue("The tube light in my room has stopped working. Need a replacement urgently as the room is very dark at night.")
                .priority(MaintenanceRequest.Priority.MEDIUM)
                .status(MaintenanceRequest.MaintenanceStatus.ASSIGNED)
                .assignedTo("Ramu Electrician")
                .createdAt(LocalDateTime.now().minusDays(2))
                .build());

        maintenanceRepo.save(MaintenanceRequest.builder()
                .tenant(priya).room(r102)
                .title("Wardrobe door hinge broken")
                .issue("The wardrobe hinge is broken and the door keeps falling off. Cannot use the wardrobe properly.")
                .priority(MaintenanceRequest.Priority.LOW)
                .status(MaintenanceRequest.MaintenanceStatus.PENDING)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // ANNOUNCEMENTS
        // ═══════════════════════════════════════════════════════════════════
        announcementRepo.save(Announcement.builder()
                .owner(owner).pg(pg1)
                .title("Water supply disruption — 25th May")
                .message("Dear residents, water supply will be off on 25th May from 9 AM to 2 PM due to BWSSB maintenance. Please store water in advance. Apologies for the inconvenience.")
                .priority(Announcement.Priority.HIGH)
                .createdAt(LocalDateTime.now().minusDays(2))
                .build());

        announcementRepo.save(Announcement.builder()
                .owner(owner).pg(pg1)
                .title("Rent due reminder — Pay by 5th")
                .message("Friendly reminder: monthly rent is due by the 5th. You can pay via UPI (rajesh@upi), bank transfer, or cash to the caretaker. Receipts will be marked in the app.")
                .priority(Announcement.Priority.NORMAL)
                .createdAt(LocalDateTime.now().minusDays(5))
                .build());

        announcementRepo.save(Announcement.builder()
                .owner(owner).pg(null)
                .title("Diwali celebration on the terrace 🪔")
                .message("All residents of Sunrise and Lotus Heights are invited to the Diwali celebration on the terrace. Date: 1st November, 7 PM onwards. Sweets, snacks, and music. Bring your friends!")
                .priority(Announcement.Priority.URGENT)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // NOTIFICATIONS — Keep a few unread for demo
        // ═══════════════════════════════════════════════════════════════════
        notifRepo.save(Notification.builder().user(aarav)
                .message("Your complaint 'Water leakage in bathroom' is now IN PROGRESS")
                .type("COMPLAINT").isRead(false).createdAt(LocalDateTime.now().minusDays(2)).build());
        notifRepo.save(Notification.builder().user(aarav)
                .message("Rent for " + lastMonth + " marked as PAID. Amount: ₹8500")
                .type("RENT").isRead(true).createdAt(LocalDateTime.now().minusMonths(1)).build());

        notifRepo.save(Notification.builder().user(priya)
                .message("New announcement: Water supply disruption — 25th May")
                .type("ANNOUNCEMENT").isRead(false).createdAt(LocalDateTime.now().minusDays(2)).build());

        notifRepo.save(Notification.builder().user(rohan)
                .message("Your complaint 'AC making noise' has been RESOLVED!")
                .type("COMPLAINT").isRead(false).createdAt(LocalDateTime.now().minusDays(7)).build());

        // ═══════════════════════════════════════════════════════════════════
        // FOOD MENU — Realistic Indian weekly menu for pg1
        // ═══════════════════════════════════════════════════════════════════
        seedMenu(pg1, FoodMenu.DayOfWeek.MON, "Idli, Sambar, Coconut Chutney, Filter Coffee", "Roti, Aloo Sabzi, Dal Tadka, Salad, Curd", "Tea & Marie biscuits", "Veg Pulao, Boondi Raita, Papad");
        seedMenu(pg1, FoodMenu.DayOfWeek.TUE, "Poha with peanuts, Banana, Tea", "Roti, Rajma Chawal, Salad, Pickle", "Samosa & Chai", "Jeera Rice, Chicken Curry, Salad");
        seedMenu(pg1, FoodMenu.DayOfWeek.WED, "Masala Dosa, Sambar, Chutney", "Roti, Paneer Bhurji, Mixed Dal, Salad", "Bread Pakora, Tea", "Veg Biryani, Raita, Pickle");
        seedMenu(pg1, FoodMenu.DayOfWeek.THU, "Upma with Chutney, Coffee", "Roti, Chana Masala, Salad, Curd", "Tea & Bourbon biscuits", "Pulao, Egg Curry, Salad");
        seedMenu(pg1, FoodMenu.DayOfWeek.FRI, "Aloo Paratha, Curd, Pickle", "Roti, Mixed Veg, Dal Fry", "Maggi & Tea", "Rice, Dal Tadka, Bhindi Sabzi");
        seedMenu(pg1, FoodMenu.DayOfWeek.SAT, "Idli, Vada, Sambar", "Special: Chole Bhature, Lassi", "Coffee & Cake", "Rice, Sambhar, Kerala Veg Curry");
        seedMenu(pg1, FoodMenu.DayOfWeek.SUN, "Puri, Aloo Sabzi, Halwa", "Special: Veg Biryani, Raita, Papad", "Tea & Pakoras", "Roti, Paneer Butter Masala, Gulab Jamun");

        // ═══════════════════════════════════════════════════════════════════
        // FORUM — Sample threads
        // ═══════════════════════════════════════════════════════════════════
        ForumPost fp1 = forumPostRepo.save(ForumPost.builder()
                .pg(pg1).author(owner).title("📢 Welcome to the community board!")
                .body("Hi everyone, use this space to discuss anything PG-related: trade ideas, ask for help, organize movie nights, whatever. Be respectful 🙏")
                .isPinned(true)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build());
        forumReplyRepo.save(ForumReply.builder().post(fp1).author(aarav)
                .body("Thanks Rajesh sir, looking forward to it!")
                .createdAt(LocalDateTime.now().minusDays(9)).build());

        ForumPost fp2 = forumPostRepo.save(ForumPost.builder()
                .pg(pg1).author(aarav).title("Anyone interested in a weekend trek to Nandi Hills?")
                .body("Planning a day trek to Nandi Hills this Saturday at 5 AM. Reply if you're in!")
                .isPinned(false)
                .createdAt(LocalDateTime.now().minusDays(2))
                .build());
        forumReplyRepo.save(ForumReply.builder().post(fp2).author(rohan)
                .body("Count me in! Should we book a cab together?")
                .createdAt(LocalDateTime.now().minusDays(1)).build());

        // ═══════════════════════════════════════════════════════════════════
        // PENDING ROOM REQUEST — for the GA demo (Ananya wants a SINGLE/floor1/AC room)
        // The perfect match is r105 (SINGLE, floor 1, AC, vacant) → score will be 100/100
        // ═══════════════════════════════════════════════════════════════════
        roomRequestRepo.save(RoomRequest.builder()
                .tenant(ananya).pg(pg1)
                .preferredType(Room.RoomType.SINGLE)
                .preferredFloor(1)
                .acPreference(true)
                .notes("Working professional, quiet preferred. Need AC and ground/first floor access.")
                .status(RoomRequest.Status.PENDING)
                .createdAt(LocalDateTime.now().minusHours(8))
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // PG REVIEWS — A couple of seed reviews so Search PGs shows ratings
        // ═══════════════════════════════════════════════════════════════════
        pgReviewRepo.save(PGReview.builder()
                .pg(pg1).tenant(aarav)
                .rating(5)
                .comment("Great PG, clean rooms, owner is very responsive. Food is consistently good and the location is unbeatable.")
                .build());

        pgReviewRepo.save(PGReview.builder()
                .pg(pg1).tenant(rohan)
                .rating(4)
                .comment("Comfortable stay, good amenities. Only issue is WiFi could be faster, but overall worth the money.")
                .build());

        // ═══════════════════════════════════════════════════════════════════
        // ELECTRICITY BILLS — Past 2 months for occupied rooms
        // ═══════════════════════════════════════════════════════════════════
        electricityBillRepo.save(ElectricityBill.builder()
                .room(r101).month(lastMonth)
                .amount(new BigDecimal("1450"))
                .note("Normal usage")
                .build());
        electricityBillRepo.save(ElectricityBill.builder()
                .room(r103).month(lastMonth)
                .amount(new BigDecimal("2100"))
                .note("Higher due to AC running all month")
                .build());

        log.info("✅ Nest Hub demo data seeded successfully!");
        log.info("   Owner login   → owner@demo.com  / demo123");
        log.info("   Tenant login  → priya@demo.com  / demo123  (active, partial-room demo)");
        log.info("   Tenant login  → aarav@demo.com  / demo123  (full history, paid + reviewed)");
        log.info("   Applicant     → ananya@demo.com / demo123  (pending room request — GA demo!)");
    }

    /** Helper: save 4 meals (Breakfast / Lunch / Snacks / Dinner) for one day of the week. */
    private void seedMenu(PG pg, FoodMenu.DayOfWeek day, String breakfast, String lunch, String snacks, String dinner) {
        foodMenuRepo.save(FoodMenu.builder().pg(pg).dayOfWeek(day).mealType(FoodMenu.MealType.BREAKFAST).items(breakfast).build());
        foodMenuRepo.save(FoodMenu.builder().pg(pg).dayOfWeek(day).mealType(FoodMenu.MealType.LUNCH).items(lunch).build());
        foodMenuRepo.save(FoodMenu.builder().pg(pg).dayOfWeek(day).mealType(FoodMenu.MealType.SNACKS).items(snacks).build());
        foodMenuRepo.save(FoodMenu.builder().pg(pg).dayOfWeek(day).mealType(FoodMenu.MealType.DINNER).items(dinner).build());
    }
}
