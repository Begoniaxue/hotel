package com.hotel.config;

import com.hotel.entity.Booking;
import com.hotel.entity.CleaningTask;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.mapper.BookingMapper;
import com.hotel.mapper.CleaningTaskMapper;
import com.hotel.service.BookingService;
import com.hotel.service.CleaningTaskService;
import com.hotel.service.RoomService;
import com.hotel.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final BookingService bookingService;
    private final CleaningTaskService cleaningTaskService;
    private final RoomService roomService;
    private final UserService userService;
    private final BookingMapper bookingMapper;
    private final CleaningTaskMapper cleaningTaskMapper;

    public DataInitializer(BookingService bookingService,
                           CleaningTaskService cleaningTaskService,
                           RoomService roomService,
                           UserService userService,
                           BookingMapper bookingMapper,
                           CleaningTaskMapper cleaningTaskMapper) {
        this.bookingService = bookingService;
        this.cleaningTaskService = cleaningTaskService;
        this.roomService = roomService;
        this.userService = userService;
        this.bookingMapper = bookingMapper;
        this.cleaningTaskMapper = cleaningTaskMapper;
    }

    @Override
    public void run(String... args) {
        try {
            initBookings();
        } catch (Exception e) {
            System.err.println("初始化预订数据失败: " + e.getMessage());
        }
        try {
            initCleaningTasks();
        } catch (Exception e) {
            System.err.println("初始化保洁任务失败: " + e.getMessage());
        }
    }

    private void initBookings() {
        Long bookingCount = bookingMapper.selectCount(null);
        if (bookingCount != null && bookingCount > 0) {
            return;
        }

        List<Room> rooms = roomService.getAllRooms();
        if (rooms == null || rooms.isEmpty()) return;

        LocalDate today = LocalDate.now();

        if (rooms.size() > 0) {
            try {
                Booking b1 = new Booking();
                b1.setRoomId(rooms.get(0).getId());
                b1.setGuestName("张三");
                b1.setGuestPhone("13900001111");
                b1.setGuestIdCard("110101199001011234");
                b1.setCheckinDate(today.minusDays(2));
                b1.setCheckoutDate(today.plusDays(2));
                b1.setDeposit(new BigDecimal("200"));
                b1.setStatus("CHECKED_IN");
                b1.setTags("VIP");
                bookingService.addBooking(b1);
            } catch (Exception e) {
                System.err.println("初始化预订 b1 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 1) {
            try {
                Booking b2 = new Booking();
                b2.setRoomId(rooms.get(1).getId());
                b2.setGuestName("李四");
                b2.setGuestPhone("13900002222");
                b2.setGuestIdCard("110101199202022345");
                b2.setCheckinDate(today.plusDays(1));
                b2.setCheckoutDate(today.plusDays(4));
                b2.setDeposit(new BigDecimal("300"));
                b2.setStatus("PENDING");
                b2.setTags("LONG_STAY");
                bookingService.addBooking(b2);
            } catch (Exception e) {
                System.err.println("初始化预订 b2 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 2) {
            try {
                Booking b3 = new Booking();
                b3.setRoomId(rooms.get(2).getId());
                b3.setGuestName("王五");
                b3.setGuestPhone("13900003333");
                b3.setGuestIdCard("110101198803033456");
                b3.setCheckinDate(today.minusDays(5));
                b3.setCheckoutDate(today.minusDays(1));
                b3.setDeposit(new BigDecimal("200"));
                b3.setStatus("CHECKED_OUT");
                bookingService.addBooking(b3);
            } catch (Exception e) {
                System.err.println("初始化预订 b3 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 4) {
            try {
                Booking b4 = new Booking();
                b4.setRoomId(rooms.get(4).getId());
                b4.setGuestName("赵六");
                b4.setGuestPhone("13900004444");
                b4.setGuestIdCard("110101199505054567");
                b4.setCheckinDate(today.plusDays(3));
                b4.setCheckoutDate(today.plusDays(6));
                b4.setDeposit(new BigDecimal("500"));
                b4.setStatus("PENDING");
                b4.setTags("GROUP");
                bookingService.addBooking(b4);
            } catch (Exception e) {
                System.err.println("初始化预订 b4 失败: " + e.getMessage());
            }
        }
    }

    private void initCleaningTasks() {
        Long taskCount = cleaningTaskMapper.selectCount(null);
        if (taskCount != null && taskCount > 0) {
            return;
        }

        List<Room> rooms = roomService.getAllRooms();
        List<User> cleaners = userService.getUserByRole("CLEANER");
        if (rooms == null || rooms.isEmpty()) return;
        User cleaner1 = cleaners != null && cleaners.size() > 0 ? cleaners.get(0) : null;
        User cleaner2 = cleaners != null && cleaners.size() > 1 ? cleaners.get(1) : null;

        LocalDateTime now = LocalDateTime.now();

        if (rooms.size() > 0) {
            try {
                CleaningTask t1 = new CleaningTask();
                t1.setTaskNo(cleaningTaskService.generateTaskNo());
                t1.setRoomId(rooms.get(0).getId());
                if (cleaner1 != null) {
                    t1.setCleanerId(cleaner1.getId());
                    t1.setAssignedAt(now.minusHours(2));
                }
                t1.setTaskType("DAILY");
                t1.setStatus("PENDING");
                t1.setPriority("NORMAL");
                t1.setRemark("日常清洁");
                t1.setCreatedAt(now.minusHours(3));
                t1.setUpdatedAt(now.minusHours(2));
                t1.setCreatedBy(1L);
                cleaningTaskService.addCleaningTask(t1);
            } catch (Exception e) {
                System.err.println("初始化保洁任务 t1 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 2) {
            try {
                CleaningTask t2 = new CleaningTask();
                t2.setTaskNo(cleaningTaskService.generateTaskNo());
                t2.setRoomId(rooms.get(2).getId());
                if (cleaner1 != null) {
                    t2.setCleanerId(cleaner1.getId());
                    t2.setAssignedAt(now.minusHours(5));
                }
                t2.setTaskType("CHECKOUT");
                t2.setStatus("IN_PROGRESS");
                t2.setPriority("HIGH");
                t2.setRemark("退房清洁，客人刚走");
                t2.setStartedAt(now.minusHours(1));
                t2.setCreatedAt(now.minusDays(1));
                t2.setUpdatedAt(now.minusHours(1));
                t2.setCreatedBy(1L);
                cleaningTaskService.addCleaningTask(t2);
                if (cleaner1 != null) {
                    t2.setCleanerId(cleaner1.getId());
                    t2.setAssignedAt(now.minusHours(5));
                    cleaningTaskService.updateCleaningTask(t2);
                }
            } catch (Exception e) {
                System.err.println("初始化保洁任务 t2 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 3) {
            try {
                CleaningTask t3 = new CleaningTask();
                t3.setTaskNo(cleaningTaskService.generateTaskNo());
                t3.setRoomId(rooms.get(3).getId());
                t3.setTaskType("SPECIAL");
                t3.setStatus("PENDING");
                t3.setPriority("HIGH");
                t3.setRemark("深清洁，地毯需要清洗");
                t3.setCreatedAt(now.minusHours(4));
                t3.setUpdatedAt(now.minusHours(4));
                t3.setCreatedBy(1L);
                cleaningTaskService.addCleaningTask(t3);
            } catch (Exception e) {
                System.err.println("初始化保洁任务 t3 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 5 && cleaner2 != null) {
            try {
                CleaningTask t4 = new CleaningTask();
                t4.setTaskNo(cleaningTaskService.generateTaskNo());
                t4.setRoomId(rooms.get(5).getId());
                t4.setCleanerId(cleaner2.getId());
                t4.setAssignedAt(now.minusDays(1));
                t4.setTaskType("DAILY");
                t4.setStatus("COMPLETED");
                t4.setPriority("LOW");
                t4.setRemark("已完成");
                t4.setStartedAt(now.minusDays(1).plusHours(2));
                t4.setCompletedAt(now.minusDays(1).plusHours(4));
                t4.setCreatedAt(now.minusDays(2));
                t4.setUpdatedAt(now.minusDays(1).plusHours(4));
                t4.setCreatedBy(1L);
                cleaningTaskService.addCleaningTask(t4);
                t4.setStatus("COMPLETED");
                cleaningTaskService.updateCleaningTask(t4);
            } catch (Exception e) {
                System.err.println("初始化保洁任务 t4 失败: " + e.getMessage());
            }
        }

        if (rooms.size() > 6) {
            try {
                CleaningTask t5 = new CleaningTask();
                t5.setTaskNo(cleaningTaskService.generateTaskNo());
                t5.setRoomId(rooms.get(6).getId());
                if (cleaner2 != null) {
                    t5.setCleanerId(cleaner2.getId());
                    t5.setAssignedAt(now.minusMinutes(30));
                }
                t5.setTaskType("CHECKOUT");
                t5.setStatus("PENDING");
                t5.setPriority("NORMAL");
                t5.setRemark("退房待清洁");
                t5.setCreatedAt(now.minusMinutes(45));
                t5.setUpdatedAt(now.minusMinutes(30));
                t5.setCreatedBy(1L);
                cleaningTaskService.addCleaningTask(t5);
            } catch (Exception e) {
                System.err.println("初始化保洁任务 t5 失败: " + e.getMessage());
            }
        }
    }
}
