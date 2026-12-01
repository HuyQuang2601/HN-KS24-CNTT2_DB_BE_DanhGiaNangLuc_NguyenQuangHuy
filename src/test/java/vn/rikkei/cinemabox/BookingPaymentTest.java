package vn.rikkei.cinemabox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@AutoConfigureMockMvc
class BookingPaymentTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Test
    void thanhToanBiTuChoiThiDuLieuKhongThayDoi() throws Exception {
        long bookingCount = bookingRepository.count();
        int seatsBefore = showtimeRepository.findById(14L).orElseThrow().getAvailableSeats();

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":14,\"quantity\":6}"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        int seatsAfter = showtimeRepository.findById(14L).orElseThrow().getAvailableSeats();
        assertThat(seatsAfter).isEqualTo(seatsBefore);
        assertThat(bookingRepository.count()).isEqualTo(bookingCount);
    }

    @Test
    void huyVeTraLaiGheVaChuyenTrangThaiCancelled() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":12,\"quantity\":1}"))
                .andExpect(status().isCreated())
                .andReturn();

        Long bookingId = bookingRepository.findAll().stream()
                .filter(booking -> "CONFIRMED".equals(booking.getStatus()))
                .reduce((first, second) -> second)
                .orElseThrow()
                .getId();
        int seatsBeforeCancel = showtimeRepository.findById(12L).orElseThrow().getAvailableSeats();

        mvc.perform(post("/api/bookings/" + bookingId + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        int seatsAfterCancel = showtimeRepository.findById(12L).orElseThrow().getAvailableSeats();
        assertThat(seatsAfterCancel).isEqualTo(seatsBeforeCancel + 1);
    }

    @Test
    void datVeDongThoiKhongBanVuotGhe() throws Exception {
        int seatsBefore = showtimeRepository.findById(1L).orElseThrow().getAvailableSeats();
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch ready = new CountDownLatch(10);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(10);
        AtomicInteger successes = new AtomicInteger();

        for (int i = 0; i < 10; i++) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    mvc.perform(post("/api/bookings")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"customerId\":2,\"showtimeId\":1,\"quantity\":4}"))
                            .andExpect(result -> {
                                int status = result.getResponse().getStatus();
                                if (status == 201) successes.incrementAndGet();
                            });
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        int seatsAfter = showtimeRepository.findById(1L).orElseThrow().getAvailableSeats();
        assertThat(seatsBefore - seatsAfter).isEqualTo(successes.get() * 4);
        assertThat(seatsAfter).isGreaterThanOrEqualTo(0);
    }
}
