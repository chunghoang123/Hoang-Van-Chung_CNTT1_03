package com.fitslot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fitslot.exception.ApiException;
import com.fitslot.model.Booking;
import com.fitslot.model.BookingStatus;
import com.fitslot.model.ClassCategory;
import com.fitslot.model.Trainer;
import com.fitslot.repository.BookingRepository;
import com.fitslot.repository.RescheduleLogRepository;
import com.fitslot.repository.TrainerRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/** Kiểm tra lọc theo loại lớp (kết hợp trạng thái) và quy tắc check-in. Hôm nay của hệ thống: 2026-12-22. */
class BookingServiceListCheckInTest {

  private BookingRepository bookingRepository;
  private BookingService service;

  @BeforeEach
  void setUp() {
    bookingRepository = mock(BookingRepository.class);
    service = new BookingService(bookingRepository, mock(TrainerRepository.class), mock(RescheduleLogRepository.class), "2026-12-22");
  }

  private Trainer trainer(long id, ClassCategory category) {
    Trainer trainer = new Trainer();
    trainer.setId(id);
    trainer.setCategory(category);
    trainer.setSessionMinutes(60);
    return trainer;
  }

  private Booking booking(long id, Trainer trainer, BookingStatus status, LocalDate date) {
    Booking booking = new Booking();
    booking.setId(id);
    booking.setTrainer(trainer);
    booking.setStatus(status);
    booking.setSessionDate(date);
    booking.setStartTime(LocalTime.of(7, 0));
    booking.setPrice(185000);
    return booking;
  }

  @Test
  void listBookings_invalidCategory_throws400() {
    assertThatThrownBy(() -> service.listBookings(null, "PILATES"))
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void listBookings_combinesCategoryAndStatusFilters() {
    Trainer yoga = trainer(1, ClassCategory.YOGA);
    Trainer boxing = trainer(2, ClassCategory.BOXING);
    Booking yogaBooked = booking(1, yoga, BookingStatus.BOOKED, LocalDate.of(2026, 12, 22));
    Booking yogaCancelled = booking(2, yoga, BookingStatus.CANCELLED, LocalDate.of(2026, 12, 23));
    Booking boxingBooked = booking(3, boxing, BookingStatus.BOOKED, LocalDate.of(2026, 12, 24));
    when(bookingRepository.findAllByOrderBySessionDateAscStartTimeAscIdAsc())
        .thenReturn(List.of(yogaBooked, yogaCancelled, boxingBooked));

    List<Booking> result = service.listBookings("BOOKED", "YOGA");

    assertThat(result).containsExactly(yogaBooked);
  }

  @Test
  void checkInBookedOnToday_succeeds() {
    Booking booking = booking(1, trainer(1, ClassCategory.YOGA), BookingStatus.BOOKED, LocalDate.of(2026, 12, 22));
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
    when(bookingRepository.save(booking)).thenReturn(booking);

    Booking result = service.checkInBooking(1L);

    assertThat(result.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);
  }

  @Test
  void checkInNotBooked_throws409() {
    Booking booking = booking(1, trainer(1, ClassCategory.YOGA), BookingStatus.CHECKED_IN, LocalDate.of(2026, 12, 22));
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertThatThrownBy(() -> service.checkInBooking(1L))
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT));
  }

  @Test
  void checkInDifferentDate_throws409() {
    Booking booking = booking(1, trainer(1, ClassCategory.YOGA), BookingStatus.BOOKED, LocalDate.of(2026, 12, 25));
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertThatThrownBy(() -> service.checkInBooking(1L))
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT));
  }

  @Test
  void checkInNotFound_throws404() {
    when(bookingRepository.findById(9999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.checkInBooking(9999L))
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
  }
}
